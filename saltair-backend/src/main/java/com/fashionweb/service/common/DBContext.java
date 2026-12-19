package com.fashionweb.service.common;


import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Tạo kết nối MySQL và chạy transaction. Đọc thông tin từ db.properties trên classpath
 * (src/main/resources/db.properties, sao chép từ db.properties.example).
 */
public final class DBContext {
    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(DBContext.class.getName());


    /**
     * Mã lỗi MySQL khi trùng giá trị ở cột UNIQUE hoặc khóa chính (ER_DUP_ENTRY). Không dùng SQLState vì MySQL trả
     * chung SQLState 23000 cho cả lỗi trùng khóa lẫn lỗi khóa ngoại.
     */
    public static final int DUPLICATE_ENTRY = 1062;
    private static final int DEADLOCK = 1213;
    private static final int MAX_ATTEMPTS = 3;

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DBContext.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
        // Tomcat không tự đăng ký driver nằm trong WEB-INF/lib với DriverManager
        // (lỗi "No suitable driver found"), nên nạp driver MySQL thủ công.
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    // Lớp tiện ích chỉ có hàm static, không tạo đối tượng.
    private DBContext() {
    }

    /** Một phần việc chạy trong transaction, nhận Connection chung để mọi câu SQL cùng commit hoặc cùng rollback. */
    @FunctionalInterface
    public interface SqlWork<T> {
        T run(Connection con) throws SQLException;
    }

    /** Pool kết nối, tạo lười ở lần gọi đầu tiên để thiếu db.properties vẫn báo lỗi rõ ràng như trước. */
    private static volatile HikariDataSource pool;

    private static HikariDataSource pool() {
        HikariDataSource p = pool;
        if (p == null) {
            synchronized (DBContext.class) {
                p = pool;
                if (p == null) {
                    HikariConfig cfg = new HikariConfig();
                    cfg.setPoolName("saltair-pool");
                    cfg.setJdbcUrl(url());
                    cfg.setUsername(username());
                    cfg.setPassword(password());
                    cfg.setMaximumPoolSize(intProp("db.pool.max", 10));
                    cfg.setMinimumIdle(intProp("db.pool.minIdle", 2));
                    cfg.setConnectionTimeout(10_000);
                    cfg.setKeepaliveTime(120_000);   // giữ kết nối sống, tránh MySQL/Railway cắt kết nối rảnh
                    cfg.setMaxLifetime(25 * 60_000L);
                    cfg.setInitializationFailTimeout(-1); // không chặn khởi động nếu DB chưa sẵn sàng
                    pool = p = new HikariDataSource(cfg);
                }
            }
        }
        return p;
    }

    private static int intProp(String key, int def) {
        try {
            return Integer.parseInt(PROPS.getProperty(key, String.valueOf(def)).trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    /**
     * Mượn kết nối từ pool; DAO mở bằng try-with-resources nên close() chỉ trả kết nối về pool (không đóng thật),
     * kể cả autoCommit đã bị tắt trong transaction cũng được Hikari đặt lại khi trả về.
     */
    public static Connection getConnection() throws SQLException {
        return pool().getConnection();
    }

    /** Mở sẵn kết nối tối thiểu của pool khi ứng dụng khởi động (gọi từ WarmupListener). */
    public static void warmUp() {
        try (Connection con = getConnection()) {
            con.isValid(2);
        } catch (Exception e) {
            // DB chưa sẵn sàng: request đầu tiên sẽ tự thử lại
            LOG.log(java.util.logging.Level.WARNING, "Chưa mở được kết nối DB lúc khởi động: {0}", e.getClass().getSimpleName());
        }
    }

    /** Đóng pool khi ứng dụng dừng để không rò rỉ kết nối. */
    public static void shutdown() {
        HikariDataSource p = pool;
        if (p != null) {
            p.close();
        }
    }

    /**
     * Chạy work trong MỘT transaction: xong thì commit, có lỗi (SQL hoặc ValidationException) thì rollback toàn bộ rồi
     * ném lại lỗi đó. Gom một chỗ đoạn setAutoCommit/commit/rollback mà đặt hàng, hủy đơn, lưu sản phẩm đều cần.
     *
     * @param errorMessage câu bọc trong DataAccessException khi lỗi SQL
     */
    public static <T> T inTransaction(String errorMessage, SqlWork<T> work) {
        for (int attempt = 1; ; attempt++) {
            try (Connection con = getConnection()) {
                con.setAutoCommit(false);
                try {
                    T result = work.run(con);
                    con.commit();
                    return result;
                } catch (SQLException | RuntimeException e) {
                    con.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                if (attempt >= MAX_ATTEMPTS || !isDeadlock(e)) {
                    throw new DataAccessException(errorMessage, e);
                }
            } catch (DataAccessException e) {
                if (attempt >= MAX_ATTEMPTS || !isDeadlock(e)) {
                    throw e;
                }
            }
        }
    }

    /**
     * true khi MySQL vừa hủy transaction vì khóa chéo với transaction khác. Dữ liệu đã rollback nên chạy lại từ đầu là an
     * toàn; vì vậy {@code work} không được gửi mail, gọi API ngoài hay giữ lại thay đổi trên đối tượng giữa hai lần chạy.
     */
    static boolean isDeadlock(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SQLException s && s.getErrorCode() == DEADLOCK) {
                return true;
            }
        }
        return false;
    }

    /** true khi lỗi (hoặc nguyên nhân của nó) là vi phạm UNIQUE: dùng để xử lý hai request trùng nhau đến cùng lúc. */
    public static boolean isUniqueViolation(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SQLException s && s.getErrorCode() == DUPLICATE_ENTRY) {
                return true;
            }
        }
        return false;
    }

    // Đọc từng khóa riêng để báo lỗi rõ khi thiếu db.properties, thay vì lỗi kết nối khó hiểu.
    private static String url() {
        String url = PROPS.getProperty("db.url");
        if (url == null) {
            throw new IllegalStateException("Thiếu db.properties: hãy sao chép db.properties.example thành db.properties");
        }
        return url;
    }

    /** Tài khoản đăng nhập CSDL (khóa db.username). */
    private static String username() {
        return PROPS.getProperty("db.username");
    }

    /** Mật khẩu CSDL (khóa db.password); không có giá trị mặc định để không có mật khẩu nào nằm trong code. */
    private static String password() {
        return PROPS.getProperty("db.password");
    }
}

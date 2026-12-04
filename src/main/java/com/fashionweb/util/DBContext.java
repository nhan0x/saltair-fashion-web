package com.fashionweb.util;

import com.fashionweb.exception.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Tạo kết nối PostgreSQL và chạy transaction. Đọc thông tin từ db.properties trên classpath
 * (src/main/resources khi chạy trên IntelliJ, thư mục /config khi chạy bằng Docker).
 */
public final class DBContext {

    /** Mã SQLState khi vi phạm ràng buộc UNIQUE (chuẩn SQL, PostgreSQL trả đúng mã này). */
    public static final String UNIQUE_VIOLATION = "23505";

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
        // (lỗi "No suitable driver found"), nên nạp driver PostgreSQL thủ công.
        try {
            Class.forName("org.postgresql.Driver");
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

    /** Kết nối mới cho mỗi lần gọi; DAO mở bằng try-with-resources nên luôn được đóng. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url(), username(), password());
    }

    /**
     * Chạy work trong MỘT transaction: xong thì commit, có lỗi (SQL hoặc ValidationException) thì rollback toàn bộ rồi
     * ném lại lỗi đó. Gom một chỗ đoạn setAutoCommit/commit/rollback mà đặt hàng, hủy đơn, lưu sản phẩm đều cần.
     *
     * @param errorMessage câu bọc trong DataAccessException khi lỗi SQL
     */
    public static <T> T inTransaction(String errorMessage, SqlWork<T> work) {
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
            throw new DataAccessException(errorMessage, e);
        }
    }

    /** true khi lỗi (hoặc nguyên nhân của nó) là vi phạm UNIQUE: dùng để xử lý hai request trùng nhau đến cùng lúc. */
    public static boolean isUniqueViolation(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SQLException s && UNIQUE_VIOLATION.equals(s.getSQLState())) {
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

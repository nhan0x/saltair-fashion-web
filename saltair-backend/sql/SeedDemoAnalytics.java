import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Tự động đồng bộ CSDL MySQL cho SALTAIR (chạy an toàn nhiều lần trên cả Windows & macOS):
 *  1. Kiểm tra kết nối MySQL theo db.properties; tự thêm allowPublicKeyRetrieval=true&useSSL=false nếu thiếu.
 *     Nếu sai mật khẩu, tự thử các mật khẩu phổ biến (rỗng, root, 123456...) hoặc hỏi trực tiếp và lưu lại db.properties.
 *  2. Nếu chưa có database saltair hoặc chưa có bảng/sản phẩm (hoặc truyền --reset-db), tự động nạp saltair.sql.
 *  3. Tự động nạp dữ liệu thống kê mẫu (90 khách hàng, ~511 đơn hàng, ~986 chi tiết đơn, 240 đánh giá, 130 yêu thích)
 *     nếu chưa có SADM% (hoặc truyền --force / --reset-db).
 *
 * Mã thoát (exit code):
 *  - 0  : Hoàn tất bình thường.
 *  - 10 : Hoàn tất và đã cập nhật db.properties (script khởi động sẽ tự cập nhật lại db.properties trong saltair.war).
 */
public class SeedDemoAnalytics {

    /** Ghi log ra stdout, chỉ in nội dung (không thông tin đăng nhập). Thay cho System.out.println trực tiếp. */
    private static final java.util.logging.Logger LOG = createLogger();

    private static java.util.logging.Logger createLogger() {
        java.util.logging.Logger logger = java.util.logging.Logger.getLogger("SeedDemoAnalytics");
        logger.setUseParentHandlers(false);
        java.util.logging.StreamHandler handler = new java.util.logging.StreamHandler(System.out, new java.util.logging.Formatter() {
            @Override
            public String format(java.util.logging.LogRecord r) {
                return r.getMessage() + System.lineSeparator();
            }
        }) {
            @Override
            public synchronized void publish(java.util.logging.LogRecord r) {
                super.publish(r);
                flush();
            }
        };
        logger.addHandler(handler);
        return logger;
    }

    private static final int EXIT_DB_PROPS_UPDATED = 10;

    static class VariantInfo {
        int variantId, productId;
        String productName, colorName, sizeName, image;
        long price;
    }

    public static void main(String[] args) {
        boolean forceSeed = false;
        boolean resetDb = false;
        boolean checkSqlOnly = false;
        String propPath = "saltair-backend/src/main/resources/db.properties";
        String sqlPath = "saltair-backend/sql/saltair.sql";

        for (String a : args) {
            if ("--force".equalsIgnoreCase(a) || "reseed".equalsIgnoreCase(a)) {
                forceSeed = true;
            } else if ("--reset-db".equalsIgnoreCase(a) || "resetdb".equalsIgnoreCase(a)) {
                resetDb = true;
                forceSeed = true;
            } else if ("--check-sql".equalsIgnoreCase(a)) {
                checkSqlOnly = true;
            } else if (a.endsWith(".properties")) {
                propPath = a;
            } else if (a.endsWith(".sql")) {
                sqlPath = a;
            }
        }

        if (checkSqlOnly) {
            try {
                List<String> stmts = parseSqlFile(new File(sqlPath));
                LOG.info("[CHECK-SQL] Parsed " + stmts.size() + " SQL statements from " + sqlPath);
            } catch (Exception e) {
                LOG.severe("[CHECK-SQL] Failed: " + e.getMessage());
                System.exit(1);
            }
            return;
        }

        File propFile = new File(propPath);
        if (!propFile.exists()) {
            LOG.info("[DB-SYNC] Khong tim thay " + propPath + " — bo qua dong bo CSDL.");
            return;
        }

        Properties props = new Properties();
        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(propFile), StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (Exception e) {
            LOG.info("[DB-SYNC] Khong doc duoc db.properties: " + e.getMessage());
            return;
        }

        String origUrl = props.getProperty("db.url", "").trim();
        String user = props.getProperty("db.username", "root").trim();
        String pass = props.getProperty("db.password", "");
        if (origUrl.isBlank()) {
            LOG.info("[DB-SYNC] db.url dang de trong — bo qua dong bo CSDL.");
            return;
        }

        boolean propsChanged = false;
        String url = ensureSafeMysqlParams(origUrl);
        if (!url.equals(origUrl)) {
            propsChanged = true;
        }

        String dbName = extractDatabaseName(url);
        String serverUrl = stripDatabaseName(url);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            LOG.warning("[DB-SYNC] Khong nap duoc driver MySQL: " + e.getMessage());
        }

        // 1. Kết nối tới MySQL Server (tự thử mật khẩu phổ biến hoặc hỏi người dùng nếu sai)
        String[] resolvedCreds = resolveMySqlCredentials(serverUrl, user, pass);
        if (resolvedCreds == null) {
            LOG.info("[DB-SYNC] Canh bao: Khong ket noi duoc MySQL. Hay kiem tra MySQL dang chay va db.properties.");
            return;
        }
        if (!resolvedCreds[0].equals(user) || !resolvedCreds[1].equals(pass)) {
            user = resolvedCreds[0];
            pass = resolvedCreds[1];
            propsChanged = true;
        }

        if (propsChanged) {
            saveDbProperties(propFile, url, user, pass);
            LOG.info("[DB-SYNC] Da tu dong cap nhat db.properties voi thong tin ket noi MySQL hop le.");
        }

        // 2. Kiểm tra schema & dữ liệu gốc (saltair.sql)
        boolean needImportBase = resetDb;
        if (!needImportBase) {
            needImportBase = !isBaseSchemaReady(url, user, pass);
        }

        if (needImportBase) {
            File sqlFile = new File(sqlPath);
            if (!sqlFile.exists()) {
                LOG.info("[DB-SYNC] Khong tim thay file " + sqlPath + " de nap CSDL goc.");
                return;
            }
            LOG.info("[DB-SYNC] Dang tu dong nap CSDL goc tu " + sqlFile.getName() + " (15 bang + san pham + tai khoan mau)...");
            if (!importSqlFile(serverUrl, user, pass, sqlFile, dbName)) {
                LOG.info("[DB-SYNC] Loi khi nap " + sqlFile.getName() + ".");
                return;
            }
            LOG.info("[DB-SYNC] Da nap xong CSDL goc (" + dbName + ")!");
        } else {
            LOG.info("[DB-SYNC] CSDL goc (" + dbName + ") da san sang.");
        }

        // 3. Nạp dữ liệu thống kê demo cho Dashboard Admin (an toàn khi chạy nhiều lần)
        seedDemoAnalytics(url, user, pass, forceSeed);

        if (propsChanged) {
            System.exit(EXIT_DB_PROPS_UPDATED);
        }
    }

    private static String ensureSafeMysqlParams(String url) {
        String updated = url;
        if (!updated.contains("allowPublicKeyRetrieval=")) {
            updated += (updated.contains("?") ? "&" : "?") + "allowPublicKeyRetrieval=true";
        }
        if (!updated.contains("useSSL=")) {
            updated += (updated.contains("?") ? "&" : "?") + "useSSL=false";
        }
        return updated;
    }

    private static String extractDatabaseName(String url) {
        int q = url.indexOf('?');
        String base = (q >= 0) ? url.substring(0, q) : url;
        int schemeIdx = base.indexOf("://");
        if (schemeIdx < 0) return "saltair";
        int slashIdx = base.indexOf('/', schemeIdx + 3);
        if (slashIdx < 0 || slashIdx == base.length() - 1) return "saltair";
        return base.substring(slashIdx + 1);
    }

    private static String stripDatabaseName(String url) {
        int q = url.indexOf('?');
        String base = (q >= 0) ? url.substring(0, q) : url;
        String query = (q >= 0) ? url.substring(q) : "";
        int schemeIdx = base.indexOf("://");
        if (schemeIdx < 0) return url;
        int slashIdx = base.indexOf('/', schemeIdx + 3);
        if (slashIdx < 0) return base + "/" + query;
        return base.substring(0, slashIdx + 1) + query;
    }

    private static String[] resolveMySqlCredentials(String serverUrl, String user, String pass) {
        SQLException lastErr = null;
        try (Connection ignored = DriverManager.getConnection(serverUrl, user, pass)) {
            return new String[]{user, pass};
        } catch (SQLException e) {
            lastErr = e;
        }

        // Nếu không phải lỗi sai mật khẩu (ví dụ MySQL chưa bật), dừng ngay tránh chờ lâu
        if (!isAuthError(lastErr)) {
            LOG.info("[DB-SYNC] Khong ket noi duoc cong MySQL: " + lastErr.getMessage());
            return null;
        }

        // Thử các mật khẩu local phổ biến trên Windows (XAMPP, Laragon, MySQL Installer)
        String[] commonPasswords = {"", "root", "123456", "admin", "12345678", "password", "mysql"};
        for (String candidate : commonPasswords) {
            if (candidate.equals(pass)) continue;
            try (Connection ignored = DriverManager.getConnection(serverUrl, user, candidate)) {
                LOG.info("[DB-SYNC] Tu dong nhan dien mat khau MySQL thanh cong.");
                return new String[]{user, candidate};
            } catch (SQLException e) {
                // Mật khẩu thử này không đúng, thử mật khẩu kế tiếp
                LOG.fine("[DB-SYNC] Mat khau thu khong khop (ma loi " + e.getErrorCode() + ")");
            }
        }

        // Hỏi trực tiếp người dùng nếu đang chạy trong terminal tương tác
        Console console = System.console();
        if (console != null) {
            LOG.info("");
            LOG.info("[DB-SYNC] Mat khau MySQL trong db.properties chua khop voi may cua ban.");
            for (int attempt = 1; attempt <= 3; attempt++) {
                String inputUser = console.readLine("  Nhap MySQL username [mac dinh: %s]: ", user);
                if (inputUser != null && !inputUser.trim().isEmpty()) {
                    user = inputUser.trim();
                }
                char[] pwChars = console.readPassword("  Nhap MySQL password cho '%s' (Enter neu de trong): ", user);
                String inputPass = (pwChars != null) ? new String(pwChars) : "";
                try (Connection ignored = DriverManager.getConnection(serverUrl, user, inputPass)) {
                    LOG.info("[DB-SYNC] Ket noi MySQL thanh cong!");
                    return new String[]{user, inputPass};
                } catch (SQLException e) {
                    LOG.info("  [LOI] Dang nhap MySQL that bai (lan " + attempt + "/3): " + e.getMessage());
                }
            }
        } else {
            LOG.info("[DB-SYNC] Ket noi MySQL that bai: sai tai khoan. Hay cap nhat thong tin dang nhap trong db.properties.");
        }
        return null;
    }

    private static boolean isAuthError(SQLException e) {
        if (e == null) return false;
        int code = e.getErrorCode();
        String msg = e.getMessage() != null ? e.getMessage().toLowerCase(Locale.ROOT) : "";
        return code == 1045 || msg.contains("access denied");
    }

    private static void saveDbProperties(File propFile, String url, String user, String pass) {
        String content = "# Cau hinh ket noi MySQL (tu dong tao/cap nhat boi start-saltair)\n"
                + "db.url=" + url + "\n"
                + "db.username=" + user + "\n"
                + "db.password=" + pass + "\n";
        try {
            Files.writeString(propFile.toPath(), content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOG.info("[DB-SYNC] Canh bao: Khong ghi duoc db.properties: " + e.getMessage());
        }
    }

    private static boolean isBaseSchemaReady(String url, String user, String pass) {
        try (Connection con = DriverManager.getConnection(url, user, pass);
             Statement st = con.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM products")) {
                if (!rs.next() || rs.getInt(1) == 0) {
                    return false;
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
                if (!rs.next() || rs.getInt(1) == 0) {
                    return false;
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM product_variants")) {
                if (!rs.next() || rs.getInt(1) == 0) {
                    return false;
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM orders")) {
                rs.next();
            }
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private static boolean importSqlFile(String serverUrl, String user, String pass, File sqlFile, String dbName) {
        try {
            List<String> statements = parseSqlFile(sqlFile);
            try (Connection con = DriverManager.getConnection(serverUrl, user, pass);
                 Statement st = con.createStatement()) {
                int executed = 0;
                for (String sql : statements) {
                    if (sql.isEmpty()) continue;
                    st.execute(sql);
                    executed++;
                }
                LOG.info("[DB-SYNC] Da thuc thi " + executed + " cau lenh SQL cho CSDL '" + dbName + "'.");
                return true;
            }
        } catch (Exception e) {
            LOG.info("[DB-SYNC] Loi thuc thi saltair.sql: " + e.getMessage());
            return false;
        }
    }

    /**
     * Tách file SQL chuẩn UTF-8 thành từng câu lệnh độc lập:
     * bỏ qua comment (-- ..., # ..., /* ... *\/) và giữ nguyên dấu ';' bên trong chuỗi nháy đơn/kép.
     */
    static List<String> parseSqlFile(File sqlFile) throws IOException {
        String raw = Files.readString(sqlFile.toPath(), StandardCharsets.UTF_8);
        if (!raw.isEmpty() && raw.charAt(0) == '\uFEFF') {
            raw = raw.substring(1); // Bỏ UTF-8 BOM nếu có
        }

        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int len = raw.length();
        boolean inSingle = false;
        boolean inDouble = false;
        boolean inBacktick = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        for (int i = 0; i < len; i++) {
            char c = raw.charAt(i);
            char next = (i + 1 < len) ? raw.charAt(i + 1) : '\0';

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    current.append('\n');
                }
                continue;
            }
            if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++;
                }
                continue;
            }
            if (inSingle) {
                current.append(c);
                if (c == '\\' && i + 1 < len) {
                    current.append(next);
                    i++;
                } else if (c == '\'') {
                    if (next == '\'') {
                        current.append(next);
                        i++;
                    } else {
                        inSingle = false;
                    }
                }
                continue;
            }
            if (inDouble) {
                current.append(c);
                if (c == '\\' && i + 1 < len) {
                    current.append(next);
                    i++;
                } else if (c == '"') {
                    if (next == '"') {
                        current.append(next);
                        i++;
                    } else {
                        inDouble = false;
                    }
                }
                continue;
            }
            if (inBacktick) {
                current.append(c);
                if (c == '`') {
                    inBacktick = false;
                }
                continue;
            }

            // Bắt đầu comment ngoài chuỗi
            if (c == '-' && next == '-' && (i + 2 >= len || Character.isWhitespace(raw.charAt(i + 2)))) {
                inLineComment = true;
                i++;
                continue;
            }
            if (c == '#') {
                inLineComment = true;
                continue;
            }
            if (c == '/' && next == '*') {
                inBlockComment = true;
                i++;
                continue;
            }

            if (c == '\'') {
                inSingle = true;
                current.append(c);
            } else if (c == '"') {
                inDouble = true;
                current.append(c);
            } else if (c == '`') {
                inBacktick = true;
                current.append(c);
            } else if (c == ';') {
                String stmt = current.toString().trim();
                if (!stmt.isEmpty()) {
                    statements.add(stmt);
                }
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        String tail = current.toString().trim();
        if (!tail.isEmpty()) {
            statements.add(tail);
        }
        return statements;
    }

    private static void seedDemoAnalytics(String url, String user, String pass, boolean force) {
        try (Connection con = DriverManager.getConnection(url, user, pass)) {
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM orders WHERE order_code LIKE 'SADM%'")) {
                rs.next();
                int existing = rs.getInt(1);
                if (existing >= 100 && !force) {
                    LOG.info("[SEED] Du lieu thong ke demo da co san (" + existing + " don hang) — bo qua.");
                    return;
                }
            } catch (SQLException e) {
                LOG.info("[SEED] Bang CSDL chua san sang: " + e.getMessage());
                return;
            }

            con.setAutoCommit(false);

            try (Statement st = con.createStatement()) {
                st.executeUpdate("DELETE FROM orders WHERE order_code LIKE 'SADM%'");
                st.executeUpdate("DELETE FROM users WHERE email LIKE 'demo.kh%@saltair.vn'");
            }

            List<VariantInfo> variants = new ArrayList<>();
            Map<Integer, List<VariantInfo>> byProduct = new LinkedHashMap<>();
            String vSql = "SELECT pv.id, p.id, p.name, c.name, s.name, COALESCE(p.image_thumb, p.image), p.price "
                    + "FROM product_variants pv "
                    + "JOIN products p ON p.id = pv.product_id AND p.is_deleted = FALSE "
                    + "JOIN colors c ON c.id = pv.color_id "
                    + "JOIN sizes s ON s.id = pv.size_id";
            try (PreparedStatement ps = con.prepareStatement(vSql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VariantInfo v = new VariantInfo();
                    v.variantId = rs.getInt(1);
                    v.productId = rs.getInt(2);
                    v.productName = rs.getString(3);
                    v.colorName = rs.getString(4);
                    v.sizeName = rs.getString(5);
                    v.image = rs.getString(6);
                    v.price = rs.getLong(7);
                    variants.add(v);
                    byProduct.computeIfAbsent(v.productId, k -> new ArrayList<>()).add(v);
                }
            }
            if (variants.isEmpty()) {
                LOG.info("[SEED] Chua co san pham trong DB — bo qua nap du lieu thong ke.");
                con.rollback();
                return;
            }
            List<Integer> productIds = new ArrayList<>(byProduct.keySet());

            String sampleHash = "$2a$10$demoSaltairHashPlaceholder000000000000000000000000000";
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT password_hash FROM users WHERE password_hash IS NOT NULL LIMIT 1")) {
                if (rs.next()) sampleHash = rs.getString(1);
            }

            String[] ho = {"Nguyễn", "Trần", "Lê", "Phạm", "Hoàng", "Huỳnh", "Phan", "Vũ", "Võ", "Đặng", "Bùi", "Đỗ", "Hồ", "Ngô", "Dương", "Lý"};
            String[] dem = {"Minh", "Quốc", "Gia", "Đức", "Anh", "Thanh", "Tuấn", "Hoàng", "Hải", "Văn", "Thị", "Ngọc", "Khánh", "Bảo", "Hữu", "Xuân"};
            String[] ten = {"Khang", "Huy", "Nam", "Dũng", "Khoa", "Long", "Phong", "Quân", "Sơn", "Thịnh", "Tùng", "Vinh", "Đạt", "Phúc", "Bình", "Hùng", "Cường", "Lâm", "Tài", "Hiếu", "Trang", "Linh", "Anh", "Thảo"};
            String[] cities = {"TP. Hồ Chí Minh", "Hà Nội", "Đà Nẵng", "Hải Phòng", "Cần Thơ", "Biên Hòa", "Nha Trang", "Huế", "Vũng Tàu", "Bình Dương"};
            String[] districts = {"Quận 1", "Quận 3", "Quận 7", "Quận Tân Bình", "Quận Cầu Giấy", "Quận Đống Đa", "Quận Hải Châu", "Quận Ninh Kiều", "TP. Thủ Đức", "Quận Bình Thạnh"};
            String[] streets = {"Nguyễn Huệ", "Lê Lợi", "Trần Hưng Đạo", "Cách Mạng Tháng 8", "Hai Bà Trưng", "Nguyễn Văn Linh", "Võ Văn Kiệt", "Lý Tự Trọng", "Phạm Văn Đồng", "Điện Biên Phủ"};

            Random rnd = new Random(20261214L);
            LocalDate today = LocalDate.now();
            List<Integer> customerIds = new ArrayList<>();
            Map<Integer, String[]> customerInfo = new HashMap<>();

            int[] custPerMonth = {8, 11, 13, 16, 19, 23};
            int custIdx = 1;
            String insUser = "INSERT INTO users (email, password_hash, full_name, phone, role, created_at, updated_at) VALUES (?, ?, ?, ?, 'CUSTOMER', ?, ?)";
            String insAddr = "INSERT INTO addresses (user_id, receiver_name, phone, address_line, ward, district, city, is_default, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, TRUE, ?)";

            try (PreparedStatement psU = con.prepareStatement(insUser, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psA = con.prepareStatement(insAddr)) {
                for (int mOffset = 5; mOffset >= 0; mOffset--) {
                    LocalDate monthStart = today.minusMonths(mOffset).withDayOfMonth(1);
                    int maxDay = (mOffset == 0) ? today.getDayOfMonth() : monthStart.lengthOfMonth();
                    int count = custPerMonth[5 - mOffset];
                    for (int i = 0; i < count; i++) {
                        String fullName = ho[rnd.nextInt(ho.length)] + " " + dem[rnd.nextInt(dem.length)] + " " + ten[rnd.nextInt(ten.length)];
                        String email = String.format("demo.kh%03d@saltair.vn", custIdx++);
                        String phone = String.format("09%08d", 10000000 + rnd.nextInt(89999999));
                        int day = 1 + rnd.nextInt(Math.max(1, maxDay));
                        LocalDateTime created = monthStart.withDayOfMonth(day).atTime(8 + rnd.nextInt(13), rnd.nextInt(60), rnd.nextInt(60));
                        Timestamp ts = Timestamp.valueOf(created);

                        psU.setString(1, email);
                        psU.setString(2, sampleHash);
                        psU.setString(3, fullName);
                        psU.setString(4, phone);
                        psU.setTimestamp(5, ts);
                        psU.setTimestamp(6, ts);
                        psU.executeUpdate();
                        int uid;
                        try (ResultSet gk = psU.getGeneratedKeys()) {
                            gk.next();
                            uid = gk.getInt(1);
                        }
                        String city = cities[rnd.nextInt(cities.length)];
                        String dist = districts[rnd.nextInt(districts.length)];
                        String addrLine = (10 + rnd.nextInt(490)) + " " + streets[rnd.nextInt(streets.length)];
                        String fullAddr = addrLine + ", " + dist + ", " + city;

                        psA.setInt(1, uid);
                        psA.setString(2, fullName);
                        psA.setString(3, phone);
                        psA.setString(4, addrLine);
                        psA.setString(5, "Phường " + (1 + rnd.nextInt(15)));
                        psA.setString(6, dist);
                        psA.setString(7, city);
                        psA.setTimestamp(8, ts);
                        psA.executeUpdate();

                        customerIds.add(uid);
                        customerInfo.put(uid, new String[]{fullName, phone, fullAddr});
                    }
                }
            }

            String insOrder = "INSERT INTO orders (order_code, user_id, receiver_name, receiver_phone, shipping_address, note, "
                    + "payment_method, payment_status, payment_attempts, status, subtotal, discount_amount, shipping_fee, total_amount, "
                    + "cancel_reason, cancelled_by, created_at, updated_at, completed_at) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            String insDetail = "INSERT INTO order_details (order_id, variant_id, product_id, product_name, color_name, size_name, image, unit_price, quantity, line_total) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            String[] cancelReasons = {"Đổi ý không mua nữa", "Đặt nhầm kích cỡ", "Muốn đổi sang màu khác", "Khách yêu cầu hủy để đặt lại kèm voucher"};
            String[] notes = {null, null, null, "Giao giờ hành chính giúp mình", "Gọi trước khi giao 15 phút", "Gói quà cẩn thận giúp shop"};

            int orderSeq = 1;
            int totalOrdersInserted = 0;
            int totalDetailsInserted = 0;

            try (PreparedStatement psO = con.prepareStatement(insOrder, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psD = con.prepareStatement(insDetail)) {

                for (int daysAgo = 175; daysAgo >= 0; daysAgo--) {
                    LocalDate d = today.minusDays(daysAgo);
                    int ordersToday;
                    if (daysAgo <= 30) {
                        ordersToday = 4 + rnd.nextInt(5);
                        if (d.getDayOfWeek().getValue() >= 6) ordersToday += 2;
                        if (d.getDayOfMonth() == 12 && d.getMonthValue() == 12) ordersToday += 6;
                        if (d.getDayOfMonth() == 27 && d.getMonthValue() == 11) ordersToday += 5;
                    } else if (daysAgo <= 90) {
                        ordersToday = 2 + rnd.nextInt(3);
                        if (d.getDayOfMonth() == 11 && d.getMonthValue() == 11) ordersToday += 7;
                        if (d.getDayOfMonth() == 10 && d.getMonthValue() == 10) ordersToday += 5;
                    } else {
                        ordersToday = (rnd.nextDouble() < 0.72) ? (1 + rnd.nextInt(2)) : 0;
                    }

                    for (int k = 0; k < ordersToday; k++) {
                        int uid = customerIds.get(rnd.nextInt(customerIds.size()));
                        String[] info = customerInfo.get(uid);

                        int itemCount = 1 + (rnd.nextDouble() < 0.65 ? (rnd.nextDouble() < 0.45 ? 2 : 1) : 0);
                        Set<Integer> usedVars = new HashSet<>();
                        List<VariantInfo> chosen = new ArrayList<>();
                        List<Integer> qtys = new ArrayList<>();
                        long subtotal = 0;

                        for (int j = 0; j < itemCount; j++) {
                            VariantInfo v;
                            if (rnd.nextDouble() < 0.40 && productIds.size() >= 10) {
                                int pid = productIds.get(rnd.nextInt(10));
                                List<VariantInfo> pVars = byProduct.get(pid);
                                v = pVars.get(rnd.nextInt(pVars.size()));
                            } else {
                                v = variants.get(rnd.nextInt(variants.size()));
                            }
                            if (!usedVars.add(v.variantId)) continue;
                            int qty = (rnd.nextDouble() < 0.78) ? 1 : (rnd.nextDouble() < 0.75 ? 2 : 3);
                            chosen.add(v);
                            qtys.add(qty);
                            subtotal += v.price * qty;
                        }
                        if (chosen.isEmpty()) continue;

                        long discount = (rnd.nextDouble() < 0.25 && subtotal >= 500000) ? ((subtotal / 10000) * 1000) : 0;
                        long shipFee = subtotal >= 500000 ? 0 : 30000;
                        long total = subtotal - discount + shipFee;

                        String payMethod = (rnd.nextDouble() < 0.56) ? "BANK_TRANSFER" : "COD";
                        String status;
                        double rSt = rnd.nextDouble();
                        if (daysAgo <= 3) {
                            if (rSt < 0.45) status = "COMPLETED";
                            else if (rSt < 0.72) status = "SHIPPING";
                            else if (rSt < 0.92) status = "PENDING";
                            else status = "CANCELLED";
                        } else if (daysAgo <= 10) {
                            if (rSt < 0.72) status = "COMPLETED";
                            else if (rSt < 0.86) status = "SHIPPING";
                            else if (rSt < 0.92) status = "PENDING";
                            else status = "CANCELLED";
                        } else {
                            if (rSt < 0.86) status = "COMPLETED";
                            else if (rSt < 0.91) status = "SHIPPING";
                            else status = "CANCELLED";
                        }

                        String payStatus = ("COMPLETED".equals(status) || ("BANK_TRANSFER".equals(payMethod) && !"CANCELLED".equals(status)))
                                ? "PAID" : "UNPAID";
                        String cancelReason = "CANCELLED".equals(status) ? cancelReasons[rnd.nextInt(cancelReasons.length)] : null;
                        String cancelledBy = "CANCELLED".equals(status) ? (rnd.nextDouble() < 0.8 ? "CUSTOMER" : "ADMIN") : null;

                        LocalDateTime created = d.atTime(8 + rnd.nextInt(14), rnd.nextInt(60), rnd.nextInt(60));
                        Timestamp tsCreated = Timestamp.valueOf(created);
                        Timestamp tsCompleted = "COMPLETED".equals(status) ? Timestamp.valueOf(created.plusHours(18 + rnd.nextInt(48))) : null;

                        String orderCode = String.format("SADM%s%04d", d.format(DateTimeFormatter.ofPattern("yyMMdd")), orderSeq++);

                        psO.setString(1, orderCode);
                        psO.setInt(2, uid);
                        psO.setString(3, info[0]);
                        psO.setString(4, info[1]);
                        psO.setString(5, info[2]);
                        psO.setString(6, notes[rnd.nextInt(notes.length)]);
                        psO.setString(7, payMethod);
                        psO.setString(8, payStatus);
                        psO.setInt(9, "BANK_TRANSFER".equals(payMethod) ? 1 : 0);
                        psO.setString(10, status);
                        psO.setLong(11, subtotal);
                        psO.setLong(12, discount);
                        psO.setLong(13, shipFee);
                        psO.setLong(14, total);
                        psO.setString(15, cancelReason);
                        psO.setString(16, cancelledBy);
                        psO.setTimestamp(17, tsCreated);
                        psO.setTimestamp(18, tsCompleted != null ? tsCompleted : tsCreated);
                        if (tsCompleted != null) psO.setTimestamp(19, tsCompleted);
                        else psO.setNull(19, Types.TIMESTAMP);
                        psO.executeUpdate();

                        int oid;
                        try (ResultSet gk = psO.getGeneratedKeys()) {
                            gk.next();
                            oid = gk.getInt(1);
                        }
                        totalOrdersInserted++;

                        for (int j = 0; j < chosen.size(); j++) {
                            VariantInfo v = chosen.get(j);
                            int q = qtys.get(j);
                            psD.setInt(1, oid);
                            psD.setInt(2, v.variantId);
                            psD.setInt(3, v.productId);
                            psD.setString(4, v.productName);
                            psD.setString(5, v.colorName);
                            psD.setString(6, v.sizeName);
                            psD.setString(7, v.image);
                            psD.setLong(8, v.price);
                            psD.setInt(9, q);
                            psD.setLong(10, v.price * q);
                            psD.addBatch();
                            totalDetailsInserted++;
                        }
                    }
                }
                psD.executeBatch();
            }

            String[] cmt5 = {
                "Chất vải dày dặn, mặc rất mát và đứng form. Giao hàng cực nhanh!",
                "Sản phẩm đúng như mô tả, đường may tỉ mỉ, rất hài lòng với Saltair.",
                "Form đẹp, mặc đi làm hay đi chơi đều hợp. Sẽ tiếp tục ủng hộ shop.",
                "Đóng gói chỉn chu, vải mềm mịn, mặc lên rất tôn dáng.",
                "Mua lần thứ 3 ở Saltair rồi, chất lượng lúc nào cũng ổn định!"
            };
            String[] cmt4 = {
                "Áo đẹp, vải ổn, giao hàng hơi chậm 1 ngày nhưng nhìn chung rất ok.",
                "Form chuẩn, màu ngoài hơi đậm hơn ảnh một chút nhưng vẫn rất đẹp.",
                "Chất lượng tốt trong tầm giá, mặc khá thoải mái."
            };
            String[] cmt3 = {
                "Sản phẩm tạm ổn, vải hơi mỏng hơn mình nghĩ một chút.",
                "Mặc vừa vặn nhưng thời gian giao hàng hơi lâu."
            };
            String[] cmtLow = {
                "Size hơi rộng so với bảng size, mình cần đổi lại size nhỏ hơn.",
                "Giao nhầm màu nhưng shop đã hỗ trợ đổi trả nhanh."
            };

            String insRev = "INSERT IGNORE INTO reviews (user_id, product_id, rating, comment, is_hidden, created_at, updated_at) VALUES (?, ?, ?, ?, FALSE, ?, ?)";
            int revInserted = 0;
            try (PreparedStatement psR = con.prepareStatement(insRev)) {
                for (int i = 0; i < 240; i++) {
                    int uid = customerIds.get(rnd.nextInt(customerIds.size()));
                    int pid = productIds.get(rnd.nextInt(productIds.size()));
                    double r = rnd.nextDouble();
                    int star;
                    String comment;
                    if (r < 0.62) { star = 5; comment = cmt5[rnd.nextInt(cmt5.length)]; }
                    else if (r < 0.85) { star = 4; comment = cmt4[rnd.nextInt(cmt4.length)]; }
                    else if (r < 0.94) { star = 3; comment = cmt3[rnd.nextInt(cmt3.length)]; }
                    else if (r < 0.98) { star = 2; comment = cmtLow[rnd.nextInt(cmtLow.length)]; }
                    else { star = 1; comment = cmtLow[rnd.nextInt(cmtLow.length)]; }

                    LocalDateTime dt = today.minusDays(rnd.nextInt(150)).atTime(9 + rnd.nextInt(12), rnd.nextInt(60));
                    Timestamp ts = Timestamp.valueOf(dt);
                    psR.setInt(1, uid);
                    psR.setInt(2, pid);
                    psR.setInt(3, star);
                    psR.setString(4, comment);
                    psR.setTimestamp(5, ts);
                    psR.setTimestamp(6, ts);
                    revInserted += psR.executeUpdate();
                }
            }

            String insWish = "INSERT IGNORE INTO wishlists (user_id, product_id, created_at) VALUES (?, ?, ?)";
            int wishInserted = 0;
            try (PreparedStatement psW = con.prepareStatement(insWish)) {
                for (int i = 0; i < 130; i++) {
                    int uid = customerIds.get(rnd.nextInt(customerIds.size()));
                    int pid = productIds.get(rnd.nextInt(productIds.size()));
                    Timestamp ts = Timestamp.valueOf(today.minusDays(rnd.nextInt(120)).atTime(10 + rnd.nextInt(10), rnd.nextInt(60)));
                    psW.setInt(1, uid);
                    psW.setInt(2, pid);
                    psW.setTimestamp(3, ts);
                    wishInserted += psW.executeUpdate();
                }
            }

            con.commit();
            LOG.info(String.format("[SEED] Da nap thanh cong du lieu thong ke: %d khach hang, %d don hang, %d chi tiet don, %d danh gia, %d yeu thich.%n",
                    customerIds.size(), totalOrdersInserted, totalDetailsInserted, revInserted, wishInserted));
        } catch (Exception e) {
            LOG.info("[SEED] Canh bao chua nap duoc du lieu mau (kiem tra MySQL & db.properties): " + e.getMessage());
        }
    }
}

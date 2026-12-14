import java.io.File;
import java.io.FileInputStream;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Tự động nạp dữ liệu thống kê mẫu (90 khách hàng, ~511 đơn hàng, ~986 chi tiết đơn,
 * 240 đánh giá, 130 yêu thích) vào MySQL cho Dashboard Admin SALTAIR.
 *
 * - An toàn khi chạy nhiều lần: nếu đã có dữ liệu SADM% thì tự bỏ qua (trừ khi truyền --force).
 * - Đọc trực tiếp kết nối từ saltair-backend/src/main/resources/db.properties.
 */
public class SeedDemoAnalytics {
    static class VariantInfo {
        int variantId, productId;
        String productName, colorName, sizeName, image;
        long price;
    }

    public static void main(String[] args) {
        boolean force = false;
        String propPath = "saltair-backend/src/main/resources/db.properties";
        for (String a : args) {
            if ("--force".equalsIgnoreCase(a)) force = true;
            else if (a.endsWith(".properties")) propPath = a;
        }

        File propFile = new File(propPath);
        if (!propFile.exists()) {
            System.out.println("[SEED] Khong tim thay " + propPath + " — bo qua nap du lieu mau.");
            return;
        }

        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(propFile)) {
            props.load(fis);
        } catch (Exception e) {
            System.out.println("[SEED] Khong doc duoc db.properties: " + e.getMessage());
            return;
        }

        String url = props.getProperty("db.url", "");
        String user = props.getProperty("db.username", "root");
        String pass = props.getProperty("db.password", "");
        if (url.isBlank()) {
            System.out.println("[SEED] db.url dang de trong — bo qua nap du lieu mau.");
            return;
        }

        try (Connection con = DriverManager.getConnection(url, user, pass)) {
            // Kiểm tra bảng orders & product_variants đã được tạo từ saltair.sql chưa
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM orders WHERE order_code LIKE 'SADM%'")) {
                rs.next();
                int existing = rs.getInt(1);
                if (existing >= 100 && !force) {
                    System.out.println("[SEED] Du lieu thong ke demo da co san (" + existing + " don hang) — bo qua.");
                    return;
                }
            } catch (SQLException e) {
                System.out.println("[SEED] Bang CSDL chua duoc tao (hay chay saltair-backend/sql/saltair.sql truoc).");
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
                System.out.println("[SEED] Chua co san pham trong DB — hay chay saltair.sql truoc.");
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
            System.out.printf("[SEED] Da nap thanh cong du lieu thong ke: %d khach hang, %d don hang, %d chi tiet don, %d danh gia, %d yeu thich.%n",
                    customerIds.size(), totalOrdersInserted, totalDetailsInserted, revInserted, wishInserted);
        } catch (Exception e) {
            System.out.println("[SEED] Canh bao chua nap duoc du lieu mau (kiem tra MySQL & db.properties): " + e.getMessage());
        }
    }
}

package com.fashionweb.service.admin;

import com.fashionweb.service.common.DBContext;
import com.fashionweb.service.common.DataAccessException;
import com.fashionweb.model.admin.DashboardStats;
import com.fashionweb.model.common.Product;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Truy vấn thống kê cho dashboard của Admin.
 *
 * <p>Khoảng ngày [from, to] tính trên created_at của đơn: created_at &gt;= from 00:00 và &lt; (to + 1 ngày) 00:00.
 * <p>Chỉ chứa SQL (PreparedStatement). Kết nối lấy từ DBContext.getConnection().
 */
public class StatisticDAO {

    private static final String RANGE = "o.created_at >= ? AND o.created_at < ? ";
    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MM/yyyy");

    /** Số đơn trong khoảng ngày; statusOrNull khác null thì chỉ đếm đơn có trạng thái đó. */
    public int countOrders(LocalDate from, LocalDate to, String statusOrNull) {
        String sql = "SELECT COUNT(*) FROM orders o WHERE " + RANGE + (statusOrNull == null ? "" : "AND o.status = ?");
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindRange(ps, from, to);
            if (statusOrNull != null) {
                ps.setString(3, statusOrNull);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đếm đơn hàng", e);
        }
    }

    /** Số đơn đang chờ xác nhận (mọi thời điểm, việc cần xử lý ngay). */
    public int countPendingNow() {
        return scalarInt("SELECT COUNT(*) FROM orders WHERE status = 'PENDING'");
    }

    /** Tổng doanh thu của các đơn COMPLETED trong khoảng ngày (SUM total_amount). Đơn hủy không tính. */
    public long sumRevenue(LocalDate from, LocalDate to) {
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COALESCE(SUM(o.total_amount), 0) FROM orders o WHERE o.status = 'COMPLETED' AND " + RANGE)) {
            bindRange(ps, from, to);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tính doanh thu", e);
        }
    }

    /** Tổng số lượng sản phẩm đã bán trong khoảng ngày (không tính đơn đã hủy). */
    public int sumItemsSold(LocalDate from, LocalDate to) {
        String sql = "SELECT COALESCE(SUM(d.quantity), 0) FROM order_details d "
                + "JOIN orders o ON o.id = d.order_id WHERE o.status <> 'CANCELLED' AND " + RANGE;
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindRange(ps, from, to);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đếm số lượng sản phẩm đã bán", e);
        }
    }

    /** Doanh thu đơn COMPLETED và tổng số đơn theo từng ngày trong khoảng. */
    public List<DashboardStats.DailyRevenue> revenueByDay(LocalDate from, LocalDate to) {
        Map<LocalDate, Long> revMap = new LinkedHashMap<>();
        Map<LocalDate, Integer> ordMap = new LinkedHashMap<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            revMap.put(d, 0L);
            ordMap.put(d, 0);
        }
        String sql = "SELECT DATE(o.created_at) AS d, "
                + "COALESCE(SUM(CASE WHEN o.status = 'COMPLETED' THEN o.total_amount ELSE 0 END), 0) AS rev, "
                + "COUNT(*) AS cnt "
                + "FROM orders o WHERE " + RANGE + "GROUP BY DATE(o.created_at)";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindRange(ps, from, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate day = rs.getDate(1).toLocalDate();
                    revMap.put(day, rs.getLong(2));
                    ordMap.put(day, rs.getInt(3));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tính doanh thu theo ngày", e);
        }
        List<DashboardStats.DailyRevenue> list = new ArrayList<>();
        revMap.forEach((d, v) -> list.add(new DashboardStats.DailyRevenue(d.format(LABEL), v, ordMap.getOrDefault(d, 0))));
        return list;
    }

    /** Doanh thu và số lượng bán theo từng danh mục trong khoảng ngày (không tính đơn đã hủy). */
    public List<DashboardStats.ChartMetric> revenueByCategory(LocalDate from, LocalDate to) {
        String sql = "SELECT c.name, COALESCE(SUM(d.line_total), 0) AS rev, COALESCE(SUM(d.quantity), 0) AS qty "
                + "FROM order_details d JOIN orders o ON o.id = d.order_id "
                + "JOIN products p ON p.id = d.product_id "
                + "JOIN categories c ON c.id = p.category_id "
                + "WHERE o.status <> 'CANCELLED' AND " + RANGE
                + "GROUP BY c.id, c.name ORDER BY rev DESC";
        List<DashboardStats.ChartMetric> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindRange(ps, from, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DashboardStats.ChartMetric(rs.getString(1), rs.getLong(2), rs.getInt(3)));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thống kê doanh thu theo danh mục", e);
        }
        return list;
    }

    /** Xu hướng doanh thu (COMPLETED) và tổng số đơn trong 6 tháng gần nhất tính đến tháng của ngày `to`. */
    public List<DashboardStats.ChartMetric> monthlyTrend(LocalDate to, int months) {
        YearMonth endYm = YearMonth.from(to);
        YearMonth startYm = endYm.minusMonths(months - 1L);
        Map<YearMonth, Long> revMap = new LinkedHashMap<>();
        Map<YearMonth, Integer> cntMap = new LinkedHashMap<>();
        for (int i = 0; i < months; i++) {
            YearMonth ym = startYm.plusMonths(i);
            revMap.put(ym, 0L);
            cntMap.put(ym, 0);
        }
        String sql = "SELECT YEAR(o.created_at) AS y, MONTH(o.created_at) AS m, "
                + "COALESCE(SUM(CASE WHEN o.status = 'COMPLETED' THEN o.total_amount ELSE 0 END), 0) AS rev, "
                + "COUNT(*) AS cnt "
                + "FROM orders o WHERE o.created_at >= ? AND o.created_at < ? "
                + "GROUP BY YEAR(o.created_at), MONTH(o.created_at)";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(startYm.atDay(1)));
            ps.setDate(2, Date.valueOf(endYm.plusMonths(1).atDay(1)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    YearMonth ym = YearMonth.of(rs.getInt(1), rs.getInt(2));
                    if (revMap.containsKey(ym)) {
                        revMap.put(ym, rs.getLong(3));
                        cntMap.put(ym, rs.getInt(4));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thống kê theo tháng", e);
        }
        List<DashboardStats.ChartMetric> list = new ArrayList<>();
        revMap.forEach((ym, rev) -> list.add(new DashboardStats.ChartMetric(ym.format(MONTH_LABEL), rev, cntMap.getOrDefault(ym, 0))));
        return list;
    }

    /** Thống kê theo phương thức thanh toán (COD / BANK_TRANSFER) trong khoảng ngày. */
    public List<DashboardStats.ChartMetric> paymentMethodStats(LocalDate from, LocalDate to) {
        String sql = "SELECT o.payment_method, COALESCE(SUM(o.total_amount), 0) AS total_val, COUNT(*) AS cnt "
                + "FROM orders o WHERE o.status <> 'CANCELLED' AND " + RANGE
                + "GROUP BY o.payment_method ORDER BY cnt DESC";
        List<DashboardStats.ChartMetric> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindRange(ps, from, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String method = rs.getString(1);
                    String label = "BANK_TRANSFER".equals(method) ? "Chuyển khoản (VietQR)" : "Thanh toán COD";
                    list.add(new DashboardStats.ChartMetric(label, rs.getLong(2), rs.getInt(3)));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thống kê phương thức thanh toán", e);
        }
        return list;
    }

    /** Phân bố kích cỡ (Size) sản phẩm đã bán trong khoảng ngày. */
    public List<DashboardStats.ChartMetric> sizeDistribution(LocalDate from, LocalDate to) {
        String sql = "SELECT d.size_name, COALESCE(SUM(d.line_total), 0) AS rev, COALESCE(SUM(d.quantity), 0) AS qty "
                + "FROM order_details d JOIN orders o ON o.id = d.order_id "
                + "WHERE o.status <> 'CANCELLED' AND " + RANGE
                + "GROUP BY d.size_name ORDER BY qty DESC LIMIT 8";
        List<DashboardStats.ChartMetric> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindRange(ps, from, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DashboardStats.ChartMetric(rs.getString(1), rs.getLong(2), rs.getInt(3)));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thống kê phân bố kích cỡ", e);
        }
        return list;
    }

    /** Phân bố đánh giá từ 5 sao xuống 1 sao (toàn hệ thống, không ẩn). */
    public List<DashboardStats.ChartMetric> ratingDistribution() {
        Map<Integer, Integer> counts = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            counts.put(star, 0);
        }
        String sql = "SELECT rating, COUNT(*) FROM reviews WHERE is_hidden = FALSE GROUP BY rating";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getInt(1), rs.getInt(2));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thống kê đánh giá", e);
        }
        List<DashboardStats.ChartMetric> list = new ArrayList<>();
        counts.forEach((star, cnt) -> list.add(new DashboardStats.ChartMetric(star + " sao", star, cnt)));
        return list;
    }

    /** Điểm đánh giá trung bình và tổng số đánh giá (không ẩn). */
    public double[] ratingSummary() {
        String sql = "SELECT COALESCE(AVG(rating), 0), COUNT(*) FROM reviews WHERE is_hidden = FALSE";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new double[]{rs.getDouble(1), rs.getInt(2)};
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tính điểm đánh giá trung bình", e);
        }
    }

    /** Tăng trưởng khách hàng mới theo 6 tháng gần nhất. */
    public List<DashboardStats.ChartMetric> customerGrowth(LocalDate to, int months) {
        YearMonth endYm = YearMonth.from(to);
        YearMonth startYm = endYm.minusMonths(months - 1L);
        Map<YearMonth, Integer> cntMap = new LinkedHashMap<>();
        for (int i = 0; i < months; i++) {
            cntMap.put(startYm.plusMonths(i), 0);
        }
        String sql = "SELECT YEAR(created_at), MONTH(created_at), COUNT(*) FROM users "
                + "WHERE role = 'CUSTOMER' AND created_at >= ? AND created_at < ? "
                + "GROUP BY YEAR(created_at), MONTH(created_at)";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(startYm.atDay(1)));
            ps.setDate(2, Date.valueOf(endYm.plusMonths(1).atDay(1)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    YearMonth ym = YearMonth.of(rs.getInt(1), rs.getInt(2));
                    if (cntMap.containsKey(ym)) {
                        cntMap.put(ym, rs.getInt(3));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thống kê tăng trưởng khách hàng", e);
        }
        List<DashboardStats.ChartMetric> list = new ArrayList<>();
        cntMap.forEach((ym, cnt) -> list.add(new DashboardStats.ChartMetric(ym.format(MONTH_LABEL), cnt, cnt)));
        return list;
    }

    /** Số khách hàng mới đăng ký trong khoảng [from, to]. */
    public int countNewCustomers(LocalDate from, LocalDate to) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER' AND created_at >= ? AND created_at < ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindRange(ps, from, to);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đếm khách hàng mới", e);
        }
    }

    /** n sản phẩm bán chạy nhất trong khoảng ngày (SUM quantity trong order_details của đơn không bị hủy). */
    public List<Product> topProducts(LocalDate from, LocalDate to, int n) {
        String sql = "SELECT p.id, p.name, p.slug, p.price, p.image_thumb, c.name AS category_name, SUM(d.quantity) AS sold, "
                + "COALESCE((SELECT SUM(v.stock) FROM product_variants v WHERE v.product_id = p.id), 0) AS stock_total "
                + "FROM order_details d JOIN orders o ON o.id = d.order_id JOIN products p ON p.id = d.product_id "
                + "JOIN categories c ON c.id = p.category_id "
                + "WHERE o.status <> 'CANCELLED' AND " + RANGE
                + "GROUP BY p.id, p.name, p.slug, p.price, p.image_thumb, c.name ORDER BY sold DESC, p.id LIMIT ?";
        List<Product> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindRange(ps, from, to);
            ps.setInt(3, n);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product p = new Product();
                    p.setId(rs.getInt("id"));
                    p.setName(rs.getString("name"));
                    p.setSlug(rs.getString("slug"));
                    p.setPrice(rs.getLong("price"));
                    p.setImageThumb(rs.getString("image_thumb"));
                    p.setCategoryName(rs.getString("category_name"));
                    p.setSoldCount(rs.getInt("sold"));
                    p.setStockTotal(rs.getInt("stock_total"));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc sản phẩm bán chạy", e);
        }
        return list;
    }

    /** Số đơn theo từng trạng thái trong khoảng ngày (khóa là tên trạng thái: PENDING, SHIPPING...). */
    public Map<String, Integer> ordersByStatus(LocalDate from, LocalDate to) {
        Map<String, Integer> map = new LinkedHashMap<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT o.status, COUNT(*) FROM orders o WHERE " + RANGE + "GROUP BY o.status")) {
            bindRange(ps, from, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString(1), rs.getInt(2));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đếm đơn theo trạng thái", e);
        }
        return map;
    }

    /** Số khách hàng (role CUSTOMER). */
    public int countCustomers() {
        return scalarInt("SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER'");
    }

    /** Gắn khoảng ngày [from, to] vào câu thống kê: to cộng 1 ngày để lấy trọn ngày cuối. */
    private static void bindRange(PreparedStatement ps, LocalDate from, LocalDate to) throws SQLException {
        ps.setDate(1, Date.valueOf(from));
        ps.setDate(2, Date.valueOf(to.plusDays(1)));
    }

    /** Chạy câu SELECT trả một số không tham số (đếm khách, đếm đơn chờ). */
    private static int scalarInt(String sql) {
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thống kê", e);
        }
    }
}

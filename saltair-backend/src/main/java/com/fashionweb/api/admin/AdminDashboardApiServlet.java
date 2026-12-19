package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.admin.DashboardStats;
import com.fashionweb.service.admin.AdminOrderService;
import com.fashionweb.service.admin.AdminProductService;
import com.fashionweb.service.admin.StatisticService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/api/admin/dashboard")
public class AdminDashboardApiServlet extends HttpServlet {

    private static final int MAX_RANGE_DAYS = 1826;

    private final StatisticService statisticService = new StatisticService();
    private final AdminOrderService orderService = new AdminOrderService();
    private final AdminProductService productService = new AdminProductService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LocalDate today = LocalDate.now();
        LocalDate to = parseDate(req.getParameter("to"), today);
        LocalDate from = parseDate(req.getParameter("from"), to.minusDays(29));
        if (from.isAfter(to)) {
            LocalDate tmp = from;
            from = to;
            to = tmp;
        }
        // Biểu đồ vẽ từng ngày: chặn năm gõ dở (0002) hoặc năm quá xa làm treo máy chủ và trình duyệt
        if (to.isAfter(today)) to = today;
        if (from.isBefore(to.minusDays(MAX_RANGE_DAYS - 1))) from = to.minusDays(MAX_RANGE_DAYS - 1);
        if (from.isAfter(to)) from = to;
        DashboardStats stats = statisticService.getStats(from, to);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("from", from.toString());
        out.put("to", to.toString());
        out.put("stats", stats);
        out.put("latestOrders", orderService.latest(8));
        out.put("lowestStock", productService.lowestStock(8));
        ApiUtil.ok(resp, out);
    }

    private LocalDate parseDate(String s, LocalDate def) {
        if (s == null || s.isBlank()) return def;
        try { return LocalDate.parse(s.trim()); } catch (DateTimeParseException e) { return def; }
    }
}

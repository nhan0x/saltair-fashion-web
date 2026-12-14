package com.fashionweb.service.admin;

import com.fashionweb.model.common.OrderStatus;
import com.fashionweb.model.admin.DashboardStats;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Số liệu cho dashboard của Admin.
 *
 * <p>Luồng gọi: Servlet -> Service -> DAO -> MySQL.
 */
public class StatisticService {

    private static final int TOP_PRODUCTS = 8;
    private static final int TREND_MONTHS = 6;

    private final StatisticDAO statisticDAO = new StatisticDAO();

    /**
     * Tổng hợp toàn bộ KPI và dữ liệu biểu đồ cho Dashboard Admin trong khoảng [from, to].
     */
    public DashboardStats getStats(LocalDate from, LocalDate to) {
        DashboardStats s = new DashboardStats();

        long periodDays = Math.max(1, ChronoUnit.DAYS.between(from, to) + 1);
        LocalDate prevTo = from.minusDays(1);
        LocalDate prevFrom = prevTo.minusDays(periodDays - 1);

        int totalOrders = statisticDAO.countOrders(from, to, null);
        int prevOrders = statisticDAO.countOrders(prevFrom, prevTo, null);
        long totalRevenue = statisticDAO.sumRevenue(from, to);
        long prevRevenue = statisticDAO.sumRevenue(prevFrom, prevTo);
        int completedOrders = statisticDAO.countOrders(from, to, OrderStatus.COMPLETED.name());

        s.setTotalOrders(totalOrders);
        s.setPreviousOrders(prevOrders);
        s.setTotalRevenue(totalRevenue);
        s.setPreviousRevenue(prevRevenue);
        s.setAvgOrderValue(completedOrders > 0 ? totalRevenue / completedOrders : 0L);
        s.setCompletionRate(totalOrders > 0 ? Math.round((completedOrders * 1000.0) / totalOrders) / 10.0 : 0.0);

        s.setTotalCustomers(statisticDAO.countCustomers());
        s.setNewCustomers(statisticDAO.countNewCustomers(from, to));
        s.setPendingOrders(statisticDAO.countPendingNow());
        s.setTotalItemsSold(statisticDAO.sumItemsSold(from, to));

        double[] ratingInfo = statisticDAO.ratingSummary();
        s.setAvgRating(Math.round(ratingInfo[0] * 10.0) / 10.0);
        s.setTotalReviews((int) ratingInfo[1]);

        s.setRevenueByDay(statisticDAO.revenueByDay(from, to));
        s.setTopProducts(statisticDAO.topProducts(from, to, TOP_PRODUCTS));

        Map<String, Integer> raw = statisticDAO.ordersByStatus(from, to);
        Map<String, Integer> byStatusLabel = new LinkedHashMap<>();
        Map<String, Integer> byStatusCode = new LinkedHashMap<>();
        for (OrderStatus st : OrderStatus.values()) {
            int cnt = raw.getOrDefault(st.name(), 0);
            byStatusLabel.put(st.getLabel(), cnt);
            byStatusCode.put(st.name(), cnt);
        }
        s.setOrdersByStatus(byStatusLabel);
        s.setOrdersByStatusCode(byStatusCode);

        s.setRevenueByCategory(statisticDAO.revenueByCategory(from, to));
        s.setMonthlyTrend(statisticDAO.monthlyTrend(to, TREND_MONTHS));
        s.setPaymentMethodStats(statisticDAO.paymentMethodStats(from, to));
        s.setSizeDistribution(statisticDAO.sizeDistribution(from, to));
        s.setRatingDistribution(statisticDAO.ratingDistribution());
        s.setCustomerGrowth(statisticDAO.customerGrowth(to, TREND_MONTHS));

        return s;
    }
}

package com.fashionweb.model.admin;

import com.fashionweb.model.common.Product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Số liệu cho trang Dashboard của Admin (không phải bảng trong CSDL). */
public class DashboardStats {

    /** Một điểm dữ liệu theo ngày: nhãn ngày, doanh thu và số đơn hàng. */
    public static class DailyRevenue {
        private final String label;
        private final long value;
        private final int orders;

        public DailyRevenue(String label, long value) {
            this(label, value, 0);
        }

        public DailyRevenue(String label, long value, int orders) {
            this.label = label;
            this.value = value;
            this.orders = orders;
        }

        public String getLabel() {
            return label;
        }

        public long getValue() {
            return value;
        }

        public int getOrders() {
            return orders;
        }
    }

    /** Một mục thống kê dạng nhãn + số lượng + tổng giá trị (danh mục, tháng, phương thức thanh toán, size...). */
    public static class ChartMetric {
        private final String label;
        private final long value;
        private final int count;

        public ChartMetric(String label, long value, int count) {
            this.label = label;
            this.value = value;
            this.count = count;
        }

        public String getLabel() {
            return label;
        }

        public long getValue() {
            return value;
        }

        public int getCount() {
            return count;
        }
    }

    private int totalOrders;
    private int previousOrders;
    private long totalRevenue;
    private long previousRevenue;
    private long avgOrderValue;
    private double completionRate;
    private int totalCustomers;
    private int newCustomers;
    private int pendingOrders;
    private int totalItemsSold;
    private double avgRating;
    private int totalReviews;

    private List<DailyRevenue> revenueByDay = new ArrayList<>();
    private List<Product> topProducts = new ArrayList<>();
    private Map<String, Integer> ordersByStatus = new LinkedHashMap<>();
    private Map<String, Integer> ordersByStatusCode = new LinkedHashMap<>();

    private List<ChartMetric> revenueByCategory = new ArrayList<>();
    private List<ChartMetric> monthlyTrend = new ArrayList<>();
    private List<ChartMetric> paymentMethodStats = new ArrayList<>();
    private List<ChartMetric> sizeDistribution = new ArrayList<>();
    private List<ChartMetric> ratingDistribution = new ArrayList<>();
    private List<ChartMetric> customerGrowth = new ArrayList<>();

    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }

    public int getPreviousOrders() { return previousOrders; }
    public void setPreviousOrders(int previousOrders) { this.previousOrders = previousOrders; }

    public long getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(long totalRevenue) { this.totalRevenue = totalRevenue; }

    public long getPreviousRevenue() { return previousRevenue; }
    public void setPreviousRevenue(long previousRevenue) { this.previousRevenue = previousRevenue; }

    public long getAvgOrderValue() { return avgOrderValue; }
    public void setAvgOrderValue(long avgOrderValue) { this.avgOrderValue = avgOrderValue; }

    public double getCompletionRate() { return completionRate; }
    public void setCompletionRate(double completionRate) { this.completionRate = completionRate; }

    public int getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(int totalCustomers) { this.totalCustomers = totalCustomers; }

    public int getNewCustomers() { return newCustomers; }
    public void setNewCustomers(int newCustomers) { this.newCustomers = newCustomers; }

    public int getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(int pendingOrders) { this.pendingOrders = pendingOrders; }

    public int getTotalItemsSold() { return totalItemsSold; }
    public void setTotalItemsSold(int totalItemsSold) { this.totalItemsSold = totalItemsSold; }

    public double getAvgRating() { return avgRating; }
    public void setAvgRating(double avgRating) { this.avgRating = avgRating; }

    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }

    public List<DailyRevenue> getRevenueByDay() { return revenueByDay; }
    public void setRevenueByDay(List<DailyRevenue> revenueByDay) { this.revenueByDay = revenueByDay; }

    public List<Product> getTopProducts() { return topProducts; }
    public void setTopProducts(List<Product> topProducts) { this.topProducts = topProducts; }

    public Map<String, Integer> getOrdersByStatus() { return ordersByStatus; }
    public void setOrdersByStatus(Map<String, Integer> ordersByStatus) { this.ordersByStatus = ordersByStatus; }

    public Map<String, Integer> getOrdersByStatusCode() { return ordersByStatusCode; }
    public void setOrdersByStatusCode(Map<String, Integer> ordersByStatusCode) { this.ordersByStatusCode = ordersByStatusCode; }

    public List<ChartMetric> getRevenueByCategory() { return revenueByCategory; }
    public void setRevenueByCategory(List<ChartMetric> revenueByCategory) { this.revenueByCategory = revenueByCategory; }

    public List<ChartMetric> getMonthlyTrend() { return monthlyTrend; }
    public void setMonthlyTrend(List<ChartMetric> monthlyTrend) { this.monthlyTrend = monthlyTrend; }

    public List<ChartMetric> getPaymentMethodStats() { return paymentMethodStats; }
    public void setPaymentMethodStats(List<ChartMetric> paymentMethodStats) { this.paymentMethodStats = paymentMethodStats; }

    public List<ChartMetric> getSizeDistribution() { return sizeDistribution; }
    public void setSizeDistribution(List<ChartMetric> sizeDistribution) { this.sizeDistribution = sizeDistribution; }

    public List<ChartMetric> getRatingDistribution() { return ratingDistribution; }
    public void setRatingDistribution(List<ChartMetric> ratingDistribution) { this.ratingDistribution = ratingDistribution; }

    public List<ChartMetric> getCustomerGrowth() { return customerGrowth; }
    public void setCustomerGrowth(List<ChartMetric> customerGrowth) { this.customerGrowth = customerGrowth; }
}

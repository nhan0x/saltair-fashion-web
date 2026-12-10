package com.fashionweb.model.customer;

/**
 * Thống kê đánh giá của một sản phẩm cho trang chi tiết: số lượt theo từng mức sao, tổng số lượt, điểm trung bình.
 * ReviewService tính sẵn để Servlet chỉ việc đưa sang JSP (không tính nghiệp vụ trong Controller).
 *
 * @param breakdown mảng 6 phần tử, chỉ số 1 đến 5 là số lượt đánh giá mức sao đó (phần tử 0 không dùng)
 * @param total     tổng số lượt đánh giá
 * @param average   điểm trung bình làm tròn 1 chữ số, 0 khi chưa có đánh giá
 */
public record RatingSummary(int[] breakdown, int total, double average) {
}

package com.fashionweb.service.customer;

import com.fashionweb.model.customer.RatingSummary;
import com.fashionweb.model.common.Review;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Test thống kê sao ở trang chi tiết sản phẩm (trước đây tính trong Servlet, nay ở ReviewService). */
class ReviewSummaryTest {

    private static Review stars(int rating) {
        Review r = new Review();
        r.setRating(rating);
        return r;
    }

    @Test
    @DisplayName("Chưa có đánh giá: tổng 0, trung bình 0, không chia cho 0")
    void empty() {
        RatingSummary s = ReviewService.summarize(List.of());
        assertEquals(0, s.total());
        assertEquals(0.0, s.average());
        assertArrayEquals(new int[6], s.breakdown());
    }

    @Test
    @DisplayName("Đếm theo mức sao và làm tròn trung bình 1 chữ số: (5+5+4+3)/4 = 4.25 -> 4.3")
    void countsAndAverage() {
        RatingSummary s = ReviewService.summarize(List.of(stars(5), stars(5), stars(4), stars(3)));
        assertEquals(4, s.total());
        assertEquals(4.3, s.average());
        assertArrayEquals(new int[]{0, 0, 0, 1, 1, 2}, s.breakdown());
    }

    @Test
    @DisplayName("Điểm ngoài 1..5 (dữ liệu bẩn) được kẹp vào 1 hoặc 5, không làm lỗi mảng")
    void clampsOutOfRange() {
        RatingSummary s = ReviewService.summarize(List.of(stars(0), stars(9)));
        assertArrayEquals(new int[]{0, 1, 0, 0, 0, 1}, s.breakdown());
        assertEquals(3.0, s.average());
    }
}

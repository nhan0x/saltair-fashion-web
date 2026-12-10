package com.fashionweb.service.customer;

import com.fashionweb.model.common.Voucher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test trạng thái voucher (không cần database). Danh sách của Admin và gợi ý ở trang thanh toán dùng chung hàm này,
 * nên thứ tự ưu tiên phải đúng: Tạm dừng, Chưa bắt đầu, Hết hạn, Hết lượt, Đang hoạt động.
 */
class VoucherStatusTest {

    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final Date NOW = new Date();

    private static Voucher voucher(boolean active, long startOffsetDays, long endOffsetDays, int used, int limit) {
        Voucher v = new Voucher();
        v.setActive(active);
        v.setStartDate(new Date(NOW.getTime() + startOffsetDays * DAY));
        v.setEndDate(new Date(NOW.getTime() + endOffsetDays * DAY));
        v.setUsedCount(used);
        v.setUsageLimit(limit);
        return v;
    }

    @Test
    @DisplayName("Đang bật, trong hạn, còn lượt: Đang hoạt động")
    void running() {
        assertEquals("Đang hoạt động", VoucherService.statusLabel(voucher(true, -1, 1, 0, 10), NOW));
    }

    @Test
    @DisplayName("Tạm dừng được ưu tiên trước mọi trạng thái khác")
    void pausedWins() {
        assertEquals("Tạm dừng", VoucherService.statusLabel(voucher(false, -5, -1, 10, 10), NOW));
    }

    @Test
    @DisplayName("Chưa tới ngày bắt đầu: Chưa bắt đầu")
    void notStarted() {
        assertEquals("Chưa bắt đầu", VoucherService.statusLabel(voucher(true, 1, 5, 0, 10), NOW));
    }

    @Test
    @DisplayName("Quá ngày kết thúc: Hết hạn (kể cả còn lượt)")
    void expired() {
        assertEquals("Hết hạn", VoucherService.statusLabel(voucher(true, -5, -1, 0, 10), NOW));
    }

    @Test
    @DisplayName("Dùng hết tổng lượt: Hết lượt")
    void usedUp() {
        assertEquals("Hết lượt", VoucherService.statusLabel(voucher(true, -1, 1, 10, 10), NOW));
    }
}

package com.fashionweb.service.customer;

import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.DiscountType;
import com.fashionweb.model.common.Voucher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test cách tính tiền giảm và phí ship (không cần database). Số liệu lấy theo voucher mẫu trong project.md:
 * WELCOME10 giảm 10% tối đa 50.000đ, GIAM50K giảm 50.000đ.
 */
class VoucherServiceTest {

    private final VoucherService service = new VoucherService();

    private static Voucher percent(long value, Long max) {
        Voucher v = new Voucher();
        v.setDiscountType(DiscountType.PERCENT);
        v.setDiscountValue(value);
        v.setMaxDiscount(max);
        return v;
    }

    private static Voucher amount(long value) {
        Voucher v = new Voucher();
        v.setDiscountType(DiscountType.AMOUNT);
        v.setDiscountValue(value);
        return v;
    }

    @ParameterizedTest(name = "WELCOME10, tiền hàng {0} -> giảm {1}")
    @CsvSource({
            "200000, 20000",   // đơn tối thiểu
            "300000, 30000",
            "500000, 50000",   // vừa chạm mức tối đa
            "800000, 50000",   // 10% là 80.000 nhưng chỉ được giảm tối đa 50.000
    })
    @DisplayName("Giảm theo phần trăm có mức tối đa")
    void percentWithCap(long subtotal, long expected) {
        assertEquals(expected, service.computeDiscount(percent(10, 50_000L), subtotal));
    }

    @Test
    @DisplayName("Giảm theo phần trăm không có mức tối đa")
    void percentWithoutCap() {
        assertEquals(200_000, service.computeDiscount(percent(20, null), 1_000_000));
    }

    @Test
    @DisplayName("Giảm phần trăm làm tròn xuống tới đồng (tiền VNĐ không có phần lẻ)")
    void percentRoundsDown() {
        assertEquals(19_999, service.computeDiscount(percent(10, null), 199_999));
    }

    @Test
    @DisplayName("Giảm số tiền cố định")
    void fixedAmount() {
        assertEquals(50_000, service.computeDiscount(amount(50_000), 600_000));
    }

    @Test
    @DisplayName("Tiền giảm không vượt tiền hàng")
    void discountNeverExceedsSubtotal() {
        assertEquals(30_000, service.computeDiscount(amount(50_000), 30_000));
        assertEquals(40_000, service.computeDiscount(percent(100, null), 40_000));
    }

    @Test
    @DisplayName("Không có voucher hoặc giỏ trống thì không giảm")
    void noVoucherOrEmptyCart() {
        assertEquals(0, service.computeDiscount(null, 500_000));
        assertEquals(0, service.computeDiscount(amount(50_000), 0));
    }

    @Test
    @DisplayName("Phí ship 30.000đ khi không dùng voucher, miễn phí khi dùng voucher hợp lệ")
    void shippingFee() {
        assertEquals(30_000, AppConstant.SHIPPING_FEE);
        assertEquals(AppConstant.SHIPPING_FEE, service.shippingFee(null));
        assertEquals(0, service.shippingFee(amount(50_000)));
    }

    @Test
    @DisplayName("Tổng thanh toán = tiền hàng - giảm giá + phí ship (khớp CHECK của bảng orders)")
    void totalFormula() {
        Voucher welcome = percent(10, 50_000L);
        long subtotal = 350_000;
        long total = subtotal - service.computeDiscount(welcome, subtotal) + service.shippingFee(welcome);
        assertEquals(315_000, total);

        long totalNoVoucher = subtotal - service.computeDiscount(null, subtotal) + service.shippingFee(null);
        assertEquals(380_000, totalNoVoucher);
    }
}

package com.fashionweb.service.order;

import com.fashionweb.constant.PaymentMethod;
import com.fashionweb.constant.PaymentStatus;
import com.fashionweb.model.Order;
import com.fashionweb.model.OrderDetail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test phần tạo nội dung mail cảm ơn đặt hàng của OrderMailService (không cần database và không gửi mail thật). */
class OrderMailServiceTest {

    private static OrderDetail item(String name, String color, String size, int qty, long unitPrice) {
        OrderDetail d = new OrderDetail();
        d.setProductName(name);
        d.setColorName(color);
        d.setSizeName(size);
        d.setQuantity(qty);
        d.setUnitPrice(unitPrice);
        d.setLineTotal(unitPrice * qty);
        return d;
    }

    /** Đơn mẫu: 2 áo 250.000đ + 1 quần 400.000đ = 900.000đ, phí ship 30.000đ, không voucher. */
    private static Order order(PaymentMethod method, PaymentStatus payment) {
        Order o = new Order();
        o.setOrderCode("SA20261129001");
        o.setReceiverName("Nguyễn Văn An");
        o.setReceiverPhone("0901234567");
        o.setShippingAddress("12 Lê Lợi, Phường Bến Nghé, Quận 1, TP.HCM");
        o.setPaymentMethod(method);
        o.setPaymentStatus(payment);
        o.setSubtotal(900_000);
        o.setDiscountAmount(0);
        o.setShippingFee(30_000);
        o.setTotalAmount(930_000);
        o.setItems(List.of(
                item("Áo thun basic", "Đen", "M", 2, 250_000),
                item("Quần jean slim", "Xanh", "30", 1, 400_000)));
        return o;
    }

    @Test
    @DisplayName("money: dấu chấm ngăn cách hàng nghìn, kèm chữ đ")
    void moneyFormat() {
        assertEquals("0đ", OrderMailService.money(0));
        assertEquals("30.000đ", OrderMailService.money(30_000));
        assertEquals("1.250.000đ", OrderMailService.money(1_250_000));
    }

    @Test
    @DisplayName("Tiêu đề mail có mã đơn")
    void subjectHasOrderCode() {
        assertTrue(OrderMailService.buildSubject(order(PaymentMethod.COD, PaymentStatus.UNPAID)).contains("SA20261129001"));
    }

    @Test
    @DisplayName("Đơn COD: lời cảm ơn, mã đơn, từng sản phẩm, tổng tiền, địa chỉ và dòng thanh toán khi nhận hàng")
    void codBody() {
        String body = OrderMailService.buildBody(order(PaymentMethod.COD, PaymentStatus.UNPAID));
        assertTrue(body.startsWith("Chào Nguyễn Văn An,"));
        assertTrue(body.contains("Cảm ơn bạn đã đặt hàng tại Saltair"));
        assertTrue(body.contains("Mã đơn: SA20261129001"));
        assertTrue(body.contains("- Áo thun basic (Đen, M) x 2: 500.000đ"));
        assertTrue(body.contains("- Quần jean slim (Xanh, 30) x 1: 400.000đ"));
        assertTrue(body.contains("Tạm tính: 900.000đ"));
        assertTrue(body.contains("Phí vận chuyển: 30.000đ"));
        assertTrue(body.contains("Tổng cộng: 930.000đ"));
        assertTrue(body.contains("Bạn thanh toán 930.000đ khi nhận hàng."));
        assertTrue(body.contains("12 Lê Lợi, Phường Bến Nghé, Quận 1, TP.HCM"));
        assertTrue(body.contains("0901234567"));
    }

    @Test
    @DisplayName("Không có voucher thì không hiện dòng giảm giá; có voucher thì hiện kèm mã và ship miễn phí")
    void voucherLines() {
        assertFalse(OrderMailService.buildBody(order(PaymentMethod.COD, PaymentStatus.UNPAID)).contains("Giảm giá"));

        Order o = order(PaymentMethod.COD, PaymentStatus.UNPAID);
        o.setDiscountAmount(90_000);
        o.setVoucherCode("WELCOME10");
        o.setShippingFee(0);
        o.setTotalAmount(810_000);
        String body = OrderMailService.buildBody(o);
        assertTrue(body.contains("Giảm giá (WELCOME10): -90.000đ"));
        assertTrue(body.contains("Phí vận chuyển: Miễn phí"));
        assertTrue(body.contains("Tổng cộng: 810.000đ"));
    }

    @Test
    @DisplayName("Ghi chú của khách chỉ hiện khi có")
    void noteOnlyWhenPresent() {
        Order o = order(PaymentMethod.COD, PaymentStatus.UNPAID);
        assertFalse(OrderMailService.buildBody(o).contains("Ghi chú của bạn"));
        o.setNote("Giao giờ hành chính");
        assertTrue(OrderMailService.buildBody(o).contains("Ghi chú của bạn: Giao giờ hành chính"));
    }

    @Test
    @DisplayName("Đơn chuyển khoản đã thanh toán: xác nhận đã nhận tiền, không có dòng thanh toán khi nhận hàng")
    void bankTransferPaidBody() {
        String body = OrderMailService.buildBody(order(PaymentMethod.BANK_TRANSFER, PaymentStatus.PAID));
        assertTrue(body.contains("đã nhận được khoản chuyển khoản"));
        assertTrue(body.contains("(đã thanh toán)"));
        assertFalse(body.contains("khi nhận hàng"));
    }

    @Test
    @DisplayName("Đơn chuyển khoản chưa thanh toán: không nói đã nhận tiền")
    void bankTransferUnpaidBody() {
        String body = OrderMailService.buildBody(order(PaymentMethod.BANK_TRANSFER, PaymentStatus.UNPAID));
        assertFalse(body.contains("đã nhận được khoản chuyển khoản"));
        assertTrue(body.contains("(chưa thanh toán)"));
    }
}

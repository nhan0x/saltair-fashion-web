package com.fashionweb.controller.order;

import com.fashionweb.exception.ValidationException;
import com.fashionweb.model.Order;
import com.fashionweb.service.order.OrderService;
import com.fashionweb.service.order.PayOSClient.PayOSException;
import com.fashionweb.service.order.PaymentService;
import com.fashionweb.util.PaymentConfig;
import com.fashionweb.util.WebUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * GET /order-pay?code=... : tạo link thanh toán payOS cho đơn chuyển khoản rồi chuyển khách sang trang thanh toán payOS
 * (có mã QR). Gọi ngay sau khi đặt hàng và mỗi lần khách bấm "Thanh toán" lại. Đơn phải là đơn khách được xem
 * (xem {@link OrderSuccessServlet#findVisibleOrder}).
 * <p>payOS chuyển khách về /order-success?code=... cả khi thanh toán xong lẫn khi khách bấm hủy; trang đó tự biết đơn
 * đã thanh toán chưa. Lỗi payOS thì quay về /order-success kèm thông báo.
 */
@WebServlet("/order-pay")
public class OrderPayServlet extends HttpServlet {

    private final OrderService orderService = new OrderService();
    private final PaymentService paymentService = new PaymentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Order order = OrderSuccessServlet.findVisibleOrder(req, orderService);
        if (order == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String back = absolute(req) + "/order-success?code=" + URLEncoder.encode(order.getOrderCode(), StandardCharsets.UTF_8);
        String checkoutUrl = null;
        if (!PaymentConfig.get().isEnabled()) {
            WebUtil.flash(req, "Hiện chưa hỗ trợ chuyển khoản.", "error");
        } else {
            try {
                checkoutUrl = paymentService.startPayment(order, back, back);
            } catch (ValidationException | PayOSException e) {
                WebUtil.flash(req, e.getMessage(), "error");
            }
        }
        // Có link thì sang trang thanh toán payOS; lỗi thì về trang đặt hàng thành công kèm thông báo
        resp.sendRedirect(checkoutUrl != null ? checkoutUrl : back);
    }

    /** Địa chỉ gốc của web (có context path) dạng tuyệt đối, vì payOS cần URL đầy đủ để chuyển khách về. */
    private static String absolute(HttpServletRequest req) {
        int port = req.getServerPort();
        boolean defaultPort = ("http".equals(req.getScheme()) && port == 80) || ("https".equals(req.getScheme()) && port == 443);
        return req.getScheme() + "://" + req.getServerName() + (defaultPort ? "" : ":" + port) + req.getContextPath();
    }
}

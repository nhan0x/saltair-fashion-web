package com.fashionweb.api.customer;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Order;
import com.fashionweb.model.common.OrderStatus;
import com.fashionweb.model.common.PaymentMethod;
import com.fashionweb.model.common.PaymentStatus;
import com.fashionweb.model.common.Role;
import com.fashionweb.model.common.User;
import com.fashionweb.model.customer.Address;
import com.fashionweb.model.customer.Cart;
import com.fashionweb.service.common.AuthService;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.service.common.VoucherException;
import com.fashionweb.service.customer.AccountService;
import com.fashionweb.service.customer.CartService;
import com.fashionweb.service.customer.OrderMailService;
import com.fashionweb.service.customer.OrderService;
import com.fashionweb.service.customer.PayOSClient;
import com.fashionweb.service.customer.PayOSClient.PaymentLink;
import com.fashionweb.service.customer.PaymentConfig;
import com.fashionweb.service.customer.PaymentService;
import com.fashionweb.service.customer.QrSvg;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST API Đặt hàng & Thanh toán VietQR (PayOS):
 * - POST /api/checkout             đặt hàng (cả khách vãng lai & khách đã đăng nhập)
 * - GET  /api/checkout/order?code= xem đơn vừa đặt (hỗ trợ polling trạng thái thanh toán)
 * - GET  /api/checkout/pay?code=   tạo/lấy link & mã QR VietQR (SVG)
 * - POST /api/checkout/pay         hủy hoặc làm mới link thanh toán
 */
@WebServlet("/api/checkout/*")
public class CheckoutApiServlet extends HttpServlet {

    private static final Map<String, String> BANKS = Map.ofEntries(
            Map.entry("970422", "MB Bank"), Map.entry("970448", "OCB"), Map.entry("970416", "ACB"),
            Map.entry("970436", "Vietcombank"), Map.entry("970415", "VietinBank"), Map.entry("970418", "BIDV"),
            Map.entry("970407", "Techcombank"), Map.entry("970432", "VPBank"), Map.entry("970423", "TPBank"),
            Map.entry("970405", "Agribank"), Map.entry("970403", "Sacombank"));

    private final OrderService orderService = new OrderService();
    private final CartService cartService = new CartService();
    private final AccountService accountService = new AccountService();
    private final AuthService authService = new AuthService();
    private final OrderMailService orderMailService = new OrderMailService();
    private final PaymentService paymentService = new PaymentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        String code = TextUtil.trim(req.getParameter("code"));
        Order order = findVisibleOrder(req, code);
        if (order == null) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy đơn hàng.");
            return;
        }

        if ("order".equals(seg)) {
            if (order.getPaymentMethod() == PaymentMethod.BANK_TRANSFER
                    && order.getPaymentStatus() == PaymentStatus.UNPAID
                    && PaymentConfig.get().isEnabled()
                    && paymentService.syncPayment(order)) {
                order = orderService.findByCode(order.getOrderCode());
            }
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("order", order);
            out.put("paymentEnabled", PaymentConfig.get().isEnabled());
            ApiUtil.ok(resp, out);
            return;
        }

        if ("pay".equals(seg)) {
            if (!PaymentConfig.get().isEnabled()) {
                ApiUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Hiện chưa cấu hình cổng thanh toán chuyển khoản PayOS.");
                return;
            }
            if (order.getPaymentMethod() == PaymentMethod.BANK_TRANSFER
                    && order.getPaymentStatus() == PaymentStatus.UNPAID
                    && paymentService.syncPayment(order)) {
                order = orderService.findByCode(order.getOrderCode());
            }
            if (order.getPaymentStatus() == PaymentStatus.PAID || order.getStatus() == OrderStatus.CANCELLED) {
                ApiUtil.ok(resp, Map.of("order", order, "paid", order.getPaymentStatus() == PaymentStatus.PAID));
                return;
            }
            try {
                String returnUrl = req.getParameter("returnUrl");
                if (returnUrl == null || returnUrl.isBlank()) returnUrl = "http://localhost:5500/account/orders.html?code=" + order.getOrderCode();
                PaymentLink link = getOrCreateLink(req, order, returnUrl);
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("order", order);
                out.put("paid", false);
                out.put("link", link);
                out.put("qrSvg", QrSvg.render(link.qrCode()));
                out.put("bankName", BANKS.getOrDefault(link.bin(), "Ngân hàng (BIN " + link.bin() + ")"));
                out.put("remaining", Math.max(0, link.expiredAt() - System.currentTimeMillis() / 1000));
                ApiUtil.ok(resp, out);
            } catch (ValidationException e) {
                ApiUtil.writeValidation(resp, e);
            } catch (PayOSClient.PayOSException e) {
                ApiUtil.writeError(resp, HttpServletResponse.SC_BAD_GATEWAY, e.getMessage());
            }
            return;
        }

        ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint không tồn tại.");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        JsonNode body = ApiUtil.readJson(req);

        if ("pay".equals(seg)) {
            String code = ApiUtil.str(body, "code");
            Order order = findVisibleOrder(req, code);
            if (order == null) {
                ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy đơn hàng.");
                return;
            }
            String action = ApiUtil.str(body, "action");
            if ("cancel".equals(action)) {
                paymentService.cancelPayment(order);
                HttpSession s = req.getSession(false);
                if (s != null) s.removeAttribute("payLink_" + order.getOrderCode());
                ApiUtil.ok(resp, Map.of("success", true));
                return;
            }
            ApiUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Hành động không hợp lệ.");
            return;
        }

        // POST /api/checkout : place order (bắt buộc đăng nhập để lưu đơn & giỏ hàng ổn định trong DB)
        try {
            User u = ApiUtil.currentUser(req);
            if (u == null) {
                ApiUtil.writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Vui lòng đăng nhập để tiến hành đặt hàng.");
                return;
            }
            String methodStr = ApiUtil.str(body, "paymentMethod");
            PaymentMethod method = "BANK_TRANSFER".equalsIgnoreCase(methodStr)
                    ? PaymentMethod.BANK_TRANSFER
                    : PaymentMethod.COD;
            String voucherCode = TextUtil.trimToNull(ApiUtil.str(body, "voucherCode"));
            String note = TextUtil.trimToNull(ApiUtil.str(body, "note"));

            Address addr;
            int addressId = ApiUtil.intVal(body, "addressId", 0);
            if (addressId > 0) {
                addr = accountService.findAddress(u.getId(), addressId);
                if (addr == null) throw new ValidationException("addressId", "Địa chỉ giao hàng không tồn tại.");
            } else {
                addr = new Address();
                addr.setReceiverName(TextUtil.trim(ApiUtil.str(body, "receiverName")));
                addr.setPhone(TextUtil.trim(ApiUtil.str(body, "phone")));
                addr.setAddressLine(TextUtil.trim(ApiUtil.str(body, "addressLine")));
                addr.setWard(TextUtil.trim(ApiUtil.str(body, "ward")));
                addr.setDistrict(TextUtil.trim(ApiUtil.str(body, "district")));
                addr.setCity(TextUtil.trim(ApiUtil.str(body, "city")));
                String fullAddr = java.util.stream.Stream.of(
                                addr.getAddressLine(), addr.getWard(), addr.getDistrict(), addr.getCity())
                        .filter(s -> s != null && !s.isBlank())
                        .collect(java.util.stream.Collectors.joining(", "));
                if (addr.getReceiverName().isEmpty()) throw new ValidationException("receiverName", "Vui lòng nhập họ tên người nhận.");
                if (addr.getPhone().isEmpty()) throw new ValidationException("phone", "Vui lòng nhập số điện thoại.");
                if (fullAddr.isEmpty()) throw new ValidationException("addressLine", "Vui lòng nhập địa chỉ giao hàng.");
                addr.setFullAddress(fullAddr);
            }

            Order placed;
            Cart dbCart = cartService.getCart(u.getId());
            if (dbCart.getItems().isEmpty()) {
                Map<Integer, Integer> fallbackLines = parseFallbackItems(body);
                if (!fallbackLines.isEmpty()) {
                    Cart fallbackCart = cartService.getGuestCart(fallbackLines);
                    placed = orderService.placeGuestOrder(u.getId(), fallbackCart, addr, voucherCode, note, method);
                } else {
                    placed = orderService.placeOrder(u.getId(), addr, voucherCode, note, method);
                }
            } else {
                placed = orderService.placeOrder(u.getId(), addr, voucherCode, note, method);
            }
            ApiUtil.cartCount(req, cartService);

            orderMailService.sendThankYouAsync(placed.getOrderCode());
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("order", placed);
            out.put("paymentEnabled", PaymentConfig.get().isEnabled());
            ApiUtil.ok(resp, out);
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    private Map<Integer, Integer> parseFallbackItems(JsonNode body) {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        if (body == null || !body.has("items") || !body.get("items").isArray()) return map;
        for (JsonNode it : body.get("items")) {
            int vid = it.path("variantId").asInt(0);
            int qty = it.path("quantity").asInt(0);
            if (vid > 0 && qty > 0) {
                map.merge(vid, Math.min(qty, 99), Integer::sum);
            }
        }
        return map;
    }

    private Order findVisibleOrder(HttpServletRequest req, String code) {
        if (code == null || code.isBlank()) return null;
        User u = ApiUtil.currentUser(req);
        if (u != null) {
            if (u.getRole() == Role.ADMIN) return orderService.findByCode(code);
            Order o = orderService.findByCodeAndUser(code, u.getId());
            if (o != null) return o;
        }
        HttpSession s = req.getSession(false);
        if (s != null && code.equals(s.getAttribute(AppConstant.SESSION_GUEST_ORDER))) {
            return orderService.findByCode(code);
        }
        return null;
    }

    private PaymentLink getOrCreateLink(HttpServletRequest req, Order order, String returnUrl) {
        HttpSession session = req.getSession(true);
        String key = "payLink_" + order.getOrderCode();
        PaymentLink cached = (PaymentLink) session.getAttribute(key);
        long nowSec = System.currentTimeMillis() / 1000;
        if (cached != null && cached.expiredAt() - nowSec > 60) {
            return cached;
        }
        PaymentLink created = paymentService.startPayment(order, returnUrl, returnUrl);
        session.setAttribute(key, created);
        return created;
    }
}

package com.fashionweb.api.customer;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.User;
import com.fashionweb.model.common.Voucher;
import com.fashionweb.model.customer.Cart;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.service.common.VoucherException;
import com.fashionweb.service.customer.CartService;
import com.fashionweb.service.customer.VoucherService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST API giỏ hàng (hỗ trợ cả Khách chưa đăng nhập qua Session và Khách đã đăng nhập qua DB):
 * - GET    /api/cart
 * - POST   /api/cart/items   { variantId, quantity }
 * - PUT    /api/cart/items   { itemId, variantId, quantity }
 * - DELETE /api/cart/items?itemId=&variantId=
 * - POST   /api/cart/voucher { code }
 */
@WebServlet("/api/cart/*")
public class CartApiServlet extends HttpServlet {

    private final CartService cartService = new CartService();
    private final VoucherService voucherService = new VoucherService();

    private Cart loadCart(HttpServletRequest req) {
        User u = ApiUtil.currentUser(req);
        if (u != null) {
            return cartService.getCart(u.getId());
        }
        Map<Integer, Integer> guest = ApiUtil.guestCart(req, false);
        return cartService.getGuestCart(guest == null ? Map.of() : guest);
    }

    private Map<String, Object> cartResponse(HttpServletRequest req) {
        Cart cart = loadCart(req);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("cart", cart);
        out.put("cartCount", ApiUtil.cartCount(req, cartService));
        out.put("shippingFee", AppConstant.SHIPPING_FEE);
        out.put("activeVouchers", voucherService.findActive());
        return out;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ApiUtil.ok(resp, cartResponse(req));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        JsonNode body = ApiUtil.readJson(req);
        try {
            if ("items".equals(seg) || seg.isEmpty()) {
                int variantId = ApiUtil.intVal(body, "variantId", 0);
                int qty = Math.max(1, ApiUtil.intVal(body, "quantity", 1));
                User u = ApiUtil.currentUser(req);
                if (u != null) {
                    cartService.addItem(u.getId(), variantId, qty);
                } else {
                    cartService.addGuestItem(ApiUtil.guestCart(req, true), variantId, qty);
                }
                ApiUtil.ok(resp, cartResponse(req));
                return;
            }
            if ("voucher".equals(seg)) {
                String code = ApiUtil.str(body, "code");
                Cart cart = loadCart(req);
                User u = ApiUtil.currentUser(req);
                Voucher v = voucherService.validate(code, u == null ? 0 : u.getId(), cart);
                long discount = voucherService.computeDiscount(v, cart.getSubtotal());
                long ship = voucherService.shippingFee(v);
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("voucher", v);
                out.put("discountAmount", discount);
                out.put("shippingFee", ship);
                out.put("totalAmount", Math.max(0, cart.getSubtotal() - discount + ship));
                ApiUtil.ok(resp, out);
                return;
            }
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint không tồn tại.");
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        } catch (VoucherException e) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JsonNode body = ApiUtil.readJson(req);
        try {
            int qty = ApiUtil.intVal(body, "quantity", 1);
            User u = ApiUtil.currentUser(req);
            if (u != null) {
                int itemId = ApiUtil.intVal(body, "itemId", 0);
                cartService.updateQuantity(u.getId(), itemId, qty);
            } else {
                int variantId = ApiUtil.intVal(body, "variantId", 0);
                cartService.updateGuestQuantity(ApiUtil.guestCart(req, true), variantId, qty);
            }
            ApiUtil.ok(resp, cartResponse(req));
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = ApiUtil.currentUser(req);
        if (u != null) {
            int itemId = ApiUtil.parseInt(req.getParameter("itemId"), 0);
            cartService.removeItem(u.getId(), itemId);
        } else {
            int variantId = ApiUtil.parseInt(req.getParameter("variantId"), 0);
            Map<Integer, Integer> guest = ApiUtil.guestCart(req, false);
            if (guest != null) guest.remove(variantId);
        }
        ApiUtil.ok(resp, cartResponse(req));
    }
}

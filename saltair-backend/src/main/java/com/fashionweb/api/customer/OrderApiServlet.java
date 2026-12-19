package com.fashionweb.api.customer;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Order;
import com.fashionweb.model.common.OrderStatus;
import com.fashionweb.model.common.Page;
import com.fashionweb.model.common.User;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.service.customer.OrderService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST API đơn hàng của khách đã đăng nhập (ApiAuthFilter bảo vệ):
 * - GET  /api/orders?status=&page=
 * - GET  /api/orders/{code}
 * - POST /api/orders/{code}/cancel   { reason }
 * - POST /api/orders/{code}/confirm
 */
@WebServlet("/api/orders/*")
public class OrderApiServlet extends
 HttpServlet {

    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = ApiUtil.currentUser(req);
        String seg = ApiUtil.pathSegment(req);
        if (seg.isEmpty()) {
            String statusStr = req.getParameter("status");
            OrderStatus status = null;
            if (statusStr != null && !statusStr.isBlank()) {
                try { status = OrderStatus.valueOf(statusStr.trim().toUpperCase()); } catch (IllegalArgumentException e) { status = null; /* trạng thái không hợp lệ: bỏ lọc */ }
            }
            int page = Math.max(1, ApiUtil.parseInt(req.getParameter("page"), 1));
            Page<Order> result = orderService.findPageByUser(u.getId(), status, page, AppConstant.ORDER_PAGE_SIZE);
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("page", result);
            out.put("statusCounts", orderService.countByStatusForUser(u.getId()));
            out.put("totalSpent", orderService.totalSpentByUser(u.getId()));
            ApiUtil.ok(resp, out);
            return;
        }

        Order o = orderService.findByCodeAndUser(seg, u.getId());
        if (o == null) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy đơn hàng.");
            return;
        }
        ApiUtil.ok(resp, Map.of("order", o));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = ApiUtil.currentUser(req);
        String seg = ApiUtil.pathSegment(req);
        String[] parts = seg.split("/");
        if (parts.length < 2) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Đường dẫn không hợp lệ.");
            return;
        }
        String code = parts[0];
        String action = parts[1];
        JsonNode body = ApiUtil.readJson(req);
        try {
            if ("cancel".equals(action)) {
                orderService.cancelByCustomer(code, u.getId(), ApiUtil.str(body, "reason"));
                ApiUtil.ok(resp, Map.of("order", orderService.findByCodeAndUser(code, u.getId()), "message", "Đã hủy đơn hàng."));
                return;
            }
            if ("confirm".equals(action)) {
                orderService.confirmReceived(code, u.getId());
                ApiUtil.ok(resp, Map.of("order", orderService.findByCodeAndUser(code, u.getId()), "message", "Đã xác nhận nhận hàng."));
                return;
            }
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Hành động không hợp lệ.");
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }
}

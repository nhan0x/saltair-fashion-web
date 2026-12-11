package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Order;
import com.fashionweb.model.common.OrderStatus;
import com.fashionweb.model.common.Page;
import com.fashionweb.model.common.PaymentStatus;
import com.fashionweb.service.admin.AdminOrderService;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/api/admin/orders/*")
public class AdminOrderApiServlet extends HttpServlet {

    private final AdminOrderService orderService = new AdminOrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        if (seg.isEmpty()) {
            String q = TextUtil.trimToNull(req.getParameter("q"));
            OrderStatus status = parseEnum(OrderStatus.class, req.getParameter("status"));
            PaymentStatus payment = parseEnum(PaymentStatus.class, req.getParameter("payment"));
            int page = Math.max(1, ApiUtil.parseInt(req.getParameter("page"), 1));
            Page<Order> result = orderService.search(q, status, payment, page, AppConstant.ADMIN_PAGE_SIZE);
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("page", result);
            out.put("statusCounts", orderService.countByStatus(q, payment));
            ApiUtil.ok(resp, out);
            return;
        }
        Order o = orderService.findByCode(seg);
        if (o == null) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy đơn hàng.");
            return;
        }
        ApiUtil.ok(resp, Map.of("order", o));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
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
            if ("status".equals(action)) {
                OrderStatus next = parseEnum(OrderStatus.class, ApiUtil.str(body, "status"));
                if (next == null) throw new ValidationException("status", "Trạng thái không hợp lệ.");
                orderService.updateStatus(code, next);
                ApiUtil.ok(resp, Map.of("order", orderService.findByCode(code), "message", "Đã cập nhật trạng thái đơn hàng."));
                return;
            }
            if ("cancel".equals(action)) {
                orderService.cancelByAdmin(code, ApiUtil.str(body, "reason"));
                ApiUtil.ok(resp, Map.of("order", orderService.findByCode(code), "message", "Đã hủy đơn hàng."));
                return;
            }
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Hành động không hợp lệ.");
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    private <E extends Enum<E>> E parseEnum(Class<E> cls, String s) {
        if (s == null || s.isBlank()) return null;
        try { return Enum.valueOf(cls, s.trim().toUpperCase()); } catch (IllegalArgumentException e) { return null; }
    }
}

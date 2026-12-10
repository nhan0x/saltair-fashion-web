package com.fashionweb.controller.admin;

import com.fashionweb.controller.common.AdminFilter;
import com.fashionweb.controller.common.WebUtil;

import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.OrderStatus;
import com.fashionweb.model.common.PaymentStatus;
import com.fashionweb.service.admin.AdminOrderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * GET /admin/orders?q=&amp;status=&amp;payment=&amp;page= : danh sách đơn hàng cho Admin.
 * JSP: /WEB-INF/views/admin/sales/orders.jsp
 * Tham số: q (mã đơn hoặc tên khách), status (PENDING|SHIPPING|COMPLETED|CANCELLED), payment (UNPAID|PAID), page.
 * AdminFilter phải bảo vệ /admin/* (chỉ role ADMIN).
 * Dữ liệu từ AdminOrderService.search và countByStatus (số trên chip lọc áp dụng q và payment).
 * Không có doPost ở servlet này (cập nhật trạng thái nằm ở AdminOrderDetailServlet).
 */
@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {

    private final AdminOrderService orderService = new AdminOrderService();

    /** Hiện bảng đơn hàng của Admin: tìm, lọc trạng thái và thanh toán, chip đếm số đơn, phân trang. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = WebUtil.text(req, "q");
        OrderStatus status = WebUtil.enumValue(OrderStatus.class, req.getParameter("status"));
        PaymentStatus payment = WebUtil.enumValue(PaymentStatus.class, req.getParameter("payment"));
        int page = WebUtil.page(req);

        req.setAttribute("orderPage", orderService.search(q, status, payment, page, AppConstant.ADMIN_PAGE_SIZE));
        req.setAttribute("q", q);
        req.setAttribute("status", status == null ? "" : status.name());
        req.setAttribute("payment", payment == null ? "" : payment.name());
        req.setAttribute("statusCounts", orderService.countByStatus(q, payment));
        req.getRequestDispatcher("/WEB-INF/views/admin/sales/orders.jsp").forward(req, resp);
    }
}

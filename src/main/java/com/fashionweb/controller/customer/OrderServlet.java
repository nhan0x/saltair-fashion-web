package com.fashionweb.controller.customer;

import com.fashionweb.controller.common.WebUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.OrderStatus;
import com.fashionweb.model.common.Order;
import com.fashionweb.model.common.User;
import com.fashionweb.service.customer.OrderService;
import com.fashionweb.service.customer.ProductService;
import com.fashionweb.model.common.Page;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * GET /orders?status=...&page=... : danh sách đơn hàng của khách đang đăng nhập (Customer, khu vực tài khoản).
 * JSP: /WEB-INF/views/order/orders.jsp
 * Tham số: status = PENDING | SHIPPING | COMPLETED | CANCELLED (rỗng hoặc sai = tất cả); page (mặc định 1).
 * Thuộc tính request: orders (List&lt;Order&gt; của trang hiện tại, mới nhất trước, kèm items), orderPage (Page&lt;Order&gt;),
 * status (String), statusCounts (Map&lt;String,Integer&gt;), baseUrl (cho phân trang); welcomeProducts (List&lt;Product&gt;)
 * chỉ có khi khách chưa có đơn nào, để hiện dải ảnh ở thẻ chào mừng.
 * Hủy đơn và "Đã nhận hàng" gửi POST sang /order (xem OrderDetailServlet).
 */
@WebServlet("/orders")
public class OrderServlet extends HttpServlet {

    /** Số ảnh sản phẩm trong dải ảnh của thẻ chào mừng (khi chưa có đơn nào). */
    private static final int WELCOME_PRODUCTS = 5;

    private final OrderService orderService = new OrderService();
    private final ProductService productService = new ProductService();

    /** Hiện danh sách đơn của khách theo tab trạng thái, có phân trang. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = WebUtil.currentUser(req);
        OrderStatus status = WebUtil.enumValue(OrderStatus.class, req.getParameter("status"));
        int page = WebUtil.page(req);

        Page<Order> orderPage = orderService.findPageByUser(user.getId(), status, page, AppConstant.ORDER_PAGE_SIZE);

        req.setAttribute("orders", orderPage.getItems());
        req.setAttribute("orderPage", orderPage);
        req.setAttribute("status", status == null ? "" : status.name());
        var statusCounts = orderService.countByStatusForUser(user.getId());
        req.setAttribute("statusCounts", statusCounts);
        if (statusCounts.getOrDefault("ALL", 0) == 0) {
            req.setAttribute("welcomeProducts", productService.bestSellers(WELCOME_PRODUCTS));
        }
        req.setAttribute("baseUrl", status == null ? "/orders" : "/orders?status=" + status.name());
        req.getRequestDispatcher("/WEB-INF/views/order/orders.jsp").forward(req, resp);
    }

}

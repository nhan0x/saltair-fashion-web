package com.fashionweb.controller.admin;

import com.fashionweb.controller.common.AdminFilter;
import com.fashionweb.controller.common.WebUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Role;
import com.fashionweb.service.admin.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * GET /admin/users?q=&amp;role=&amp;page= : danh sách người dùng cho Admin.
 * JSP: /WEB-INF/views/admin/system/users.jsp
 * Tham số: q (email hoặc họ tên), role (CUSTOMER|ADMIN), page.
 * AdminFilter bảo vệ /admin/*.
 */
@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {

    private final UserService userService = new UserService();

    /** Hiện bảng người dùng cho Admin: tìm theo email hoặc tên, lọc vai trò, phân trang (chỉ xem). */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = WebUtil.text(req, "q");
        Role role = WebUtil.enumValue(Role.class, req.getParameter("role"));
        int page = WebUtil.page(req);

        req.setAttribute("userPage", userService.search(q, role, page, AppConstant.ADMIN_PAGE_SIZE));
        req.setAttribute("q", q);
        req.setAttribute("role", role == null ? "" : role.name());
        req.setAttribute("currentAdminId", WebUtil.currentUser(req).getId());
        req.getRequestDispatcher("/WEB-INF/views/admin/system/users.jsp").forward(req, resp);
    }
}

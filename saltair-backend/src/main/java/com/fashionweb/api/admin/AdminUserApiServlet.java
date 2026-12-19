package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Role;
import com.fashionweb.service.admin.UserService;
import com.fashionweb.service.common.TextUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/admin/users")
public class AdminUserApiServlet extends
 HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String q = TextUtil.trimToNull(req.getParameter("q"));
        String roleStr = TextUtil.trimToNull(req.getParameter("role"));
        Role role = null;
        if (roleStr != null) {
            try { role = Role.valueOf(roleStr.toUpperCase()); } catch (IllegalArgumentException e) { role = null; /* vai trò không hợp lệ: bỏ lọc */ }
        }
        int page = Math.max(1, ApiUtil.parseInt(req.getParameter("page"), 1));
        ApiUtil.ok(resp, Map.of("page", userService.search(q, role, page, AppConstant.ADMIN_PAGE_SIZE)));
    }
}

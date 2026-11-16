package com.fashionweb.controller.auth;

import com.fashionweb.constant.AppConstant;
import com.fashionweb.constant.Role;
import com.fashionweb.exception.ValidationException;
import com.fashionweb.model.User;
import com.fashionweb.service.auth.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Đăng nhập trang quản trị bằng email + mật khẩu. AdminFilter không chặn đường dẫn này.
 * <p>GET /admin/login : form (dùng chung login.jsp, mode = "admin").
 * <p>POST /admin/login (email, password, redirect): chỉ tài khoản ADMIN đang hoạt động đăng nhập được.
 * Phiên 30 phút, gửi mail báo đăng nhập (thời gian, IP, trình duyệt).
 */
@WebServlet("/admin/login")
public class AdminLoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User current = LoginSupport.currentUser(req);
        if (current != null && current.getRole() == Role.ADMIN) {
            resp.sendRedirect(req.getContextPath() + "/admin");
            return;
        }
        show(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user;
        try {
            user = authService.login(req.getParameter("email"), req.getParameter("password"), true);
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            show(req, resp);
            return;
        }
        HttpSession session = LoginSupport.login(req, user);
        session.setMaxInactiveInterval(AppConstant.ADMIN_SESSION_SECONDS);
        authService.notifyAdminLogin(user, req.getRemoteAddr(), req.getHeader("User-Agent"));
        String target = LoginSupport.safeRedirect(req.getParameter("redirect"));
        if (target == null || !target.startsWith("/admin")) {
            target = "/admin";
        }
        resp.sendRedirect(req.getContextPath() + target);
    }

    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("mode", "admin");
        LoginServlet.show(req, resp);
    }
}

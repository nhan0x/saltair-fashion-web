package com.fashionweb.controller.auth;

import com.fashionweb.constant.Role;
import com.fashionweb.exception.ValidationException;
import com.fashionweb.model.User;
import com.fashionweb.service.auth.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Đăng nhập của khách bằng email + mật khẩu.
 * <p>GET /login : trang đăng nhập. Đã đăng nhập thì về trang chủ (Admin về /admin).
 * <p>POST /login (email, password, redirect): đúng thì đăng nhập, về trang redirect hoặc /home; sai thì hiện lại form.
 * <p>JSP: /WEB-INF/views/auth/login.jsp. Request attribute: authImage, mode ("customer" | "admin"), errors.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    static final String AUTH_IMAGE = "assets/images/banners/hero-01.jpg";

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User current = LoginSupport.currentUser(req);
        if (current != null) {
            resp.sendRedirect(req.getContextPath() + (current.getRole() == Role.ADMIN ? "/admin" : "/home"));
            return;
        }
        show(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user;
        try {
            user = authService.login(req.getParameter("email"), req.getParameter("password"), false);
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            show(req, resp);
            return;
        }
        LoginSupport.login(req, user);
        String target = LoginSupport.safeRedirect(req.getParameter("redirect"));
        if (target == null || target.startsWith("/admin")) {
            target = "/home";
        }
        resp.sendRedirect(req.getContextPath() + target);
    }

    static void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("authImage", AUTH_IMAGE);
        if (req.getAttribute("mode") == null) {
            req.setAttribute("mode", "customer");
        }
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
    }
}

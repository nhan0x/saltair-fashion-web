package com.fashionweb.controller.auth;

import com.fashionweb.exception.ValidationException;
import com.fashionweb.model.User;
import com.fashionweb.service.auth.AuthService;
import com.fashionweb.service.auth.PasswordResetService;
import com.fashionweb.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Đăng ký tài khoản khách.
 * <p>GET /register : form đăng ký (họ tên, email). Đã đăng nhập thì về /home.
 * <p>POST /register (email, fullName): tạo tài khoản CUSTOMER chưa có mật khẩu (hoặc dùng tài khoản khách vãng lai sẵn có)
 * rồi gửi link đặt mật khẩu tới email. KHÔNG đăng nhập: chỉ chủ hộp thư mới đặt được mật khẩu (sửa BUG-S01).
 * Lỗi thì hiện lại form kèm lỗi từng ô.
 * <p>JSP: /WEB-INF/views/auth/register.jsp. Request attributes: errors; sent (true khi đã gửi link), sentEmail.
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final AuthService authService = new AuthService();
    private final PasswordResetService resetService = new PasswordResetService();

    /** Hiện form đăng ký (họ tên + Gmail); đã đăng nhập thì về trang chủ. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (WebUtil.currentUser(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        show(req, resp);
    }

    /** Đăng ký qua AuthService rồi gửi link đặt mật khẩu tới email; không đăng nhập ngay (sửa BUG-S01). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (WebUtil.currentUser(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        User user;
        try {
            user = authService.register(req.getParameter("email"), req.getParameter("fullName"));
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            show(req, resp);
            return;
        }
        resetService.sendSetPasswordLink(user, ForgotPasswordServlet.baseUrl(req));
        req.setAttribute("sent", true);
        req.setAttribute("sentEmail", user.getEmail());
        show(req, resp);
    }

    /** Forward sang register.jsp; dùng chung cho GET và POST có lỗi. */
    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
    }
}

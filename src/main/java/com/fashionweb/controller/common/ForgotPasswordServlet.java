package com.fashionweb.controller.common;

import com.fashionweb.service.common.ValidationException;
import com.fashionweb.service.common.PasswordResetService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Quên mật khẩu, bước 1: nhập email để nhận link đặt lại mật khẩu.
 * <p>GET /forgot-password : form nhập email.
 * <p>POST /forgot-password (email): luôn báo "đã gửi nếu email có tài khoản" (không lộ email nào đã đăng ký).
 * Email sai định dạng thì hiện lỗi ở ô email.
 * <p>JSP: /WEB-INF/views/auth/forgot-password.jsp. Request attributes: errors, sent.
 */
@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private final PasswordResetService resetService = new PasswordResetService();

    /** Hiện form nhập email để nhận link đặt lại mật khẩu. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp);
    }

    /** Gửi link đặt lại mật khẩu; luôn báo cùng một câu dù email có tài khoản hay không, để không lộ email. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            resetService.requestReset(req.getParameter("email"), baseUrl(req));
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            show(req, resp);
            return;
        }
        req.setAttribute("sent", true);
        show(req, resp);
    }

    /** Địa chỉ gốc của ứng dụng, ví dụ http://localhost:8080/saltair (dùng để dựng link trong mail). */
    static String baseUrl(HttpServletRequest req) {
        String url = req.getRequestURL().toString();
        String path = req.getRequestURI();
        return url.substring(0, url.length() - path.length() + req.getContextPath().length());
    }

    /** Forward sang forgot-password.jsp; dùng chung cho GET và POST có lỗi. */
    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
    }
}

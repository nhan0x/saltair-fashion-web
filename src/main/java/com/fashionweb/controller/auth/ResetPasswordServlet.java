package com.fashionweb.controller.auth;

import com.fashionweb.exception.ValidationException;
import com.fashionweb.service.auth.PasswordResetService;
import com.fashionweb.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Đặt mật khẩu bằng link trong mail (Quên mật khẩu, hoặc hoàn tất đăng ký).
 * <p>GET /reset-password?token=... : form đặt mật khẩu mới, hoặc thông báo link không hợp lệ/hết hạn.
 * <p>POST /reset-password (token, password, confirm): đặt mật khẩu, về trang đăng nhập. Lỗi thì hiện lại form.
 * <p>JSP: /WEB-INF/views/auth/reset-password.jsp. Request attributes: errors, invalidToken.
 */
@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {

    private final PasswordResetService resetService = new PasswordResetService();

    /** Mở link trong mail: token còn hiệu lực thì hiện form đặt mật khẩu, không thì báo link hết hạn. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String token = req.getParameter("token");
        req.setAttribute("token", token == null ? "" : token);
        req.setAttribute("invalidToken", !resetService.isValid(token));
        show(req, resp);
    }

    /** Đặt mật khẩu mới bằng token (dùng một lần) rồi chuyển sang đăng nhập. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String token = req.getParameter("token");
        try {
            resetService.resetPassword(token, req.getParameter("password"), req.getParameter("confirm"));
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            req.setAttribute("token", token == null ? "" : token);
            req.setAttribute("invalidToken", e.getErrors().containsKey("token"));
            show(req, resp);
            return;
        }
        WebUtil.flash(req, "Đã đặt mật khẩu. Vui lòng đăng nhập bằng mật khẩu mới.", "success");
        resp.sendRedirect(req.getContextPath() + "/login");
    }

    /** Forward sang reset-password.jsp; dùng chung cho GET và POST có lỗi. */
    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp").forward(req, resp);
    }
}

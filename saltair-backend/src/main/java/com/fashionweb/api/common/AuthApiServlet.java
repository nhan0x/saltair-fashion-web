package com.fashionweb.api.common;

import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Role;
import com.fashionweb.model.common.User;
import com.fashionweb.service.common.AuthService;
import com.fashionweb.service.common.PasswordResetService;
import com.fashionweb.service.common.RegistrationOtpService;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.service.customer.CartService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST API xác thực:
 * - GET  /api/auth/me
 * - POST /api/auth/login
 * - POST /api/auth/register      (gửi mã OTP 6 số tới email)
 * - POST /api/auth/verify-otp    (nhập đúng mã: tạo tài khoản và đăng nhập luôn)
 * - POST /api/auth/resend-otp    (gửi lại mã)
 * - POST /api/auth/logout
 * - POST /api/auth/forgot-password
 * - GET  /api/auth/reset-password?token=...
 * - POST /api/auth/reset-password
 */
@WebServlet("/api/auth/*")
public class AuthApiServlet extends HttpServlet {

    private final AuthService authService = new AuthService();
    private final PasswordResetService resetService = new PasswordResetService();
    private final RegistrationOtpService otpService = new RegistrationOtpService();
    private final CartService cartService = new CartService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        if ("me".equals(seg) || seg.isEmpty()) {
            User u = ApiUtil.currentUser(req);
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("authenticated", u != null);
            out.put("user", u);
            out.put("cartCount", ApiUtil.cartCount(req, cartService));
            ApiUtil.ok(resp, out);
            return;
        }
        if ("reset-password".equals(seg)) {
            String token = req.getParameter("token");
            ApiUtil.ok(resp, Map.of("valid", resetService.isValid(token)));
            return;
        }
        ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint không tồn tại.");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        JsonNode body = ApiUtil.readJson(req);
        try {
            switch (seg) {
                case "login" -> handleLogin(req, resp, body);
                case "register" -> handleRegister(req, resp, body);
                case "verify-otp" -> handleVerifyOtp(req, resp, body);
                case "resend-otp" -> ApiUtil.ok(resp, otpResponse(otpService.resend(req.getSession(false))));
                case "logout" -> {
                    HttpSession s = req.getSession(false);
                    if (s != null) s.invalidate();
                    ApiUtil.ok(resp, Map.of("success", true));
                }
                case "forgot-password" -> {
                    String email = ApiUtil.str(body, "email");
                    String baseUrl = resolveFrontendBase(req, body);
                    resetService.requestReset(email, baseUrl);
                    ApiUtil.ok(resp, Map.of("success", true, "message", "Nếu email tồn tại, liên kết đặt lại mật khẩu đã được gửi."));
                }
                case "reset-password" -> {
                    resetService.resetPassword(
                            ApiUtil.str(body, "token"),
                            ApiUtil.str(body, "password"),
                            ApiUtil.str(body, "confirm"));
                    ApiUtil.ok(resp, Map.of("success", true, "message", "Đặt lại mật khẩu thành công. Bạn có thể đăng nhập ngay."));
                }
                default -> ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint không tồn tại.");
            }
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp, JsonNode body) throws IOException {
        User u = authService.login(ApiUtil.str(body, "email"), ApiUtil.str(body, "password"));
        startSession(req, resp, u);
    }

    /** Tạo phiên đăng nhập mới cho u (đổi session id, gộp giỏ hàng khách, ghi nhận Admin) rồi trả user + số món trong giỏ. */
    private void startSession(HttpServletRequest req, HttpServletResponse resp, User u) throws IOException {
        HttpSession old = req.getSession(false);
        Map<Integer, Integer> guestLines = null;
        if (old != null) {
            @SuppressWarnings("unchecked")
            Map<Integer, Integer> g = (Map<Integer, Integer>) old.getAttribute(AppConstant.SESSION_GUEST_CART);
            guestLines = g;
            old.invalidate();
        }
        HttpSession session = req.getSession(true);
        session.setAttribute(AppConstant.SESSION_USER, u);
        if (u.getRole() == Role.ADMIN) {
            session.setMaxInactiveInterval(AppConstant.ADMIN_SESSION_SECONDS);
            authService.notifyAdminLogin(u, ApiUtil.clientIp(req), req.getHeader("User-Agent"));
        } else if (guestLines != null && !guestLines.isEmpty()) {
            cartService.mergeGuestCart(u.getId(), guestLines);
        }
        int cartCount = ApiUtil.cartCount(req, cartService);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("user", u);
        out.put("cartCount", cartCount);
        ApiUtil.ok(resp, out);
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp, JsonNode body) throws IOException {
        RegistrationOtpService.Sent sent = otpService.start(req.getSession(true),
                ApiUtil.str(body, "email"), ApiUtil.str(body, "fullName"), ApiUtil.str(body, "phone"),
                ApiUtil.str(body, "password"));
        ApiUtil.ok(resp, otpResponse(sent));
    }

    private void handleVerifyOtp(HttpServletRequest req, HttpServletResponse resp, JsonNode body) throws IOException {
        User u = otpService.verify(req.getSession(false), ApiUtil.str(body, "otp"));
        startSession(req, resp, u);
    }

    private static Map<String, Object> otpResponse(RegistrationOtpService.Sent sent) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("otpRequired", true);
        out.put("email", sent.email());
        out.put("expiresInSeconds", sent.expiresInSeconds());
        out.put("resendAfterSeconds", sent.resendAfterSeconds());
        out.put("message", "Mã xác minh đã được gửi tới " + sent.email() + ".");
        return out;
    }

    /**
     * Địa chỉ gốc của giao diện để ghép liên kết trong mail quên mật khẩu. Chỉ nhận frontendBaseUrl / Origin thuộc danh sách được phép
     * ({@link FrontendOrigins}); địa chỉ lạ bị bỏ qua để mail không chứa liên kết sang trang của người khác.
     */
    private String resolveFrontendBase(HttpServletRequest req, JsonNode body) {
        return FrontendOrigins.resolveBase(ApiUtil.str(body, "frontendBaseUrl"), req.getHeader("Origin"));
    }
}

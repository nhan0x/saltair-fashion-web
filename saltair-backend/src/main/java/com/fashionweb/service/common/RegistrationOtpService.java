package com.fashionweb.service.common;

import com.fashionweb.model.common.User;
import jakarta.servlet.http.HttpSession;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * Đăng ký bằng mã OTP 6 số gửi qua email: nhập đúng mã thì tạo tài khoản và đăng nhập luôn, không cần đặt mật khẩu qua link.
 *
 * <p>Thông tin đăng ký chờ xác minh (email, họ tên, mật khẩu đã băm, mã OTP đã băm) nằm trong phiên (HttpSession) của
 * chính trình duyệt đăng ký, KHÔNG ghi database cho tới khi mã đúng. Vì vậy chỉ người có hộp thư mới hoàn tất được.
 * Mã sống {@value #VALID_MINUTES} phút, sai tối đa {@value #MAX_ATTEMPTS} lần, gửi lại cách nhau {@value #RESEND_SECONDS} giây.
 * <p>auth.devCode bật thì mã được ghi vào log Tomcat thay vì gửi mail (xem {@link MailUtil#sendAsync}).
 */
public class RegistrationOtpService {

    public static final int CODE_DIGITS = 6;
    public static final int VALID_MINUTES = 10;
    public static final int MAX_ATTEMPTS = 5;
    public static final int RESEND_SECONDS = 60;

    static final String SESSION_KEY = "saltair.pendingRegistration";

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AuthService authService = new AuthService();

    /** Đăng ký đang chờ nhập mã. Serializable để Tomcat lưu phiên khi khởi động lại không báo lỗi. */
    static final class Pending implements Serializable {
        private static final long serialVersionUID = 1L;
        String email;
        String fullName;
        String phone;
        String passwordHash;
        String codeHash;
        long expiresAt;
        long lastSentAt;
        int attempts;
    }

    /** Kết quả gửi mã: giao diện dùng để hiện email đã gửi tới và đếm ngược nút "Gửi lại mã". */
    public record Sent(String email, int expiresInSeconds, int resendAfterSeconds) {
    }

    /**
     * Bước 1: kiểm tra thông tin đăng ký rồi gửi mã OTP tới email. Lỗi theo ô (email, fullName, phone, password) như
     * {@link AuthService#prepareRegistration}; gửi lại quá nhanh thì ném lỗi field "email".
     */
    public Sent start(HttpSession session, String email, String fullName, String phone, String password) {
        AuthService.RegistrationDraft d = authService.prepareRegistration(email, fullName, phone, password);
        Pending old = (Pending) session.getAttribute(SESSION_KEY);
        long now = System.currentTimeMillis();
        if (old != null && old.email.equals(d.email())) {
            checkCooldown(old, now, "email");
        }
        Pending p = new Pending();
        p.email = d.email();
        p.fullName = d.fullName();
        p.phone = d.phone();
        p.passwordHash = d.passwordHash();
        return issue(session, p, now);
    }

    /** Gửi lại mã mới cho đăng ký đang chờ (mã cũ hết tác dụng, số lần sai được tính lại). */
    public Sent resend(HttpSession session) {
        Pending p = session == null ? null : (Pending) session.getAttribute(SESSION_KEY);
        if (p == null) {
            throw new ValidationException("otp", "Phiên đăng ký đã hết hạn. Vui lòng đăng ký lại.");
        }
        long now = System.currentTimeMillis();
        checkCooldown(p, now, "otp");
        return issue(session, p, now);
    }

    /**
     * Bước 2: kiểm tra mã. Đúng thì tạo tài khoản và trả User (Servlet đăng nhập luôn). Sai thì ném ValidationException
     * field "otp"; sai quá {@value #MAX_ATTEMPTS} lần hoặc hết hạn thì phải đăng ký / gửi lại mã.
     */
    public User verify(HttpSession session, String code) {
        Pending p = session == null ? null : (Pending) session.getAttribute(SESSION_KEY);
        if (p == null) {
            throw new ValidationException("otp", "Phiên đăng ký đã hết hạn. Vui lòng đăng ký lại.");
        }
        String c = TextUtil.trim(code);
        if (!c.matches("\\d{" + CODE_DIGITS + "}")) {
            throw new ValidationException("otp", "Vui lòng nhập mã gồm " + CODE_DIGITS + " chữ số.");
        }
        // Khóa theo lượt đăng ký: nhiều request song song cùng phiên không được đoán quá MAX_ATTEMPTS lần
        // và không tạo tài khoản hai lần
        synchronized (p) {
            if (session.getAttribute(SESSION_KEY) != p) {
                throw new ValidationException("otp", "Phiên đăng ký đã hết hạn. Vui lòng đăng ký lại.");
            }
            if (System.currentTimeMillis() > p.expiresAt) {
                throw new ValidationException("otp", "Mã đã hết hạn. Bấm \"Gửi lại mã\" để nhận mã mới.");
            }
            if (!MessageDigest.isEqual(PasswordResetService.hash(c).getBytes(StandardCharsets.UTF_8),
                    p.codeHash.getBytes(StandardCharsets.UTF_8))) {
                p.attempts++;
                if (p.attempts >= MAX_ATTEMPTS) {
                    session.removeAttribute(SESSION_KEY);
                    throw new ValidationException("otp", "Bạn đã nhập sai quá " + MAX_ATTEMPTS + " lần. Vui lòng đăng ký lại.");
                }
                session.setAttribute(SESSION_KEY, p);
                throw new ValidationException("otp", "Mã không đúng. Bạn còn " + (MAX_ATTEMPTS - p.attempts) + " lần thử.");
            }
            User u = authService.completeRegistration(
                    new AuthService.RegistrationDraft(p.email, p.fullName, p.phone, p.passwordHash));
            session.removeAttribute(SESSION_KEY);
            return u;
        }
    }

    private static void checkCooldown(Pending p, long now, String field) {
        long wait = RESEND_SECONDS - (now - p.lastSentAt) / 1000;
        if (wait > 0) {
            throw new ValidationException(field, "Vui lòng đợi " + wait + " giây rồi bấm gửi lại mã.");
        }
    }

    private Sent issue(HttpSession session, Pending p, long now) {
        String code = String.format("%0" + CODE_DIGITS + "d", RANDOM.nextInt((int) Math.pow(10, CODE_DIGITS)));
        p.codeHash = PasswordResetService.hash(code);
        p.expiresAt = now + VALID_MINUTES * 60_000L;
        p.lastSentAt = now;
        p.attempts = 0;
        session.setAttribute(SESSION_KEY, p);
        MailUtil.sendAsync(p.email, "Mã xác minh Saltair: " + code, buildBody(p.fullName, code));
        return new Sent(p.email, VALID_MINUTES * 60, RESEND_SECONDS);
    }

    /** Nội dung mail văn bản thuần. */
    static String buildBody(String fullName, String code) {
        return "Chào " + fullName + ",\n\n"
                + "Mã xác minh đăng ký tài khoản Saltair của bạn là:\n\n"
                + "    " + code + "\n\n"
                + "Mã có hiệu lực trong " + VALID_MINUTES + " phút. Vui lòng không chia sẻ mã này cho bất kỳ ai.\n"
                + "Nếu không phải bạn đăng ký, hãy bỏ qua mail này: tài khoản sẽ không được tạo.\n";
    }
}

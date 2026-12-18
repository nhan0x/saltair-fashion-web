package com.fashionweb.service.common;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test các nhánh lỗi của đăng ký bằng OTP (không cần database): sai mã, quá số lần, hết hạn, sai định dạng,
 * gửi lại quá nhanh, và nội dung mail. Nhánh nhập đúng mã (ghi database) được kiểm bằng integration test.
 */
class RegistrationOtpServiceTest {

    private final RegistrationOtpService service = new RegistrationOtpService();
    private Map<String, Object> attrs;
    private HttpSession session;

    @BeforeEach
    void setUp() {
        attrs = new HashMap<>();
        session = (HttpSession) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {HttpSession.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getAttribute" -> attrs.get((String) args[0]);
                    case "setAttribute" -> attrs.put((String) args[0], args[1]);
                    case "removeAttribute" -> attrs.remove((String) args[0]);
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private RegistrationOtpService.Pending pending(String code, long expiresInMs, long sentAgoMs) {
        RegistrationOtpService.Pending p = new RegistrationOtpService.Pending();
        p.email = "a@mailforspam.com";
        p.fullName = "A";
        p.passwordHash = "hash";
        p.codeHash = PasswordResetService.hash(code);
        p.expiresAt = System.currentTimeMillis() + expiresInMs;
        p.lastSentAt = System.currentTimeMillis() - sentAgoMs;
        attrs.put(RegistrationOtpService.SESSION_KEY, p);
        return p;
    }

    private String otpError(Runnable r) {
        return assertThrows(ValidationException.class, r::run).getErrors().get("otp");
    }

    @Test
    @DisplayName("Chưa đăng ký mà nhập mã: báo phiên hết hạn")
    void noPendingRegistration() {
        assertTrue(otpError(() -> service.verify(session, "123456")).contains("hết hạn"));
        assertTrue(otpError(() -> service.verify(null, "123456")).contains("hết hạn"));
    }

    @Test
    @DisplayName("Mã không đủ 6 chữ số: bị từ chối và không tính là lần sai")
    void badFormat() {
        RegistrationOtpService.Pending p = pending("123456", 60_000, 0);
        for (String bad : new String[] {"", "abc", "12345", "1234567", "12 456"}) {
            assertTrue(otpError(() -> service.verify(session, bad)).contains("6 chữ số"), bad);
        }
        assertEquals(0, p.attempts);
    }

    @Test
    @DisplayName("Mã sai: báo số lần còn lại, sai đủ 5 lần thì xóa đăng ký chờ")
    void wrongCodeLocksAfterFiveAttempts() {
        RegistrationOtpService.Pending p = pending("123456", 60_000, 0);
        assertTrue(otpError(() -> service.verify(session, "000000")).contains("còn 4 lần"));
        assertEquals(1, p.attempts);
        for (int i = 0; i < 3; i++) {
            otpError(() -> service.verify(session, "000000"));
        }
        assertTrue(otpError(() -> service.verify(session, "000000")).contains("đăng ký lại"));
        assertNull(attrs.get(RegistrationOtpService.SESSION_KEY));
        // Sau khi bị khóa, ngay cả mã đúng cũng không dùng được
        assertTrue(otpError(() -> service.verify(session, "123456")).contains("hết hạn"));
    }

    @Test
    @DisplayName("Mã hết hạn (quá 10 phút): bị từ chối dù đúng")
    void expiredCode() {
        pending("123456", -1_000, 0);
        assertTrue(otpError(() -> service.verify(session, "123456")).contains("hết hạn"));
    }

    @Test
    @DisplayName("Gửi lại mã trong 60 giây bị chặn; không có đăng ký chờ thì không gửi lại được")
    void resendCooldown() {
        assertTrue(otpError(() -> service.resend(session)).contains("hết hạn"));
        pending("123456", 60_000, 5_000);
        String msg = otpError(() -> service.resend(session));
        assertTrue(msg.contains("đợi"), msg);
    }

    @Test
    @DisplayName("Gửi lại sau 60 giây: sinh mã mới, mã cũ mất tác dụng, số lần sai tính lại")
    void resendAfterCooldownIssuesNewCode() {
        RegistrationOtpService.Pending p = pending("123456", 60_000, 61_000);
        p.attempts = 3;
        RegistrationOtpService.Sent sent = service.resend(session);
        assertEquals("a@mailforspam.com", sent.email());
        assertEquals(600, sent.expiresInSeconds());
        assertEquals(0, p.attempts);
        assertNotNull(p.codeHash);
        assertTrue(p.expiresAt > System.currentTimeMillis() + 9 * 60_000L);
    }

    @Test
    @DisplayName("Nội dung mail có mã, thời hạn, lời nhắc không chia sẻ và KHÔNG có link")
    void mailBody() {
        String body = RegistrationOtpService.buildBody("Đỗ Gia Phúc", "042917");
        assertTrue(body.contains("042917"));
        assertTrue(body.contains("10 phút"));
        assertTrue(body.contains("không chia sẻ"));
        assertTrue(body.startsWith("Chào Đỗ Gia Phúc"));
        assertTrue(!body.contains("http"));
    }
}

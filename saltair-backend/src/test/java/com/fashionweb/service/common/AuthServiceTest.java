package com.fashionweb.service.common;

import com.fashionweb.model.common.Role;
import com.fashionweb.model.common.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test chuẩn hóa email và quy tắc mật khẩu mới (không cần database). */
class AuthServiceTest {

    private final AuthService service = new AuthService();

    @Test
    @DisplayName("Email được bỏ khoảng trắng hai đầu và chuyển chữ thường")
    void normalizeEmail() {
        assertEquals("khach@gmail.com", service.normalizeEmail("  Khach@Gmail.COM "));
    }

    @ParameterizedTest(name = "\"{0}\" hợp lệ (không bắt buộc @gmail.com)")
    @ValueSource(strings = {"khach@yahoo.com", "khach@outlook.com", "khach@congty.vn", "khach@fpt.edu.vn", "ten.ho+tag@mail.example.org"})
    @DisplayName("Đăng ký/đăng nhập nhận email của mọi nhà cung cấp, không chỉ Gmail")
    void anyEmailDomainIsAccepted(String email) {
        assertEquals(email.toLowerCase(), service.normalizeEmail(email));
    }

    @Test
    @DisplayName("Email trống báo \"Vui lòng nhập email.\" ở ô email")
    void emptyEmail() {
        ValidationException e = assertThrows(ValidationException.class, () -> service.normalizeEmail("   "));
        assertEquals("Vui lòng nhập email.", e.getErrors().get("email"));
        assertThrows(ValidationException.class, () -> service.normalizeEmail(null));
    }

    @ParameterizedTest(name = "\"{0}\" sai định dạng")
    @ValueSource(strings = {"khach", "khach@gmail", "@gmail.com", "khach@@gmail.com", "kh ach@gmail.com"})
    void invalidEmail(String email) {
        ValidationException e = assertThrows(ValidationException.class, () -> service.normalizeEmail(email));
        assertEquals("Email không đúng định dạng.", e.getErrors().get("email"));
    }

    @Test
    @DisplayName("Email dài quá 150 ký tự bị từ chối (cột users.email là VARCHAR(150))")
    void emailTooLong() {
        String email = "a".repeat(141) + "@gmail.com"; // 151 ký tự
        assertThrows(ValidationException.class, () -> service.normalizeEmail(email));
        assertEquals(150, service.normalizeEmail("a".repeat(140) + "@gmail.com").length());
    }

    // ---------- quy tắc mật khẩu mới: dùng khi đặt mật khẩu từ link và khi đổi mật khẩu ----------

    private static Map<String, String> check(String password, String confirm) {
        Map<String, String> errors = new LinkedHashMap<>();
        AuthService.checkNewPassword(password, confirm, errors);
        return errors;
    }

    @Test
    @DisplayName("Mật khẩu 8 và 64 ký tự (hai biên) là hợp lệ")
    void passwordBoundsAccepted() {
        assertTrue(check("a".repeat(8), "a".repeat(8)).isEmpty());
        assertTrue(check("a".repeat(64), "a".repeat(64)).isEmpty());
    }

    @Test
    @DisplayName("Mật khẩu 7 ký tự hoặc 65 ký tự bị từ chối")
    void passwordOutOfBounds() {
        assertEquals("Mật khẩu tối thiểu 8 ký tự.", check("a".repeat(7), "a".repeat(7)).get("password"));
        assertEquals("Mật khẩu tối đa 64 ký tự.", check("a".repeat(65), "a".repeat(65)).get("password"));
        assertEquals("Mật khẩu tối thiểu 8 ký tự.", check(null, null).get("password"));
    }

    @Test
    @DisplayName("Nhập lại không khớp báo ở ô confirm")
    void confirmMismatch() {
        Map<String, String> errors = check("MatKhau@2026", "MatKhau@2025");
        assertEquals("Mật khẩu nhập lại không khớp.", errors.get("confirm"));
        assertEquals(1, errors.size());
    }

    @Test
    @DisplayName("Kiểm tra phân quyền quản trị (chưa đăng nhập / khách hàng / admin)")
    void checkAdminAccess() {
        assertEquals(AuthService.AdminAccessStatus.UNAUTHENTICATED, service.checkAdminAccess(null));

        User customer = new User();
        customer.setRole(Role.CUSTOMER);
        assertEquals(AuthService.AdminAccessStatus.FORBIDDEN, service.checkAdminAccess(customer));

        User admin = new User();
        admin.setRole(Role.ADMIN);
        assertEquals(AuthService.AdminAccessStatus.ALLOWED, service.checkAdminAccess(admin));
    }
}

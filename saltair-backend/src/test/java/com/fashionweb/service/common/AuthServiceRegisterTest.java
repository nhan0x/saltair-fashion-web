package com.fashionweb.service.common;

import com.fashionweb.model.common.Role;
import com.fashionweb.model.common.User;
import com.fashionweb.service.common.AuthService.RegisterAction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test phần quyết định khi đăng ký (không cần database). Ca quan trọng nhất là hồi quy BUG-S01: đăng ký bằng email của
 * khách vãng lai chỉ được GỬI LINK, không được đặt mật khẩu hay đăng nhập vào tài khoản đó.
 */
class AuthServiceRegisterTest {

    private static User account(Role role) {
        User u = new User();
        u.setEmail("khach@gmail.com");
        u.setRole(role);
        return u;
    }

    @Test
    @DisplayName("Email mới: tạo tài khoản chưa có mật khẩu rồi gửi link")
    void newEmailCreatesAccountAndSendsLink() {
        assertEquals(RegisterAction.CREATE_AND_SEND_LINK, AuthService.decideRegister(null, false));
    }

    @Test
    @DisplayName("BUG-S01: email của khách vãng lai (chưa có mật khẩu) chỉ được gửi link, không chiếm tài khoản")
    void guestAccountOnlyGetsLink() {
        assertEquals(RegisterAction.SEND_LINK, AuthService.decideRegister(account(Role.CUSTOMER), false));
    }

    @Test
    @DisplayName("Email đã có mật khẩu: báo đã có tài khoản")
    void customerWithPasswordIsAlreadyRegistered() {
        assertEquals(RegisterAction.ALREADY_REGISTERED, AuthService.decideRegister(account(Role.CUSTOMER), true));
    }

    @Test
    @DisplayName("Email của Admin: báo đã có tài khoản, kể cả khi chưa có mật khẩu")
    void adminEmailIsAlreadyRegistered() {
        assertEquals(RegisterAction.ALREADY_REGISTERED, AuthService.decideRegister(account(Role.ADMIN), false));
    }

    @Test
    void emailThatTheMailLibraryWouldSplitIsRejected() {
        AuthService auth = new AuthService();
        assertEquals("a.b+c@mail.example.vn", auth.normalizeEmail("  A.B+c@Mail.Example.VN "));
        for (String bad : new String[] {"victim,me@evil.com", "a;b@x.com", "<a@x.com>", "a@x.com,b", "\"a\"@x.com"}) {
            assertThrows(ValidationException.class, () -> auth.normalizeEmail(bad), bad);
        }
    }
}

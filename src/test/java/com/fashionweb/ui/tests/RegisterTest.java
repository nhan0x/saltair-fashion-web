package com.fashionweb.ui.tests;

import com.fashionweb.ui.base.BaseUiTest;
import com.fashionweb.ui.base.UiConfig;
import com.fashionweb.ui.pages.LoginPage;
import com.fashionweb.ui.pages.RegisterPage;
import com.fashionweb.ui.pages.ResetPasswordPage;
import com.fashionweb.ui.support.Mailpit;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/** Đăng ký bằng email mới: nhận link qua mail (Mailpit), tự đặt mật khẩu rồi đăng nhập. */
public class RegisterTest extends BaseUiTest {

    static final String REGISTER_SUBJECT = "Hoàn tất đăng ký";

    private final Mailpit mailpit = new Mailpit(UiConfig.mailpitUrl());

    @BeforeMethod(alwaysRun = true)
    public void guest() {
        startAsGuest();
    }

    @Test(groups = "regression", description = "UI-08: đăng ký email mới, đặt mật khẩu bằng link trong mail rồi đăng nhập được")
    public void registerNewEmailThroughMailLink() {
        String email = "ui.dangky." + System.currentTimeMillis() + "@gmail.com";
        RegisterPage register = new RegisterPage(driver, baseUrl).open();
        assertFalse(register.hasPasswordField(), "Form đăng ký không được có ô mật khẩu");

        register.register("Người Dùng Thử", email);
        assertTrue(register.linkSent(), "Phải báo đã gửi link. Lỗi: " + register.fieldErrors());
        assertFalse(register.isLoggedIn(), "Đăng ký xong chưa được đăng nhập khi chưa đặt mật khẩu");

        String link = mailpit.waitForResetLink(email, REGISTER_SUBJECT, Duration.ofSeconds(20));
        LoginPage login = new ResetPasswordPage(driver, baseUrl).openLink(link).setPassword("MatKhau@2026");
        login.loginAs(email, "MatKhau@2026");
        assertTrue(login.isLoggedIn(), "Đặt mật khẩu xong phải đăng nhập được");
    }

    @DataProvider(name = "invalidRegistrations")
    public Object[][] invalidRegistrations() {
        return new Object[][]{
                {"Nguyễn Văn A", "nguyenvana@yahoo.com", "Gmail"},
                {"Nguyễn Văn A", "khach@saltair.vn", "đã có tài khoản"},
                {"Quản trị", "admin@saltair.vn", "đã có tài khoản"},
        };
    }

    @Test(groups = "regression", dataProvider = "invalidRegistrations",
            description = "UI-09: email không phải Gmail hoặc đã có tài khoản thì bị từ chối, không gửi link")
    public void invalidRegistrationIsRejected(String name, String email, String expectedError) {
        RegisterPage register = new RegisterPage(driver, baseUrl).open().register(name, email);
        assertFalse(register.linkSent(), "Không được gửi link");
        assertTrue(register.fieldErrors().contains(expectedError), "Lỗi hiển thị: " + register.fieldErrors());
    }
}

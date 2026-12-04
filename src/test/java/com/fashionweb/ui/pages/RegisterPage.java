package com.fashionweb.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Trang /register: chỉ nhập họ tên và email, hệ thống gửi link đặt mật khẩu qua mail. */
public class RegisterPage extends BasePage {

    private static final By NAME = By.id("reg-name");
    private static final By EMAIL = By.id("reg-email");
    private static final By SUBMIT = By.cssSelector("form.auth-form button[type=submit]");
    private static final By SENT = By.cssSelector("[data-register-sent]");
    private static final By PASSWORD_FIELDS = By.cssSelector("input[type=password]");

    public RegisterPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public RegisterPage open() {
        driver.get(baseUrl + "/register");
        visible(EMAIL);
        return this;
    }

    public RegisterPage register(String fullName, String email) {
        type(NAME, fullName);
        type(EMAIL, email);
        submitAndWait(driver.findElement(SUBMIT));
        return this;
    }

    /** true khi trang báo đã gửi link đặt mật khẩu. */
    public boolean linkSent() {
        return !driver.findElements(SENT).isEmpty();
    }

    public String sentMessage() {
        return text(driver.findElement(SENT));
    }

    /** Form đăng ký không còn ô mật khẩu (mật khẩu chỉ đặt qua link trong mail). */
    public boolean hasPasswordField() {
        return !driver.findElements(PASSWORD_FIELDS).isEmpty();
    }
}

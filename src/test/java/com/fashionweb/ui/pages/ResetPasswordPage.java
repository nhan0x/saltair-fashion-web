package com.fashionweb.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Trang /reset-password?token=...: mở từ link trong mail để đặt mật khẩu (đăng ký mới hoặc quên mật khẩu). */
public class ResetPasswordPage extends BasePage {

    private static final By PASSWORD = By.id("rp-password");
    private static final By CONFIRM = By.id("rp-confirm");
    private static final By SUBMIT = By.cssSelector("form.auth-form button[type=submit]");

    public ResetPasswordPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    /** Mở link lấy từ mail. */
    public ResetPasswordPage openLink(String link) {
        driver.get(link);
        return this;
    }

    public boolean hasForm() {
        return !driver.findElements(PASSWORD).isEmpty();
    }

    /** Đặt mật khẩu; thành công thì ứng dụng chuyển về /login. */
    public LoginPage setPassword(String password) {
        type(PASSWORD, password);
        type(CONFIRM, password);
        jsClick(driver.findElement(SUBMIT));
        wait.until(ExpectedConditions.urlContains("/login"));
        return new LoginPage(driver, baseUrl);
    }
}

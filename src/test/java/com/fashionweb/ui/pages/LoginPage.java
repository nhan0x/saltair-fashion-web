package com.fashionweb.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Trang /login: khách và Admin dùng chung một form. */
public class LoginPage extends BasePage {

    private static final By EMAIL = By.id("login-email");
    private static final By PASSWORD = By.id("login-password");
    private static final By SUBMIT = By.cssSelector("form.auth-form button[type=submit]");

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public LoginPage open() {
        driver.get(baseUrl + "/login");
        visible(EMAIL);
        return this;
    }

    /** Nhập và gửi form, chờ trang mới tải xong (kể cả khi bị trả lại trang đăng nhập vì sai). */
    public LoginPage loginAs(String email, String password) {
        type(EMAIL, email);
        type(PASSWORD, password);
        submitAndWait(driver.findElement(SUBMIT));
        return this;
    }
}

package com.fashionweb.ui.base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

/**
 * Lớp cha của mọi kịch bản UI: mở Chrome một lần cho mỗi class test và đóng khi class chạy xong.
 * {@code alwaysRun = true} để cấu hình vẫn chạy khi lọc theo groups (-Dgroups=smoke).
 */
public abstract class BaseUiTest {

    protected WebDriver driver;
    protected final String baseUrl = UiConfig.baseUrl();

    @BeforeClass(alwaysRun = true)
    public void openBrowser() {
        driver = DriverManager.start();
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        DriverManager.quit();
    }

    /** Đăng xuất và xóa cookie để ca test bắt đầu với phiên khách mới (giỏ hàng trống). */
    protected void startAsGuest() {
        driver.get(baseUrl + "/logout");
        driver.manage().deleteAllCookies();
    }
}

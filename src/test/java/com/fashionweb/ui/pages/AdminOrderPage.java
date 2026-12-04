package com.fashionweb.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Trang /admin/order?code=...: chi tiết đơn và các nút chuyển trạng thái của Admin. */
public class AdminOrderPage extends BasePage {

    private static final By SHIP = By.xpath("//form[.//input[@name='status' and @value='SHIPPING']]//button[@type='submit']");
    private static final By COMPLETE = By.xpath("//form[.//input[@name='status' and @value='COMPLETED']]//button[@type='submit']");

    public AdminOrderPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public AdminOrderPage open(String orderCode) {
        driver.get(baseUrl + "/admin/order?code=" + orderCode);
        return this;
    }

    /** Đơn đang Chờ xác nhận: có nút "Xác nhận và giao hàng". */
    public boolean canShip() {
        return !driver.findElements(SHIP).isEmpty();
    }

    /** Đơn đang Đang giao: có nút "Đánh dấu hoàn thành". */
    public boolean canComplete() {
        return !driver.findElements(COMPLETE).isEmpty();
    }

    public AdminOrderPage ship() {
        submitAndWait(driver.findElement(SHIP));
        return this;
    }
}

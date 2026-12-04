package com.fashionweb.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/** Trang /orders của khách hàng (cần đăng nhập). */
public class OrdersPage extends BasePage {

    private static final By ORDER_CODES = By.cssSelector(".sh-order__code");

    public OrdersPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    /** Mở /orders. Chưa đăng nhập thì ứng dụng chuyển sang /login. */
    public OrdersPage open() {
        driver.get(baseUrl + "/orders");
        return this;
    }

    public List<String> orderCodes() {
        return driver.findElements(ORDER_CODES).stream().map(BasePage::text).toList();
    }
}

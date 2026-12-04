package com.fashionweb.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Trang /checkout khi CHƯA đăng nhập: nhập email, địa chỉ giao hàng, chọn COD rồi đặt hàng. */
public class CheckoutPage extends BasePage {

    private static final By EMAIL = By.id("f-email");
    private static final By NAME = By.id("f-receiverName");
    private static final By ADDRESS = By.id("f-addressLine");
    private static final By CITY = By.id("f-city");
    private static final By PHONE = By.id("f-receiverPhone");
    private static final By COD = By.cssSelector("input[name=paymentMethod][value=COD]");
    private static final By SUBMIT = By.cssSelector("[data-co-submit]");

    public CheckoutPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public CheckoutPage open() {
        driver.get(baseUrl + "/checkout");
        visible(SUBMIT);
        return this;
    }

    public boolean isGuestForm() {
        return !driver.findElements(EMAIL).isEmpty();
    }

    /** Điền form khách vãng lai, đặt hàng COD và chờ trang "Đặt hàng thành công". */
    public OrderSuccessPage placeGuestCodOrder(String email, String receiverName, String phone) {
        type(EMAIL, email);
        type(NAME, receiverName);
        type(ADDRESS, "12 Nguyễn Huệ");
        type(CITY, "TP. Hồ Chí Minh");
        type(PHONE, phone);
        jsClick(driver.findElement(COD));
        jsClick(driver.findElement(SUBMIT));
        wait.until(ExpectedConditions.urlContains("/order-success"));
        return new OrderSuccessPage(driver, baseUrl);
    }
}

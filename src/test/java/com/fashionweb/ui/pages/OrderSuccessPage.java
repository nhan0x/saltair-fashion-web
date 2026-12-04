package com.fashionweb.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Trang /order-success: hiện mã đơn vừa đặt. */
public class OrderSuccessPage extends BasePage {

    private static final By TITLE = By.id("sh-success-title");
    private static final By CODE = By.cssSelector(".sh-code");
    private static final Pattern ORDER_CODE = Pattern.compile("SA[0-9]{11}");

    public OrderSuccessPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public String title() {
        return text(visible(TITLE));
    }

    /** Mã đơn dạng SAyyyyMMddNNN. */
    public String orderCode() {
        Matcher m = ORDER_CODE.matcher(text(visible(CODE)));
        if (!m.find()) {
            throw new AssertionError("Không đọc được mã đơn trên trang đặt hàng thành công");
        }
        return m.group();
    }
}

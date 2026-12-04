package com.fashionweb.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Trang chi tiết sản phẩm: chọn màu, size rồi thêm vào giỏ. */
public class ProductDetailPage extends BasePage {

    private static final By FORM = By.id("add-form");
    private static final By SIZE_INPUTS = By.cssSelector("#add-form input[name=sizeId]");
    private static final By ADD = By.cssSelector("[data-add-main]");
    private static final By CART_BADGE = By.cssSelector(".header .cart-badge, .cart-badge");

    public ProductDetailPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    ProductDetailPage waitLoaded() {
        visible(FORM);
        return this;
    }

    /** Chọn size đầu tiên còn bấm được (màu mặc định là màu đầu tiên), bấm Thêm vào giỏ và chờ số trên giỏ tăng. */
    public ProductDetailPage addFirstAvailableSizeToCart() {
        int before = cartCount();
        WebElement size = driver.findElements(SIZE_INPUTS).stream()
                .filter(WebElement::isEnabled)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Sản phẩm không còn size nào để chọn"));
        jsClick(size);
        jsClick(driver.findElement(ADD));
        wait.until(d -> cartCount() > before);
        return this;
    }

    /** Số trên biểu tượng giỏ hàng ở header (0 nếu ẩn). */
    public int cartCount() {
        return driver.findElements(CART_BADGE).stream()
                .map(e -> e.getAttribute("textContent").trim())
                .filter(t -> t.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .findFirst().orElse(0);
    }
}

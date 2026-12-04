package com.fashionweb.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Trang /products: danh sách, tìm theo tên, phân trang 12 sản phẩm/trang. */
public class ProductListPage extends BasePage {

    private static final By CARD = By.cssSelector("a.product-card");
    private static final By COUNT = By.cssSelector(".toolbar__count strong");
    private static final By SOLD_OUT = By.cssSelector(".product-card__badge--sold");

    public ProductListPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public ProductListPage open() {
        driver.get(baseUrl + "/products");
        visible(COUNT);
        return this;
    }

    public ProductListPage search(String keyword) {
        driver.get(baseUrl + "/products?q=" + URLEncoder.encode(keyword, StandardCharsets.UTF_8));
        visible(COUNT);
        return this;
    }

    /** Số sản phẩm hiển thị trên trang hiện tại. */
    public int cardCount() {
        return driver.findElements(CARD).size();
    }

    /** Tổng số sản phẩm khớp điều kiện (dòng "N sản phẩm" trên thanh công cụ). */
    public int totalCount() {
        return Integer.parseInt(text(driver.findElement(COUNT)).replaceAll("\\D", ""));
    }

    public List<String> productNames() {
        return driver.findElements(CARD).stream().map(c -> text(c).toLowerCase()).toList();
    }

    /** Mở sản phẩm đầu tiên còn hàng. */
    public ProductDetailPage openFirstInStock() {
        for (WebElement card : driver.findElements(CARD)) {
            if (card.findElements(SOLD_OUT).isEmpty()) {
                driver.get(card.getAttribute("href"));
                return new ProductDetailPage(driver, baseUrl).waitLoaded();
            }
        }
        throw new AssertionError("Không có sản phẩm nào còn hàng trên trang danh sách");
    }
}

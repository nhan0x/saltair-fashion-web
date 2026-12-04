package com.fashionweb.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Phần dùng chung của mọi Page Object: chờ phần tử, nhập liệu, gửi form, đọc thông báo và trạng thái đăng nhập.
 *
 * <p>Đọc chữ bằng textContent thay cho getText(): các khối trên trang có hiệu ứng hiện dần (opacity 0 lúc đầu), lúc đó
 * getText() của Selenium trả về chuỗi rỗng dù chữ đã có trong trang.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final String baseUrl;
    protected final WebDriverWait wait;

    private static final By ALERT = By.cssSelector(".alert span");
    private static final By FIELD_ERROR = By.cssSelector(".field__error, .co-error");

    protected BasePage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        // Trang có thể tải lại giữa chừng (gửi form, redirect): bỏ qua lỗi phần tử cũ và thử lại
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void type(By by, String text) {
        WebElement el = visible(by);
        el.clear();
        el.sendKeys(text);
    }

    /** Bấm bằng JavaScript: dùng cho nút có thể bị thanh header dính hoặc hiệu ứng che lúc cuộn trang. */
    protected void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    /** Bấm nút gửi form rồi chờ trang mới tải xong hẳn (trang cũ bị thay và document.readyState = complete). */
    protected void submitAndWait(WebElement submit) {
        WebElement oldBody = driver.findElement(By.tagName("body"));
        jsClick(submit);
        wait.until(d -> {
            try {
                oldBody.isEnabled();
                return false;
            } catch (StaleElementReferenceException e) {
                return true;
            } catch (WebDriverException e) {
                // Chrome có thể báo "Node ... does not belong to the document" khi trang đang thay: cũng là đã rời trang cũ
                return true;
            }
        });
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    /** Chữ trong phần tử (textContent, gọn khoảng trắng). */
    protected static String text(WebElement el) {
        String t = el.getAttribute("textContent");
        return t == null ? "" : t.replaceAll("\\s+", " ").trim();
    }

    /** true khi thẻ body có data-logged-in="true" (layout.tag đặt theo session). */
    public boolean isLoggedIn() {
        return "true".equals(driver.findElement(By.tagName("body")).getAttribute("data-logged-in"));
    }

    /** Nội dung thông báo (flash) đầu tiên trên trang, hoặc chuỗi rỗng. */
    public String alertText() {
        List<WebElement> alerts = driver.findElements(ALERT);
        return alerts.isEmpty() ? "" : text(alerts.get(0));
    }

    /** Toàn bộ lỗi theo ô đang hiển thị, nối bằng " | ". */
    public String fieldErrors() {
        return String.join(" | ", driver.findElements(FIELD_ERROR).stream().map(BasePage::text).toList());
    }

    public String currentPath() {
        return driver.getCurrentUrl().substring(baseUrl.length());
    }
}

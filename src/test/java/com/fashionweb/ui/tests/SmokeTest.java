package com.fashionweb.ui.tests;

import com.fashionweb.ui.base.BaseUiTest;
import com.fashionweb.ui.pages.ProductListPage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Kiểm tra nhanh trang công khai còn chạy (nhóm smoke: chạy đầu tiên, lỗi ở đây thì không cần chạy tiếp). */
public class SmokeTest extends BaseUiTest {

    @BeforeMethod(alwaysRun = true)
    public void guest() {
        startAsGuest();
    }

    @Test(groups = "smoke", description = "UI-01: trang chủ mở được, đúng tiêu đề Saltair")
    public void homePageLoads() {
        driver.get(baseUrl + "/home");
        assertTrue(driver.getTitle().contains("Saltair"), "Tiêu đề trang: " + driver.getTitle());
    }

    @Test(groups = "smoke", description = "UI-02: danh sách sản phẩm phân trang 12 sản phẩm/trang")
    public void productListIsPaged() {
        ProductListPage list = new ProductListPage(driver, baseUrl).open();
        assertTrue(list.totalCount() > 12, "Dữ liệu mẫu phải có hơn 12 sản phẩm, thực tế " + list.totalCount());
        assertEquals(list.cardCount(), 12, "Trang 1 phải có 12 sản phẩm");
    }

    @Test(groups = "smoke", description = "UI-03: tìm theo tên chỉ trả về sản phẩm có từ khóa")
    public void searchByName() {
        ProductListPage list = new ProductListPage(driver, baseUrl).search("áo thun");
        assertTrue(list.totalCount() > 0, "Tìm \"áo thun\" phải có kết quả");
        for (String name : list.productNames()) {
            assertTrue(name.contains("áo thun"), "Kết quả không chứa từ khóa: " + name);
        }
    }

    @Test(groups = "smoke", description = "UI-04: trang quản trị chặn khách chưa đăng nhập")
    public void adminRequiresLogin() {
        driver.get(baseUrl + "/admin");
        assertTrue(driver.getCurrentUrl().contains("/login"), "Phải chuyển sang /login, thực tế " + driver.getCurrentUrl());
    }
}

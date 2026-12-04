package com.fashionweb.ui.tests;

import com.fashionweb.ui.base.BaseUiTest;
import com.fashionweb.ui.base.UiConfig;
import com.fashionweb.ui.pages.LoginPage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/** Đăng nhập: tài khoản đúng (khách, Admin) và nhiều tài khoản sai chạy lặp bằng DataProvider. */
public class LoginTest extends BaseUiTest {

    private static final String WRONG = "Email hoặc mật khẩu không đúng.";

    @BeforeMethod(alwaysRun = true)
    public void guest() {
        startAsGuest();
    }

    @Test(groups = "smoke", description = "UI-05: khách đăng nhập đúng thì về trang chủ")
    public void customerLogin() {
        LoginPage page = new LoginPage(driver, baseUrl).open().loginAs(UiConfig.customerEmail(), UiConfig.customerPassword());
        assertTrue(page.isLoggedIn(), "Phải ở trạng thái đã đăng nhập");
        assertTrue(page.currentPath().startsWith("/home"), "Khách phải về /home, thực tế " + page.currentPath());
    }

    @Test(groups = "smoke", description = "UI-06: Admin đăng nhập đúng thì vào trang quản trị")
    public void adminLogin() {
        LoginPage page = new LoginPage(driver, baseUrl).open().loginAs(UiConfig.adminEmail(), UiConfig.adminPassword());
        assertTrue(page.currentPath().startsWith("/admin"), "Admin phải vào /admin, thực tế " + page.currentPath());
    }

    @DataProvider(name = "wrongLogins")
    public Object[][] wrongLogins() {
        return new Object[][]{
                {"khach@saltair.vn", "SaiMatKhau1"},
                {"admin@saltair.vn", "admin@123"},          // đúng chữ nhưng sai hoa/thường
                {"chua.co.tai.khoan@gmail.com", "Khach@123"},
                {"  KHACH@SALTAIR.VN ", "Khach@1234"},      // email có khoảng trắng, chữ hoa: vẫn chuẩn hóa, sai mật khẩu
        };
    }

    @Test(groups = "regression", dataProvider = "wrongLogins",
            description = "UI-07: sai email hoặc mật khẩu đều báo cùng một câu, không lộ email nào đã có tài khoản")
    public void wrongLoginShowsSameMessage(String email, String password) {
        LoginPage page = new LoginPage(driver, baseUrl).open().loginAs(email, password);
        assertFalse(page.isLoggedIn(), "Không được đăng nhập");
        assertEquals(page.fieldErrors(), WRONG);
    }
}

package com.fashionweb.ui.tests;

import com.fashionweb.ui.base.BaseUiTest;
import com.fashionweb.ui.base.UiConfig;
import com.fashionweb.ui.pages.AdminOrderPage;
import com.fashionweb.ui.pages.CheckoutPage;
import com.fashionweb.ui.pages.LoginPage;
import com.fashionweb.ui.pages.OrderSuccessPage;
import com.fashionweb.ui.pages.OrdersPage;
import com.fashionweb.ui.pages.ProductListPage;
import com.fashionweb.ui.pages.RegisterPage;
import com.fashionweb.ui.pages.ResetPasswordPage;
import com.fashionweb.ui.support.Mailpit;
import org.testng.annotations.Test;

import java.time.Duration;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Luồng đầy đủ của khách vãng lai và kiểm thử hồi quy BUG-S01.
 *
 * <p>BUG-S01 (mức Cao): trước đây ai biết email của một khách vãng lai chỉ cần đăng ký bằng email đó là đặt được mật khẩu
 * và xem đơn cũ (họ tên, số điện thoại, địa chỉ). Các bước dưới đây chạy nối tiếp (dependsOnMethods):
 * khách đặt hàng → "kẻ gian" đăng ký bằng email đó → không đăng nhập được, không xem được đơn → chủ email mở link
 * trong mail, đặt mật khẩu và thấy đơn của mình → link chỉ dùng một lần → Admin xử lý đơn.
 */
public class GuestOrderSecurityTest extends BaseUiTest {

    private final Mailpit mailpit = new Mailpit(UiConfig.mailpitUrl());
    private final String guestEmail = "ui.khachvanglai." + System.currentTimeMillis() + "@gmail.com";
    private static final String OWNER_PASSWORD = "ChuEmail@2026";

    private String orderCode;
    private String resetLink;

    @Test(groups = "regression", description = "UI-10: khách chưa đăng nhập thêm vào giỏ và đặt hàng COD")
    public void guestPlacesCodOrder() {
        startAsGuest();
        new ProductListPage(driver, baseUrl).open().openFirstInStock().addFirstAvailableSizeToCart();

        CheckoutPage checkout = new CheckoutPage(driver, baseUrl).open();
        assertTrue(checkout.isGuestForm(), "Chưa đăng nhập thì form thanh toán phải hỏi email");
        OrderSuccessPage success = checkout.placeGuestCodOrder(guestEmail, "Khách Vãng Lai", "0912345678");

        assertEquals(success.title(), "Đặt hàng thành công");
        orderCode = success.orderCode();
        assertFalse(success.isLoggedIn(), "Đặt hàng không được tự đăng nhập");
    }

    @Test(groups = "regression", dependsOnMethods = "guestPlacesCodOrder",
            description = "UI-11 (BUG-S01): đăng ký bằng email của khách vãng lai không đăng nhập được, không xem được đơn")
    public void registeringWithGuestEmailDoesNotGrantAccess() {
        startAsGuest();
        RegisterPage register = new RegisterPage(driver, baseUrl).open().register("Kẻ Gian", guestEmail);
        assertTrue(register.linkSent(), "Phải chỉ báo đã gửi link tới email. Lỗi: " + register.fieldErrors());
        assertFalse(register.isLoggedIn(), "BUG-S01: không được đăng nhập vào tài khoản của khách vãng lai");

        new OrdersPage(driver, baseUrl).open();
        assertTrue(driver.getCurrentUrl().contains("/login"), "Chưa đăng nhập thì /orders phải chuyển sang /login");
    }

    @Test(groups = "regression", dependsOnMethods = "registeringWithGuestEmailDoesNotGrantAccess",
            description = "UI-12: chủ email mở link trong mail, đặt mật khẩu và thấy đơn đã đặt")
    public void emailOwnerSetsPasswordAndSeesOrder() {
        resetLink = mailpit.waitForResetLink(guestEmail, RegisterTest.REGISTER_SUBJECT, Duration.ofSeconds(20));
        LoginPage login = new ResetPasswordPage(driver, baseUrl).openLink(resetLink).setPassword(OWNER_PASSWORD);
        login.loginAs(guestEmail, OWNER_PASSWORD);
        assertTrue(login.isLoggedIn(), "Chủ email phải đăng nhập được sau khi đặt mật khẩu");

        OrdersPage orders = new OrdersPage(driver, baseUrl).open();
        assertTrue(orders.orderCodes().contains(orderCode), "Lịch sử đơn phải có " + orderCode + ", thực tế " + orders.orderCodes());
    }

    @Test(groups = "regression", dependsOnMethods = "emailOwnerSetsPasswordAndSeesOrder",
            description = "UI-13: link đặt mật khẩu chỉ dùng được một lần; đăng ký lại báo đã có tài khoản")
    public void linkIsSingleUseAndAccountIsTaken() {
        startAsGuest();
        assertFalse(new ResetPasswordPage(driver, baseUrl).openLink(resetLink).hasForm(), "Link đã dùng không được mở lại form");

        RegisterPage register = new RegisterPage(driver, baseUrl).open().register("Kẻ Gian", guestEmail);
        assertFalse(register.linkSent(), "Email đã có mật khẩu thì không gửi link mới");
        assertTrue(register.fieldErrors().contains("đã có tài khoản"), "Lỗi hiển thị: " + register.fieldErrors());
    }

    @Test(groups = "regression", dependsOnMethods = "guestPlacesCodOrder",
            description = "UI-14: Admin chuyển đơn của khách từ Chờ xác nhận sang Đang giao")
    public void adminShipsGuestOrder() {
        startAsGuest();
        new LoginPage(driver, baseUrl).open().loginAs(UiConfig.adminEmail(), UiConfig.adminPassword());
        AdminOrderPage admin = new AdminOrderPage(driver, baseUrl).open(orderCode);
        assertTrue(admin.canShip(), "Đơn mới phải đang Chờ xác nhận");
        admin.ship();
        assertTrue(admin.canComplete(), "Sau khi giao, đơn phải chuyển sang Đang giao. Thông báo: " + admin.alertText());
    }
}

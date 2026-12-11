package com.fashionweb.api.customer;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.User;
import com.fashionweb.model.customer.Address;
import com.fashionweb.service.common.AuthService;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.service.customer.AccountService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * REST API tài khoản khách hàng (ApiAuthFilter bảo vệ):
 * - GET/PUT  /api/account/profile
 * - POST     /api/account/password
 * - GET/POST/DELETE /api/account/addresses
 * - POST     /api/account/addresses/default
 * - GET/POST/DELETE /api/account/wishlist
 */
@WebServlet("/api/account/*")
public class AccountApiServlet extends HttpServlet {

    private final AccountService accountService = new AccountService();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = ApiUtil.currentUser(req);
        String seg = ApiUtil.pathSegment(req);
        switch (seg) {
            case "profile", "" -> ApiUtil.ok(resp, Map.of("user", accountService.findUser(u.getId())));
            case "addresses" -> ApiUtil.ok(resp, Map.of("addresses", accountService.findAddresses(u.getId())));
            case "wishlist" -> ApiUtil.ok(resp, Map.of("products", accountService.findWishlist(u.getId())));
            default -> ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint không tồn tại.");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = ApiUtil.currentUser(req);
        String seg = ApiUtil.pathSegment(req);
        JsonNode body = ApiUtil.readJson(req);
        try {
            if ("profile".equals(seg)) {
                accountService.updateProfile(u.getId(), ApiUtil.str(body, "fullName"), ApiUtil.str(body, "phone"));
                User refreshed = accountService.findUser(u.getId());
                req.getSession(true).setAttribute(AppConstant.SESSION_USER, refreshed);
                ApiUtil.ok(resp, Map.of("user", refreshed, "message", "Cập nhật hồ sơ thành công."));
                return;
            }
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint không tồn tại.");
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = ApiUtil.currentUser(req);
        String seg = ApiUtil.pathSegment(req);
        JsonNode body = ApiUtil.readJson(req);
        try {
            switch (seg) {
                case "profile" -> {
                    accountService.updateProfile(u.getId(), ApiUtil.str(body, "fullName"), ApiUtil.str(body, "phone"));
                    User refreshed = accountService.findUser(u.getId());
                    req.getSession(true).setAttribute(AppConstant.SESSION_USER, refreshed);
                    ApiUtil.ok(resp, Map.of("user", refreshed, "message", "Cập nhật hồ sơ thành công."));
                }
                case "password" -> {
                    authService.changePassword(
                            u.getId(),
                            ApiUtil.str(body, "currentPassword"),
                            ApiUtil.str(body, "newPassword"),
                            ApiUtil.str(body, "confirmPassword"));
                    ApiUtil.ok(resp, Map.of("success", true, "message", "Đổi mật khẩu thành công."));
                }
                case "addresses" -> {
                    Address a = new Address();
                    a.setId(ApiUtil.intVal(body, "id", 0));
                    a.setUserId(u.getId());
                    a.setReceiverName(TextUtil.trim(ApiUtil.str(body, "receiverName")));
                    a.setPhone(TextUtil.trim(ApiUtil.str(body, "phone")));
                    a.setAddressLine(TextUtil.trim(ApiUtil.str(body, "addressLine")));
                    a.setWard(TextUtil.trim(ApiUtil.str(body, "ward")));
                    a.setDistrict(TextUtil.trim(ApiUtil.str(body, "district")));
                    a.setCity(TextUtil.trim(ApiUtil.str(body, "city")));
                    a.setDefaultAddress(ApiUtil.boolVal(body, "defaultAddress", false));
                    accountService.saveAddress(a);
                    ApiUtil.ok(resp, Map.of("addresses", accountService.findAddresses(u.getId()), "message", "Đã lưu địa chỉ."));
                }
                case "addresses/default" -> {
                    int id = ApiUtil.intVal(body, "id", 0);
                    accountService.setDefaultAddress(u.getId(), id);
                    ApiUtil.ok(resp, Map.of("addresses", accountService.findAddresses(u.getId())));
                }
                case "wishlist" -> {
                    int productId = ApiUtil.intVal(body, "productId", 0);
                    accountService.addWishlist(u.getId(), productId);
                    ApiUtil.ok(resp, Map.of("inWishlist", true, "products", accountService.findWishlist(u.getId())));
                }
                default -> ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint không tồn tại.");
            }
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = ApiUtil.currentUser(req);
        String seg = ApiUtil.pathSegment(req);
        if ("addresses".equals(seg)) {
            int id = ApiUtil.parseInt(req.getParameter("id"), 0);
            accountService.deleteAddress(u.getId(), id);
            ApiUtil.ok(resp, Map.of("addresses", accountService.findAddresses(u.getId())));
            return;
        }
        if ("wishlist".equals(seg)) {
            int productId = ApiUtil.parseInt(req.getParameter("productId"), 0);
            accountService.removeWishlist(u.getId(), productId);
            ApiUtil.ok(resp, Map.of("inWishlist", false, "products", accountService.findWishlist(u.getId())));
            return;
        }
        ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint không tồn tại.");
    }
}

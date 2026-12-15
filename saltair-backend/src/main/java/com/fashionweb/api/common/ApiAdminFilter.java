package com.fashionweb.api.common;

import com.fashionweb.model.common.User;
import com.fashionweb.service.common.AuthService;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Filter bảo vệ tuyệt đối toàn bộ tài nguyên /api/admin/*.
 * Chưa đăng nhập -> 401 (ADMIN_AUTH_REQUIRED); không phải ADMIN -> 403 (ADMIN_FORBIDDEN).
 */
public class ApiAdminFilter implements Filter {

    public static final String CODE_UNAUTHENTICATED = "ADMIN_AUTH_REQUIRED";
    public static final String CODE_FORBIDDEN = "ADMIN_FORBIDDEN";
    public static final String ACCESS_DENIED_PATH = "/admin/access-denied.html";

    private final AuthService authService = new AuthService();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        User u = ApiUtil.currentUser(req);
        AuthService.AdminAccessStatus status = authService.checkAdminAccess(u);

        if (status == AuthService.AdminAccessStatus.UNAUTHENTICATED) {
            resp.setHeader("X-Admin-Auth-Required", "true");
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("error", "Bạn không có quyền truy cập vào trang này.");
            body.put("code", CODE_UNAUTHENTICATED);
            body.put("authenticated", false);
            body.put("authorized", false);
            body.put("redirectTo", ACCESS_DENIED_PATH + "?reason=unauthenticated");
            ApiUtil.writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED, body);
            return;
        }
        if (status == AuthService.AdminAccessStatus.FORBIDDEN) {
            resp.setHeader("X-Admin-Auth-Required", "true");
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("error", "Bạn không có quyền truy cập vào trang này.");
            body.put("code", CODE_FORBIDDEN);
            body.put("authenticated", true);
            body.put("authorized", false);
            body.put("role", u.getRole() != null ? u.getRole().name() : null);
            body.put("redirectTo", ACCESS_DENIED_PATH + "?reason=forbidden");
            ApiUtil.writeJson(resp, HttpServletResponse.SC_FORBIDDEN, body);
            return;
        }
        chain.doFilter(request, response);
    }
}

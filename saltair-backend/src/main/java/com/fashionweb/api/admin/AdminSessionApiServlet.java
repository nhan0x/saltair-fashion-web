package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Endpoint xác thực phiên quản trị (đi qua {@link com.fashionweb.api.common.ApiAdminFilter}).
 * - GET /api/admin/session: chỉ trả 200 khi đã đăng nhập tài khoản ADMIN;
 *   chưa đăng nhập hoặc không phải ADMIN sẽ bị ApiAdminFilter chặn với 401/403.
 */
@WebServlet("/api/admin/session")
public class AdminSessionApiServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = ApiUtil.currentUser(req);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("authenticated", true);
        out.put("authorized", true);
        out.put("user", u);
        ApiUtil.ok(resp, out);
    }
}

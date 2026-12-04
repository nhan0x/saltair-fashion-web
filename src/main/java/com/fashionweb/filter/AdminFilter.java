package com.fashionweb.filter;

import com.fashionweb.constant.Role;
import com.fashionweb.model.User;
import com.fashionweb.util.WebUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Chỉ ADMIN được vào /admin và /admin/*. Khai báo và thứ tự chạy nằm trong web.xml.
 * Chưa đăng nhập: chuyển sang /login?redirect=...; đã đăng nhập nhưng không phải ADMIN: trang 403.
 * /admin/login (đường dẫn cũ, chuyển về /login) được cho qua.
 */
public class AdminFilter implements Filter {

    /** Chặn mọi trang /admin/*: chưa đăng nhập thì sang /login, đăng nhập nhưng không phải ADMIN thì 403. */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.equals("/admin/login") || path.startsWith("/admin/login/")) {
            chain.doFilter(request, response);
            return;
        }
        User u = WebUtil.currentUser(req);
        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect="
                    + URLEncoder.encode(AuthFilter.returnPath(req), StandardCharsets.UTF_8));
            return;
        }
        if (u.getRole() != Role.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }
}

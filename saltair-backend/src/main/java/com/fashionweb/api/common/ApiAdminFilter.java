package com.fashionweb.api.common;

import com.fashionweb.model.common.Role;
import com.fashionweb.model.common.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ApiAdminFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        User u = ApiUtil.currentUser(req);
        if (u == null) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Vui lòng đăng nhập tài khoản quản trị.");
            return;
        }
        if (u.getRole() != Role.ADMIN) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang quản trị.");
            return;
        }
        chain.doFilter(request, response);
    }
}

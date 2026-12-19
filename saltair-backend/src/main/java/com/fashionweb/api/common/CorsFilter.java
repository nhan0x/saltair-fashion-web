package com.fashionweb.api.common;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Cho phép Frontend HTML/CSS/JS độc lập (chạy ở port/domain riêng) gọi REST API kèm Session Cookie.
 * Mặc định cho phép localhost / 127.0.0.1 mọi port; có thể cấu hình thêm qua biến môi trường CORS_ALLOWED_ORIGINS
 * (xem {@link FrontendOrigins}).
 */
public class CorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String origin = req.getHeader("Origin");
        if (origin != null && isAllowed(origin, req.getServerName())) {
            resp.setHeader("Access-Control-Allow-Origin", origin);
            resp.setHeader("Vary", "Origin");
            resp.setHeader("Access-Control-Allow-Credentials", "true");
            resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
            resp.setHeader("Access-Control-Allow-Headers", "Content-Type, X-Requested-With, Accept");
            resp.setHeader("Access-Control-Expose-Headers", "X-Admin-Auth-Required");
            resp.setHeader("Access-Control-Max-Age", "3600");
        }

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }
        chain.doFilter(request, response);
    }

    /**
     * "null" là trang mở trực tiếp từ file, chỉ nhận khi backend chạy trên máy (iframe sandbox của trang lạ cũng gửi
     * "null"); còn lại theo danh sách chung trong {@link FrontendOrigins}.
     */
    private boolean isAllowed(String origin, String serverName) {
        if (origin.equals("null")) {
            return "localhost".equalsIgnoreCase(serverName) || "127.0.0.1".equals(serverName);
        }
        return FrontendOrigins.isAllowedOrigin(origin);
    }
}

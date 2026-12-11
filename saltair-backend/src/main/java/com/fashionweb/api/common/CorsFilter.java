package com.fashionweb.api.common;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Cho phép Frontend HTML/CSS/JS độc lập (chạy ở port/domain riêng) gọi REST API kèm Session Cookie.
 * Mặc định cho phép localhost / 127.0.0.1 mọi port; có thể cấu hình thêm qua biến môi trường CORS_ALLOWED_ORIGINS.
 */
public class CorsFilter implements Filter {

    private static final Set<String> EXTRA_ORIGINS = loadExtraOrigins();

    private static Set<String> loadExtraOrigins() {
        Set<String> set = new HashSet<>();
        String env = System.getenv("CORS_ALLOWED_ORIGINS");
        if (env != null && !env.isBlank()) {
            Arrays.stream(env.split(",")).map(String::trim).filter(s -> !s.isEmpty()).forEach(set::add);
        }
        return set;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String origin = req.getHeader("Origin");
        if (origin != null && isAllowed(origin)) {
            resp.setHeader("Access-Control-Allow-Origin", origin);
            resp.setHeader("Vary", "Origin");
            resp.setHeader("Access-Control-Allow-Credentials", "true");
            resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
            resp.setHeader("Access-Control-Allow-Headers", "Content-Type, X-Requested-With, Accept");
            resp.setHeader("Access-Control-Max-Age", "3600");
        }

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean isAllowed(String origin) {
        if (origin.startsWith("http://localhost:") || origin.equals("http://localhost")
                || origin.startsWith("http://127.0.0.1:") || origin.equals("http://127.0.0.1")
                || origin.startsWith("https://localhost:") || origin.equals("null")) {
            return true;
        }
        return EXTRA_ORIGINS.contains(origin);
    }
}

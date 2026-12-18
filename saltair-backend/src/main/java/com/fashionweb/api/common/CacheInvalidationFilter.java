package com.fashionweb.api.common;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;

/**
 * Xóa {@link PublicCache} sau mọi request ghi dữ liệu (POST/PUT/PATCH/DELETE) vào /api/admin/*, /api/checkout/*,
 * /api/orders/*, /api/reviews/*, để thay đổi của admin và tồn kho sau khi đặt hàng hiện ra ngay thay vì chờ hết TTL.
 */
public class CacheInvalidationFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            chain.doFilter(request, response);
        } finally {
            if (request instanceof HttpServletRequest req) {
                String m = req.getMethod();
                if (!"GET".equals(m) && !"HEAD".equals(m) && !"OPTIONS".equals(m)) {
                    PublicCache.CATALOG.clear();
                }
            }
        }
    }
}

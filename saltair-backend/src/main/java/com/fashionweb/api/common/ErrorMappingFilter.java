package com.fashionweb.api.common;

import com.fashionweb.service.common.ValidationException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Lưới an toàn cho API: lỗi do dữ liệu khách gửi lên mà Servlet chưa tự bắt thì trả JSON 400 kèm thông báo,
 * không để Tomcat trả trang lỗi 500.
 */
public class ErrorMappingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            chain.doFilter(request, response);
        } catch (ValidationException e) {
            ApiUtil.writeValidation((HttpServletResponse) response, e);
        }
    }
}

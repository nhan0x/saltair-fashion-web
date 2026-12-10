package com.fashionweb.controller.customer;

import com.fashionweb.service.customer.BlogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * GET /blog : danh sách bài viết đang hiển thị (is_published = TRUE), mới nhất trước (Guest + Customer).
 * JSP: /WEB-INF/views/shop/blog-list.jsp. Thuộc tính: blogs.
 */
@WebServlet("/blog")
public class BlogServlet extends HttpServlet {

    private final BlogService blogService = new BlogService();

    /** Hiện danh sách bài viết đang đăng. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("blogs", blogService.listPublished());
        req.getRequestDispatcher("/WEB-INF/views/shop/blog-list.jsp").forward(req, resp);
    }
}

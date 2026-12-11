package com.fashionweb.api.customer;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.Blog;
import com.fashionweb.service.customer.BlogService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/blogs/*")
public class BlogApiServlet extends HttpServlet {

    private final BlogService blogService = new BlogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        if (seg.isEmpty()) {
            ApiUtil.ok(resp, Map.of("blogs", blogService.listPublished()));
            return;
        }
        Blog blog = blogService.findPublishedBySlug(seg);
        if (blog == null) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài viết.");
            return;
        }
        ApiUtil.ok(resp, Map.of("blog", blog, "others", blogService.listOthers(blog.getId(), 4)));
    }
}

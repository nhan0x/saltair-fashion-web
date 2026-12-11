package com.fashionweb.service.customer;

import com.fashionweb.model.common.Blog;
import com.fashionweb.service.common.BlogDAO;

import java.util.List;

/**
 * Bài viết blog phía khách hàng (chỉ thấy bài đang hiển thị, is_published = TRUE).
 *
 * <p>Luồng gọi: BlogServlet / BlogDetailServlet / HomeServlet -> BlogService -> BlogDAO -> MySQL.
 */
public class BlogService {

    private final BlogDAO blogDAO = new BlogDAO();

    /**
     * Bài đã xuất bản, mới nhất trước.
     */
    public List<Blog> listPublished() {
        return blogDAO.findPublished(0);
    }

    /**
     * n bài đã xuất bản mới nhất (trang chủ).
     */
    public List<Blog> latestPublished(int n) {
        return blogDAO.findPublished(n);
    }

    /**
     * Bài đã xuất bản theo slug (kèm authorName). null nếu không có hoặc đang ẩn.
     */
    public Blog findPublishedBySlug(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        Blog b = blogDAO.findBySlug(slug.trim());
        return b != null && b.isPublished() ? b : null;
    }

    /**
     * n bài đã xuất bản khác bài excludeId, mới nhất trước (khối gợi ý).
     */
    public List<Blog> listOthers(int excludeId, int n) {
        return blogDAO.findPublishedExcept(excludeId, n);
    }
}

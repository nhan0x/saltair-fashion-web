package com.fashionweb.service.admin;

import com.fashionweb.model.common.Blog;
import com.fashionweb.model.common.Page;
import com.fashionweb.service.common.BlogDAO;
import com.fashionweb.service.common.SlugUtil;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Quản lý bài viết blog phía Admin (tìm kiếm cả bài ẩn, thêm, sửa, đăng/ẩn, xóa).
 *
 * <p>Luồng gọi: AdminBlogServlet / AdminBlogFormServlet -> AdminBlogService -> BlogDAO -> MySQL.
 */
public class AdminBlogService {

    private final BlogDAO blogDAO = new BlogDAO();

    /**
     * Danh sách cho Admin (cả bài đang ẩn), tìm theo tiêu đề, mới nhất trước.
     */
    public Page<Blog> search(String q, int page, int pageSize) {
        return blogDAO.findPage(q, page, pageSize);
    }

    /**
     * Bài theo id (kể cả chưa xuất bản). null nếu không có.
     */
    public Blog findById(int id) {
        return blogDAO.findById(id);
    }

    /**
     * id = 0 thêm, id &gt; 0 sửa (giữ tác giả gốc). Slug để trống thì tự sinh từ tiêu đề (không dấu), phải duy nhất.
     * Tiêu đề 5 đến 200 ký tự, tóm tắt tối đa 500, nội dung tối thiểu 20 ký tự.
     */
    public void save(Blog b) {
        Map<String, String> errors = new LinkedHashMap<>();
        String title = TextUtil.trim(b.getTitle());
        b.setTitle(title);
        if (title.length() < 5 || title.length() > 200) {
            errors.put("title", "Tiêu đề cần từ 5 đến 200 ký tự.");
        }
        String slug = b.getSlug() == null || b.getSlug().isBlank() ? SlugUtil.toSlug(title) : b.getSlug().trim();
        b.setSlug(slug);
        if (!SlugUtil.isValid(slug) || slug.length() > 220) {
            errors.put("slug", "Slug chỉ gồm chữ thường không dấu, số và dấu gạch ngang.");
        } else if (blogDAO.existsSlug(slug, b.getId())) {
            errors.put("slug", "Slug đã được dùng cho bài viết khác.");
        }
        b.setSummary(TextUtil.trimToNull(b.getSummary()));
        if (b.getSummary() != null && b.getSummary().length() > 500) {
            errors.put("summary", "Tóm tắt tối đa 500 ký tự.");
        }
        String content = TextUtil.trim(b.getContent());
        b.setContent(content);
        if (content.length() < 20) {
            errors.put("content", "Nội dung cần ít nhất 20 ký tự.");
        }
        if (b.getId() > 0 && blogDAO.findById(b.getId()) == null) {
            errors.put("title", "Bài viết không tồn tại.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        if (b.getId() == 0) {
            b.setId(blogDAO.insert(b));
        } else {
            blogDAO.update(b);
        }
    }

    /**
     * Đảo trạng thái đăng/ẩn (ẩn bài để sửa mà không phải xóa). Trả trạng thái mới.
     */
    public boolean togglePublish(int id) {
        Blog b = blogDAO.findById(id);
        if (b == null) {
            throw new ValidationException(null, "Bài viết không tồn tại.");
        }
        blogDAO.setPublished(id, !b.isPublished());
        return !b.isPublished();
    }

    /**
     * Xóa bài.
     */
    public void delete(int id) {
        if (blogDAO.findById(id) == null) {
            throw new ValidationException(null, "Bài viết không tồn tại.");
        }
        blogDAO.delete(id);
    }
}

package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Blog;
import com.fashionweb.model.common.User;
import com.fashionweb.service.admin.AdminBlogService;
import com.fashionweb.service.common.ImageUploadUtil;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/admin/blogs/*")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class AdminBlogApiServlet extends HttpServlet {

    private static final String IMAGE_DIR = "assets/images/blogs";
    private final AdminBlogService blogService = new AdminBlogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        if (seg.isEmpty()) {
            String q = TextUtil.trim(req.getParameter("q"));
            int page = Math.max(1, ApiUtil.parseInt(req.getParameter("page"), 1));
            ApiUtil.ok(resp, Map.of("page", blogService.search(q, page, AppConstant.ADMIN_PAGE_SIZE)));
            return;
        }
        int id = ApiUtil.parseInt(seg, 0);
        Blog b = id > 0 ? blogService.findById(id) : null;
        if (b == null) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài viết.");
            return;
        }
        ApiUtil.ok(resp, Map.of("blog", b));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String seg = ApiUtil.pathSegment(req);
        try {
            if (seg.endsWith("/toggle")) {
                int id = ApiUtil.parseInt(seg.replace("/toggle", ""), 0);
                boolean published = blogService.togglePublish(id);
                ApiUtil.ok(resp, Map.of("success", true, "published", published));
                return;
            }
            String stored = null;
            try {
                User admin = ApiUtil.currentUser(req);
                int id = ApiUtil.parseInt(req.getParameter("id"), 0);
                Blog existing = id > 0 ? blogService.findById(id) : null;
                Blog b = new Blog();
                b.setId(id);
                b.setAuthorId(existing != null ? existing.getAuthorId() : admin.getId());
                b.setTitle(TextUtil.trim(req.getParameter("title")));
                b.setSlug(TextUtil.trim(req.getParameter("slug")));
                b.setSummary(TextUtil.trim(req.getParameter("summary")));
                b.setContent(req.getParameter("content"));
                b.setPublished("true".equalsIgnoreCase(req.getParameter("published")) || "1".equals(req.getParameter("published")));
                b.setCoverImage(existing == null ? null : existing.getCoverImage());

                Part imagePart = req.getPart("imageFile");
                if (ImageUploadUtil.hasFile(imagePart)) {
                    stored = ImageUploadUtil.store(getServletContext(), imagePart, "imageFile", IMAGE_DIR, b.getTitle());
                    b.setCoverImage(stored);
                }
                blogService.save(b);
                ApiUtil.ok(resp, Map.of("success", true, "blog", b, "message", "Đã lưu bài viết."));
            } catch (ValidationException e) {
                if (stored != null) ImageUploadUtil.deleteQuietly(getServletContext(), stored);
                throw e;
            }
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = ApiUtil.parseInt(ApiUtil.pathSegment(req), 0);
        try {
            blogService.delete(id);
            ApiUtil.ok(resp, Map.of("success", true));
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }
}

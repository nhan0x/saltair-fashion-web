package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.Category;
import com.fashionweb.service.admin.AdminCategoryService;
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

@WebServlet("/api/admin/categories/*")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class AdminCategoryApiServlet extends HttpServlet {

    private static final String IMAGE_DIR = "assets/images/categories";
    private final AdminCategoryService categoryService = new AdminCategoryService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ApiUtil.ok(resp, Map.of("categories", categoryService.findAll()));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String stored = null;
        try {
            int id = ApiUtil.parseInt(req.getParameter("id"), 0);
            Category existing = id > 0 ? categoryService.findById(id) : null;
            Category c = new Category();
            c.setId(id);
            c.setName(TextUtil.trim(req.getParameter("name")));
            c.setSlug(TextUtil.trim(req.getParameter("slug")));
            c.setImage(existing == null ? null : existing.getImage());

            Part imagePart = req.getPart("imageFile");
            if (ImageUploadUtil.hasFile(imagePart)) {
                stored = ImageUploadUtil.store(getServletContext(), imagePart, "imageFile", IMAGE_DIR, c.getName());
                c.setImage(stored);
            }
            categoryService.save(c);
            ApiUtil.ok(resp, Map.of("success", true, "categories", categoryService.findAll(), "message", "Đã lưu danh mục."));
        } catch (ValidationException e) {
            if (stored != null) ImageUploadUtil.deleteQuietly(getServletContext(), stored);
            ApiUtil.writeValidation(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = ApiUtil.parseInt(ApiUtil.pathSegment(req), 0);
        try {
            categoryService.softDelete(id);
            ApiUtil.ok(resp, Map.of("success", true, "categories", categoryService.findAll(), "message", "Đã xóa danh mục."));
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }
}

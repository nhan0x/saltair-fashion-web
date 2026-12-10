package com.fashionweb.controller.admin;

import com.fashionweb.controller.common.AdminFilter;
import com.fashionweb.controller.common.AppStartupListener;
import com.fashionweb.controller.common.WebUtil;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.model.common.Category;
import com.fashionweb.service.admin.AdminCategoryService;
import com.fashionweb.service.common.ImageUploadUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.util.Map;

/**
 * GET /admin/categories : danh sách danh mục (thêm và sửa bằng hộp thoại ngay trên trang).
 * JSP: /WEB-INF/views/admin/catalog/categories.jsp
 * Thuộc tính: categories (kèm productCount). Khi lưu lỗi: errors, openDialog ("category-dialog").
 * AdminFilter bảo vệ /admin/*.
 * <p>POST (multipart vì có imageFile):
 * <ul>
 *   <li>action=save (id, name, slug, imageFile): id rỗng = thêm, có id = sửa. Slug để trống thì tự sinh từ tên. imageFile JPG/PNG/WebP tối đa 2MB (Cloudinary khi có cloudinary.properties, xem ImageUploadUtil),
 *       không chọn thì giữ ảnh cũ. Ảnh lưu vào assets/images/categories/ của ứng dụng đang chạy.</li>
 *   <li>action=delete: xóa mềm. Danh mục còn sản phẩm đang bán thì bị chặn (xem AdminCategoryService).</li>
 * </ul>
 */
@WebServlet("/admin/categories")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class AdminCategoryServlet extends HttpServlet {

    private static final String IMAGE_DIR = "assets/images/categories";

    private final AdminCategoryService categoryService = new AdminCategoryService();

    /** Hiện bảng danh mục của Admin. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp);
    }

    /** Thêm, sửa hoặc xóa mềm danh mục theo tham số action, rồi redirect (PRG). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action;
        try {
            action = req.getParameter("action");
        } catch (IllegalStateException tooLarge) {
            WebUtil.flash(req, "Ảnh quá lớn, chỉ nhận ảnh tối đa 2MB.", "error");
            redirect(req, resp);
            return;
        }

        if ("save".equals(action)) {
            save(req, resp);
        } else if ("delete".equals(action)) {
            try {
                categoryService.softDelete(WebUtil.parseInt(req.getParameter("id"), 0));
                AppStartupListener.refreshNavCategories(getServletContext());
                WebUtil.flash(req, "Đã chuyển danh mục vào Thùng rác.", "success");
            } catch (ValidationException e) {
                WebUtil.flash(req, e.getMessage(), "error");
            }
            redirect(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    /** Đọc form danh mục (kèm ảnh upload) rồi giao AdminCategoryService kiểm tra và lưu; lỗi thì mở lại hộp thoại. */
    private void save(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Category c = new Category();
        c.setId(WebUtil.parseInt(req.getParameter("id"), 0));
        c.setName(req.getParameter("name"));
        c.setSlug(req.getParameter("slug"));

        Part image = req.getPart("imageFile");
        String stored = null;
        try {
            boolean isNew = c.getId() == 0;
            if (ImageUploadUtil.hasFile(image)) {
                String base = c.getSlug() == null || c.getSlug().isBlank() ? c.getName() : c.getSlug();
                stored = ImageUploadUtil.store(getServletContext(), image, "imageFile", IMAGE_DIR, base);
                c.setImage(stored);
            }
            categoryService.save(c);
            AppStartupListener.refreshNavCategories(getServletContext());
            WebUtil.flash(req, isNew ? "Đã thêm danh mục \"" + c.getName() + "\"." : "Đã lưu danh mục \"" + c.getName() + "\".", "success");
            redirect(req, resp);
        } catch (ValidationException e) {
            ImageUploadUtil.deleteQuietly(getServletContext(), stored);
            showWithErrors(req, resp, e.getErrors());
        }
    }

    /** Đọc danh mục rồi forward sang categories.jsp; dùng chung cho GET và POST có lỗi. */
    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("categories", categoryService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/catalog/categories.jsp").forward(req, resp);
    }

    /** Hiện lại trang và tự mở lại hộp thoại thêm/sửa kèm lỗi theo ô, để Admin không phải nhập lại. */
    private void showWithErrors(HttpServletRequest req, HttpServletResponse resp, Map<String, String> errors)
            throws ServletException, IOException {
        req.setAttribute("errors", errors);
        req.setAttribute("openDialog", "category-dialog");
        show(req, resp);
    }



    /** Về danh sách danh mục sau mỗi thao tác (PRG: F5 không gửi lại form). */
    private static void redirect(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/admin/categories");
    }
}

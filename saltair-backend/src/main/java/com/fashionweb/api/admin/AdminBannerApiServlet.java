package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.Banner;
import com.fashionweb.service.admin.AdminBannerService;
import com.fashionweb.service.common.ImageUploadUtil;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/admin/banners/*")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class AdminBannerApiServlet extends HttpServlet {

    private static final String IMAGE_DIR = "assets/images/banners";
    private final AdminBannerService bannerService = new AdminBannerService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ApiUtil.ok(resp, Map.of("banners", bannerService.findAll()));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String seg = ApiUtil.pathSegment(req);
        try {
            if (seg.endsWith("/toggle")) {
                int id = ApiUtil.parseInt(seg.replace("/toggle", ""), 0);
                JsonNode body = ApiUtil.readJson(req);
                boolean active = ApiUtil.boolVal(body, "active", true);
                bannerService.setActive(id, active);
                ApiUtil.ok(resp, Map.of("success", true, "banners", bannerService.findAll()));
                return;
            }
            String stored = null;
            try {
                int id = ApiUtil.parseInt(req.getParameter("id"), 0);
                Banner existing = id > 0 ? bannerService.findById(id) : null;
                Banner b = new Banner();
                b.setId(id);
                b.setTitle(TextUtil.trim(req.getParameter("title")));
                b.setLinkUrl(TextUtil.trim(req.getParameter("linkUrl")));
                b.setSortOrder(ApiUtil.parseInt(req.getParameter("sortOrder"), 0));
                b.setActive("true".equalsIgnoreCase(req.getParameter("active")) || "1".equals(req.getParameter("active")));
                b.setImage(existing == null ? null : existing.getImage());

                Part imagePart = req.getPart("imageFile");
                if (ImageUploadUtil.hasFile(imagePart)) {
                    stored = ImageUploadUtil.store(getServletContext(), imagePart, "imageFile", IMAGE_DIR, b.getTitle());
                    b.setImage(stored);
                }
                bannerService.save(b);
                ApiUtil.ok(resp, Map.of("success", true, "banners", bannerService.findAll(), "message", "Đã lưu banner."));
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
            bannerService.delete(id);
            ApiUtil.ok(resp, Map.of("success", true, "banners", bannerService.findAll()));
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }
}

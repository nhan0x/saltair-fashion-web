package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Page;
import com.fashionweb.model.common.Product;
import com.fashionweb.model.common.ProductVariant;
import com.fashionweb.service.admin.AdminAttributeService;
import com.fashionweb.service.admin.AdminCategoryService;
import com.fashionweb.service.admin.AdminProductService;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin REST API Sản phẩm & Biến thể:
 * - GET    /api/admin/products?q=&category=&page=
 * - GET    /api/admin/products/meta    (categories, colors, sizes cho form tạo mới)
 * - GET    /api/admin/products/{id}    (chi tiết sản phẩm + stockMap + categories/colors/sizes)
 * - POST   /api/admin/products         (multipart/form-data: id, name, slug, categoryId, price, description, featured, imageFile, variantsJson)
 * - DELETE /api/admin/products/{id}    (xóa mềm vào Thùng rác)
 */
@WebServlet("/api/admin/products/*")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class AdminProductApiServlet extends HttpServlet {

    private static final String IMAGE_DIR = "assets/images/products";

    private final AdminProductService productService = new AdminProductService();
    private final AdminCategoryService categoryService = new AdminCategoryService();
    private final AdminAttributeService attributeService = new AdminAttributeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);

        if ("meta".equals(seg)) {
            Map<String, Object> out = new HashMap<>();
            out.put("categories", categoryService.findAll());
            out.put("colors", attributeService.findColors());
            out.put("sizes", attributeService.findSizes());
            ApiUtil.ok(resp, out);
            return;
        }

        if (seg.isEmpty()) {
            String q = TextUtil.trim(req.getParameter("q"));
            String category = TextUtil.trimToNull(req.getParameter("category"));
            int page = Math.max(1, ApiUtil.parseInt(req.getParameter("page"), 1));
            Page<Product> result = productService.searchForAdmin(q, category, page, AppConstant.ADMIN_PAGE_SIZE);
            Map<String, Object> out = new HashMap<>();
            out.put("page", result);
            out.put("categories", categoryService.findAll());
            ApiUtil.ok(resp, out);
            return;
        }

        int id = ApiUtil.parseInt(seg, 0);
        Product p = id > 0 ? productService.findById(id) : null;
        if (p == null) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy sản phẩm.");
            return;
        }
        Map<String, Integer> stockMap = new HashMap<>();
        if (p.getVariants() != null) {
            for (ProductVariant v : p.getVariants()) {
                stockMap.put(v.getColorId() + "_" + v.getSizeId(), v.getStock());
            }
        }
        Map<String, Object> out = new HashMap<>();
        out.put("product", p);
        out.put("stockMap", stockMap);
        out.put("categories", categoryService.findAll());
        out.put("colors", attributeService.findColors());
        out.put("sizes", attributeService.findSizes());
        ApiUtil.ok(resp, out);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String stored = null;
        try {
            int id = ApiUtil.parseInt(req.getParameter("id"), 0);
            Product existing = id > 0 ? productService.findById(id) : null;

            Product p = new Product();
            p.setId(id);
            p.setName(TextUtil.trim(req.getParameter("name")));
            p.setSlug(TextUtil.trim(req.getParameter("slug")));
            p.setCategoryId(ApiUtil.parseInt(req.getParameter("categoryId"), 0));
            p.setPrice(ApiUtil.parseLongObj(req.getParameter("price")) == null ? 0L : ApiUtil.parseLongObj(req.getParameter("price")));
            p.setDescription(req.getParameter("description"));
            p.setFeatured("true".equalsIgnoreCase(req.getParameter("featured")) || "1".equals(req.getParameter("featured")));
            p.setImage(existing == null ? null : existing.getImage());
            p.setImageThumb(existing == null ? null : existing.getImageThumb());

            Part imagePart = null;
            try {
                imagePart = req.getPart("imageFile");
            } catch (IllegalStateException tooLarge) {
                ApiUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Ảnh quá lớn, tối đa 2MB.");
                return;
            }
            if (ImageUploadUtil.hasFile(imagePart)) {
                stored = ImageUploadUtil.store(getServletContext(), imagePart, "imageFile", IMAGE_DIR, p.getName());
                p.setImage(stored);
                p.setImageThumb(ImageUploadUtil.thumbOf(stored));
            }

            List<ProductVariant> variants = parseVariants(req.getParameter("variantsJson"));
            if (id > 0) {
                productService.update(p, variants);
            } else {
                productService.create(p, variants);
            }
            ApiUtil.ok(resp, Map.of("success", true, "product", p, "message", id > 0 ? "Đã cập nhật sản phẩm." : "Đã thêm sản phẩm mới."));
        } catch (ValidationException e) {
            if (stored != null) ImageUploadUtil.deleteQuietly(getServletContext(), stored);
            ApiUtil.writeValidation(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = ApiUtil.parseInt(ApiUtil.pathSegment(req), 0);
        if (id <= 0) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "ID không hợp lệ.");
            return;
        }
        try {
            productService.softDelete(id);
            ApiUtil.ok(resp, Map.of("success", true, "message", "Đã chuyển sản phẩm vào Thùng rác."));
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    private List<ProductVariant> parseVariants(String variantsJson) throws IOException {
        List<ProductVariant> list = new ArrayList<>();
        if (variantsJson == null || variantsJson.isBlank()) return list;
        JsonNode arr = ApiUtil.JSON.readTree(variantsJson);
        if (arr != null && arr.isArray()) {
            for (JsonNode n : arr) {
                ProductVariant v = new ProductVariant();
                v.setColorId(ApiUtil.intVal(n, "colorId", 0));
                v.setSizeId(ApiUtil.intVal(n, "sizeId", 0));
                v.setStock(ApiUtil.intVal(n, "stock", 0));
                if (v.getColorId() > 0 && v.getSizeId() > 0) {
                    list.add(v);
                }
            }
        }
        return list;
    }
}

package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.service.admin.AdminAttributeService;
import com.fashionweb.service.admin.AdminCategoryService;
import com.fashionweb.service.admin.AdminProductService;
import com.fashionweb.service.common.ValidationException;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/api/admin/trash/*")
public class AdminTrashApiServlet extends HttpServlet {

    private final AdminProductService productService = new AdminProductService();
    private final AdminCategoryService categoryService = new AdminCategoryService();
    private final AdminAttributeService attributeService = new AdminAttributeService();

    private Map<String, Object> allTrash() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("products", productService.findDeleted());
        out.put("categories", categoryService.findDeleted());
        out.put("colors", attributeService.findDeletedColors());
        out.put("sizes", attributeService.findDeletedSizes());
        return out;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ApiUtil.ok(resp, allTrash());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JsonNode body = ApiUtil.readJson(req);
        String type = ApiUtil.str(body, "type");
        int id = ApiUtil.intVal(body, "id", 0);
        try {
            switch (type == null ? "" : type) {
                case "product" -> productService.restore(id);
                case "category" -> categoryService.restore(id);
                case "color" -> attributeService.restoreColor(id);
                case "size" -> attributeService.restoreSize(id);
                default -> {
                    ApiUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Loại dữ liệu khôi phục không hợp lệ.");
                    return;
                }
            }
            Map<String, Object> out = allTrash();
            out.put("message", "Đã khôi phục thành công.");
            ApiUtil.ok(resp, out);
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }
}

package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.Color;
import com.fashionweb.model.common.Size;
import com.fashionweb.service.admin.AdminAttributeService;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/admin/attributes/*")
public class AdminAttributeApiServlet extends HttpServlet {

    private final AdminAttributeService attributeService = new AdminAttributeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ApiUtil.ok(resp, Map.of("colors", attributeService.findColors(), "sizes", attributeService.findSizes()));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        JsonNode body = ApiUtil.readJson(req);
        try {
            if ("colors".equals(seg)) {
                Color c = new Color();
                c.setId(ApiUtil.intVal(body, "id", 0));
                c.setName(TextUtil.trim(ApiUtil.str(body, "name")));
                c.setCode(TextUtil.trim(ApiUtil.str(body, "code")));
                c.setHexCode(TextUtil.trim(ApiUtil.str(body, "hexCode")));
                attributeService.saveColor(c);
                ApiUtil.ok(resp, Map.of("success", true, "colors", attributeService.findColors(), "message", "Đã lưu màu sắc."));
                return;
            }
            if ("sizes".equals(seg)) {
                Size s = new Size();
                s.setId(ApiUtil.intVal(body, "id", 0));
                s.setName(TextUtil.trim(ApiUtil.str(body, "name")));
                s.setSortOrder(ApiUtil.intVal(body, "sortOrder", 0));
                attributeService.saveSize(s);
                ApiUtil.ok(resp, Map.of("success", true, "sizes", attributeService.findSizes(), "message", "Đã lưu kích thước."));
                return;
            }
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint không tồn tại.");
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        String[] parts = seg.split("/");
        if (parts.length < 2) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Đường dẫn không hợp lệ.");
            return;
        }
        int id = ApiUtil.parseInt(parts[1], 0);
        try {
            if ("colors".equals(parts[0])) {
                attributeService.deleteColor(id);
                ApiUtil.ok(resp, Map.of("success", true, "colors", attributeService.findColors()));
                return;
            }
            if ("sizes".equals(parts[0])) {
                attributeService.deleteSize(id);
                ApiUtil.ok(resp, Map.of("success", true, "sizes", attributeService.findSizes()));
                return;
            }
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Loại thuộc tính không hợp lệ.");
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }
}

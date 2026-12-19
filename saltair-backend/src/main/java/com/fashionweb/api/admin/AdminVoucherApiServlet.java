package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.DiscountType;
import com.fashionweb.model.common.Voucher;
import com.fashionweb.service.admin.AdminCategoryService;
import com.fashionweb.service.admin.AdminVoucherService;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.Map;

@WebServlet("/api/admin/vouchers/*")
public class AdminVoucherApiServlet extends HttpServlet {

    private final AdminVoucherService voucherService = new AdminVoucherService();
    private final AdminCategoryService categoryService = new AdminCategoryService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ApiUtil.ok(resp, Map.of("vouchers", voucherService.findAll(), "categories", categoryService.findAll()));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        try {
            if (seg.endsWith("/toggle")) {
                int id = ApiUtil.parseInt(seg.replace("/toggle", ""), 0);
                boolean active = voucherService.toggleActive(id);
                ApiUtil.ok(resp, Map.of("success", true, "active", active, "vouchers", voucherService.findAll()));
                return;
            }
            JsonNode body = ApiUtil.readJson(req);
            Voucher v = new Voucher();
            v.setId(ApiUtil.intVal(body, "id", 0));
            v.setCode(TextUtil.trim(ApiUtil.str(body, "code")));
            v.setDescription(TextUtil.trim(ApiUtil.str(body, "description")));
            String typeStr = ApiUtil.str(body, "discountType");
            v.setDiscountType("PERCENT".equalsIgnoreCase(typeStr) ? DiscountType.PERCENT : DiscountType.AMOUNT);
            v.setDiscountValue(ApiUtil.longVal(body, "discountValue", 0));
            String maxDisc = ApiUtil.str(body, "maxDiscount");
            v.setMaxDiscount(maxDisc == null || maxDisc.isBlank() ? null
                    : required(ApiUtil.parseLongObj(maxDisc), "maxDiscount", "Giảm tối đa phải là số nguyên."));
            v.setMinOrderAmount(ApiUtil.longVal(body, "minOrderAmount", 0));
            String catStr = ApiUtil.str(body, "categoryId");
            v.setCategoryId(catStr == null || catStr.isBlank() ? null
                    : required(ApiUtil.parseIntObj(catStr), "categoryId", "Danh mục không hợp lệ."));
            v.setStartDate(parseSqlDate(ApiUtil.str(body, "startDate")));
            v.setEndDate(endOfDay(parseSqlDate(ApiUtil.str(body, "endDate"))));
            v.setUsageLimit(ApiUtil.intVal(body, "usageLimit", 0));
            v.setPerUserLimit(ApiUtil.intVal(body, "perUserLimit", 1));
            v.setActive(ApiUtil.boolVal(body, "active", true));
            voucherService.save(v);
            ApiUtil.ok(resp, Map.of("success", true, "vouchers", voucherService.findAll(), "message", "Đã lưu mã giảm giá."));
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = ApiUtil.parseInt(ApiUtil.pathSegment(req), 0);
        try {
            voucherService.delete(id);
            ApiUtil.ok(resp, Map.of("success", true, "vouchers", voucherService.findAll()));
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    /** Ô có nhập nhưng không đọc được thành số thì báo lỗi, không coi như để trống. */
    private static <T> T required(T parsed, String field, String message) {
        if (parsed == null) {
            throw new ValidationException(field, message);
        }
        return parsed;
    }

    /** Mã còn dùng được hết ngày kết thúc, không tắt ngay lúc 0 giờ của ngày đó. */
    private static java.util.Date endOfDay(Date day) {
        return day == null ? null : Timestamp.valueOf(day.toLocalDate().atTime(23, 59, 59));
    }

    private Date parseSqlDate(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Date.valueOf(s.trim().substring(0, 10)); } catch (Exception e) { return null; }
    }
}

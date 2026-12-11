package com.fashionweb.api.admin;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.service.admin.AdminProductService;
import com.fashionweb.service.admin.AdminReviewService;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/api/admin/reviews/*")
public class AdminReviewApiServlet extends HttpServlet {

    private final AdminReviewService reviewService = new AdminReviewService();
    private final AdminProductService productService = new AdminProductService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer productId = ApiUtil.parseIntObj(req.getParameter("productId"));
        String status = TextUtil.trimToNull(req.getParameter("status"));
        int page = Math.max(1, ApiUtil.parseInt(req.getParameter("page"), 1));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("page", reviewService.search(productId, status, page, AppConstant.ADMIN_PAGE_SIZE));
        out.put("products", productService.findAllForFilter());
        ApiUtil.ok(resp, out);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);
        try {
            if (seg.endsWith("/toggle")) {
                int id = ApiUtil.parseInt(seg.replace("/toggle", ""), 0);
                boolean hidden = reviewService.toggleHidden(id);
                ApiUtil.ok(resp, Map.of("success", true, "hidden", hidden));
                return;
            }
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint không tồn tại.");
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }
}

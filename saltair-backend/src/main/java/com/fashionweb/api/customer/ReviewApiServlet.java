package com.fashionweb.api.customer;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.model.common.Review;
import com.fashionweb.model.common.User;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.service.customer.ReviewService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/reviews/*")
public class ReviewApiServlet extends HttpServlet {

    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = ApiUtil.currentUser(req);
        JsonNode body = ApiUtil.readJson(req);
        try {
            Review r = new Review();
            r.setUserId(u.getId());
            r.setProductId(ApiUtil.intVal(body, "productId", 0));
            r.setRating(ApiUtil.intVal(body, "rating", 5));
            r.setComment(TextUtil.trim(ApiUtil.str(body, "comment")));
            reviewService.save(r);
            ApiUtil.ok(resp, Map.of(
                    "success", true,
                    "reviews", reviewService.listVisibleByProduct(r.getProductId()),
                    "message", "Đã gửi đánh giá sản phẩm."));
        } catch (ValidationException e) {
            ApiUtil.writeValidation(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = ApiUtil.currentUser(req);
        int productId = ApiUtil.parseInt(req.getParameter("productId"), 0);
        reviewService.delete(u.getId(), productId);
        ApiUtil.ok(resp, Map.of("success", true, "reviews", reviewService.listVisibleByProduct(productId)));
    }
}

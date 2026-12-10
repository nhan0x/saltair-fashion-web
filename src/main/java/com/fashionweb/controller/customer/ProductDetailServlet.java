package com.fashionweb.controller.customer;

import com.fashionweb.controller.common.AuthFilter;
import com.fashionweb.controller.common.WebUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Role;
import com.fashionweb.model.customer.RatingSummary;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.model.common.Product;
import com.fashionweb.model.common.Review;
import com.fashionweb.model.common.User;
import com.fashionweb.service.customer.AccountService;
import com.fashionweb.service.customer.ReviewService;
import com.fashionweb.service.customer.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * GET /product?slug=... : chi tiết sản phẩm (Guest + Customer).
 * <p>
 * JSP: /WEB-INF/views/shop/product-detail.jsp
 * <p>
 * Tham số: slug (bắt buộc). Thiếu hoặc không tìm thấy sản phẩm thì trả 404.
 * <p>
 * Thuộc tính thêm: canReview (khách có đơn Hoàn thành chứa sản phẩm), myReview (đánh giá của chính khách, null nếu chưa có).
 * <p>
 * POST /product (khách đã đăng nhập, AuthFilter không chặn /product nên Servlet tự kiểm tra):
 * <ul>
 *   <li>action=review (productId, slug, rating 1..5, comment 10..1000 ký tự): thêm, hoặc sửa nếu đã đánh giá.
 *       Sai dữ liệu thì hiện lại trang kèm errors; đúng thì flash rồi redirect về /product?slug=...#reviews.</li>
 *   <li>action=deleteReview (productId, slug): xóa đánh giá của chính mình.</li>
 * </ul>
 * Chưa đăng nhập thì chuyển sang /login.
 */
@WebServlet("/product")
public class ProductDetailServlet extends HttpServlet {

    private static final int RELATED_LIMIT = 8;

    private final ProductService productService = new ProductService();
    private final ReviewService reviewService = new ReviewService();
    private final AccountService accountService = new AccountService();

    /** Đọc sản phẩm, đánh giá, quyền đánh giá, sản phẩm liên quan qua Service rồi hiện product-detail.jsp. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String slug = req.getParameter("slug");
        Product product = productService.findBySlug(slug);
        if (product == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Đánh giá: mới nhất trước; thống kê sao do ReviewService tính từ chính danh sách này
        List<Review> reviews = reviewService.listVisibleByProduct(product.getId());
        RatingSummary rating = ReviewService.summarize(reviews);

        // Khung ảnh: tối đa 4 ảnh (2 ảnh sản phẩm, 2 ảnh người mẫu mặc); chưa có ảnh phụ thì chỉ có ảnh chính
        List<String> galleryImages = productService.galleryImages(product);

        // Được đánh giá khi có đơn Hoàn thành chứa sản phẩm; đã đánh giá thì form dùng để sửa
        User user = WebUtil.currentUser(req);
        boolean customer = user != null && user.getRole() == Role.CUSTOMER;
        boolean canReview = customer && reviewService.canReview(user.getId(), product.getId());
        Review myReview = customer ? reviewService.findMine(user.getId(), product.getId()) : null;
        boolean inWishlist = user != null && accountService.isInWishlist(user.getId(), product.getId());

        req.setAttribute("product", product);
        req.setAttribute("galleryImages", galleryImages);
        req.setAttribute("reviews", reviews);
        req.setAttribute("relatedProducts", productService.related(product, RELATED_LIMIT));
        req.setAttribute("canReview", canReview);
        req.setAttribute("myReview", myReview);
        req.setAttribute("inWishlist", inWishlist);
        req.setAttribute("ratingBreakdown", rating.breakdown());
        req.setAttribute("reviewTotal", rating.total());
        req.setAttribute("reviewAvg", rating.average());
        req.setAttribute("shippingFee", AppConstant.SHIPPING_FEE);
        req.getRequestDispatcher("/WEB-INF/views/shop/product-detail.jsp").forward(req, resp);
    }

    /** Khách gửi, sửa hoặc xóa đánh giá của mình; xong thì quay lại khối đánh giá (PRG để F5 không gửi lại). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String slug = req.getParameter("slug");
        String back = req.getContextPath() + "/product?slug=" + URLEncoder.encode(slug == null ? "" : slug, StandardCharsets.UTF_8);
        User user = WebUtil.currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=" + URLEncoder.encode(
                    "/product?slug=" + (slug == null ? "" : slug), StandardCharsets.UTF_8));
            return;
        }
        int productId = WebUtil.parseInt(req.getParameter("productId"), 0);
        String action = req.getParameter("action");
        if ("deleteReview".equals(action)) {
            reviewService.delete(user.getId(), productId);
            WebUtil.flash(req, "Đã xóa đánh giá của bạn.", "success");
            resp.sendRedirect(back + "#reviews");
            return;
        }
        if (!"review".equals(action)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        Review r = new Review();
        r.setUserId(user.getId());
        r.setProductId(productId);
        r.setRating(WebUtil.parseInt(req.getParameter("rating"), 0));
        r.setComment(req.getParameter("comment"));
        try {
            boolean updated = reviewService.save(r);
            WebUtil.flash(req, updated ? "Đã cập nhật đánh giá của bạn." : "Cảm ơn bạn đã đánh giá sản phẩm!", "success");
        } catch (ValidationException e) {
            if (e.getErrors().isEmpty()) {
                WebUtil.flash(req, e.getMessage(), "error");
            } else {
                // Lỗi nhập liệu: hiện lại trang, giữ sao và nhận xét đã nhập (param.rating, param.comment)
                req.setAttribute("errors", e.getErrors());
                doGet(req, resp);
                return;
            }
        }
        resp.sendRedirect(back + "#reviews");
    }
}

package com.fashionweb.api.customer;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.api.common.PublicCache;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Page;
import com.fashionweb.model.common.Product;
import com.fashionweb.model.common.Review;
import com.fashionweb.model.common.User;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.customer.AccountService;
import com.fashionweb.service.customer.AttributeService;
import com.fashionweb.service.customer.CategoryService;
import com.fashionweb.service.customer.ProductService;
import com.fashionweb.service.customer.ReviewService;
import com.fashionweb.service.customer.VoucherService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * - GET /api/products?q=&category=&minPrice=&maxPrice=&color=&size=&sort=&page=&pageSize=
 * - GET /api/products/suggest?q=...
 * - GET /api/products/{slug}
 */
@WebServlet("/api/products/*")
public class ProductApiServlet extends HttpServlet {

    private final ProductService productService = new ProductService();
    private final CategoryService categoryService = new CategoryService();
    private final AttributeService attributeService = new AttributeService();
    private final ReviewService reviewService = new ReviewService();
    private final AccountService accountService = new AccountService();
    private final VoucherService voucherService = new VoucherService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String seg = ApiUtil.pathSegment(req);

        if ("suggest".equals(seg)) {
            String q = TextUtil.trim(req.getParameter("q"));
            ApiUtil.ok(resp, Map.of("suggestions", productService.suggestNames(q, 8)));
            return;
        }

        if (seg.isEmpty()) {
            String q = TextUtil.trimToNull(req.getParameter("q"));
            String category = TextUtil.trimToNull(req.getParameter("category"));
            Long minPrice = ApiUtil.parseLongObj(req.getParameter("minPrice"));
            Long maxPrice = ApiUtil.parseLongObj(req.getParameter("maxPrice"));
            String color = TextUtil.trimToNull(req.getParameter("color"));
            String size = TextUtil.trimToNull(req.getParameter("size"));
            String sort = TextUtil.trimToNull(req.getParameter("sort"));
            int page = Math.max(1, ApiUtil.parseInt(req.getParameter("page"), 1));
            int pageSize = Math.min(60, Math.max(1, ApiUtil.parseInt(req.getParameter("pageSize"), AppConstant.PAGE_SIZE)));

            // Dữ liệu công khai, không phụ thuộc người dùng: cache bộ nhớ 30 giây (khóa = toàn bộ tham số lọc) và
            // cho CDN Netlify cache thêm. Bỏ mô tả dài khỏi từng sản phẩm vì thẻ sản phẩm không dùng tới.
            String cacheKey = "products:" + req.getQueryString();
            Map<String, Object> out = PublicCache.CATALOG.get(cacheKey, () -> {
                Page<Product> result = productService.search(q, category, minPrice, maxPrice, color, size, sort, page, pageSize);
                PublicCache.slim(result.getItems());
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("page", result);
                m.put("categories", categoryService.findAll());
                m.put("colors", attributeService.findColors());
                m.put("sizes", attributeService.findSizes());
                return m;
            });
            ApiUtil.okPublicCached(resp, out, PublicCache.TTL_SECONDS);
            return;
        }

        // Product detail by slug
        Product product = productService.findBySlug(seg);
        if (product == null) {
            ApiUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy sản phẩm.");
            return;
        }

        List<Review> reviews = reviewService.listVisibleByProduct(product.getId());
        User u = ApiUtil.currentUser(req);
        boolean canReview = u != null && reviewService.canReview(u.getId(), product.getId());
        Review myReview = u != null ? reviewService.findMine(u.getId(), product.getId()) : null;
        boolean inWishlist = u != null && accountService.isInWishlist(u.getId(), product.getId());

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("product", product);
        out.put("gallery", productService.galleryImages(product));
        out.put("related", productService.related(product, 5));
        out.put("reviews", reviews);
        out.put("ratingSummary", reviewService.summarize(reviews));
        out.put("canReview", canReview);
        out.put("myReview", myReview);
        out.put("inWishlist", inWishlist);
        out.put("vouchers", voucherService.findActive());
        ApiUtil.ok(resp, out);
    }
}

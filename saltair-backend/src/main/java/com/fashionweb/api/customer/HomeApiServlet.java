package com.fashionweb.api.customer;

import com.fashionweb.api.common.ApiUtil;
import com.fashionweb.api.common.PublicCache;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Product;
import com.fashionweb.service.customer.AttributeService;
import com.fashionweb.service.customer.BannerService;
import com.fashionweb.service.customer.BlogService;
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
 * GET /api/home : toàn bộ dữ liệu động trang chủ từ MySQL (banners, sản phẩm mới/nổi bật/bán chạy, danh mục, voucher, blog, đánh giá).
 */
@WebServlet("/api/home")
public class HomeApiServlet extends HttpServlet {

    private final ProductService productService = new ProductService();
    private final BannerService bannerService = new BannerService();
    private final CategoryService categoryService = new CategoryService();
    private final AttributeService attributeService = new AttributeService();
    private final VoucherService voucherService = new VoucherService();
    private final ReviewService reviewService = new ReviewService();
    private final BlogService blogService = new BlogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Dữ liệu trang chủ giống nhau với mọi khách: cache bộ nhớ 30 giây + cho CDN cache, thay vì chạy ~15 truy vấn mỗi lượt vào.
        Map<String, Object> out = PublicCache.CATALOG.get("home", this::buildHome);
        ApiUtil.okPublicCached(resp, out, PublicCache.TTL_SECONDS);
    }

    private Map<String, Object> buildHome() {
        double[] stats = reviewService.overallStats();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("banners", bannerService.findActive());
        out.put("categories", categoryService.findAll());
        out.put("newProducts", slim(productService.newest(12)));
        out.put("featuredProducts", slim(productService.featured(12)));
        out.put("bestSellers", slim(productService.bestSellers(12)));
        out.put("denimProducts", slim(productService.search(null, "denim", null, null, null, null, "newest", 1, 10).getItems()));
        out.put("winterProducts", slim(productService.search(null, "do-thu-dong", null, null, null, null, "newest", 1, 10).getItems()));
        out.put("colors", attributeService.findColors());
        out.put("sizes", attributeService.findSizes());
        out.put("vouchers", voucherService.findActive());
        out.put("latestReviews", reviewService.latestVisible(6));
        out.put("reviewTotal", (int) stats[0]);
        out.put("reviewAvg", stats[1]);
        out.put("latestBlogs", blogService.latestPublished(4));
        out.put("shippingFee", AppConstant.SHIPPING_FEE);
        return out;
    }

    /** Thẻ sản phẩm trên trang chủ không dùng mô tả dài nên bỏ đi cho nhẹ JSON. */
    private static List<Product> slim(List<Product> products) {
        PublicCache.slim(products);
        return products;
    }
}

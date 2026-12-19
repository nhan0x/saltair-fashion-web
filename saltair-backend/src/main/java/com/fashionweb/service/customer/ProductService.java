package com.fashionweb.service.customer;

import com.fashionweb.model.common.Color;
import com.fashionweb.model.common.Page;
import com.fashionweb.model.common.Product;
import com.fashionweb.model.common.ProductVariant;
import com.fashionweb.model.common.Size;
import com.fashionweb.service.common.DBContext;
import com.fashionweb.service.common.ProductDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Sản phẩm phía khách hàng (tìm kiếm, lọc, chi tiết sản phẩm, gợi ý, bán chạy).
 *
 * <p>Khách chỉ thấy sản phẩm chưa xóa mềm.
 * <p>Luồng gọi: ProductListServlet / ProductDetailServlet / HomeServlet / QuickSearchServlet -> ProductService -> ProductDAO -> MySQL.
 */
public class ProductService {
    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(ProductService.class.getName());


    private final ProductDAO productDAO = new ProductDAO();

    /**
     * Danh sách sản phẩm cho trang /products. Chỉ lấy sản phẩm chưa xóa mềm. sort: newest | price_asc | price_desc | bestseller | rating.
     * Mỗi Product có avgRating, reviewCount, soldCount, stockTotal, colors (view-only).
     */
    public Page<Product> search(String q, String categorySlug, Long minPrice, Long maxPrice, String colorCode, String sizeName, String sort, int page, int pageSize) {
        return productDAO.findPage(q, categorySlug, minPrice, maxPrice, colorCode, sizeName, sort, page, pageSize);
    }

    /**
     * Tối đa {@code limit} tên sản phẩm đang bán có chứa {@code q} (cho khung tìm kiếm nhanh). Dưới 2 ký tự thì trả
     * rỗng, tránh truy vấn LIKE quét cả bảng mỗi lần gõ phím.
     */
    public List<String> suggestNames(String q, int limit) {
        if (q == null || q.trim().length() < 2 || limit <= 0) {
            return List.of();
        }
        return productDAO.suggestNames(q.trim(), limit);
    }

    /**
     * Chi tiết sản phẩm kèm variants, colors, sizes, avgRating, reviewCount. null nếu không có hoặc đã xóa mềm.
     */
    public Product findBySlug(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        Product p = productDAO.findBySlug(slug.trim());
        if (p == null) {
            return null;
        }
        List<ProductVariant> variants = productDAO.findVariants(p.getId());
        Map<Integer, Color> colors = new TreeMap<>();
        Map<Integer, Size> sizes = new LinkedHashMap<>();
        for (ProductVariant v : variants) {
            colors.computeIfAbsent(v.getColorId(), id -> {
                Color c = new Color();
                c.setId(id);
                c.setName(v.getColorName());
                c.setHexCode(v.getColorHex());
                return c;
            });
            sizes.computeIfAbsent(v.getSizeId(), id -> {
                Size s = new Size();
                s.setId(id);
                s.setName(v.getSizeName());
                return s;
            });
        }
        p.setVariants(variants);
        p.setColors(new ArrayList<>(colors.values()));
        p.setSizes(new ArrayList<>(sizes.values()));
        return p;
    }

    /**
     * Ảnh cho khung ảnh trang chi tiết: đọc toàn bộ bộ ảnh nhiều góc chụp từ bảng product_images,
     * nếu sản phẩm chưa có ảnh phụ thì dùng ảnh chính p.getImage().
     */
    public List<String> galleryImages(Product p) {
        List<String> images = new ArrayList<>();
        if (p != null && p.getId() > 0) {
            String sql = "SELECT image_url FROM product_images WHERE product_id = ? ORDER BY sort_order ASC, id ASC";
            try (Connection con = DBContext.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, p.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String u = rs.getString(1);
                        if (u != null && !u.isBlank()) {
                            images.add(u);
                        }
                    }
                }
            } catch (Exception e) {
                // Fallback safely in offline unit tests
                LOG.log(java.util.logging.Level.FINE, "Không đọc được ảnh phụ của sản phẩm: {0}", e.getClass().getSimpleName());
            }
        }
        if (images.isEmpty() && p != null && p.getImage() != null && !p.getImage().isBlank()) {
            images.add(p.getImage());
        }
        return images;
    }

    /**
     * n sản phẩm mới nhất (ORDER BY created_at DESC).
     */
    public List<Product> newest(int n) {
        return productDAO.findTop("newest", n);
    }

    /**
     * n sản phẩm nổi bật (Admin bật "Hiển thị nổi bật"), mới nhất trước.
     */
    public List<Product> featured(int n) {
        return productDAO.findFeatured(n);
    }

    /**
     * n sản phẩm bán chạy nhất: tổng quantity trong order_details của đơn không bị hủy.
     */
    public List<Product> bestSellers(int n) {
        return productDAO.findTop("bestseller", n);
    }

    /**
     * n sản phẩm cùng danh mục (trừ chính nó) cho khối "Có thể bạn cũng thích" ở trang chi tiết.
     */
    public List<Product> related(Product p, int n) {
        return productDAO.findRelated(p.getCategoryId(), p.getId(), n);
    }
}

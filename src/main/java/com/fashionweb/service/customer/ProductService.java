package com.fashionweb.service.customer;

import com.fashionweb.model.common.Color;
import com.fashionweb.model.common.Page;
import com.fashionweb.model.common.Product;
import com.fashionweb.model.common.ProductVariant;
import com.fashionweb.model.common.Size;
import com.fashionweb.service.common.ProductDAO;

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
     * Ảnh cho khung ảnh trang chi tiết. Hiện chỉ có ảnh chính; tách thành hàm để sau này thêm ảnh phụ (người mẫu mặc)
     * thì chỉ sửa ở đây, JSP đã hiện được nhiều ảnh.
     */
    public List<String> galleryImages(Product p) {
        List<String> images = new ArrayList<>();
        if (p.getImage() != null && !p.getImage().isBlank()) {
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

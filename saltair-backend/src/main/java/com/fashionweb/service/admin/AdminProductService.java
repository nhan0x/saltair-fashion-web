package com.fashionweb.service.admin;

import com.fashionweb.model.common.Category;
import com.fashionweb.model.common.Page;
import com.fashionweb.model.common.Product;
import com.fashionweb.model.common.ProductVariant;
import com.fashionweb.service.common.CategoryDAO;
import com.fashionweb.service.common.DBContext;
import com.fashionweb.service.common.ProductDAO;
import com.fashionweb.service.common.SlugUtil;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Quản lý sản phẩm phía Admin (thêm, sửa kèm biến thể trong một transaction, xóa mềm, thùng rác, khôi phục).
 *
 * <p>Luồng gọi: AdminProductServlet / AdminProductFormServlet / AdminTrashServlet -> AdminProductService -> ProductDAO -> MySQL.
 */
public class AdminProductService {

    private static final long MIN_PRICE = 1000;
    private static final long MAX_PRICE = 99_999_999;
    private static final int MAX_STOCK = 99_999;

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final AdminAttributeService attributeService = new AdminAttributeService();

    /**
     * Sản phẩm chưa xóa mềm theo id kèm variants (form sửa của Admin). null nếu không có.
     */
    public Product findById(int id) {
        Product p = productDAO.findById(id);
        if (p != null) {
            p.setVariants(productDAO.findVariants(id));
        }
        return p;
    }

    /**
     * Danh sách cho /admin/products. Tính stockTotal từ product_variants.
     */
    public Page<Product> searchForAdmin(String q, String categorySlug, int page, int pageSize) {
        return productDAO.findPageForAdmin(q, categorySlug, page, pageSize);
    }

    /**
     * Mọi sản phẩm (id, name) cho ô chọn lọc ở /admin/reviews.
     */
    public List<Product> findAllForFilter() {
        return productDAO.findAllNames();
    }

    /**
     * n sản phẩm có tổng tồn kho thấp nhất, để dashboard nhắc Admin nhập thêm hàng.
     */
    public List<Product> lowestStock(int n) {
        return productDAO.findLowestStock(n);
    }

    /**
     * Thêm sản phẩm và các biến thể trong một transaction. Slug để trống thì tự sinh từ tên; slug phải duy nhất.
     */
    public void create(Product p, List<ProductVariant> variants) {
        p.setId(0);
        validate(p, variants);
        save(p, variants);
    }

    /**
     * Sửa sản phẩm và upsert biến thể trong một transaction. Biến thể bị bỏ chọn: xóa nếu chưa nằm trong đơn
     * hay giỏ nào, ngược lại đặt tồn = 0.
     */
    public void update(Product p, List<ProductVariant> variants) {
        if (p.getId() <= 0 || productDAO.findById(p.getId()) == null) {
            throw new ValidationException(null, "Sản phẩm không tồn tại hoặc đã bị xóa.");
        }
        validate(p, variants);
        save(p, variants);
    }

    /**
     * Xóa mềm (is_deleted = TRUE, deleted_at = NOW()): sản phẩm biến mất khỏi cửa hàng nhưng khôi phục được, và đơn cũ
     * giữ nguyên (order_details lưu sẵn tên, giá, ảnh).
     */
    public void softDelete(int id) {
        if (!productDAO.setDeleted(id, true)) {
            throw new ValidationException(null, "Sản phẩm không tồn tại hoặc đã nằm trong Thùng rác.");
        }
    }

    /**
     * Sản phẩm đã xóa mềm (Thùng rác).
     */
    public List<Product> findDeleted() {
        return productDAO.findDeleted();
    }

    /**
     * Khôi phục sản phẩm. Danh mục của nó đang bị xóa mềm thì báo rõ, cần khôi phục danh mục trước.
     */
    public void restore(int id) {
        Boolean categoryDeleted = productDAO.isCategoryDeletedOfDeletedProduct(id);
        if (categoryDeleted == null) {
            throw new ValidationException(null, "Sản phẩm không có trong Thùng rác.");
        }
        if (categoryDeleted) {
            throw new ValidationException(null, "Danh mục của sản phẩm này đang nằm trong Thùng rác. Hãy khôi phục danh mục trước.");
        }
        productDAO.setDeleted(id, false);
    }

    // ----- Hàm phụ -----

    /** Ghi sản phẩm và biến thể trong MỘT transaction, để không bao giờ có sản phẩm mà thiếu biến thể (không mua được). */
    private void save(Product p, List<ProductVariant> variants) {
        // Ghi nhớ id ban đầu: transaction có thể được chạy lại sau deadlock, khi đó sản phẩm mới phải được thêm lại
        int originalId = p.getId();
        DBContext.inTransaction("Lỗi lưu sản phẩm", con -> {
            if (originalId == 0) {
                p.setId(productDAO.insert(con, p));
            } else {
                productDAO.update(con, p);
            }
            productDAO.upsertVariants(con, p.getId(), variants);
            return null;
        });
    }

    /** Kiểm tra dữ liệu form; gom mọi lỗi theo tên trường rồi ném ValidationException. Chuẩn hóa name, slug, description. */
    private void validate(Product p, List<ProductVariant> variants) {
        Map<String, String> errors = new LinkedHashMap<>();
        String name = TextUtil.trim(p.getName());
        p.setName(name);
        if (name.length() < 2 || name.length() > 150) {
            errors.put("name", "Tên sản phẩm cần từ 2 đến 150 ký tự.");
        }
        String slug = p.getSlug() == null || p.getSlug().isBlank() ? SlugUtil.toSlug(name) : p.getSlug().trim();
        p.setSlug(slug);
        if (!SlugUtil.isValid(slug) || slug.length() > 170) {
            errors.put("slug", "Slug chỉ gồm chữ thường không dấu, số và dấu gạch ngang.");
        } else if (productDAO.existsSlug(slug, p.getId())) {
            errors.put("slug", "Slug đã được dùng cho sản phẩm khác (kể cả trong Thùng rác).");
        }
        Category c = p.getCategoryId() > 0 ? categoryDAO.findById(p.getCategoryId()) : null;
        if (c == null || c.isDeleted()) {
            errors.put("categoryId", "Hãy chọn danh mục.");
        }
        if (p.getPrice() < MIN_PRICE || p.getPrice() > MAX_PRICE) {
            errors.put("price", "Giá bán từ 1.000đ đến 99.999.999đ.");
        }
        p.setDescription(TextUtil.trimToNull(p.getDescription()));
        if (p.getDescription() != null && p.getDescription().length() > 2000) {
            errors.put("description", "Mô tả tối đa 2000 ký tự.");
        }
        if (variants == null || variants.isEmpty()) {
            errors.put("colorIds", "Chọn ít nhất một màu.");
        } else {
            Set<Integer> colorIds = new HashSet<>();
            Set<Integer> sizeIds = new HashSet<>();
            attributeService.findColors().forEach(col -> colorIds.add(col.getId()));
            attributeService.findSizes().forEach(sz -> sizeIds.add(sz.getId()));
            Set<String> seen = new HashSet<>();
            for (ProductVariant v : variants) {
                if (!colorIds.contains(v.getColorId()) || !sizeIds.contains(v.getSizeId())) {
                    errors.put("colorIds", "Màu hoặc size không hợp lệ (có thể đã bị xóa).");
                } else if (!seen.add(v.getColorId() + "_" + v.getSizeId())) {
                    errors.put("stock", "Mỗi cặp màu x size chỉ được nhập một lần.");
                } else if (v.getStock() < 0 || v.getStock() > MAX_STOCK) {
                    errors.put("stock", "Tồn kho phải là số nguyên từ 0 đến 99.999.");
                }
            }
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}

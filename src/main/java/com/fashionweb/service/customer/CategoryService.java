package com.fashionweb.service.customer;

import com.fashionweb.model.common.Category;
import com.fashionweb.service.common.CategoryDAO;

import java.util.List;

/**
 * Danh mục sản phẩm phía khách hàng (menu, lọc sản phẩm, tìm kiếm nhanh).
 *
 * <p>Luồng gọi: Servlet (customer) -> CategoryService -> CategoryDAO -> MySQL.
 */
public class CategoryService {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    /**
     * Danh mục chưa xóa mềm kèm productCount, cho menu và trang /products.
     */
    public List<Category> findAll() {
        return categoryDAO.findAll();
    }

    /**
     * Danh mục chưa xóa mềm có tên chứa {@code q}, kèm productCount (cho khung tìm kiếm nhanh).
     */
    public List<Category> searchByName(String q) {
        if (q == null || q.trim().length() < 2) {
            return List.of();
        }
        return categoryDAO.searchByName(q.trim());
    }

    /**
     * Một danh mục chưa xóa mềm theo slug (đường dẫn đẹp /products?category=ao-thun). null nếu không có.
     */
    public Category findBySlug(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        return categoryDAO.findBySlug(slug.trim());
    }
}

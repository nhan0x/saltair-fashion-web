package com.fashionweb.service.customer;

import com.fashionweb.service.common.DBContext;
import com.fashionweb.service.common.DataAccessException;
import com.fashionweb.model.customer.Cart;
import com.fashionweb.model.customer.CartItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn bảng cart_items (đã gộp bảng carts bằng user_id).
 *
 * <p>Chỉ chứa SQL (PreparedStatement) và chuyển ResultSet thành entity. Kết nối lấy từ DBContext.getConnection().
 */
public class CartDAO {

    private static final String SELECT_ITEMS = "SELECT ci.*, p.id AS product_id, p.category_id, p.name AS product_name, "
            + "p.slug AS product_slug, p.image_thumb, p.price, p.is_deleted, v.stock, co.name AS color_name, s.name AS size_name "
            + "FROM cart_items ci JOIN product_variants v ON v.id = ci.variant_id JOIN products p ON p.id = v.product_id "
            + "JOIN colors co ON co.id = v.color_id JOIN sizes s ON s.id = v.size_id ";

    /**
     * SELECT giỏ và các dòng của user (JOIN product_variants, products, colors, sizes).
     */
    public Cart findByUser(int userId) {
        Cart cart = new Cart();
        cart.setUserId(userId);
        List<CartItem> items = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ITEMS + "WHERE ci.user_id = ? ORDER BY ci.id")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc giỏ hàng", e);
        }
        cart.setItems(items);
        return cart;
    }

    /**
     * Thông tin hiển thị của các biến thể (giỏ của khách chưa đăng nhập, lưu trong session).
     * Trả CartItem với id = variantId, quantity = 0; biến thể không còn tồn tại thì không có trong kết quả.
     */
    public List<CartItem> findVariantItems(java.util.Collection<Integer> variantIds) {
        List<CartItem> items = new ArrayList<>();
        if (variantIds.isEmpty()) {
            return items;
        }
        String marks = String.join(",", java.util.Collections.nCopies(variantIds.size(), "?"));
        String sql = "SELECT v.id, 0 AS user_id, v.id AS variant_id, 0 AS quantity, p.id AS product_id, p.category_id, "
                + "p.name AS product_name, p.slug AS product_slug, p.image_thumb, p.price, p.is_deleted, v.stock, "
                + "co.name AS color_name, s.name AS size_name "
                + "FROM product_variants v JOIN products p ON p.id = v.product_id "
                + "JOIN colors co ON co.id = v.color_id JOIN sizes s ON s.id = v.size_id WHERE v.id IN (" + marks + ")";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            for (Integer id : variantIds) {
                ps.setInt(i++, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc giỏ hàng", e);
        }
        return items;
    }

    /**
     * INSERT ... ON DUPLICATE KEY UPDATE: giỏ đã có dòng (user_id, variant_id) thì cộng thêm số lượng.
     */
    public void upsertItem(int userId, int variantId, int quantity) {
        String sql = "INSERT INTO cart_items (user_id, variant_id, quantity) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE quantity = quantity + ?";
        update(sql, "Lỗi thêm sản phẩm vào giỏ", userId, variantId, quantity, quantity);
    }

    /**
     * UPDATE.
     */
    public void setQuantity(int itemId, int quantity) {
        update("UPDATE cart_items SET quantity = ? WHERE id = ?", "Lỗi đổi số lượng trong giỏ", quantity, itemId);
    }

    /**
     * DELETE.
     */
    public void deleteItem(int itemId) {
        update("DELETE FROM cart_items WHERE id = ?", "Lỗi xóa dòng trong giỏ", itemId);
    }


    /**
     * Khóa các dòng giỏ của user đến hết transaction và trả số dòng. Dùng khi đặt hàng để hai yêu cầu cùng lúc phải xếp hàng.
     */
    public int lockItemsOfUser(Connection con, int userId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT id FROM cart_items WHERE user_id = ? FOR UPDATE")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                int n = 0;
                while (rs.next()) {
                    n++;
                }
                return n;
            }
        }
    }

    /**
     * Xóa toàn bộ dòng trong giỏ của user, chạy trong transaction đặt hàng.
     */
    public void deleteAllItemsOfUser(Connection con, int userId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM cart_items WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    /**
     * Một dòng trong giỏ của user (kèm tồn kho hiện tại). null nếu dòng không thuộc giỏ của user.
     */
    public CartItem findItemOfUser(int itemId, int userId) {
        String sql = SELECT_ITEMS + "WHERE ci.id = ? AND ci.user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapItem(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc dòng trong giỏ", e);
        }
    }

    /**
     * Số lượng biến thể này đang có trong giỏ của user (0 nếu chưa có).
     */
    public int quantityInCart(int userId, int variantId) {
        String sql = "SELECT quantity FROM cart_items WHERE user_id = ? AND variant_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, variantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc số lượng trong giỏ", e);
        }
    }

    /**
     * Tồn kho của biến thể đang bán. null nếu biến thể không có hoặc sản phẩm đã xóa mềm.
     */
    public Integer findSellableStock(int variantId) {
        String sql = "SELECT v.stock FROM product_variants v JOIN products p ON p.id = v.product_id "
                + "WHERE v.id = ? AND p.is_deleted = FALSE";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, variantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc tồn kho", e);
        }
    }

    /**
     * Số dòng trong giỏ của user (0 nếu chưa có).
     */
    public int countItems(int userId) {
        String sql = "SELECT COUNT(*) FROM cart_items WHERE user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đếm giỏ hàng", e);
        }
    }

    /** Chạy câu INSERT/UPDATE/DELETE trên cart_items; gom try-with-resources và bọc lỗi. */
    private void update(String sql, String error, int... params) {
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setInt(i + 1, params[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(error, e);
        }
    }

    /** Chuyển một dòng (cart_items JOIN biến thể, sản phẩm, màu, size) thành CartItem đủ thông tin hiển thị. */
    private CartItem mapItem(ResultSet rs) throws SQLException {
        CartItem it = new CartItem();
        it.setId(rs.getInt("id"));
        it.setUserId(rs.getInt("user_id"));
        it.setVariantId(rs.getInt("variant_id"));
        it.setQuantity(rs.getInt("quantity"));
        it.setProductId(rs.getInt("product_id"));
        it.setCategoryId(rs.getInt("category_id"));
        it.setProductName(rs.getString("product_name"));
        it.setProductSlug(rs.getString("product_slug"));
        it.setImage(rs.getString("image_thumb"));
        it.setColorName(rs.getString("color_name"));
        it.setSizeName(rs.getString("size_name"));
        it.setUnitPrice(rs.getLong("price"));
        it.setLineTotal(it.getUnitPrice() * it.getQuantity());
        // Sản phẩm đã ngừng bán (xóa mềm) coi như hết hàng
        it.setStock(rs.getBoolean("is_deleted") ? 0 : rs.getInt("stock"));
        return it;
    }
}

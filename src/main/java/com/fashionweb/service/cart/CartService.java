package com.fashionweb.service.cart;

import com.fashionweb.dao.cart.CartDAO;
import com.fashionweb.exception.ValidationException;
import com.fashionweb.model.Cart;
import com.fashionweb.model.CartItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Giỏ hàng. Có hai loại giỏ dùng chung một bộ quy tắc (số lượng mỗi lần thêm, không vượt tồn kho):
 * <ul>
 *   <li>khách đã đăng nhập: giỏ lưu trong bảng cart_items, giữ lại giữa các lần đăng nhập;</li>
 *   <li>khách chưa đăng nhập: giỏ là Map variantId -&gt; số lượng trong session, gộp vào giỏ DB khi đăng nhập.</li>
 * </ul>
 * <p>Luồng gọi: Servlet -&gt; Service -&gt; DAO -&gt; PostgreSQL.
 */
public class CartService {

    /** Số lượng tối đa của một dòng mỗi lần thêm (khớp ô số lượng ở trang sản phẩm). */
    public static final int MAX_ADD = 10;

    private final CartDAO cartDAO = new CartDAO();

    /** Giỏ trong DB kèm tổng tiền, để trang giỏ, trang thanh toán và đặt hàng dùng chung một cách tính. */
    public Cart getCart(int userId) {
        Cart cart = cartDAO.findByUser(userId);
        return summarize(cart, cart.getItems() == null ? new ArrayList<>() : cart.getItems());
    }

    /**
     * Giỏ trong session dựng thành Cart cùng dạng với getCart (mỗi dòng có id = variantId), để JSP và đặt hàng không phải
     * phân biệt khách đã hay chưa đăng nhập. Biến thể không còn bán được bị gỡ khỏi lines.
     */
    public Cart getGuestCart(Map<Integer, Integer> lines) {
        Map<Integer, CartItem> found = new HashMap<>();
        for (CartItem it : cartDAO.findVariantItems(lines.keySet())) {
            found.put(it.getVariantId(), it);
        }
        lines.keySet().retainAll(found.keySet());
        List<CartItem> items = new ArrayList<>();
        for (Map.Entry<Integer, Integer> line : lines.entrySet()) {
            CartItem it = found.get(line.getKey());
            it.setQuantity(line.getValue());
            it.setLineTotal(it.getUnitPrice() * it.getQuantity());
            items.add(it);
        }
        return summarize(new Cart(), items);
    }

    /** Như addItem nhưng cho giỏ trong session. */
    public void addGuestItem(Map<Integer, Integer> lines, int variantId, int quantity) {
        int inCart = lines.getOrDefault(variantId, 0);
        checkAdd(variantId, quantity, inCart);
        lines.put(variantId, inCart + quantity);
    }

    /** Như updateQuantity nhưng cho giỏ trong session (itemId chính là variantId). */
    public void updateGuestQuantity(Map<Integer, Integer> lines, int variantId, int quantity) {
        if (!lines.containsKey(variantId)) {
            throw new ValidationException(null, "Sản phẩm không còn trong giỏ hàng.");
        }
        if (quantity <= 0) {
            lines.remove(variantId);
            return;
        }
        List<CartItem> found = cartDAO.findVariantItems(List.of(variantId));
        if (found.isEmpty()) {
            lines.remove(variantId);
            throw new ValidationException(null, "Sản phẩm không còn trong giỏ hàng.");
        }
        checkStock(found.get(0), quantity);
        lines.put(variantId, quantity);
    }

    /**
     * Gộp giỏ trong session vào giỏ DB lúc khách đăng nhập, để món đã chọn trước khi đăng nhập không bị mất. Cộng dồn
     * nhưng không vượt tồn kho; món đã ngừng bán thì bỏ qua. Xong thì làm rỗng lines.
     */
    public void mergeGuestCart(int userId, Map<Integer, Integer> lines) {
        if (lines == null || lines.isEmpty()) {
            return;
        }
        for (Map.Entry<Integer, Integer> line : lines.entrySet()) {
            Integer stock = cartDAO.findSellableStock(line.getKey());
            if (stock == null) {
                continue;
            }
            int add = Math.min(line.getValue(), stock - cartDAO.quantityInCart(userId, line.getKey()));
            if (add > 0) {
                cartDAO.upsertItem(userId, line.getKey(), add);
            }
        }
        lines.clear();
    }

    /** Thêm hoặc cộng dồn số lượng vào giỏ DB, không vượt tồn kho. Sai thì ném ValidationException kèm thông báo. */
    public void addItem(int userId, int variantId, int quantity) {
        checkAdd(variantId, quantity, cartDAO.quantityInCart(userId, variantId));
        cartDAO.upsertItem(userId, variantId, quantity);
    }

    /** Đổi số lượng một dòng trong giỏ của chính user (chặn sửa giỏ người khác), không vượt tồn kho. quantity &lt;= 0 thì xóa dòng. */
    public void updateQuantity(int userId, int itemId, int quantity) {
        CartItem item = cartDAO.findItemOfUser(itemId, userId);
        if (item == null) {
            throw new ValidationException(null, "Sản phẩm không còn trong giỏ hàng.");
        }
        if (quantity <= 0) {
            cartDAO.deleteItem(itemId);
            return;
        }
        checkStock(item, quantity);
        cartDAO.setQuantity(itemId, quantity);
    }

    /** Xóa dòng khỏi giỏ; chỉ xóa khi dòng thuộc giỏ của user, nên gửi itemId của người khác cũng không có tác dụng. */
    public void removeItem(int userId, int itemId) {
        if (cartDAO.findItemOfUser(itemId, userId) != null) {
            cartDAO.deleteItem(itemId);
        }
    }

    /** Số dòng trong giỏ, lưu vào session để header hiện số trên icon giỏ mà không phải truy vấn mỗi trang. */
    public int countItems(int userId) {
        return cartDAO.countItems(userId);
    }

    // ----- Hàm phụ -----

    /** Gắn danh sách dòng, tổng tiền hàng và số dòng vào giỏ: dùng chung cho giỏ DB và giỏ session. */
    private static Cart summarize(Cart cart, List<CartItem> items) {
        long subtotal = 0;
        for (CartItem it : items) {
            subtotal += it.getLineTotal();
        }
        cart.setItems(items);
        cart.setSubtotal(subtotal);
        cart.setItemCount(items.size());
        return cart;
    }

    /** Quy tắc khi thêm vào giỏ (dùng chung cho hai loại giỏ): 1 đến MAX_ADD mỗi lần, biến thể còn bán, không vượt tồn kho. */
    private void checkAdd(int variantId, int quantity, int inCart) {
        if (quantity < 1 || quantity > MAX_ADD) {
            throw new ValidationException(null, "Số lượng mỗi lần thêm từ 1 đến " + MAX_ADD + ".");
        }
        Integer stock = cartDAO.findSellableStock(variantId);
        if (stock == null) {
            throw new ValidationException(null, "Sản phẩm không tồn tại hoặc đã ngừng bán. Vui lòng chọn lại màu và size.");
        }
        if (inCart + quantity > stock) {
            String msg = stock == 0 ? "Phân loại này đã hết hàng."
                    : "Chỉ còn " + stock + " sản phẩm trong kho" + (inCart > 0 ? " (giỏ của bạn đã có " + inCart + ")" : "") + ".";
            throw new ValidationException(null, msg);
        }
    }

    /** Quy tắc khi sửa số lượng (dùng chung cho hai loại giỏ): không vượt tồn kho hiện tại của biến thể. */
    private static void checkStock(CartItem item, int quantity) {
        if (quantity > item.getStock()) {
            throw new ValidationException(null, "\"" + item.getProductName() + "\" chỉ còn " + item.getStock() + " sản phẩm trong kho.");
        }
    }
}

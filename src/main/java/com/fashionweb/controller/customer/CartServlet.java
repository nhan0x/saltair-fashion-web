package com.fashionweb.controller.customer;

import com.fashionweb.controller.common.WebUtil;
import com.fashionweb.model.common.AppConstant;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.model.common.User;
import com.fashionweb.service.customer.CartService;
import com.fashionweb.service.customer.ProductService;
import com.fashionweb.service.common.TextUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URI;

/**
 * GET /cart : giỏ hàng. Khách đã đăng nhập dùng giỏ trong DB; khách chưa đăng nhập dùng giỏ trong session
 * (WebUtil.guestCart, itemId chính là variantId), đăng nhập thì được gộp vào giỏ trong DB.
 * JSP: /WEB-INF/views/cart/cart.jsp. Thuộc tính: cart (Cart), shippingFee (long), suggestions (List&lt;Product&gt;).
 * <p>POST action=note (note): lưu ghi chú đơn hàng vào session (AppConstant.SESSION_CART_NOTE), trang thanh toán điền sẵn.
 * <p>POST (PRG, cập nhật session cartCount sau mỗi thay đổi):
 * <ul>
 *   <li>action=add (variantId, quantity): thêm vào giỏ rồi chuyển sang trang giỏ hàng; lỗi (chưa chọn size...) thì quay lại
 *       trang sản phẩm (Referer) kèm thông báo.</li>
 *   <li>action=update (itemId, quantity): đổi số lượng, không vượt tồn kho; 0 thì xóa dòng.</li>
 *   <li>action=remove (itemId): xóa dòng.</li>
 * </ul>
 */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private static final int SUGGESTION_COUNT = 4;

    private final CartService cartService = new CartService();
    private final ProductService productService = new ProductService();

    /** Hiện giỏ hàng (giỏ DB hoặc giỏ session) và cập nhật số trên icon giỏ. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = WebUtil.currentUser(req);
        var cart = user != null ? cartService.getCart(user.getId()) : cartService.getGuestCart(WebUtil.guestCart(req));
        req.getSession().setAttribute(AppConstant.SESSION_CART_COUNT, cart.getItemCount());
        req.setAttribute("cart", cart);
        req.setAttribute("shippingFee", AppConstant.SHIPPING_FEE);
        req.setAttribute("suggestions", productService.bestSellers(SUGGESTION_COUNT));
        req.getRequestDispatcher("/WEB-INF/views/cart/cart.jsp").forward(req, resp);
    }

    /** Thêm, sửa số lượng, xóa dòng hoặc lưu ghi chú giỏ; xong thì redirect (PRG) kèm thông báo. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User user = WebUtil.currentUser(req);
        String action = req.getParameter("action");
        String back = "/cart";
        String message = null;
        boolean ok = true;
        try {
            switch (action == null ? "" : action) {
                case "add" -> {
                    back = refererPath(req);
                    int variantId = WebUtil.parseInt(req.getParameter("variantId"), 0);
                    if (variantId <= 0) {
                        throw new ValidationException(null, "Vui lòng chọn màu và size.");
                    }
                    int quantity = WebUtil.parseInt(req.getParameter("quantity"), 1);
                    if (user != null) {
                        cartService.addItem(user.getId(), variantId, quantity);
                    } else {
                        cartService.addGuestItem(WebUtil.guestCart(req), variantId, quantity);
                    }
                    message = "Đã thêm vào giỏ hàng.";
                    back = "/cart";
                }
                case "update" -> {
                    int itemId = WebUtil.parseInt(req.getParameter("itemId"), 0);
                    int quantity = WebUtil.parseInt(req.getParameter("quantity"), 1);
                    if (user != null) {
                        cartService.updateQuantity(user.getId(), itemId, quantity);
                    } else {
                        cartService.updateGuestQuantity(WebUtil.guestCart(req), itemId, quantity);
                    }
                }
                case "remove" -> {
                    int itemId = WebUtil.parseInt(req.getParameter("itemId"), 0);
                    if (user != null) {
                        cartService.removeItem(user.getId(), itemId);
                    } else {
                        WebUtil.guestCart(req).remove(itemId);
                    }
                    message = "Đã xóa sản phẩm khỏi giỏ hàng.";
                }
                case "note" -> {
                    String note = TextUtil.trim(req.getParameter("note"));
                    session.setAttribute(AppConstant.SESSION_CART_NOTE, note.length() > 500 ? note.substring(0, 500) : note);
                    message = "Đã lưu ghi chú.";
                }
                default -> {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }
            }
        } catch (ValidationException e) {
            ok = false;
            message = e.getMessage();
        }
        int count = user != null ? cartService.countItems(user.getId()) : WebUtil.guestCart(req).size();
        session.setAttribute(AppConstant.SESSION_CART_COUNT, count);
        if (message != null) {
            WebUtil.flash(req, message, ok ? "success" : "error");
        }
        resp.sendRedirect(req.getContextPath() + back);
    }

    /** Trang trước đó trong cùng ứng dụng (không kèm context path), mặc định /cart. */
    private static String refererPath(HttpServletRequest req) {
        String referer = req.getHeader("Referer");
        String ctx = req.getContextPath();
        if (referer != null) {
            try {
                URI uri = URI.create(referer);
                if ((uri.getHost() == null || uri.getHost().equalsIgnoreCase(req.getServerName()))
                        && uri.getRawPath() != null && uri.getRawPath().startsWith(ctx + "/")) {
                    String path = uri.getRawPath().substring(ctx.length());
                    return uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery();
                }
            } catch (IllegalArgumentException ignored) {
                // Referer không hợp lệ
            }
        }
        return "/cart";
    }

}

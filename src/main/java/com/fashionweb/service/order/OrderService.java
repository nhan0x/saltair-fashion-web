package com.fashionweb.service.order;

import com.fashionweb.constant.CancelledBy;
import com.fashionweb.constant.OrderStatus;
import com.fashionweb.constant.PaymentMethod;
import com.fashionweb.constant.PaymentStatus;
import com.fashionweb.dao.cart.CartDAO;
import com.fashionweb.dao.cart.VoucherDAO;
import com.fashionweb.dao.order.OrderDAO;
import com.fashionweb.dao.order.OrderDetailDAO;
import com.fashionweb.dao.shop.ProductDAO;
import com.fashionweb.exception.ValidationException;
import com.fashionweb.exception.VoucherException;
import com.fashionweb.model.Address;
import com.fashionweb.model.Cart;
import com.fashionweb.model.CartItem;
import com.fashionweb.model.Order;
import com.fashionweb.model.OrderDetail;
import com.fashionweb.model.Voucher;
import com.fashionweb.service.cart.CartService;
import com.fashionweb.service.cart.VoucherService;
import com.fashionweb.util.DBContext;
import com.fashionweb.util.Page;
import com.fashionweb.util.TextUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Đặt hàng, đơn của khách và quản lý đơn của Admin.
 *
 * <p>Luồng gọi: Servlet -> Service -> DAO -> PostgreSQL. Thao tác nhiều bảng (đặt hàng, hủy đơn, đổi trạng thái) chạy
 * trong một transaction qua {@link DBContext#inTransaction}; DAO nhận Connection của transaction đó. Các thao tác đổi
 * trạng thái khóa dòng đơn (SELECT ... FOR UPDATE) trước khi kiểm tra, nên hai request cùng lúc không làm sai tồn kho.
 */
public class OrderService {

    private static final DateTimeFormatter CODE_DATE = DateTimeFormatter.BASIC_ISO_DATE; // yyyyMMdd

    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderDetailDAO orderDetailDAO = new OrderDetailDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final VoucherDAO voucherDAO = new VoucherDAO();
    private final CartDAO cartDAO = new CartDAO();
    private final CartService cartService = new CartService();
    private final VoucherService voucherService = new VoucherService();

    /**
     * Khách đã đăng nhập đặt hàng từ giỏ trong DB; đặt xong thì xóa giỏ đó (cùng transaction).
     * shippingFee = AppConstant.SHIPPING_FEE, bằng 0 khi có voucher hợp lệ. total = subtotal - discount + shippingFee.
     */
    public Order placeOrder(int userId, Address shippingAddress, String voucherCode, String note, PaymentMethod method) {
        return placeOrder(userId, cartService.getCart(userId), true, shippingAddress, voucherCode, note, method);
    }

    /**
     * Đặt hàng cho khách chưa đăng nhập: giỏ lấy từ session (CartService.getGuestCart), đơn gắn vào tài khoản userId
     * (tài khoản của email khách nhập). Không đụng tới giỏ trong DB của tài khoản đó.
     */
    public Order placeGuestOrder(int userId, Cart guestCart, Address shippingAddress, String voucherCode, String note, PaymentMethod method) {
        return placeOrder(userId, guestCart, false, shippingAddress, voucherCode, note, method);
    }

    /**
     * Phần chung của hai cách đặt hàng. Kiểm tra giỏ và voucher trước, rồi trong MỘT transaction: tạo order và
     * order_details (lưu snapshot tên, giá, màu, size, ảnh để đơn cũ không đổi khi sản phẩm bị sửa), trừ tồn kho, tăng
     * lượt dùng voucher, xóa giỏ DB. Bước nào lỗi thì rollback toàn bộ. Mã đơn dạng SAyyyyMMddNNN.
     */
    private Order placeOrder(int userId, Cart cart, boolean clearDbCart, Address shippingAddress, String voucherCode, String note,
                             PaymentMethod method) {
        if (cart.getItems().isEmpty()) {
            throw new ValidationException(null, "Giỏ hàng đang trống, không thể đặt hàng.");
        }
        for (CartItem it : cart.getItems()) {
            if (it.getQuantity() > it.getStock()) {
                throw new ValidationException(null, "\"" + it.getProductName() + "\" (" + it.getColorName() + ", "
                        + it.getSizeName() + ") chỉ còn " + it.getStock() + " sản phẩm. Hãy chỉnh lại giỏ hàng.");
            }
        }
        Voucher voucher = null;
        if (!TextUtil.isBlank(voucherCode)) {
            try {
                voucher = voucherService.validate(voucherCode, userId, cart);
            } catch (VoucherException e) {
                throw new ValidationException("voucherCode", e.getMessage());
            }
        }
        Order o = newOrder(userId, cart, shippingAddress, voucher, note, method);
        List<OrderDetail> details = toDetails(cart);
        Voucher usedVoucher = voucher;

        DBContext.inTransaction("Lỗi đặt hàng", con -> {
            o.setOrderCode(orderDAO.nextOrderCode(con, "SA" + LocalDate.now().format(CODE_DATE)));
            o.setId(orderDAO.insert(con, o));
            orderDetailDAO.insertAll(con, o.getId(), details);
            for (OrderDetail d : details) {
                // Kiểm tra lại tồn kho ngay trong transaction (chống hai người cùng mua món cuối)
                if (!productDAO.decreaseStock(con, d.getVariantId(), d.getQuantity())) {
                    throw new ValidationException(null, "\"" + d.getProductName() + "\" (" + d.getColorName() + ", "
                            + d.getSizeName() + ") vừa hết hàng. Hãy chỉnh lại giỏ hàng.");
                }
            }
            if (usedVoucher != null && !voucherDAO.increaseUsed(con, usedVoucher.getId())) {
                throw new ValidationException("voucherCode", "Mã giảm giá " + usedVoucher.getCode() + " vừa hết lượt sử dụng.");
            }
            if (clearDbCart) {
                cartDAO.deleteAllItemsOfUser(con, userId);
            }
            return null;
        });
        o.setItems(details);
        return o;
    }

    /** Một trang đơn của khách (trang "Đơn hàng của tôi"), mỗi đơn kèm items để hiện ảnh và tên sản phẩm. */
    public Page<Order> findPageByUser(int userId, OrderStatus status, int page, int pageSize) {
        Page<Order> p = orderDAO.findPageByUser(userId, status, page, pageSize);
        p.getItems().forEach(o -> o.setItems(orderDetailDAO.findByOrder(o.getId())));
        return p;
    }

    /** Số đơn của khách theo từng trạng thái và khóa ALL, cho các tab lọc ở trang "Đơn hàng của tôi". */
    public Map<String, Integer> countByStatusForUser(int userId) {
        return orderDAO.countByStatus(userId, null, null);
    }

    /** Đơn kèm items; null nếu không có hoặc không phải đơn của user (chặn xem đơn người khác bằng cách đoán mã). */
    public Order findByCodeAndUser(String code, int userId) {
        Order o = findByCode(code);
        return o != null && o.getUserId() == userId ? o : null;
    }

    /** Khách hủy đơn: chỉ khi PENDING và chưa thanh toán. Trả tồn kho, trả lượt voucher, cancelledBy = CUSTOMER. */
    public void cancelByCustomer(String code, int userId, String reason) {
        cancel(code, userId, CancelledBy.CUSTOMER, reason, EnumSet.of(OrderStatus.PENDING),
                "Chỉ hủy được đơn đang ở trạng thái Chờ xác nhận.");
    }

    /** Khách bấm "Đã nhận hàng": chỉ khi SHIPPING. status = COMPLETED, paymentStatus = PAID, completedAt = bây giờ. */
    public void confirmReceived(String code, int userId) {
        DBContext.inTransaction("Lỗi xác nhận đã nhận hàng", con -> {
            Order o = lockOrder(con, code, userId);
            if (o.getStatus() != OrderStatus.SHIPPING) {
                throw new ValidationException(null, "Chỉ xác nhận đã nhận hàng khi đơn đang giao.");
            }
            orderDAO.updateStatus(con, o.getId(), OrderStatus.COMPLETED, PaymentStatus.PAID, new Date());
            return null;
        });
    }

    /**
     * Hủy đơn dùng chung cho khách và Admin, chạy trong MỘT transaction: khóa dòng đơn rồi kiểm tra trạng thái, nên gọi
     * hủy hai lần thì lần sau bị từ chối và tồn kho không bị cộng hai lần. Cộng trả tồn kho từng biến thể, trả một lượt
     * voucher, ghi lý do và người hủy.
     *
     * @param ownerId id khách sở hữu đơn; null khi Admin hủy (không kiểm tra chủ đơn)
     */
    private void cancel(String code, Integer ownerId, CancelledBy by, String reason,
                        Set<OrderStatus> allowed, String notAllowedMessage) {
        String r = TextUtil.trim(reason);
        if (r.length() < 5 || r.length() > 255) {
            throw new ValidationException("cancelReason", "Lý do hủy cần từ 5 đến 255 ký tự.");
        }
        DBContext.inTransaction("Lỗi hủy đơn hàng", con -> {
            Order o = lockOrder(con, code, ownerId);
            if (!allowed.contains(o.getStatus())) {
                throw new ValidationException(null, notAllowedMessage);
            }
            if (by == CancelledBy.CUSTOMER && o.getPaymentStatus() == PaymentStatus.PAID) {
                throw new ValidationException(null, "Đơn đã thanh toán chuyển khoản. Vui lòng liên hệ Saltair để được hỗ trợ hoàn tiền.");
            }
            for (OrderDetail d : orderDetailDAO.findByOrder(o.getId())) {
                productDAO.increaseStock(con, d.getVariantId(), d.getQuantity());
            }
            if (o.getVoucherId() != null) {
                voucherDAO.decreaseUsed(con, o.getVoucherId());
            }
            orderDAO.cancel(con, o.getId(), r, by);
            return null;
        });
    }

    /** Admin: tìm theo mã đơn hoặc tên khách, lọc trạng thái và thanh toán. */
    public Page<Order> search(String q, OrderStatus status, PaymentStatus payment, int page, int pageSize) {
        Page<Order> p = orderDAO.findPage(q, status, payment, page, pageSize);
        // Trang vượt quá số trang (ví dụ vừa lọc hẹp lại khi đang ở trang 5): đọc lại trang cuối thay vì hiện bảng rỗng.
        // OrderDAO.findPage không tự kẹp số trang nên phải đọc lại ở đây.
        if (p.getPage() > p.getTotalPages() && p.getTotalPages() > 0) {
            p = orderDAO.findPage(q, status, payment, p.getTotalPages(), pageSize);
        }
        return p;
    }

    /** Admin: số đơn theo trạng thái cho các chip lọc (theo cùng từ khóa và bộ lọc thanh toán đang chọn). */
    public Map<String, Integer> countByStatus(String q, PaymentStatus payment) {
        return orderDAO.countByStatus(null, q, payment);
    }

    /** Đơn kèm items (Admin xem chi tiết, mail cảm ơn); null nếu mã trống hoặc không có. */
    public Order findByCode(String code) {
        if (TextUtil.isBlank(code)) {
            return null;
        }
        Order o = orderDAO.findByCode(code.trim());
        if (o != null) {
            o.setItems(orderDetailDAO.findByOrder(o.getId()));
        }
        return o;
    }

    /**
     * Admin chuyển trạng thái theo đúng thứ tự PENDING -> SHIPPING -> COMPLETED (không nhảy cóc, không quay lui).
     * COMPLETED đặt paymentStatus = PAID và completedAt.
     */
    public void updateStatus(String code, OrderStatus next) {
        DBContext.inTransaction("Lỗi cập nhật trạng thái đơn", con -> {
            Order o = lockOrder(con, code, null);
            OrderStatus allowedNext = switch (o.getStatus()) {
                case PENDING -> OrderStatus.SHIPPING;
                case SHIPPING -> OrderStatus.COMPLETED;
                default -> null;
            };
            if (next == null || next != allowedNext) {
                throw new ValidationException(null, allowedNext == null
                        ? "Đơn đã " + (o.getStatus() == OrderStatus.CANCELLED ? "hủy" : "hoàn thành") + ", không đổi trạng thái được nữa."
                        : "Chỉ chuyển được theo thứ tự Chờ xác nhận → Đang giao → Hoàn thành.");
            }
            boolean done = next == OrderStatus.COMPLETED;
            orderDAO.updateStatus(con, o.getId(), next, done ? PaymentStatus.PAID : o.getPaymentStatus(), done ? new Date() : null);
            return null;
        });
    }

    /** Admin hủy đơn: khi PENDING hoặc SHIPPING (kể cả đã thanh toán, Admin tự hoàn tiền), trả tồn kho và lượt voucher. */
    public void cancelByAdmin(String code, String reason) {
        cancel(code, null, CancelledBy.ADMIN, reason, EnumSet.of(OrderStatus.PENDING, OrderStatus.SHIPPING),
                "Chỉ hủy được đơn đang Chờ xác nhận hoặc Đang giao.");
    }

    /** n đơn mới nhất cho bảng "Đơn gần đây" ở dashboard. */
    public List<Order> latest(int n) {
        return orderDAO.findLatest(n);
    }

    // ----- Hàm phụ -----

    /** Khóa đơn theo mã trong transaction. Không có, hoặc không phải đơn của ownerId (khi khác null), thì báo không tìm thấy. */
    private Order lockOrder(Connection con, String code, Integer ownerId) throws SQLException {
        Order o = TextUtil.isBlank(code) ? null : orderDAO.lockByCode(con, code.trim());
        if (o == null || (ownerId != null && o.getUserId() != ownerId)) {
            throw new ValidationException(null, "Không tìm thấy đơn hàng.");
        }
        return o;
    }

    /** Dựng đơn PENDING, chưa thanh toán từ giỏ, địa chỉ và voucher (đã kiểm tra); tiền tính một lần ở đây. */
    private Order newOrder(int userId, Cart cart, Address address, Voucher voucher, String note, PaymentMethod method) {
        long subtotal = cart.getSubtotal();
        long discount = voucherService.computeDiscount(voucher, subtotal);
        long shipping = voucherService.shippingFee(voucher);
        Order o = new Order();
        o.setUserId(userId);
        o.setReceiverName(address.getReceiverName());
        o.setReceiverPhone(address.getPhone());
        o.setShippingAddress(address.getFullAddress());
        o.setNote(TextUtil.trimToNull(note));
        o.setPaymentMethod(method == null ? PaymentMethod.COD : method);
        o.setPaymentStatus(PaymentStatus.UNPAID);
        o.setStatus(OrderStatus.PENDING);
        o.setSubtotal(subtotal);
        o.setDiscountAmount(discount);
        o.setShippingFee(shipping);
        o.setTotalAmount(subtotal - discount + shipping);
        if (voucher != null) {
            o.setVoucherId(voucher.getId());
            o.setVoucherCode(voucher.getCode());
        }
        return o;
    }

    /** Chép từng dòng giỏ thành chi tiết đơn (snapshot tên, màu, size, ảnh, đơn giá tại lúc đặt). */
    private static List<OrderDetail> toDetails(Cart cart) {
        List<OrderDetail> details = new ArrayList<>();
        for (CartItem it : cart.getItems()) {
            OrderDetail d = new OrderDetail();
            d.setVariantId(it.getVariantId());
            d.setProductId(it.getProductId());
            d.setProductName(it.getProductName());
            d.setColorName(it.getColorName());
            d.setSizeName(it.getSizeName());
            d.setImage(it.getImage());
            d.setUnitPrice(it.getUnitPrice());
            d.setQuantity(it.getQuantity());
            d.setLineTotal(it.getUnitPrice() * it.getQuantity());
            details.add(d);
        }
        return details;
    }
}

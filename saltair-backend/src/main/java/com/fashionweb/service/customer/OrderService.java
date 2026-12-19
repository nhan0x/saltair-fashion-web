package com.fashionweb.service.customer;

import com.fashionweb.model.common.CancelledBy;
import com.fashionweb.model.common.Order;
import com.fashionweb.model.common.OrderDetail;
import com.fashionweb.model.common.OrderStatus;
import com.fashionweb.model.common.Page;
import com.fashionweb.model.common.PaymentMethod;
import com.fashionweb.model.common.PaymentStatus;
import com.fashionweb.model.common.Voucher;
import com.fashionweb.model.customer.Address;
import com.fashionweb.model.customer.Cart;
import com.fashionweb.model.customer.CartItem;
import com.fashionweb.service.common.DBContext;
import com.fashionweb.service.common.OrderDAO;
import com.fashionweb.service.common.OrderDetailDAO;
import com.fashionweb.service.common.ProductDAO;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.service.common.VoucherDAO;
import com.fashionweb.service.common.VoucherException;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Đặt hàng và quản lý đơn phía khách hàng (đặt hàng, xem đơn của tôi, hủy đơn, xác nhận đã nhận hàng).
 *
 * <p>Luồng gọi: CheckoutServlet / OrderServlet / OrderDetailServlet / OrderPayServlet / OrderSuccessServlet
 * -> OrderService -> OrderDAO / OrderDetailDAO / ProductDAO / VoucherDAO -> MySQL.
 * <p>Thao tác nhiều bảng chạy trong một transaction qua {@link DBContext#inTransaction}; các thao tác đổi trạng thái
 * khóa dòng đơn (SELECT ... FOR UPDATE) trước khi kiểm tra.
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
        Cart cart = cartService.getCart(userId);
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

        // Trừ kho theo thứ tự id biến thể để hai đơn cùng mua các món giống nhau không khóa chéo nhau
        List<OrderDetail> byVariant = details.stream().sorted(Comparator.comparingInt(OrderDetail::getVariantId)).toList();

        DBContext.inTransaction("Lỗi đặt hàng", con -> {
            // Khóa giỏ trước tiên: hai yêu cầu đặt cùng lúc thì yêu cầu sau chờ, thấy giỏ đã rỗng và dừng, không sinh đơn
            // trùng; giỏ bị sửa giữa chừng cũng dừng thay vì mất món vừa thêm
            if (cartDAO.lockItemsOfUser(con, userId) != details.size()) {
                throw new ValidationException(null, "Giỏ hàng vừa thay đổi. Hãy kiểm tra lại giỏ hàng rồi đặt lại.");
            }
            // Cập nhật kho và lượt voucher TRƯỚC khi ghi đơn: ghi đơn trước sẽ giữ khóa đọc qua khóa ngoại rồi mới xin
            // khóa ghi, hai khách mua cùng lúc dễ bị MySQL báo deadlock
            for (OrderDetail d : byVariant) {
                if (!productDAO.decreaseStock(con, d.getVariantId(), d.getQuantity())) {
                    throw new ValidationException(null, "\"" + d.getProductName() + "\" (" + d.getColorName() + ", "
                            + d.getSizeName() + ") vừa hết hàng. Hãy chỉnh lại giỏ hàng.");
                }
            }
            if (usedVoucher != null && !voucherDAO.increaseUsed(con, usedVoucher.getId())) {
                throw new ValidationException("voucherCode", "Mã giảm giá " + usedVoucher.getCode() + " vừa hết lượt sử dụng.");
            }
            o.setOrderCode(orderDAO.nextOrderCode(con, "SA" + LocalDate.now().format(CODE_DATE)));
            o.setId(orderDAO.insert(con, o));
            orderDetailDAO.insertAll(con, o.getId(), details);
            cartDAO.deleteAllItemsOfUser(con, userId);
            return null;
        });
        o.setItems(details);
        return o;
    }

    /** Một trang đơn của khách (trang "Đơn hàng của tôi"), mỗi đơn kèm items để hiện ảnh và tên sản phẩm. */
    public Page<Order> findPageByUser(int userId, OrderStatus status, int page, int pageSize) {
        Page<Order> p = orderDAO.findPageByUser(userId, status, page, pageSize);
        // Một câu SELECT cho cả trang (không hỏi database một lần cho mỗi đơn)
        Map<Integer, List<OrderDetail>> lines = orderDetailDAO.findByOrders(
                p.getItems().stream().map(Order::getId).toList());
        p.getItems().forEach(o -> o.setItems(lines.getOrDefault(o.getId(), new ArrayList<>())));
        return p;
    }

    /** Số đơn của khách theo từng trạng thái và khóa ALL, cho các tab lọc ở trang "Đơn hàng của tôi". */
    public Map<String, Integer> countByStatusForUser(int userId) {
        return orderDAO.countByStatus(userId, null, null);
    }

    /** Tổng tiền các đơn đã giao của khách, dùng để xếp hạng thành viên. */
    public long totalSpentByUser(int userId) {
        return orderDAO.sumCompletedTotal(userId);
    }

    /** Đơn kèm items theo mã (trang thành công, trang thanh toán); null nếu mã trống hoặc không có. */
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

    /** Đơn kèm items; null nếu không có hoặc không phải đơn của user (chặn xem đơn người khác bằng cách đoán mã). */
    public Order findByCodeAndUser(String code, int userId) {
        Order o = findByCode(code);
        return o != null && o.getUserId() == userId ? o : null;
    }

    /** Khách hủy đơn: chỉ khi PENDING và chưa thanh toán. Trả tồn kho, trả lượt voucher, cancelledBy = CUSTOMER. */
    public void cancelByCustomer(String code, int userId, String reason) {
        String r = TextUtil.trim(reason);
        if (r.length() < 5 || r.length() > 255) {
            throw new ValidationException("cancelReason", "Lý do hủy cần từ 5 đến 255 ký tự.");
        }
        DBContext.inTransaction("Lỗi hủy đơn hàng", con -> {
            Order o = lockOrder(con, code, userId);
            if (o.getStatus() != OrderStatus.PENDING) {
                throw new ValidationException(null, "Chỉ hủy được đơn đang ở trạng thái Chờ xác nhận.");
            }
            if (o.getPaymentStatus() == PaymentStatus.PAID) {
                throw new ValidationException(null, "Đơn đã thanh toán chuyển khoản. Vui lòng liên hệ Saltair để được hỗ trợ hoàn tiền.");
            }
            for (OrderDetail d : orderDetailDAO.findByOrder(o.getId())) {
                productDAO.increaseStock(con, d.getVariantId(), d.getQuantity());
            }
            if (o.getVoucherId() != null) {
                voucherDAO.decreaseUsed(con, o.getVoucherId());
            }
            orderDAO.cancel(con, o.getId(), r, CancelledBy.CUSTOMER);
            return null;
        });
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

    // ----- Hàm phụ -----

    /** Khóa đơn theo mã trong transaction và kiểm tra đúng chủ đơn. */
    private Order lockOrder(Connection con, String code, int ownerId) throws SQLException {
        Order o = TextUtil.isBlank(code) ? null : orderDAO.lockByCode(con, code.trim());
        if (o == null || o.getUserId() != ownerId) {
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

package com.fashionweb.service.admin;

import com.fashionweb.model.common.CancelledBy;
import com.fashionweb.model.common.Order;
import com.fashionweb.model.common.OrderDetail;
import com.fashionweb.model.common.OrderStatus;
import com.fashionweb.model.common.Page;
import com.fashionweb.model.common.PaymentStatus;
import com.fashionweb.service.common.DBContext;
import com.fashionweb.service.common.OrderDAO;
import com.fashionweb.service.common.OrderDetailDAO;
import com.fashionweb.service.common.ProductDAO;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.service.common.VoucherDAO;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/**
 * Quản lý đơn hàng phía Admin (tìm kiếm, lọc trạng thái, xem chi tiết, duyệt/giao/hoàn thành, hủy đơn).
 *
 * <p>Luồng gọi: AdminOrderServlet / AdminOrderDetailServlet / AdminDashboardServlet
 * -> AdminOrderService -> OrderDAO / OrderDetailDAO / ProductDAO / VoucherDAO -> MySQL.
 */
public class AdminOrderService {

    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderDetailDAO orderDetailDAO = new OrderDetailDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final VoucherDAO voucherDAO = new VoucherDAO();

    /** Admin: tìm theo mã đơn hoặc tên khách, lọc trạng thái và thanh toán. */
    public Page<Order> search(String q, OrderStatus status, PaymentStatus payment, int page, int pageSize) {
        Page<Order> p = orderDAO.findPage(q, status, payment, page, pageSize);
        if (p.getPage() > p.getTotalPages() && p.getTotalPages() > 0) {
            p = orderDAO.findPage(q, status, payment, p.getTotalPages(), pageSize);
        }
        return p;
    }

    /** Admin: số đơn theo trạng thái cho các chip lọc (theo cùng từ khóa và bộ lọc thanh toán đang chọn). */
    public Map<String, Integer> countByStatus(String q, PaymentStatus payment) {
        return orderDAO.countByStatus(null, q, payment);
    }

    /** Đơn kèm items (Admin xem chi tiết); null nếu mã trống hoặc không có. */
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
            Order o = lockOrder(con, code);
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
        String r = TextUtil.trim(reason);
        if (r.length() < 5 || r.length() > 255) {
            throw new ValidationException("cancelReason", "Lý do hủy cần từ 5 đến 255 ký tự.");
        }
        DBContext.inTransaction("Lỗi hủy đơn hàng", con -> {
            Order o = lockOrder(con, code);
            if (!EnumSet.of(OrderStatus.PENDING, OrderStatus.SHIPPING).contains(o.getStatus())) {
                throw new ValidationException(null, "Chỉ hủy được đơn đang Chờ xác nhận hoặc Đang giao.");
            }
            for (OrderDetail d : orderDetailDAO.findByOrder(o.getId())) {
                productDAO.increaseStock(con, d.getVariantId(), d.getQuantity());
            }
            if (o.getVoucherId() != null) {
                voucherDAO.decreaseUsed(con, o.getVoucherId());
            }
            orderDAO.cancel(con, o.getId(), r, CancelledBy.ADMIN);
            return null;
        });
    }

    /** n đơn mới nhất cho bảng "Đơn gần đây" ở dashboard. */
    public List<Order> latest(int n) {
        return orderDAO.findLatest(n);
    }

    /** Khóa đơn theo mã trong transaction. */
    private Order lockOrder(Connection con, String code) throws SQLException {
        Order o = TextUtil.isBlank(code) ? null : orderDAO.lockByCode(con, code.trim());
        if (o == null) {
            throw new ValidationException(null, "Không tìm thấy đơn hàng.");
        }
        return o;
    }
}

package com.fashionweb.service.order;

import com.fashionweb.constant.PaymentMethod;
import com.fashionweb.constant.PaymentStatus;
import com.fashionweb.dao.auth.UserDAO;
import com.fashionweb.dao.order.OrderDAO;
import com.fashionweb.dao.order.OrderDetailDAO;
import com.fashionweb.model.Order;
import com.fashionweb.model.OrderDetail;
import com.fashionweb.model.User;
import com.fashionweb.util.MailUtil;
import jakarta.mail.MessagingException;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Gửi mail cảm ơn khách khi đặt hàng thành công, qua {@link MailUtil} (SMTP Gmail).
 *
 * <p>Khi nào gửi: đơn COD thì ngay sau khi đặt xong (CheckoutServlet); đơn chuyển khoản thì khi tiền về và đơn được
 * đánh dấu đã thanh toán (PaymentService.recordTransfer), vì lúc đó đơn mới thật sự thành công. Mỗi đơn chỉ gửi một lần.
 *
 * <p>Gửi trong luồng nền, lỗi chỉ ghi log để không ảnh hưởng việc đặt hàng hay xử lý webhook. Mail gửi tới email của
 * tài khoản sở hữu đơn (khách vãng lai: email họ nhập lúc đặt). auth.devCode bật thì không gửi mà ghi nội dung vào log.
 *
 * <p>buildSubject, buildBody và money là hàm thuần, không cần database nên test được trực tiếp.
 */
public class OrderMailService {

    private static final Logger LOG = Logger.getLogger(OrderMailService.class.getName());

    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderDetailDAO orderDetailDAO = new OrderDetailDAO();
    private final UserDAO userDAO = new UserDAO();

    /** Gửi mail cảm ơn cho đơn orderCode trong luồng nền. Đọc đơn từ database nên gọi sau khi transaction đã commit. */
    public void sendThankYouAsync(String orderCode) {
        Thread t = new Thread(() -> {
            try {
                sendThankYou(orderCode);
            } catch (Exception e) {
                LOG.log(Level.WARNING, "Không gửi được mail cảm ơn đặt hàng " + orderCode, e);
            }
        }, "order-thank-you-mail");
        t.setDaemon(true);
        t.start();
    }

    void sendThankYou(String orderCode) throws MessagingException {
        Order order = orderDAO.findByCode(orderCode);
        if (order == null) {
            return;
        }
        User customer = userDAO.findById(order.getUserId());
        if (customer == null || customer.getEmail() == null || customer.getEmail().isBlank()) {
            return;
        }
        order.setItems(orderDetailDAO.findByOrder(order.getId()));
        String subject = buildSubject(order);
        String body = buildBody(order);
        if (MailUtil.isDevCode()) {
            LOG.info("[DEV] Mail cảm ơn đặt hàng gửi tới " + customer.getEmail() + ":\n" + subject + "\n\n" + body);
            return;
        }
        MailUtil.send(customer.getEmail(), subject, body);
    }

    /** Tiêu đề mail. */
    static String buildSubject(Order o) {
        return "Saltair cảm ơn bạn đã đặt hàng - đơn " + o.getOrderCode();
    }

    /** Nội dung mail văn bản thuần. Đơn chuyển khoản đã thanh toán thì có thêm dòng xác nhận đã nhận tiền. */
    static String buildBody(Order o) {
        boolean paid = o.getPaymentStatus() == PaymentStatus.PAID;
        StringBuilder sb = new StringBuilder();
        sb.append("Chào ").append(o.getReceiverName()).append(",\n\n");
        sb.append("Cảm ơn bạn đã đặt hàng tại Saltair! ");
        if (o.getPaymentMethod() == PaymentMethod.BANK_TRANSFER && paid) {
            sb.append("Chúng tôi đã nhận được khoản chuyển khoản của bạn và đang chuẩn bị đơn hàng.\n\n");
        } else {
            sb.append("Chúng tôi đã nhận được đơn hàng của bạn và sẽ sớm liên hệ để xác nhận.\n\n");
        }

        sb.append("THÔNG TIN ĐƠN HÀNG\n");
        sb.append("Mã đơn: ").append(o.getOrderCode()).append('\n');
        if (o.getCreatedAt() != null) {
            sb.append("Thời gian đặt: ").append(new SimpleDateFormat("HH:mm dd/MM/yyyy").format(o.getCreatedAt())).append('\n');
        }
        sb.append("Thanh toán: ").append(o.getPaymentMethod().getLabel());
        if (o.getPaymentMethod() == PaymentMethod.BANK_TRANSFER) {
            sb.append(paid ? " (đã thanh toán)" : " (chưa thanh toán)");
        }
        sb.append("\n\n");

        sb.append("SẢN PHẨM\n");
        if (o.getItems() != null) {
            for (OrderDetail d : o.getItems()) {
                sb.append("- ").append(d.getProductName()).append(" (").append(d.getColorName()).append(", ")
                        .append(d.getSizeName()).append(") x ").append(d.getQuantity()).append(": ")
                        .append(money(d.getLineTotal())).append('\n');
            }
        }
        sb.append('\n');
        sb.append("Tạm tính: ").append(money(o.getSubtotal())).append('\n');
        if (o.getDiscountAmount() > 0) {
            sb.append("Giảm giá");
            if (o.getVoucherCode() != null && !o.getVoucherCode().isBlank()) {
                sb.append(" (").append(o.getVoucherCode()).append(')');
            }
            sb.append(": -").append(money(o.getDiscountAmount())).append('\n');
        }
        sb.append("Phí vận chuyển: ").append(o.getShippingFee() > 0 ? money(o.getShippingFee()) : "Miễn phí").append('\n');
        sb.append("Tổng cộng: ").append(money(o.getTotalAmount())).append('\n');
        if (o.getPaymentMethod() == PaymentMethod.COD) {
            sb.append("Bạn thanh toán ").append(money(o.getTotalAmount())).append(" khi nhận hàng.\n");
        }
        sb.append('\n');

        sb.append("GIAO TỚI\n");
        sb.append(o.getReceiverName()).append(" - ").append(o.getReceiverPhone()).append('\n');
        sb.append(o.getShippingAddress()).append('\n');
        if (o.getNote() != null && !o.getNote().isBlank()) {
            sb.append("Ghi chú của bạn: ").append(o.getNote()).append('\n');
        }
        sb.append('\n');

        sb.append("Bạn có thể xem lại đơn ở mục \"Đơn hàng của tôi\" sau khi đăng nhập (hoặc đăng ký) bằng email này.\n");
        sb.append("Nếu cần hỗ trợ, bạn chỉ cần trả lời email này.\n\n");
        sb.append("Cảm ơn bạn đã tin tưởng Saltair!\n");
        sb.append("Saltair\n");
        return sb.toString();
    }

    /** Số tiền VND có dấu chấm ngăn cách hàng nghìn, ví dụ 1250000 -> "1.250.000đ". */
    static String money(long amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setGroupingSeparator('.');
        return new DecimalFormat("#,##0", symbols).format(amount) + "đ";
    }
}

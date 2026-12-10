package com.fashionweb.service.customer;

import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.DiscountType;
import com.fashionweb.model.common.Voucher;
import com.fashionweb.model.customer.Cart;
import com.fashionweb.model.customer.CartItem;
import com.fashionweb.service.common.MoneyUtil;
import com.fashionweb.service.common.VoucherDAO;
import com.fashionweb.service.common.VoucherException;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Mã giảm giá phía khách hàng (kiểm tra hợp lệ, tính số tiền giảm, phí ship, gợi ý voucher đang hoạt động).
 *
 * <p>Luồng gọi: CheckoutServlet / OrderService -> VoucherService -> VoucherDAO -> MySQL.
 */
public class VoucherService {

    public static final String STATUS_RUNNING = "Đang hoạt động";

    private final VoucherDAO voucherDAO = new VoucherDAO();

    /**
     * Kiểm tra mã khách nhập ở trang thanh toán và lúc đặt hàng (đặt hàng kiểm tra lại vì voucher có thể vừa hết lượt).
     * Hợp lệ trả Voucher; sai ném VoucherException với thông báo tiếng Việt riêng cho từng bước.
     */
    public Voucher validate(String code, int userId, Cart cart) throws VoucherException {
        String c = code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
        Voucher v = c.isEmpty() ? null : voucherDAO.findByCode(c);
        if (v == null) {
            throw new VoucherException("Mã giảm giá không tồn tại.");
        }
        if (!v.isActive()) {
            throw new VoucherException("Mã giảm giá " + v.getCode() + " đang bị vô hiệu hóa.");
        }
        Date now = new Date();
        if (now.before(v.getStartDate())) {
            throw new VoucherException("Mã giảm giá " + v.getCode() + " chưa đến thời gian áp dụng.");
        }
        if (now.after(v.getEndDate())) {
            throw new VoucherException("Mã giảm giá " + v.getCode() + " đã hết hạn.");
        }
        if (v.getUsedCount() >= v.getUsageLimit()) {
            throw new VoucherException("Mã giảm giá " + v.getCode() + " đã hết lượt sử dụng.");
        }
        if (voucherDAO.countUsedByUser(v.getId(), userId) >= v.getPerUserLimit()) {
            throw new VoucherException("Bạn đã dùng mã " + v.getCode() + " đủ số lần cho phép.");
        }
        long subtotal = cart == null ? 0 : cart.getSubtotal();
        if (subtotal < v.getMinOrderAmount()) {
            throw new VoucherException("Đơn hàng cần tối thiểu " + MoneyUtil.format(v.getMinOrderAmount())
                    + " để dùng mã " + v.getCode() + ".");
        }
        if (v.getCategoryId() != null) {
            boolean hasCategory = false;
            if (cart != null && cart.getItems() != null) {
                for (CartItem it : cart.getItems()) {
                    if (it.getCategoryId() == v.getCategoryId()) {
                        hasCategory = true;
                        break;
                    }
                }
            }
            if (!hasCategory) {
                throw new VoucherException("Mã " + v.getCode() + " chỉ áp dụng cho đơn có sản phẩm thuộc danh mục \""
                        + v.getCategoryName() + "\".");
            }
        }
        return v;
    }

    /**
     * Số tiền giảm, tách riêng khỏi validate để trang thanh toán hiện trước và đặt hàng tính lại cùng một công thức.
     * PERCENT: subtotal x % (không vượt maxDiscount). AMOUNT: số tiền cố định. Không vượt subtotal.
     */
    public long computeDiscount(Voucher v, long subtotal) {
        if (v == null || subtotal <= 0) {
            return 0;
        }
        long discount;
        if (v.getDiscountType() == DiscountType.PERCENT) {
            discount = subtotal * v.getDiscountValue() / 100;
            if (v.getMaxDiscount() != null) {
                discount = Math.min(discount, v.getMaxDiscount());
            }
        } else {
            discount = v.getDiscountValue();
        }
        return Math.max(0, Math.min(discount, subtotal));
    }

    /**
     * Phí ship: 0 khi đơn dùng voucher hợp lệ, ngược lại phí cố định AppConstant.SHIPPING_FEE.
     */
    public long shippingFee(Voucher validVoucher) {
        return validVoucher == null ? AppConstant.SHIPPING_FEE : 0;
    }

    /**
     * Voucher đang dùng được (bật, trong thời hạn, còn lượt), để gợi ý ở trang thanh toán.
     */
    public List<Voucher> findActive() {
        Date now = new Date();
        List<Voucher> list = new ArrayList<>();
        for (Voucher v : voucherDAO.findAll()) {
            if (STATUS_RUNNING.equals(statusLabel(v, now))) {
                list.add(v);
            }
        }
        return list;
    }

    /**
     * Trạng thái hiện tại của voucher, ưu tiên theo thứ tự: Tạm dừng, Chưa bắt đầu, Hết hạn, Hết lượt, Đang hoạt động.
     * Gom một chỗ để danh sách của Admin và gợi ý ở trang thanh toán luôn hiểu "còn dùng được" giống nhau.
     */
    public static String statusLabel(Voucher v, Date now) {
        if (!v.isActive()) {
            return "Tạm dừng";
        }
        if (now.before(v.getStartDate())) {
            return "Chưa bắt đầu";
        }
        if (now.after(v.getEndDate())) {
            return "Hết hạn";
        }
        return v.getUsedCount() >= v.getUsageLimit() ? "Hết lượt" : STATUS_RUNNING;
    }
}

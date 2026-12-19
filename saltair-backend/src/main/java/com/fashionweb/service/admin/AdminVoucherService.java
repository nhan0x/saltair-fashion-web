package com.fashionweb.service.admin;

import com.fashionweb.model.common.Category;
import com.fashionweb.model.common.DiscountType;
import com.fashionweb.model.common.Voucher;
import com.fashionweb.service.common.CategoryDAO;
import com.fashionweb.service.common.TextUtil;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.service.common.VoucherDAO;
import com.fashionweb.service.customer.VoucherService;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Quản lý mã giảm giá phía Admin (xem danh sách, thêm, sửa, bật/tạm dừng, xóa).
 *
 * <p>Luồng gọi: AdminVoucherServlet -> AdminVoucherService -> VoucherDAO -> MySQL.
 */
public class AdminVoucherService {

    private static final Pattern CODE = Pattern.compile("[A-Z0-9]{4,20}");
    private static final long MAX_AMOUNT = 999_999_999L;

    private final VoucherDAO voucherDAO = new VoucherDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    /**
     * Mọi voucher kèm usedCount, categoryName ("Tất cả danh mục" khi không giới hạn), statusLabel (Admin), mới tạo trước.
     * Trạng thái: Tạm dừng | Chưa bắt đầu | Hết hạn | Hết lượt | Đang hoạt động (ưu tiên theo thứ tự này).
     */
    public List<Voucher> findAll() {
        Date now = new Date();
        List<Voucher> list = voucherDAO.findAll();
        for (Voucher v : list) {
            if (v.getCategoryName() == null) {
                v.setCategoryName("Tất cả danh mục");
            }
            v.setStatusLabel(VoucherService.statusLabel(v, now));
        }
        return list;
    }

    /**
     * id = 0 thêm, id &gt; 0 sửa. code viết hoa không dấu [A-Z0-9]{4,20}, duy nhất, không sửa code khi đã tạo;
     * endDate không trước startDate; PERCENT 1 đến 100, AMOUNT &gt; 0; maxDiscount chỉ dùng cho PERCENT;
     * usageLimit &gt; 0 và không nhỏ hơn số lượt đã dùng; perUserLimit từ 1 đến usageLimit.
     */
    public void save(Voucher v) {
        Map<String, String> errors = new LinkedHashMap<>();
        Voucher existing = v.getId() > 0 ? voucherDAO.findById(v.getId()) : null;
        if (v.getId() > 0 && existing == null) {
            throw new ValidationException(null, "Voucher không tồn tại.");
        }
        if (existing != null) {
            v.setCode(existing.getCode());
        } else {
            String code = TextUtil.trim(v.getCode()).toUpperCase(Locale.ROOT);
            v.setCode(code);
            if (!CODE.matcher(code).matches()) {
                errors.put("code", "Mã gồm 4 đến 20 chữ in hoa không dấu hoặc số.");
            } else if (voucherDAO.findByCode(code) != null) {
                errors.put("code", "Mã đã tồn tại.");
            }
        }
        v.setDescription(TextUtil.trimToNull(v.getDescription()));
        if (v.getDescription() != null && v.getDescription().length() > 255) {
            errors.put("description", "Mô tả tối đa 255 ký tự.");
        }
        if (v.getDiscountType() == null) {
            errors.put("discountType", "Chọn loại giảm giá.");
        } else if (v.getDiscountType() == DiscountType.PERCENT) {
            if (v.getDiscountValue() < 1 || v.getDiscountValue() > 100) {
                errors.put("discountValue", "Phần trăm giảm từ 1 đến 100.");
            }
            if (v.getMaxDiscount() != null && v.getMaxDiscount() <= 0) {
                errors.put("maxDiscount", "Giảm tối đa phải lớn hơn 0 (để trống nếu không giới hạn).");
            }
        } else {
            if (v.getDiscountValue() <= 0) {
                errors.put("discountValue", "Số tiền giảm phải lớn hơn 0.");
            }
            v.setMaxDiscount(null);
        }
        if (v.getMinOrderAmount() < 0) {
            errors.put("minOrderAmount", "Đơn tối thiểu không được âm.");
        }
        if (v.getCategoryId() != null) {
            Category c = categoryDAO.findById(v.getCategoryId());
            if (c == null || c.isDeleted()) {
                errors.put("categoryId", "Danh mục không hợp lệ.");
            }
        }
        if (v.getStartDate() == null) {
            errors.put("startDate", "Chọn ngày bắt đầu.");
        }
        if (v.getEndDate() == null) {
            errors.put("endDate", "Chọn ngày kết thúc.");
        } else if (v.getStartDate() != null && v.getEndDate().before(v.getStartDate())) {
            errors.put("endDate", "Ngày kết thúc không được trước ngày bắt đầu.");
        }
        // Giới hạn nghiệp vụ (dưới 1 tỷ), đồng thời tránh tràn cột DECIMAL(12,0) làm MySQL báo lỗi
        if (v.getDiscountValue() > MAX_AMOUNT) {
            errors.put("discountValue", "Giá trị giảm tối đa " + MAX_AMOUNT + ".");
        }
        if (v.getMaxDiscount() != null && v.getMaxDiscount() > MAX_AMOUNT) {
            errors.put("maxDiscount", "Giảm tối đa không quá " + MAX_AMOUNT + ".");
        }
        if (v.getMinOrderAmount() > MAX_AMOUNT) {
            errors.put("minOrderAmount", "Đơn tối thiểu không quá " + MAX_AMOUNT + ".");
        }
        int used = existing == null ? 0 : existing.getUsedCount();
        if (v.getUsageLimit() <= 0) {
            errors.put("usageLimit", "Tổng lượt dùng phải lớn hơn 0.");
        } else if (v.getUsageLimit() < used) {
            errors.put("usageLimit", "Tổng lượt không được nhỏ hơn số lượt đã dùng (" + used + ").");
        }
        if (v.getPerUserLimit() < 1 || (v.getUsageLimit() > 0 && v.getPerUserLimit() > v.getUsageLimit())) {
            errors.put("perUserLimit", "Lượt mỗi khách từ 1 đến tổng lượt dùng.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        if (existing == null) {
            v.setId(voucherDAO.insert(v));
        } else {
            voucherDAO.update(v);
        }
    }

    /**
     * Admin bật hoặc tạm dừng voucher (voucher đã có người dùng thì không xóa được, chỉ tạm dừng). Trả trạng thái mới (true = đang bật).
     */
    public boolean toggleActive(int id) {
        Voucher v = voucherDAO.findById(id);
        if (v == null) {
            throw new ValidationException(null, "Voucher không tồn tại.");
        }
        voucherDAO.setActive(id, !v.isActive());
        return !v.isActive();
    }

    /**
     * Chỉ xóa khi chưa có lượt dùng và chưa nằm trong đơn nào (kể cả đơn đã hủy); ngược lại chỉ được tạm dừng.
     */
    public void delete(int id) {
        Voucher v = voucherDAO.findById(id);
        if (v == null) {
            throw new ValidationException(null, "Voucher không tồn tại.");
        }
        if (v.getUsedCount() > 0 || voucherDAO.countOrders(id) > 0) {
            throw new ValidationException(null, "Voucher " + v.getCode() + " đã có người dùng, chỉ có thể tạm dừng.");
        }
        voucherDAO.delete(id);
    }
}

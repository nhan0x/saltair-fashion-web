package com.fashionweb.service.shop;

import com.fashionweb.dao.shop.BannerDAO;
import com.fashionweb.exception.ValidationException;
import com.fashionweb.model.Banner;
import com.fashionweb.util.TextUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Banner trang chủ.
 *
 * <p>Trang chủ chỉ hiện banner đang bật, theo thứ tự sortOrder; Admin thêm, sửa, bật tắt, xóa.
 * <p>Luồng gọi: Servlet -> Service -> DAO -> PostgreSQL.
 */
public class BannerService {

    /** Trang trong web (/...) hoặc liên kết ngoài http(s)://, không khoảng trắng, không "//" đầu (tránh chuyển ra ngoài ngầm). */
    private static final Pattern LINK = Pattern.compile("(/(?!/)|https?://)\\S*");

    private final BannerDAO bannerDAO = new BannerDAO();

    /**
     * Banner đang bật, theo sortOrder (trang chủ).
     */
    public List<Banner> findActive() {
        return bannerDAO.findAll(true);
    }

    /**
     * Mọi banner (Admin).
     */
    public List<Banner> findAll() {
        return bannerDAO.findAll(false);
    }

    /**
     * id = 0 thêm, id > 0 sửa. Kiểm tra tiêu đề, thứ tự, ảnh và liên kết (chỉ trang trong web hoặc http(s)://, chặn
     * "//host" và javascript: để banner không thành đường dẫn độc hại). Sai thì ném ValidationException theo ô.
     */
    public void save(Banner b) {
        Map<String, String> errors = new LinkedHashMap<>();
        Banner existing = b.getId() > 0 ? bannerDAO.findById(b.getId()) : null;
        if (b.getId() > 0 && existing == null) {
            throw new ValidationException(null, "Banner không tồn tại.");
        }
        String title = TextUtil.trim(b.getTitle());
        b.setTitle(title);
        if (title.length() < 2 || title.length() > 120) {
            errors.put("title", "Tiêu đề cần từ 2 đến 120 ký tự.");
        }
        String link = TextUtil.trim(b.getLinkUrl());
        b.setLinkUrl(link.isEmpty() ? null : link);
        if (!link.isEmpty() && (link.length() > 255 || !LINK.matcher(link).matches())) {
            errors.put("linkUrl", "Liên kết bắt đầu bằng / (trang trong web) hoặc http(s)://, không có khoảng trắng.");
        }
        if (b.getSortOrder() < 1 || b.getSortOrder() > 99) {
            errors.put("sortOrder", "Thứ tự từ 1 đến 99.");
        }
        if (b.getImage() == null || b.getImage().isBlank()) {
            errors.put("imageFile", "Chọn ảnh banner.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        if (existing == null) {
            b.setId(bannerDAO.insert(b));
        } else {
            bannerDAO.update(b);
        }
    }

    /**
     * Bật hoặc tắt theo công tắc trong danh sách: tắt để ẩn banner tạm thời mà không phải xóa ảnh.
     */
    public void setActive(int id, boolean active) {
        require(id);
        bannerDAO.setActive(id, active);
    }

    /**
     * Banner theo id cho form sửa, null nếu không có.
     */
    public Banner findById(int id) {
        return bannerDAO.findById(id);
    }

    /**
     * Xóa hẳn.
     */
    public void delete(int id) {
        require(id);
        bannerDAO.delete(id);
    }

    /** Banner theo id; không có thì báo lỗi rõ ràng thay vì để thao tác sau âm thầm không làm gì. */
    private Banner require(int id) {
        Banner b = bannerDAO.findById(id);
        if (b == null) {
            throw new ValidationException(null, "Banner không tồn tại.");
        }
        return b;
    }
}

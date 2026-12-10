package com.fashionweb.controller.common;

import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.User;
import com.fashionweb.service.common.TextUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Hàm nhỏ dùng chung cho tầng Controller (Servlet, Filter): người dùng đang đăng nhập, giỏ của khách trong session,
 * thông báo flash, đọc tham số an toàn. Gom một chỗ thay cho các bản chép riêng trong từng Servlet.
 *
 * <p>Các hàm đọc tham số không bao giờ ném lỗi khi tham số bẩn (rỗng, sai định dạng, bị sửa tay trên URL) mà trả giá trị
 * mặc định, nên người dùng gõ bậy lên thanh địa chỉ cũng không ra trang lỗi 500.
 */
public final class WebUtil {

    private static final int MAX_TEXT = 100;

    // Lớp tiện ích chỉ có hàm static, không tạo đối tượng.
    private WebUtil() {
    }

    /** User trong session, null nếu chưa đăng nhập. Không tạo session mới chỉ để kiểm tra. */
    public static User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute(AppConstant.SESSION_USER) instanceof User u ? u : null;
    }

    /** Giỏ của khách chưa đăng nhập (Map variantId -> số lượng) trong session; chưa có thì tạo. */
    @SuppressWarnings("unchecked")
    public static Map<Integer, Integer> guestCart(HttpServletRequest req) {
        HttpSession session = req.getSession();
        if (session.getAttribute(AppConstant.SESSION_GUEST_CART) instanceof Map<?, ?> m) {
            return (Map<Integer, Integer>) m;
        }
        Map<Integer, Integer> lines = new LinkedHashMap<>();
        session.setAttribute(AppConstant.SESSION_GUEST_CART, lines);
        return lines;
    }

    /**
     * Giỏ của khách trong session nếu đang có, null nếu chưa có. Dùng lúc đăng nhập để gộp giỏ mà không tạo giỏ rỗng
     * thừa trong session.
     */
    @SuppressWarnings("unchecked")
    public static Map<Integer, Integer> guestCartIfPresent(HttpSession session) {
        return session.getAttribute(AppConstant.SESSION_GUEST_CART) instanceof Map<?, ?> m ? (Map<Integer, Integer>) m : null;
    }

    /** Thông báo hiện ở trang kế tiếp sau redirect (flash.jspf). type: success | error | info. */
    public static void flash(HttpServletRequest req, String message, String type) {
        HttpSession session = req.getSession();
        session.setAttribute("flashMessage", message);
        session.setAttribute("flashType", type);
    }

    /** Số nguyên từ tham số; rỗng hoặc sai định dạng thì trả fallback. */
    public static int parseInt(String s, int fallback) {
        try {
            return TextUtil.isBlank(s) ? fallback : Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Như parseInt nhưng cho số tiền (long): giá bán, giá trị voucher. */
    public static long parseLong(String s, long fallback) {
        try {
            return TextUtil.isBlank(s) ? fallback : Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Số nguyên dương (id trên URL), null nếu rỗng, sai định dạng hoặc &lt;= 0. */
    public static Integer positiveInt(String s) {
        int n = parseInt(s, 0);
        return n > 0 ? n : null;
    }

    /** Ô tìm kiếm, mã đơn: chuỗi đã trim, không null, cắt còn tối đa 100 ký tự để câu LIKE không nhận chuỗi quá dài. */
    public static String text(HttpServletRequest req, String name) {
        String v = TextUtil.trim(req.getParameter(name));
        return v.length() > MAX_TEXT ? v.substring(0, MAX_TEXT) : v;
    }

    /** Số trang từ tham số page, tối thiểu 1 (page=0, page=-5, page=abc đều thành trang 1). */
    public static int page(HttpServletRequest req) {
        return Math.max(1, parseInt(req.getParameter("page"), 1));
    }

    /**
     * Giá trị enum theo tên, không phân biệt hoa thường (?status=shipping), null nếu rỗng hoặc không hợp lệ.
     * Dùng Locale.ROOT để chữ "i" không bị đổi thành "İ" khi máy chủ đặt ngôn ngữ Thổ Nhĩ Kỳ.
     */
    public static <E extends Enum<E>> E enumValue(Class<E> type, String s) {
        if (TextUtil.isBlank(s)) {
            return null;
        }
        try {
            return Enum.valueOf(type, s.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}

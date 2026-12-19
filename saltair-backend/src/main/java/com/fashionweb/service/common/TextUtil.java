package com.fashionweb.service.common;

/**
 * Chuẩn hóa chuỗi người dùng nhập, dùng chung cho Service và Servlet (thuần Java, không phụ thuộc Servlet API).
 * Gom các hàm trim/emptyToNull trước đây chép riêng trong từng lớp.
 */
public final class TextUtil {

    // Lớp tiện ích chỉ có hàm static, không tạo đối tượng.
    private TextUtil() {
    }

    /** Bỏ khoảng trắng hai đầu; null thành "" để kiểm tra độ dài không cần lo NullPointerException. */
    public static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    /** Bỏ khoảng trắng hai đầu; rỗng hoặc chỉ có khoảng trắng thì thành null (cột tùy chọn lưu NULL thay vì ""). */
    public static String trimToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    /** Bỏ khoảng trắng, dấu chấm, gạch ngang và đổi +84 thành 0, để "0901 234 567" được chấp nhận. */
    public static String normalizePhone(String phone) {
        return trim(phone).replaceAll("[\\s.\\-]", "").replaceFirst("^\\+84", "0");
    }

    /** true khi null, rỗng hoặc chỉ có khoảng trắng. */
    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}

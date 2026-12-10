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

    /** true khi null, rỗng hoặc chỉ có khoảng trắng. */
    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}

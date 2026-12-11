package com.fashionweb.model.common;

/** Vai trò người dùng: quyết định trang được vào (AdminFilter) và trang chuyển tới sau khi đăng nhập. */
public enum Role {
    CUSTOMER("Khách hàng"),
    ADMIN("Quản trị viên");

    private final String label;

    /** Mỗi giá trị kèm nhãn tiếng Việt để JSP hiện thẳng, không phải tự đổi tên trong giao diện. */
    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

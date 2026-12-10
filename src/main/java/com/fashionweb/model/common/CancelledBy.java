package com.fashionweb.model.common;

/** Ai hủy đơn (cột orders.cancelled_by): khách hay Admin, để trang chi tiết đơn ghi rõ. */
public enum CancelledBy {
    CUSTOMER("Khách hàng"),
    ADMIN("Quản trị viên");

    private final String label;

    /** Mỗi giá trị kèm nhãn tiếng Việt để JSP hiện thẳng, không phải tự đổi tên trong giao diện. */
    CancelledBy(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

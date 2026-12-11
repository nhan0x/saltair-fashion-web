package com.fashionweb.model.common;

/** Đơn đã trả tiền chưa. Tách khỏi OrderStatus vì đơn chuyển khoản có thể đã trả mà chưa giao. */
public enum PaymentStatus {
    UNPAID("Chưa thanh toán"),
    PAID("Đã thanh toán");

    private final String label;

    /** Mỗi giá trị kèm nhãn tiếng Việt để JSP hiện thẳng, không phải tự đổi tên trong giao diện. */
    PaymentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

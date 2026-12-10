package com.fashionweb.model.common;

/** Cách thanh toán của đơn: COD (trả khi nhận hàng) hoặc chuyển khoản qua payOS. */
public enum PaymentMethod {
    COD("Thanh toán khi nhận hàng"),
    BANK_TRANSFER("Chuyển khoản ngân hàng (payOS)");

    private final String label;

    /** Mỗi giá trị kèm nhãn tiếng Việt để JSP hiện thẳng, không phải tự đổi tên trong giao diện. */
    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

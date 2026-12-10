package com.fashionweb.model.common;

/** Loại giảm giá của voucher: theo phần trăm hay số tiền cố định. */
public enum DiscountType {
    PERCENT("Phần trăm"),
    AMOUNT("Số tiền");

    private final String label;

    /** Mỗi giá trị kèm nhãn tiếng Việt để JSP hiện thẳng, không phải tự đổi tên trong giao diện. */
    DiscountType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

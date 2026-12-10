package com.fashionweb.model.common;

/** Luồng: PENDING -> SHIPPING -> COMPLETED, hoặc CANCELLED. */
public enum OrderStatus {
    PENDING("Chờ xác nhận", "pending"),
    SHIPPING("Đang giao", "shipping"),
    COMPLETED("Hoàn thành", "completed"),
    CANCELLED("Đã hủy", "cancelled");

    private final String label;
    private final String cssClass;

    /** Mỗi trạng thái kèm nhãn tiếng Việt và lớp CSS của nhãn màu, để mọi trang hiện trạng thái giống nhau. */
    OrderStatus(String label, String cssClass) {
        this.label = label;
        this.cssClass = cssClass;
    }

    public String getLabel() {
        return label;
    }

    /** Dùng làm hậu tố cho class CSS: badge--pending, badge--shipping... */
    public String getCssClass() {
        return cssClass;
    }
}

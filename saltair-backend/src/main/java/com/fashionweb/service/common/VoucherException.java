package com.fashionweb.service.common;

/** Voucher không dùng được. getMessage() là câu tiếng Việt hiện cho khách (ví dụ "Mã giảm giá đã hết hạn"). */
public class VoucherException extends Exception {

    /** message là câu tiếng Việt hiện thẳng cho khách ở trang thanh toán. */
    public VoucherException(String message) {
        super(message);
    }
}

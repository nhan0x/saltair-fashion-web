package com.fashionweb.service.common;

import java.util.Locale;

/** Định dạng tiền VNĐ dùng chung (thông báo lỗi voucher, chip lọc giá, mail đơn hàng, thanh thông báo). */
public final class MoneyUtil {

    // Lớp tiện ích chỉ có hàm static, không tạo đối tượng.
    private MoneyUtil() {
    }

    /** 300000 -> "300.000đ". Gom một chỗ để mọi nơi hiển thị tiền giống nhau (trước đây có 3 bản chép ở 3 lớp). */
    public static String format(long amount) {
        return String.format(Locale.ROOT, "%,d", amount).replace(',', '.') + "đ";
    }
}

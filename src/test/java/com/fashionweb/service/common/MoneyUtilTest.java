package com.fashionweb.service.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Test định dạng tiền VNĐ dùng chung cho mail đơn hàng, thông báo voucher, chip lọc giá. */
class MoneyUtilTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "0,        0đ",
            "999,      999đ",
            "30000,    30.000đ",
            "1250000,  1.250.000đ",
            "-50000,   -50.000đ",
    })
    @DisplayName("Dấu chấm ngăn cách hàng nghìn, kèm chữ đ")
    void format(long amount, String expected) {
        assertEquals(expected, MoneyUtil.format(amount));
    }
}

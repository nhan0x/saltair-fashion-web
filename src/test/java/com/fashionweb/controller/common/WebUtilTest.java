package com.fashionweb.controller.common;

import com.fashionweb.model.common.OrderStatus;
import com.fashionweb.model.common.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Test các hàm đọc tham số của WebUtil: tham số bẩn (rỗng, chữ, số âm, bị sửa tay trên URL) phải trả giá trị mặc định,
 * không được làm Servlet lỗi 500.
 */
class WebUtilTest {

    @ParameterizedTest(name = "parseInt(\"{0}\") = {1}")
    @CsvSource(value = {"12,12", " 7 ,7", "'',-1", "abc,-1", "1.5,-1", "99999999999,-1", "NULL,-1"}, nullValues = "NULL")
    @DisplayName("parseInt: sai định dạng hoặc tràn số thì trả fallback")
    void parseInt(String raw, int expected) {
        assertEquals(expected, WebUtil.parseInt(raw, -1));
    }

    @Test
    @DisplayName("parseLong: đọc được giá tiền lớn hơn int, sai thì fallback")
    void parseLong() {
        assertEquals(99_999_999_999L, WebUtil.parseLong("99999999999", 0));
        assertEquals(0, WebUtil.parseLong("1.000đ", 0));
        assertEquals(-1, WebUtil.parseLong(null, -1));
    }

    @Test
    @DisplayName("positiveInt: chỉ nhận số nguyên dương, còn lại là null")
    void positiveInt() {
        assertEquals(5, WebUtil.positiveInt("5"));
        assertNull(WebUtil.positiveInt("0"));
        assertNull(WebUtil.positiveInt("-3"));
        assertNull(WebUtil.positiveInt("x"));
        assertNull(WebUtil.positiveInt(null));
    }

    @Test
    @DisplayName("enumValue: không phân biệt hoa thường, giá trị lạ thì null")
    void enumValue() {
        assertEquals(OrderStatus.SHIPPING, WebUtil.enumValue(OrderStatus.class, " shipping "));
        assertEquals(Role.ADMIN, WebUtil.enumValue(Role.class, "ADMIN"));
        assertNull(WebUtil.enumValue(OrderStatus.class, "DELETED"));
        assertNull(WebUtil.enumValue(OrderStatus.class, ""));
        assertNull(WebUtil.enumValue(OrderStatus.class, null));
    }

    @Test
    @DisplayName("enumValue: máy chủ đặt ngôn ngữ Thổ Nhĩ Kỳ vẫn đọc đúng chữ i (nhờ Locale.ROOT)")
    void enumValueTurkishLocale() {
        Locale old = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals(OrderStatus.SHIPPING, WebUtil.enumValue(OrderStatus.class, "shipping"));
        } finally {
            Locale.setDefault(old);
        }
    }
}

package com.fashionweb.service.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test chuẩn hóa chuỗi người dùng nhập, dùng chung cho mọi Service và Servlet. */
class TextUtilTest {

    @Test
    @DisplayName("trim: null thành chuỗi rỗng, bỏ khoảng trắng hai đầu")
    void trim() {
        assertEquals("", TextUtil.trim(null));
        assertEquals("", TextUtil.trim("   "));
        assertEquals("Áo thun", TextUtil.trim("  Áo thun \t"));
    }

    @Test
    @DisplayName("trimToNull: rỗng hoặc toàn khoảng trắng thành null (cột tùy chọn lưu NULL)")
    void trimToNull() {
        assertNull(TextUtil.trimToNull(null));
        assertNull(TextUtil.trimToNull(""));
        assertNull(TextUtil.trimToNull(" \n "));
        assertEquals("Quận 1", TextUtil.trimToNull(" Quận 1 "));
    }

    @Test
    @DisplayName("isBlank: null, rỗng, toàn khoảng trắng đều là trống")
    void isBlank() {
        assertTrue(TextUtil.isBlank(null));
        assertTrue(TextUtil.isBlank(""));
        assertTrue(TextUtil.isBlank("  "));
        assertFalse(TextUtil.isBlank(" a "));
    }
}

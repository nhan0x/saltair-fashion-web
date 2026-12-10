package com.fashionweb.service.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test tạo slug (đường dẫn thân thiện) từ tên tiếng Việt có dấu. */
class SlugUtilTest {

    @ParameterizedTest(name = "\"{0}\" -> \"{1}\"")
    @CsvSource(delimiter = '|', value = {
            "Áo thun và Polo          | ao-thun-va-polo",
            "Áo nỉ và Hoodie          | ao-ni-va-hoodie",
            "Đầm Đỏ                   | dam-do",
            "Áo khoác gió Trường Sa   | ao-khoac-gio-truong-sa",
            "Xanh biển nhạt           | xanh-bien-nhat",
            "  Quần   jogger!!  2026  | quan-jogger-2026",
    })
    @DisplayName("Bỏ dấu, chữ thường, nối các cụm bằng một dấu gạch ngang")
    void toSlug(String text, String expected) {
        assertEquals(expected, SlugUtil.toSlug(text));
    }

    @Test
    @DisplayName("null hoặc chỉ có ký tự đặc biệt thì ra chuỗi rỗng")
    void emptyResult() {
        assertEquals("", SlugUtil.toSlug(null));
        assertEquals("", SlugUtil.toSlug("  --- !!! "));
    }

    @Test
    @DisplayName("Slug tạo ra luôn hợp lệ theo isValid")
    void generatedSlugIsValid() {
        assertTrue(SlugUtil.isValid(SlugUtil.toSlug("Áo sơ mi linen – tay ngắn")));
    }

    @ParameterizedTest(name = "\"{0}\" hợp lệ")
    @ValueSource(strings = {"ao-thun", "xanh-navy", "s", "2xl", "ao-thun-2026"})
    void validSlugs(String slug) {
        assertTrue(SlugUtil.isValid(slug));
    }

    @ParameterizedTest(name = "\"{0}\" không hợp lệ")
    @ValueSource(strings = {"", "Ao-thun", "ao--thun", "-ao", "ao-", "ao thun", "áo-thun", "ao_thun"})
    void invalidSlugs(String slug) {
        assertFalse(SlugUtil.isValid(slug));
    }

    @Test
    @DisplayName("null không hợp lệ")
    void nullIsInvalid() {
        assertFalse(SlugUtil.isValid(null));
    }
}

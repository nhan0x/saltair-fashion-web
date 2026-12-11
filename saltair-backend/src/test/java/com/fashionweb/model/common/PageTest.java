package com.fashionweb.model.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Test tính tổng số trang của Page (dùng cho mọi danh sách có phân trang, thẻ pagination.tag dựa vào giá trị này). */
class PageTest {

    private static Page<String> page(int page, int pageSize, long total) {
        return new Page<>(List.of(), page, pageSize, total);
    }

    @ParameterizedTest(name = "{0} dòng, {1} dòng/trang -> {2} trang")
    @CsvSource({
            "24, 12, 2",   // trang khách: 24 sản phẩm, 12 sản phẩm/trang
            "24, 10, 3",   // trang Admin: 10 dòng/trang, trang cuối có 4 dòng
            "20, 10, 2",   // chia hết thì không thừa trang
            "1,  10, 1",
            "0,  10, 1",   // không có dữ liệu vẫn có 1 trang (trang trống)
    })
    @DisplayName("Tổng số trang làm tròn lên, tối thiểu 1")
    void totalPages(long total, int pageSize, int expected) {
        assertEquals(expected, page(1, pageSize, total).getTotalPages());
    }

    @Test
    @DisplayName("pageSize không hợp lệ (0 hoặc âm) vẫn trả 1 trang, không chia cho 0")
    void invalidPageSize() {
        assertEquals(1, page(1, 0, 24).getTotalPages());
        assertEquals(1, page(1, -5, 24).getTotalPages());
    }

    @Test
    @DisplayName("Giữ nguyên dữ liệu trang được truyền vào")
    void keepsValues() {
        Page<String> p = new Page<>(List.of("a", "b"), 2, 10, 12);
        assertEquals(List.of("a", "b"), p.getItems());
        assertEquals(2, p.getPage());
        assertEquals(10, p.getPageSize());
        assertEquals(12, p.getTotalItems());
    }
}

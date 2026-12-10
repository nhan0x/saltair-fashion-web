package com.fashionweb.util;

import com.fashionweb.exception.DataAccessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test nhận diện lỗi trùng khóa UNIQUE (mã lỗi 1062 của MySQL). Service dựa vào hàm này để xử lý hai request
 * trùng nhau đến cùng lúc (gửi đánh giá hai lần, webhook payOS gửi lại), nên phải nhận ra cả khi lỗi đã bị DAO bọc lại.
 */
class DBContextTest {

    @Test
    @DisplayName("SQLException mã 1062 (Duplicate entry) là trùng khóa")
    void directUniqueViolation() {
        assertTrue(DBContext.isUniqueViolation(new SQLException("Duplicate entry", "23000", 1062)));
    }

    @Test
    @DisplayName("DAO bọc SQLException 1062 trong DataAccessException vẫn nhận ra")
    void wrappedUniqueViolation() {
        SQLException cause = new SQLException("Duplicate entry", "23000", 1062);
        assertTrue(DBContext.isUniqueViolation(new DataAccessException("Lỗi thêm đánh giá", cause)));
    }

    @Test
    @DisplayName("Lỗi SQL khác (khóa ngoại 1452 cùng SQLState 23000, vi phạm CHECK 3819, mất kết nối) không phải trùng khóa")
    void otherErrors() {
        assertFalse(DBContext.isUniqueViolation(new SQLException("foreign key", "23000", 1452)));
        assertFalse(DBContext.isUniqueViolation(new SQLException("check", "HY000", 3819)));
        assertFalse(DBContext.isUniqueViolation(new DataAccessException("x", new SQLException("conn", "08S01", 0))));
        assertFalse(DBContext.isUniqueViolation(new RuntimeException("không phải lỗi SQL")));
        assertFalse(DBContext.isUniqueViolation(null));
    }
}

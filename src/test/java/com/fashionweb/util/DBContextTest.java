package com.fashionweb.util;

import com.fashionweb.exception.DataAccessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test nhận diện lỗi trùng khóa UNIQUE (SQLState 23505 của PostgreSQL). Service dựa vào hàm này để xử lý hai request
 * trùng nhau đến cùng lúc (gửi đánh giá hai lần, webhook payOS gửi lại), nên phải nhận ra cả khi lỗi đã bị DAO bọc lại.
 */
class DBContextTest {

    @Test
    @DisplayName("SQLException 23505 là trùng khóa")
    void directUniqueViolation() {
        assertTrue(DBContext.isUniqueViolation(new SQLException("duplicate key", "23505")));
    }

    @Test
    @DisplayName("DAO bọc SQLException 23505 trong DataAccessException vẫn nhận ra")
    void wrappedUniqueViolation() {
        SQLException cause = new SQLException("duplicate key", "23505");
        assertTrue(DBContext.isUniqueViolation(new DataAccessException("Lỗi thêm đánh giá", cause)));
    }

    @Test
    @DisplayName("Lỗi SQL khác (vi phạm CHECK 23514, mất kết nối 08006) không phải trùng khóa")
    void otherErrors() {
        assertFalse(DBContext.isUniqueViolation(new SQLException("check", "23514")));
        assertFalse(DBContext.isUniqueViolation(new DataAccessException("x", new SQLException("conn", "08006"))));
        assertFalse(DBContext.isUniqueViolation(new RuntimeException("không phải lỗi SQL")));
        assertFalse(DBContext.isUniqueViolation(null));
    }
}

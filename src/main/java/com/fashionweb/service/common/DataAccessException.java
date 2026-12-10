package com.fashionweb.service.common;

/**
 * Lỗi khi làm việc với CSDL (bọc SQLException). DAO ném lỗi này để Service và Servlet
 * không phải khai báo throws SQLException. Tomcat sẽ hiện trang 500.
 */
public class DataAccessException extends RuntimeException {

    /** Bọc SQLException kèm câu mô tả thao tác đang làm, để log chỉ rõ lỗi ở đâu. */
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}

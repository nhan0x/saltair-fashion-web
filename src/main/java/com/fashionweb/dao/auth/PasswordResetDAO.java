package com.fashionweb.dao.auth;

import com.fashionweb.exception.DataAccessException;
import com.fashionweb.util.DBContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Truy vấn bảng password_reset_tokens. Chỉ lưu hash của token, không bao giờ lưu token gốc.
 * Thời gian hết hạn so sánh bằng NOW() của MySQL.
 */
public class PasswordResetDAO {

    /** Thêm token mới, hết hạn sau {@code minutes} phút. */
    public void insert(int userId, String tokenHash, int minutes) {
        String sql = "INSERT INTO password_reset_tokens (user_id, token_hash, expires_at) "
                + "VALUES (?, ?, DATE_ADD(NOW(), INTERVAL ? MINUTE))";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, tokenHash);
            ps.setInt(3, minutes);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tạo token đặt lại mật khẩu", e);
        }
    }

    /** Vô hiệu hóa mọi token còn dùng được của user (khi yêu cầu mới hoặc đã đặt lại xong). */
    public void invalidateAllForUser(int userId) {
        executeUpdate("UPDATE password_reset_tokens SET used_at = NOW() WHERE user_id = ? AND used_at IS NULL", userId);
    }

    /** true nếu token còn hiệu lực (chưa dùng, chưa hết hạn). */
    public boolean isValid(String tokenHash) {
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT 1 FROM password_reset_tokens WHERE token_hash = ? AND used_at IS NULL AND expires_at > NOW()")) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra token đặt lại mật khẩu", e);
        }
    }

    /**
     * Đánh dấu token đã dùng nếu nó còn hiệu lực, rồi trả user_id. Chỉ một yêu cầu thắng khi hai người cùng dùng một token
     * (UPDATE có điều kiện used_at IS NULL). Trả -1 nếu token không còn hiệu lực.
     */
    public int consume(String tokenHash) {
        try (Connection con = DBContext.getConnection()) {
            int claimed;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE password_reset_tokens SET used_at = NOW() "
                            + "WHERE token_hash = ? AND used_at IS NULL AND expires_at > NOW()")) {
                ps.setString(1, tokenHash);
                claimed = ps.executeUpdate();
            }
            if (claimed != 1) {
                return -1;
            }
            try (PreparedStatement ps = con.prepareStatement("SELECT user_id FROM password_reset_tokens WHERE token_hash = ?")) {
                ps.setString(1, tokenHash);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : -1;
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi dùng token đặt lại mật khẩu", e);
        }
    }

    private void executeUpdate(String sql, Object... params) {
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật token đặt lại mật khẩu", e);
        }
    }
}

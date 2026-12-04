package com.fashionweb.dao.auth;

import com.fashionweb.exception.DataAccessException;
import com.fashionweb.util.DBContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Lưu và kiểm tra token đặt lại mật khẩu ngay trên bảng users (reset_token_hash, reset_expires_at).
 * Chỉ lưu SHA-256 của token, không lưu token gốc. Thời gian hết hạn so sánh bằng NOW() của PostgreSQL.
 */
public class PasswordResetDAO {

    /** Lưu token mới cho user (ghi đè token cũ nếu có), hết hạn sau {@code minutes} phút. */
    public void insert(int userId, String tokenHash, int minutes) {
        String sql = "UPDATE users SET reset_token_hash = ?, reset_expires_at = NOW() + (? * INTERVAL '1 minute') WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            ps.setInt(2, minutes);
            ps.setInt(3, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tạo token đặt lại mật khẩu", e);
        }
    }

    /** Xóa token đặt lại mật khẩu hiện tại của user. */
    public void invalidateAllForUser(int userId) {
        String sql = "UPDATE users SET reset_token_hash = NULL, reset_expires_at = NULL WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật token đặt lại mật khẩu", e);
        }
    }

    /** true nếu token còn hiệu lực (tồn tại và chưa hết hạn). */
    public boolean isValid(String tokenHash) {
        String sql = "SELECT 1 FROM users WHERE reset_token_hash = ? AND reset_expires_at > NOW()";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra token đặt lại mật khẩu", e);
        }
    }

    /**
     * Xóa token nếu còn hiệu lực và trả về user_id bằng một câu UPDATE ... RETURNING id nguyên tử.
     * Trả -1 nếu token không tồn tại hoặc đã hết hạn.
     */
    public int consume(String tokenHash) {
        String sql = "UPDATE users SET reset_token_hash = NULL, reset_expires_at = NULL "
                + "WHERE reset_token_hash = ? AND reset_expires_at > NOW() RETURNING id";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi dùng token đặt lại mật khẩu", e);
        }
    }
}

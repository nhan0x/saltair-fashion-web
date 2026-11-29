-- V5: quên mật khẩu. Mỗi lần khách yêu cầu, ta tạo một token ngẫu nhiên, gửi qua mail và chỉ lưu SHA-256 của token
-- (không lưu token gốc). Token dùng được một lần (used_at) và hết hạn sau 30 phút (expires_at).
-- Thời gian hết hạn tính bằng NOW() của MySQL để không lệch múi giờ giữa Java và database.
CREATE TABLE password_reset_tokens (
  id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id     INT UNSIGNED NOT NULL,
  token_hash  CHAR(64)     NOT NULL,
  expires_at  DATETIME     NOT NULL,
  used_at     DATETIME     NULL,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE (token_hash),
  FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

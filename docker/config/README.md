# Cấu hình cho docker compose

Thư mục này được mount vào container tại `/config`. Ứng dụng đọc các file `*.properties` ở đây.

| File | Có sẵn? | Tác dụng |
|---|---|---|
| `db.properties` | Có (đã điền sẵn cho compose) | Kết nối PostgreSQL trong compose |
| `mail.properties` | Không (chứa mật khẩu) | Bật gửi mail. Sao chép từ `src/main/resources/mail.properties.example` rồi điền |
| `payment.properties` | Không (chứa khóa payOS) | Bật thanh toán chuyển khoản. Sao chép từ `payment.properties.example` |
| `cloudinary.properties` | Không (chứa khóa) | Bật upload ảnh lên Cloudinary. Sao chép từ `cloudinary.properties.example` |

File không có thì tính năng tương ứng tắt, ứng dụng vẫn chạy bình thường.
Ba file chứa mật khẩu nằm trong `.gitignore`, không bị đẩy lên GitHub.
Sau khi thêm hoặc sửa file, chạy lại: `docker compose restart app`.

# Tiến độ tạo sản phẩm

Mỗi phiên Claude nhận **lô đầu tiên còn "Chưa làm"**. Trước khi bắt đầu, đổi cột Trạng thái thành "Đang làm" và ghi tên phiên, giờ bắt đầu.
Làm xong thì đổi thành "Xong" và điền các cột còn lại. Chỉ chạy một phiên một lúc trong cùng thư mục repo (xem README).

| Lô | Sản phẩm | Trạng thái | Phiên | Bắt đầu | Ảnh đạt | Đã lên web | Bỏ qua (lý do) | PR |
|---|---|---|---|---|---|---|---|---|
| 01 | 10 | Xong | Antigravity (be0d5d7d) | 2026-11-10 07:54 | 10/10 | 10/10 | Không | |
| 02 | 10 | Xong | Antigravity (5159a883) | 2026-11-10 08:15 | 10/10 | 10/10 | Không | |
| 03 | 10 | Xong | Antigravity (5159a883) | 2026-11-10 08:15 | 10/10 | 10/10 | Không | |
| 04 | 10 | Xong | Antigravity (5159a883) | 2026-11-10 08:15 | 10/10 | 10/10 | Không | |
| 05 | 10 | Xong | Antigravity (5159a883) | 2026-11-10 08:15 | 10/10 | 10/10 | Không | |
| 06 | 10 | Xong | Antigravity (5159a883) | 2026-11-10 08:15 | 10/10 | 10/10 | Không | |

## Ghi chú các phiên

<!-- Mỗi phiên thêm vài dòng: công cụ tạo ảnh đã dùng, sản phẩm phải tạo lại nhiều lần, lỗi gặp phải. -->
- **Lô 01** (`Antigravity (be0d5d7d)`): Dùng công cụ tạo ảnh `image-generator` (Antigravity built-in image generation). Cả 10/10 ảnh đạt yêu cầu ngay lần đầu, đã gắn logo bằng `GanLogo.java` và đưa 10/10 sản phẩm lên web thành công (Cloudinary).
- **Lô 02 → Lô 06** (`Antigravity (5159a883)`): Tạo đủ 50/50 ảnh sản phẩm còn lại (`anh-goc/<slug>.png`), gắn logo bằng `GanLogo.java` sang `anh-da-gan-logo/<slug>.jpg` (đủ 60/60 ảnh), và dùng tài khoản Admin (`admin@saltair.vn`) qua `them_san_pham.py` đưa toàn bộ 50/50 sản phẩm mới lên web thành công (Cloudinary).

# Prompt dán cho mỗi phiên Claude Code

Mở một phiên Claude Code mới, thư mục làm việc là repo `saltair-fashion-web`, rồi dán nguyên khối dưới đây.
Chạy **lần lượt từng phiên**: phiên trước xong và mở PR thì mới mở phiên sau.

```text
Bạn làm một lô sản phẩm mới cho web Saltair theo quy trình trong thư mục prompt-gen-san-pham/ của repo này.

Đọc trước, theo thứ tự: prompt-gen-san-pham/README.md, prompt-gen-san-pham/TIEN-DO.md, prompt-gen-san-pham/PROMPT-ANH.md.

Việc cần làm:
1. Trong TIEN-DO.md, chọn lô đầu tiên có trạng thái "Chưa làm". Đổi thành "Đang làm", ghi tên phiên và giờ bắt đầu.
   Không còn lô nào "Chưa làm" thì báo tôi và dừng.
2. git checkout develop && git pull, rồi tạo nhánh content/lo-<số lô>.
3. Với từng sản phẩm của lô trong PROMPT-ANH.md: dùng công cụ tạo ảnh có trong phiên này để tạo ảnh từ đúng prompt đó,
   lưu vào prompt-gen-san-pham/anh-goc/<slug>.png. Mở ảnh ra xem (công cụ Read) và kiểm tra theo mục "Kiểm tra ảnh";
   lỗi thì tạo lại, tối đa 3 lần, vẫn lỗi thì bỏ qua và ghi lý do.
   Nếu phiên này không có công cụ tạo ảnh nào: dừng ở đây, nói rõ là không tạo được ảnh và liệt kê các file ảnh tôi cần
   tự tạo (tên file, prompt). Không được lấy ảnh từ web khác hay ảnh của thương hiệu khác.
4. Gắn logo: java prompt-gen-san-pham/cong-cu/GanLogo.java prompt-gen-san-pham/anh-goc prompt-gen-san-pham/anh-da-gan-logo
   Mở 2 đến 3 ảnh kết quả ra xem logo nằm đúng góc dưới phải, ảnh vuông, nền xám nhạt.
5. Kiểm tra web đang chạy: curl -s -o /dev/null -w '%{http_code}' http://localhost:8080/saltair/home phải ra 200.
   Không chạy thì báo tôi bật Tomcat, đợi tôi trả lời rồi mới làm tiếp.
   Chạy: python3 prompt-gen-san-pham/cong-cu/them_san_pham.py --lo <số lô> --thu, rồi bỏ --thu để thêm thật.
   Mật khẩu Admin: hỏi tôi nhập vào terminal hoặc đặt biến SALTAIR_ADMIN_PASSWORD; không ghi mật khẩu vào file hay commit.
6. Mở http://localhost:8080/saltair/products xem vài sản phẩm mới đã hiện, đúng ảnh có logo.
7. Cập nhật TIEN-DO.md: trạng thái "Xong", số ảnh đạt, số sản phẩm đã lên web, sản phẩm bỏ qua và lý do, ghi chú công cụ tạo ảnh đã dùng.
8. Commit prompt-gen-san-pham/anh-da-gan-logo/, san-pham-moi.csv, TIEN-DO.md (không commit anh-goc/), push nhánh,
   mở PR vào develop. Không tự merge.
9. Báo lại cho tôi: lô số mấy, bao nhiêu sản phẩm đã lên web, sản phẩm nào bỏ qua, link PR.
```

## Sau khi các lô xong

- Merge lần lượt các PR `content/lo-XX` vào `develop`.
- Thành viên khác muốn có 60 sản phẩm trên máy mình: pull `develop`, bật web, chạy bước 5 cho từng lô (`--lo 01` đến `--lo 06`).
  Ảnh đã có sẵn trong `anh-da-gan-logo/`, không cần tạo lại.

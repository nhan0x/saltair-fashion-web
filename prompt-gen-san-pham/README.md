# Prompt gen sản phẩm

Thư mục này dùng để thêm **60 sản phẩm mới** cho web Saltair, kèm ảnh có logo thương hiệu. Việc chia thành **6 lô, mỗi lô 10 sản phẩm**,
để nhiều phiên Claude Code chạy luân phiên: mỗi phiên nhận một lô, tạo ảnh, gắn logo, đưa lên web rồi đánh dấu xong.

Prompt dán cho mỗi phiên Claude nằm ở [`PROMPT-CHO-CLAUDE.md`](PROMPT-CHO-CLAUDE.md).

## Thư mục có gì

| File, thư mục | Dùng để |
|---|---|
| `san-pham-moi.csv` | Danh sách 60 sản phẩm: lô, slug, tên, danh mục, giá, màu, tồn mỗi biến thể, nổi bật, mô tả tiếng Việt, mô tả tiếng Anh cho ảnh, trạng thái |
| `PROMPT-ANH.md` | Prompt tạo ảnh cho từng sản phẩm (sinh từ CSV), phong cách chung, cách kiểm tra ảnh |
| `PROMPT-ANH-BO-4.md` | Bộ 4 ảnh dọc 2:3 cho khung ảnh trang chi tiết của cả 84 sản phẩm (sinh từ hai CSV): 2 ảnh sản phẩm, 2 ảnh người mẫu mặc |
| `PROMPT-BANNER.md` | Prompt banner trang chủ, ảnh danh mục, ảnh câu chuyện thương hiệu |
| `PROMPT-CHO-CLAUDE.md` | Prompt dán vào một phiên Claude Code mới để nó làm trọn một lô |
| `TIEN-DO.md` | Bảng tiến độ 6 lô: phiên nào đang làm lô nào, lô nào xong |
| `anh-goc/` | Ảnh gốc do công cụ tạo ảnh sinh ra, tên `<slug>.png` hoặc `.jpg` (không commit, file lớn) |
| `anh-da-gan-logo/` | Ảnh cuối: vuông 1200x1200, nền `#EDEDED`, logo Saltair góc dưới phải, tên `<slug>.jpg` (có commit) |
| `cong-cu/GanLogo.java` | Gắn logo, đưa ảnh về khổ chuẩn. Chạy bằng Java 17, không cần thư viện |
| `cong-cu/them_san_pham.py` | Đưa một lô lên web đang chạy qua trang Admin (ảnh lên Cloudinary nếu đã cấu hình) |
| `cong-cu/sinh_prompt_anh.py` | Sinh lại `PROMPT-ANH.md` và `PROMPT-ANH-BO-4.md` khi sửa CSV |

## Quy trình một lô

1. **Nhận lô**: mở `TIEN-DO.md`, chọn lô đầu tiên có trạng thái "Chưa làm", đổi thành "Đang làm" kèm tên phiên và giờ bắt đầu.
2. **Tạo nhánh**: `git checkout develop && git pull`, rồi `git checkout -b content/lo-XX`.
3. **Tạo ảnh**: với từng sản phẩm của lô trong `PROMPT-ANH.md`, đưa prompt vào công cụ tạo ảnh, lưu thành `anh-goc/<slug>.png`.
4. **Kiểm tra ảnh**: mở từng ảnh xem theo mục "Kiểm tra ảnh" trong `PROMPT-ANH.md`; ảnh lỗi thì tạo lại, tối đa 3 lần.
5. **Gắn logo**:
   ```bash
   java prompt-gen-san-pham/cong-cu/GanLogo.java prompt-gen-san-pham/anh-goc prompt-gen-san-pham/anh-da-gan-logo
   ```
   Ảnh WebP hoặc HEIC thì đổi sang PNG trước: `sips -s format png anh.webp --out anh.png`.
6. **Đưa lên web** (web đang chạy, ví dụ Tomcat trong IntelliJ ở `http://localhost:8080/saltair`):
   ```bash
   python3 prompt-gen-san-pham/cong-cu/them_san_pham.py --lo XX --thu
   python3 prompt-gen-san-pham/cong-cu/them_san_pham.py --lo XX
   ```
   Lệnh đầu chỉ kiểm tra, lệnh sau mới thêm. Script hỏi mật khẩu Admin (hoặc đọc biến môi trường `SALTAIR_ADMIN_PASSWORD`).
   Sản phẩm thêm xong được đánh dấu `done` trong CSV; chạy lại không tạo trùng.
7. **Đánh dấu xong**: cập nhật `TIEN-DO.md` (số ảnh đạt, số sản phẩm đã lên web, sản phẩm bỏ qua và lý do).
8. **Commit, PR**: commit `anh-da-gan-logo/`, `san-pham-moi.csv`, `TIEN-DO.md` vào nhánh `content/lo-XX`, push và mở PR vào `develop`.

## Bộ 4 ảnh cho trang chi tiết và banner

Trang chi tiết hiện khung ảnh lưới 2 cột, mỗi sản phẩm 4 ô: 2 ảnh sản phẩm rồi 2 ảnh người mẫu mặc.

1. Mở `PROMPT-ANH-BO-4.md`, tìm sản phẩm theo slug. Tạo **ảnh 1 trước**, rồi dùng ảnh 1 làm ảnh tham chiếu khi tạo ảnh 2, 3, 4
   để món đồ giống nhau giữa các ảnh.
2. Lưu ảnh gốc vào `anh-goc/bo-4/<slug>-1.png` đến `<slug>-4.png`, kiểm tra theo mục "Kiểm tra ảnh" trong file prompt.
3. Bộ ảnh này khổ dọc 2:3 và **không gắn logo**: `GanLogo.java` đưa ảnh về khổ vuông nên chỉ dùng cho ảnh chính.
   Đổi sang JPG rồi dùng: `sips -s format jpeg -Z 1800 anh.png --out <slug>-1.jpg`.
4. Banner: làm theo `PROMPT-BANNER.md`, lưu vào `src/main/webapp/assets/images/banners/` đúng tên file ghi trong đó.

## Lưu ý quan trọng

- **Claude không tự vẽ ảnh được.** Bước 3 cần một công cụ tạo ảnh có trong phiên (ví dụ connector Canva hoặc Figma có chức năng tạo ảnh).
  Phiên nào không có công cụ tạo ảnh thì dừng ở bước 3 và báo người dùng. Người dùng tự tạo ảnh bằng ChatGPT, Gemini...
  với đúng prompt trong `PROMPT-ANH.md`, lưu vào `anh-goc/<slug>.png`, rồi bảo phiên Claude làm tiếp từ bước 4.
- **Chạy lần lượt từng phiên trong cùng thư mục repo này**, không chạy hai phiên cùng lúc: hai phiên cùng đổi nhánh git sẽ ghi đè việc của nhau.
  Muốn chạy song song thì mỗi phiên phải dùng một worktree riêng (`git worktree add ../saltair-lo-02 develop`).
- Ảnh chỉ thể hiện **màu chính**. Các màu còn lại của sản phẩm vẫn chọn được ở trang chi tiết và dùng chung ảnh.
- Mỗi biến thể (màu x size) có tồn kho bằng cột `stock_each`; sửa CSV trước khi đưa lên nếu muốn khác.
- Không dùng ảnh của thương hiệu khác hay ảnh lấy từ web khác. Chỉ dùng ảnh tự tạo, hoặc ảnh có giấy phép cho phép dùng (Unsplash, Pexels).
- Dữ liệu được thêm vào DB của máy đang chạy web. Máy khác muốn có thì chạy lại bước 6 trên máy đó; ảnh đã nằm sẵn trong `anh-da-gan-logo/`.

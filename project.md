# Fashion Web - JAV102

Website thương mại điện tử bán quần áo thời trang. Đồ án môn Java 1 (FPT Polytechnic), nhóm 3 người. Scale nhỏ, ưu tiên chạy ổn định.

## Kiến trúc

- Ứng dụng web **Java Servlet/JSP thuần**, mô hình **MVC + DAO + Service**, render phía server.
- **Một codebase duy nhất** (một project Maven), không tách Frontend/Backend, không dùng Spring Boot.

## Thương hiệu và phạm vi sản phẩm

- Thương hiệu giả: **Saltair**. Đồ basic phong cách biển, thoải mái, **unisex**. Khẩu hiệu gợi ý: "Đồ basic cho những ngày nắng".
- Dự án chỉ để học và thi, không dùng thương hiệu thật.
- Khoảng **24 sản phẩm**, **4 danh mục**:

| Danh mục | Sản phẩm mẫu |
|---|---|
| Áo thun và Polo | Thun cổ tròn, thun oversize, thun kẻ sọc ngang, polo, áo ba lỗ, thun dài tay |
| Áo nỉ và Hoodie | Hoodie, nỉ cổ tròn, hoodie zip, áo len mỏng, nỉ cổ lọ |
| Áo khoác | Áo khoác gió, bomber, áo khoác jeans, áo khoác linen, áo khoác dù |
| Quần | Short, quần ống suông, jogger, kaki, short biển, quần linen |

- **Màu** (6): trắng ngà, đen, xanh navy, xanh biển nhạt, xám, be cát.
- **Size** (4): S, M, L, XL.
- **Giá tham khảo**: áo thun 199.000 đến 349.000đ, hoodie và nỉ 399.000 đến 599.000đ, áo khoác 499.000 đến 899.000đ, quần 299.000 đến 549.000đ.
- Mỗi sản phẩm có 2 đến 3 màu. Dữ liệu mẫu nằm ở `sql/saltair.sql`, không nhập tay.
- Không có danh mục phụ kiện.
- Danh sách đầy đủ 24 sản phẩm (giá, màu) nằm trong `sql/saltair.sql`.
- Ảnh sản phẩm, banner, danh mục đã tạo và gắn logo Saltair xong, nằm ở `src/main/webapp/assets/images/` (`products/`, `banners/`, `categories/`).

**Ảnh sản phẩm**
- 1 ảnh chính cho mỗi sản phẩm, nền trơn sáng, chỉ có sản phẩm (không người mẫu), không logo, không chữ. Màu hiển thị bằng ô chọn màu (swatch).
- Nguồn ảnh: ảnh do ChatGPT tạo, hoặc ảnh stock miễn phí bản quyền (Unsplash, Pexels, Pixabay) và phải đọc giấy phép. **Không dùng ảnh lấy từ web bán hàng của hãng khác.**
- Logo Saltair đã được gắn sẵn vào ảnh sản phẩm.
- Ảnh banner: lifestyle bãi biển sáng, khoảng 2 đến 3 ảnh.

## Phong cách giao diện

Tham khảo phong cách của template A-dam (light, airy, flat). **Chỉ mượn phong cách**, không dùng logo, ảnh hay câu chữ của họ.


**Màu**
- Nền trang `#ffffff`; ô ảnh, thẻ sản phẩm, hộp thông tin `#f4f4f4`
- Chữ chính và nút `#000e1f` (navy đậm), chữ phụ 60% của chữ chính
- Viền mảnh `#e6e7e9`, đường kẻ `#dcdddf`
- Màu nhấn `#0000c5` (xanh cobalt): thanh thông báo trên cùng và ngôi sao đánh giá
- Màu chức năng (lỗi, thành công, chờ xác nhận) chỉ dùng cho trạng thái

**Chữ**
- **Manrope** (Google Fonts, đủ dấu tiếng Việt), thay cho GT Walsheim vì là font trả phí. Chọn bằng cách đo độ rộng 11 chuỗi mẫu: sai lệch trung bình 2,3% so với font gốc
- Nội dung 15px/21px. Tiêu đề khối 37,6px, đậm 700. Tiêu đề lớn 57,6px, đậm 800, `letter-spacing: -2.3px`

**Hình khối**
- Nút, ô nhập, nhãn: `border-radius: 30px` (pill). Nút chính nền `#000e1f`, chữ trắng
- Thẻ sản phẩm: nền trắng, **không viền, không bo, không đổ bóng**
- Toàn site **không dùng box-shadow**

**Bố cục**
- Banner hero cao khoảng 610px, tràn ngang; lề hai bên nội dung 48px
- Trang danh mục: lưới 4 cột tràn rộng, khoảng cách 12px (2 cột trên điện thoại). Trang chủ: băng chuyền cuộn ngang khoảng 5 thẻ
- Điểm ngắt responsive: 990px và 750px
- Menu một hàng: liên kết bên trái, logo giữa, tìm kiếm, tài khoản, giỏ hàng bên phải; header dính trên cùng, thu nhỏ khi cuộn

**Trang chủ**: thanh thông báo -> menu (đè lên hero) -> banner -> dải 4 lợi ích -> hàng mới về -> khối chữ nền navy -> 2 thẻ ảnh lớn -> khối danh mục (2 nhóm, mỗi nhóm 3 ô) -> sản phẩm nổi bật -> bán chạy -> đánh giá khách hàng -> blog -> khối ưu đãi WELCOME10 -> footer. Mục nào không có dữ liệu thì ẩn.

**Không làm theo template**: chọn tiền tệ, ngôn ngữ, đăng ký định kỳ, tích điểm, hộp bật lên đăng ký email, huy hiệu đánh giá bên thứ ba.

**Hiệu ứng**: bám trang gốc (hover 0.2s, gạch chân liên kết chạy, menu thả xuống 0.15s, header thu nhỏ, băng chuyền); các hiệu ứng thêm ngoài trang gốc được đánh dấu `[EXTRA]` trong CSS/JS (hiện dần khi cuộn, hero zoom nhẹ, đếm số ở dashboard).

File CSS dùng chung: `webapp/assets/css/style.css` (khách hàng) và `admin.css` (quản trị); CSS riêng từng nhóm trang nằm ở `assets/css/pages/`. JS dùng chung: `assets/js/app.js` (kích hoạt bằng thuộc tính `data-*`).

## Trạng thái code

- Mọi Servlet lấy dữ liệu thật qua Service -> DAO -> PostgreSQL. Package `mock` và `DevPreviewFilter` đã xóa (#27).
- Chế độ demo (`demoMode`, `data-demo`) và mã giả lập đã bỏ.
- Trang nào cần dữ liệu gì: đọc comment đầu mỗi file JSP (route, thuộc tính request) và Javadoc của Servlet tương ứng (các `action` của form).
- Ảnh do Admin tải lên (danh mục, sản phẩm, banner, ảnh bìa blog) đi qua `util/ImageUploadUtil`:
  - Có `src/main/resources/cloudinary.properties` (sao chép từ `cloudinary.properties.example`, điền `cloud_name`, `api_key`, `api_secret`; file này không commit): ảnh lên Cloudinary, DB lưu URL https đã kèm thu nhỏ và nén, ảnh thumb sản phẩm 600px.
  - Không có: ảnh lưu vào `assets/images/...` của bản đang chạy, deploy lại sạch thì mất ảnh đã tải lên.
- Cách chạy: Java 17, Tomcat 11 (Jakarta), PostgreSQL 16. Build bằng Maven (`mvn package`), deploy `target/saltair.war`, mở `/saltair/home`.
- File cấu hình nằm ở `src/main/resources/`, sao chép từ file `.example` cùng tên. Không commit file thật.

| File | Bắt buộc | Dùng cho | Khi thiếu |
|---|---|---|---|
| `db.properties` | Có | Kết nối PostgreSQL | Không kết nối được database |
| `mail.properties` | Không | Mail: quên mật khẩu, báo đăng nhập trang quản trị, cảm ơn đặt hàng | Không gửi được mail, chỉ ghi log cảnh báo. `auth.devCode=true` thì chỉ ghi log, không gửi |
| `cloudinary.properties` | Không | Lưu ảnh tải lên | Ảnh lưu trong bản web đang chạy |
| `payment.properties` | Không | Chuyển khoản qua payOS | Khách chỉ thấy COD, webhook từ chối mọi yêu cầu |

- Database: tạo database `saltair` rồi chạy `sql/saltair.sql` (tạo 15 bảng, nạp dữ liệu mẫu). Chạy bằng Docker thì PostgreSQL tự chạy script này ở lần đầu. Script xóa bảng cũ trước khi tạo, nên **chạy lại là mất dữ liệu**; máy chủ đang chạy thật thì đổi bảng bằng câu `ALTER` sau khi sao lưu.
- Tài khoản demo: xem phần chú thích "DỮ LIỆU MẪU" trong `sql/saltair.sql`.
- Kiểm thử: `mvn test` (JUnit 5, trong `src/test/java`, không cần database): thanh toán (payOS, chữ ký, cấu hình, mã QR), mail cảm ơn đặt hàng, tính giảm giá và phí ship, đăng ký (hồi quy BUG-S01), chuẩn hóa email và quy tắc mật khẩu, băm mật khẩu, slug, phân trang, trạng thái voucher, thống kê sao, đọc tham số an toàn, nhận diện lỗi trùng khóa.
- Kiểm thử giao diện: `mvn test -Pui` (Selenium + TestNG, gói `src/test/java/com/fashionweb/ui`), cần Saltair và Mailpit chạy bằng `docker-compose.test.yml` (xem README).

## Phân quyền (Roles)

Hệ thống có **3 role**:

| Role | Mã | Ghi chú |
|---|---|---|
| Guest | (không lưu DB) | Chưa đăng nhập. Xem trang công khai, dùng giỏ hàng, đặt hàng, đăng ký, đăng nhập. |
| Customer | `CUSTOMER` | Khách hàng đã đăng nhập, mua sắm. |
| Admin | `ADMIN` | Quản trị hệ thống. |

Cột `role` trong bảng user chỉ lưu `CUSTOMER` hoặc `ADMIN`.

## Chức năng theo role (ĐÃ CHỐT, tất cả đều phải làm)

### 1. GUEST (chưa đăng nhập)

- Xem trang chủ: banner, sản phẩm mới, sản phẩm nổi bật
- Xem danh sách sản phẩm có phân trang
- Lọc theo danh mục, khoảng giá, màu và size
- Sắp xếp theo mới nhất, giá tăng, giá giảm, bán chạy, đánh giá
- Tìm kiếm theo tên, có khung tìm kiếm nhanh gợi ý sản phẩm và danh mục
- Xem chi tiết sản phẩm: ảnh, mô tả, giá, màu, size, tồn kho, đánh giá
- Xem blog và trang giới thiệu
- Đăng ký bằng họ tên và tài khoản Gmail (`@gmail.com`). Hệ thống gửi link tới email để khách tự đặt mật khẩu (link hết hạn sau 30 phút, dùng một lần); chưa đặt mật khẩu thì chưa đăng nhập được. Đăng nhập bằng email và mật khẩu
- Quên mật khẩu: nhập email để nhận link đặt lại mật khẩu qua mail, link hết hạn sau 30 phút và chỉ dùng được một lần
- Giỏ hàng lưu trong session, đăng nhập thì gộp vào giỏ của tài khoản
- Đặt hàng không cần đăng nhập: bắt buộc nhập email và địa chỉ. Đơn gắn vào tài khoản của email đó (chưa có thì tạo tài khoản chưa có mật khẩu). Không dùng được email của Admin. Trang kết quả đơn chỉ mở được trong phiên vừa đặt
- Muốn xem lại đơn: đăng ký bằng đúng email đã đặt hàng, rồi đặt mật khẩu bằng link gửi tới email đó. Chỉ chủ hộp thư mới đặt được mật khẩu, nên người khác biết email cũng không xem được đơn (đã sửa BUG-S01)

### 2. CUSTOMER

Có mọi quyền xem của Guest, cộng thêm:

- Đăng xuất
- Xem và sửa profile (họ tên, SĐT; email không sửa được)
- Đổi mật khẩu
- Sổ địa chỉ giao hàng: thêm, sửa, xóa, đặt mặc định
- Giỏ hàng: thêm sản phẩm theo màu và size, tăng giảm số lượng, xóa, kiểm tra tồn kho
- Danh sách yêu thích: thêm, bỏ, xem
- Đặt hàng: chọn địa chỉ giao, ghi chú, thanh toán COD hoặc chuyển khoản qua payOS
- Nhập mã giảm giá khi đặt hàng
- Xem lịch sử đơn hàng, lọc theo trạng thái
- Xem chi tiết đơn
- Hủy đơn khi đơn còn "Chờ xác nhận" và chưa thanh toán chuyển khoản, bắt buộc ghi lý do
- Xác nhận "Đã nhận hàng" khi đơn đang giao
- Đánh giá sao và bình luận sản phẩm, chỉ khi đơn đã hoàn thành (mỗi sản phẩm một đánh giá)
- Sửa hoặc xóa đánh giá của mình

### 3. ADMIN

- Đăng nhập chung form `/login` với khách (`/admin/login` chuyển về `/login`). Phiên hết hạn sau 30 phút không thao tác, mỗi lần đăng nhập có mail báo
- **Sản phẩm**: xem danh sách, tìm theo tên, lọc theo danh mục, thêm, sửa, xóa mềm, khôi phục. Mỗi sản phẩm gắn biến thể (màu + size) và số lượng tồn
- **Danh mục**: thêm, sửa, xóa mềm, khôi phục
- **Màu và Size**: thêm, sửa, xóa mềm (bị chặn nếu đang có trong biến thể sản phẩm)
- **Đơn hàng**: xem danh sách, tìm theo tên khách hoặc mã đơn, lọc theo trạng thái và thanh toán, xem chi tiết, cập nhật trạng thái (Đang giao, Hoàn thành), hủy đơn kèm lý do
- **Người dùng**: xem danh sách, tìm theo email hoặc họ tên, lọc theo role, xem số đơn của từng người (màn hình chỉ để xem, không khóa tài khoản hay đổi role)
- **Banner**: thêm, sửa, xóa, bật hoặc tắt hiển thị, sắp xếp thứ tự
- **Blog**: thêm, sửa, xóa, ẩn hoặc hiện bài viết
- **Mã giảm giá (voucher)**: thêm, sửa, vô hiệu hóa, xem số lần đã dùng, chọn danh mục áp dụng (xem mục "Quy tắc voucher và phí ship")
- **Bình luận**: xem theo sản phẩm, ẩn hoặc hiện bình luận
- **Thống kê**: tổng đơn, tổng doanh thu, lọc theo ngày bắt đầu và ngày kết thúc, top sản phẩm bán chạy
- **Thùng rác chung**: khôi phục dữ liệu đã xóa mềm

### Không làm

Role Staff và Marketing, cổng thanh toán VNPay và MoMo, hoàn tiền tự động, đăng nhập Google, quản lý nhập kho riêng, đổi trả hàng, export Excel, log thao tác, màn hình Admin để cấu hình phí ship (phí ship là hằng số cố định trong code).

## Trạng thái đơn hàng

`Chờ xác nhận -> Đang giao -> Hoàn thành`, và nhánh `Đã hủy`.

- Customer chỉ hủy được khi đơn là "Chờ xác nhận" và chưa thanh toán. Admin hủy được đơn "Chờ xác nhận" hoặc "Đang giao".
- Khi đặt hàng, trừ tồn kho. Khi hủy đơn, cộng trả lại.
- Chỉ đơn "Hoàn thành" mới được đánh giá.
- Đơn chuyển sang "Hoàn thành" thì được đánh dấu đã thanh toán.

## Thanh toán

Hai hình thức: `COD` (mặc định) và `BANK_TRANSFER` (chuyển khoản qua payOS). Chuyển khoản chỉ hiện khi `payment.properties` có đủ 3 khóa. Trạng thái thanh toán (`UNPAID`, `PAID`) tách riêng với trạng thái đơn.

- Đặt hàng xong, khách chuyển khoản được đưa sang `/order-pay`: trang của Saltair hiện mã QR (vẽ trên server bằng ZXing) và thông tin tài khoản nhận tiền. Link thanh toán do `service/order/PayOSClient` tạo qua API payOS.
- Đặt hàng thành công thì khách nhận mail cảm ơn (mã đơn, sản phẩm, tổng tiền, địa chỉ giao) qua SMTP Gmail, do `service/order/OrderMailService` gửi. Đơn COD gửi ngay sau khi đặt; đơn chuyển khoản gửi khi tiền về và đơn được đánh dấu đã thanh toán. Mail gửi tới email của tài khoản sở hữu đơn (khách vãng lai: email nhập lúc đặt).
- Biết tiền đã về bằng hai cách: webhook `POST /api/payment/payos` (kiểm tra chữ ký bằng Checksum Key) hoặc web tự hỏi payOS. Cách thứ hai giúp chạy được trên máy cá nhân, nơi webhook không gọi tới được.
- Mã giao dịch được ghi ngay trong bảng `orders` (cột `payment_tx_id` có ràng buộc UNIQUE; cột `payment_attempts` đếm số lần tạo link vì payOS không cho dùng lại mã của link đã hủy). Cùng một giao dịch gửi lại chỉ xử lý một lần.
- Chỉ đánh dấu đã thanh toán khi khớp đơn chuyển khoản chưa hủy, chưa thanh toán và đủ tiền. Trường hợp đơn đã hủy hoặc chuyển dư phải hoàn tiền thủ công.
- Khách bấm "Hủy thanh toán" thì chỉ hủy link ở payOS, đơn vẫn giữ để thanh toán lại.
- Cập nhật trạng thái ở trang Admin **không kiểm tra** đơn chuyển khoản đã trả tiền hay chưa, Admin cần tự xem trước khi giao.

## Quy tắc voucher và phí ship

**Thông tin một voucher**
- Mã: duy nhất, viết hoa, không dấu, không sửa sau khi tạo (ví dụ `SALE10`).
- Loại giảm: `PERCENT` (1 đến 100) hoặc `AMOUNT` (số tiền > 0).
- Giảm tối đa: chỉ dùng cho `PERCENT`, có thể để trống (không giới hạn).
- Đơn tối thiểu: tổng tiền hàng của cả đơn phải từ mức này trở lên (có thể bằng 0).
- Ngày bắt đầu, ngày kết thúc.
- Tổng lượt dùng của voucher.
- Số lần mỗi khách được dùng (Admin đặt, mặc định 1).
- Danh mục áp dụng: Admin chọn một danh mục, hoặc để trống để áp dụng cho mọi danh mục.
- Trạng thái: hoạt động hoặc vô hiệu hóa.

**Quy tắc áp dụng**
- Mỗi đơn dùng tối đa 1 voucher.
- Voucher có danh mục áp dụng: chỉ dùng được khi đơn có ít nhất 1 sản phẩm thuộc danh mục đó.
- Khi hợp lệ, giảm giá tính trên **tổng tiền hàng của cả đơn** (không chỉ riêng sản phẩm thuộc danh mục).
- `PERCENT`: giảm = tiền hàng x % (không vượt "giảm tối đa" nếu có). `AMOUNT`: giảm = số tiền cố định. Giảm giá không vượt quá tiền hàng.

**Phí ship**
- Mỗi đơn có phí ship cố định **30.000đ**, đặt thành hằng số trong package `constant` (không lưu DB, Admin không cấu hình).
- Đơn dùng voucher hợp lệ thì **phí ship bằng 0**.
- `tổng thanh toán = tiền hàng - giảm giá + phí ship`.

**Kiểm tra khi khách nhập mã** (báo lỗi theo thứ tự)
1. Mã không tồn tại
2. Voucher bị vô hiệu hóa
3. Chưa đến hạn hoặc đã quá hạn
4. Hết tổng lượt dùng
5. Khách đã dùng đủ số lần cho phép
6. Chưa đạt đơn tối thiểu
7. Đơn không có sản phẩm thuộc danh mục áp dụng

**Vòng đời lượt dùng**
- Tăng lượt dùng khi đặt hàng thành công.
- Đơn bị hủy (do khách hoặc Admin) thì trả lại lượt dùng.
- Đơn lưu sẵn mã voucher, số tiền được giảm và phí ship tại thời điểm đặt, sửa voucher sau này không đổi đơn cũ.
- Số lần khách đã dùng một voucher = số đơn của khách có mã đó và chưa bị hủy (không cần bảng riêng).

**Quy tắc cho Admin**
- Voucher đã có người dùng thì không xóa, chỉ vô hiệu hóa.
- Khi tạo: ngày kết thúc không trước ngày bắt đầu, `PERCENT` không vượt 100, tổng lượt dùng > 0.

**Dữ liệu mẫu để demo**
- `WELCOME10`: giảm 10%, tối đa 50.000đ, đơn từ 200.000đ, mọi danh mục
- `GIAM50K`: giảm 50.000đ, đơn từ 500.000đ, gắn một danh mục cụ thể
- Một voucher đã hết hạn và một voucher đã hết lượt để test thông báo lỗi

## Tech stack

Đã chốt:
- **Java 17**, Servlet 6.1 / JSP 4 (**Jakarta EE, `jakarta.*`**), JSTL 3 (`jakarta.tags.core`, `jakarta.tags.fmt`, `jakarta.tags.functions`), EL (không viết Java trong JSP: `web.xml` bật `scripting-invalid`, JSP có scriptlet sẽ không biên dịch)
- JDBC thuần với `PreparedStatement`
- Database: **PostgreSQL 16** (script `sql/saltair.sql`)
- Maven (`pom.xml`, đóng gói WAR `saltair.war`), **Apache Tomcat 11**
- HTML5, CSS3, JavaScript thuần (không framework, không Bootstrap)
- Font Manrope (Google Fonts), bộ icon đường nét kiểu Lucide (sprite SVG nội bộ)
- Thư viện: Angus Mail (SMTP), Jackson (JSON của payOS), ZXing (mã QR)
- Dịch vụ ngoài: SMTP Gmail, Cloudinary, payOS
- JUnit 5 (kiểm thử)
- Git + GitHub
- Docker, Docker Compose (đóng gói, chạy thử và chạy trên máy chủ); Caddy (reverse proxy HTTPS trên máy chủ)
- GitHub Actions (CI/CD)

## Chạy bằng Docker và CI

Chạy Saltair (Tomcat 11 + PostgreSQL 16) bằng một lệnh, không cần cài PostgreSQL hay cấu hình database:

```
docker compose up --build
```

Mở `http://localhost:8080/saltair`. Cổng bận thì đổi: `APP_PORT=8081 docker compose up --build`. Lần đầu volume CSDL còn trống, PostgreSQL tự chạy `sql/saltair.sql` (tạo bảng và nạp dữ liệu mẫu). Dữ liệu giữ trong volume `pg-data`; làm lại từ đầu bằng `docker compose down -v`.

- Có code mới: `git pull` rồi `docker compose up --build` (thiếu `--build` sẽ chạy lại image cũ).
- `Dockerfile` build 2 tầng: Maven ra file WAR, rồi chạy trên Tomcat. Image **không chứa mật khẩu**: các file `*.properties` được mount từ `docker/config/` vào `/config` lúc chạy (Tomcat đọc qua `bin/setenv.sh`).
- `docker/config/db.properties` đã điền sẵn cho compose (host `db`, PostgreSQL không mở cổng ra ngoài) nên được commit.
- Mail, payOS, Cloudinary: thêm `mail.properties`, `payment.properties`, `cloudinary.properties` vào `docker/config/` (sao chép từ file `.example` trong `src/main/resources/`). Ba file này nằm trong `.gitignore`, không bị đẩy lên GitHub và `git pull` không ghi đè. Không có file thì tính năng đó tắt, app vẫn chạy. Sửa xong chạy `docker compose restart app`.
- CI (`.github/workflows/ci.yml`, GitHub Actions) chạy khi push lên `main` và khi mở Pull Request vào `main`: `mvn verify` (test và build WAR, không cần database), rồi dựng bằng `docker compose` và kiểm tra trang chủ, trang sản phẩm trả 200; song song đó dựng Saltair + Mailpit (`docker-compose.test.yml`) và chạy bộ Selenium bằng Chrome headless, báo cáo và ảnh lỗi lưu ở Artifacts.
- CD: khi push lên `main` và cả 3 job CI xanh, job `deploy` SSH vào máy chủ chạy `deploy/deploy.sh` (lấy đúng commit, `docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build`, chờ web trả 200, lỗi thì tự quay về bản trước). Máy chủ có Caddy làm reverse proxy HTTPS (chứng chỉ Let's Encrypt tự gia hạn), Tomcat chỉ nghe ở 127.0.0.1, đọc đúng https nhờ `RemoteIpValve` trong `META-INF/context.xml`. Cài đặt máy chủ, tên miền, secrets: `deploy/README.md`.

## Đăng nhập và bảo mật

- Đăng nhập bằng **email + mật khẩu** (không dùng mã 6 số). Mật khẩu 8 đến 64 ký tự, băm bằng PBKDF2-HMAC-SHA256 (600.000 vòng, salt riêng) trong `util/PasswordUtil`, lưu ở `users.password_hash`.
- Đăng ký bắt buộc email `@gmail.com`; đăng nhập không kiểm tra đuôi email, nên tài khoản mẫu như admin vẫn vào được.
- Sai email hay sai mật khẩu đều báo cùng một câu.
- Quên mật khẩu: link đặt lại gửi qua **email thật (SMTP Gmail)** bằng `util/MailUtil`. Token ngẫu nhiên, DB chỉ lưu băm SHA-256 ở cột `users.reset_token_hash` (hạn dùng ở `reset_expires_at`). Cấu hình ở `mail.properties` (không commit). `auth.devCode=true` thì không gửi mail, link ghi vào log Tomcat.
- Đăng nhập xong thì đổi session ID (chống session fixation). Tham số `redirect` chỉ nhận đường dẫn nội bộ.
- `util/MailUtil` (SMTP Gmail) dùng để gửi mail báo có lượt đăng nhập trang quản trị, mail link đặt lại mật khẩu và mail cảm ơn đặt hàng.
- `AuthFilter` bắt buộc đăng nhập cho `/order`, `/orders`, `/profile`, `/addresses`, `/wishlist`. `/cart`, `/checkout`, `/order-success`, `/order-pay` mở được khi chưa đăng nhập. `AdminFilter` bảo vệ `/admin`, `/admin/*`. Thứ tự filter khai báo trong `web.xml`.

## Design pattern áp dụng

| Pattern | Dùng ở đâu | Tác dụng |
|---|---|---|
| **MVC** | Toàn project: Servlet (`controller`) = Controller, JSP = View, `model`/`dao`/`service` = Model | Tách giao diện, điều phối, dữ liệu |
| **DAO** | Package `dao` | Gom toàn bộ SQL vào một chỗ |
| **Service Layer** | Package `service` | Logic nghiệp vụ và transaction giữa Controller và DAO |
| **Intercepting Filter** | Package `filter` | Kiểm tra đăng nhập, quyền Admin, encoding trước khi vào Servlet |
| **Singleton** | `PaymentConfig` | Đọc cấu hình thanh toán một lần, dùng chung |

`DBContext` là lớp tiện ích chỉ có hàm static: gom việc tạo kết nối DB về một nơi, mỗi lần gọi `getConnection()` mở một kết nối mới (không có connection pool).

Không dùng Front Controller: mỗi chức năng có Servlet riêng.

**Luồng gọi bắt buộc:** `Servlet -> Service -> DAO -> PostgreSQL`
- Servlet không gọi thẳng DAO, không viết SQL.
- Thao tác cần transaction (đặt hàng, đổi trạng thái đơn, thanh toán, lưu sản phẩm): Service gọi `DBContext.inTransaction`, hàm này mở `Connection`, commit hoặc rollback; Service truyền `Connection` đó xuống DAO.
- DAO chỉ chứa SQL, không chứa nghiệp vụ.
- JSP chỉ hiển thị, không gọi DAO/Service, không có scriptlet.
- Hàm nhỏ dùng chung không chép lại trong từng lớp: tầng Controller dùng `WebUtil`, chuỗi nhập dùng `TextUtil`, tiền dùng `MoneyUtil`, gửi mail nền dùng `MailUtil.sendAsync`.

## Cấu trúc package (chia theo tầng, mỗi tầng chia tiếp theo chức năng)

Kiến trúc 3 tầng (Controller, Service, DAO) kết hợp MVC. Thư mục gốc chia theo **tầng kỹ thuật**; bên trong mỗi tầng chia tiếp theo **chức năng** (`auth`, `account`, `shop`, `cart`, `order`, `admin`). Một thành viên nhận chức năng nào thì làm trong thư mục con cùng tên ở ba tầng. Luồng gọi không đổi.

```
src/main/java/com/fashionweb/
  controller/            Servlet (Presentation)
    auth/                LoginServlet, RegisterServlet, LogoutServlet (LoginSupport: phần dùng chung)
    account/             ProfileServlet, AddressServlet, WishlistServlet
    shop/                HomeServlet, AboutServlet, ProductListServlet, ProductDetailServlet, QuickSearchServlet, BlogServlet, BlogDetailServlet
    cart/                CartServlet, CheckoutServlet
    order/               OrderServlet, OrderDetailServlet, OrderSuccessServlet, OrderPayServlet, PaymentWebhookServlet
    admin/
      catalog/           sản phẩm, danh mục, màu và size, thùng rác
      sales/             đơn hàng, voucher, bình luận
      system/            dashboard, người dùng, banner, blog
  service/               nghiệp vụ và transaction
    auth/  account/  shop/  cart/  order/  admin/
  dao/                   toàn bộ SQL (PreparedStatement)
    auth/  account/  shop/  cart/  order/  admin/
  model/                 15 lớp ánh xạ bảng (User, Product, Order...), dùng chung
  dto/                   đối tượng truyền dữ liệu (DashboardStats, RatingSummary)
  exception/             ValidationException, VoucherException, DataAccessException
  filter/                EncodingFilter, StaticCacheFilter, AuthFilter, AdminFilter
  listener/              AppStartupListener (nạp menu và thanh thông báo)
  constant/              AppConstant và các enum (Role, OrderStatus, PaymentMethod, PaymentStatus, CancelledBy, DiscountType)
  util/                  DBContext, WebUtil, TextUtil, MoneyUtil, Page, SlugUtil, PasswordUtil, MailUtil, ImageUploadUtil, CloudinaryUtil, PaymentConfig, PayOSSignature, QrSvg

src/main/resources/      mẫu file cấu hình *.properties.example
src/test/java/           kiểm thử JUnit (util, service) và Selenium (ui)
sql/saltair.sql          tạo bảng và dữ liệu mẫu PostgreSQL

src/main/webapp/
  assets/            css (style.css, admin.css, pages/), js (app.js, pages/), images, brand
  WEB-INF/
    web.xml
    tags/            layout.tag, admin-layout.tag, account-layout.tag, icon, img, price, stars, product-card, pagination
    views/
      auth/  account/  shop/  cart/  order/      JSP khách hàng, tên thư mục trùng tên chức năng
      admin/catalog/  admin/sales/  admin/system/   JSP quản trị
      common/        icons, flash (dùng chung); khung khu vực tài khoản là tags/account-layout.tag
      error/         403, 404, 500
```

Ví dụ chức năng đăng nhập nằm ở `controller/auth/LoginServlet`, `service/auth/AuthService`, `dao/auth/UserDAO`, JSP `views/auth/login.jsp`. Servlet admin dùng lại Service và DAO của các chức năng khác (ví dụ `service/order/OrderService`, `service/cart/VoucherService`).

## Bản đồ mã nguồn (nhiệm vụ từng file)

Mỗi hàm trong code có một comment ngắn nói **vì sao có hàm đó**; bảng dưới nói mỗi file làm gì. Getter/setter của `model` không comment từng hàm (chỉ đọc/ghi trường), Javadoc của lớp đã nói lớp đó ánh xạ bảng nào.

### Tầng Controller (`controller/`): nhận request, gọi Service, chọn JSP

| File | Nhiệm vụ |
|---|---|
| `auth/LoginServlet` | `/login`: một form đăng nhập cho cả khách và Admin, chuyển trang theo vai trò, mail báo Admin đăng nhập |
| `auth/RegisterServlet` | `/register`: đăng ký bằng họ tên + Gmail, gửi link đặt mật khẩu (không đăng nhập ngay, sửa BUG-S01) |
| `auth/ForgotPasswordServlet` | `/forgot-password`: gửi link đặt lại mật khẩu, luôn báo cùng một câu để không lộ email |
| `auth/ResetPasswordServlet` | `/reset-password`: mở link trong mail, đặt mật khẩu mới bằng token dùng một lần |
| `auth/LogoutServlet` | `/logout`: hủy phiên |
| `auth/LoginSupport` | Phần chung của đăng nhập: đổi session ID (chống session fixation), gộp giỏ khách vào giỏ DB, chặn redirect ra ngoài |
| `account/ProfileServlet` | `/profile`: sửa hồ sơ, đổi mật khẩu |
| `account/AddressServlet` | `/addresses`: sổ địa chỉ (thêm, sửa, xóa, đặt mặc định) |
| `account/WishlistServlet` | `/wishlist`: xem, thêm, bỏ sản phẩm yêu thích |
| `shop/HomeServlet` | `/home`: gom banner, sản phẩm mới, nổi bật, bán chạy, danh mục, đánh giá, blog cho trang chủ |
| `shop/ProductListServlet` | `/products`: lọc (danh mục, giá, màu, size), sắp xếp, tìm kiếm, phân trang, chip bộ lọc |
| `shop/ProductDetailServlet` | `/product`: chi tiết sản phẩm; POST gửi, sửa, xóa đánh giá |
| `shop/QuickSearchServlet` | `/search/quick`: trả đoạn HTML gợi ý cho khung tìm kiếm nhanh |
| `shop/BlogServlet`, `shop/BlogDetailServlet` | `/blog`, `/blog/detail`: danh sách và chi tiết bài viết đang đăng |
| `shop/AboutServlet` | `/about`: trang giới thiệu tĩnh |
| `cart/CartServlet` | `/cart`: giỏ hàng (giỏ DB khi đã đăng nhập, giỏ session khi chưa), thêm, sửa, xóa, ghi chú |
| `cart/CheckoutServlet` | `/checkout`: trang thanh toán, áp voucher, đặt hàng (kể cả khách chưa đăng nhập) |
| `order/OrderServlet` | `/orders`: đơn của khách theo tab trạng thái |
| `order/OrderDetailServlet` | `/order`: chi tiết đơn của khách; hủy đơn, xác nhận đã nhận hàng |
| `order/OrderSuccessServlet` | `/order-success`: trang đặt hàng thành công (chỉ chủ đơn xem được) |
| `order/OrderPayServlet` | `/order-pay`: trang trả tiền chuyển khoản (mã QR payOS), tạo lại hoặc hủy link |
| `order/PaymentWebhookServlet` | `/api/payment/payos`: nhận webhook payOS, kiểm chữ ký rồi ghi nhận tiền vào |
| `admin/catalog/AdminProductServlet`, `AdminProductFormServlet` | `/admin/products`: danh sách, form thêm/sửa sản phẩm kèm lưới tồn kho màu x size, xóa mềm |
| `admin/catalog/AdminCategoryServlet` | `/admin/categories`: thêm, sửa, xóa mềm danh mục |
| `admin/catalog/AdminAttributeServlet` | `/admin/attributes`: quản lý màu và size |
| `admin/catalog/AdminTrashServlet` | `/admin/trash`: khôi phục sản phẩm, danh mục, màu, size đã xóa mềm |
| `admin/sales/AdminOrderServlet`, `AdminOrderDetailServlet` | `/admin/orders`, `/admin/order`: tìm, lọc đơn; chuyển trạng thái, hủy đơn |
| `admin/sales/AdminVoucherServlet` | `/admin/vouchers`: thêm, sửa, bật tắt, xóa voucher |
| `admin/sales/AdminReviewServlet` | `/admin/reviews`: ẩn, hiện bình luận |
| `admin/system/AdminDashboardServlet` | `/admin`: số liệu, biểu đồ doanh thu, đơn gần đây, hàng sắp hết |
| `admin/system/AdminUserServlet` | `/admin/users`: xem, tìm người dùng |
| `admin/system/AdminBannerServlet` | `/admin/banners`: banner trang chủ |
| `admin/system/AdminBlogServlet`, `AdminBlogFormServlet` | `/admin/blogs`: danh sách, form, đăng/ẩn, xóa bài viết |
| `*/package-info.java` | Mô tả ngắn từng nhóm Servlet (Javadoc của package) |

### Tầng Service (`service/`): nghiệp vụ, kiểm tra dữ liệu, transaction

| File | Nhiệm vụ |
|---|---|
| `auth/AuthService` | Đăng nhập (chống dò email bằng thời gian băm), đăng ký (quyết định BUG-S01), đổi mật khẩu, tài khoản cho khách vãng lai |
| `auth/PasswordResetService` | Tạo token đặt mật khẩu (chỉ lưu SHA-256), gửi link, đặt mật khẩu bằng token |
| `auth/UserService` | Danh sách người dùng cho Admin |
| `account/AccountService` | Hồ sơ, sổ địa chỉ (luôn đúng một địa chỉ mặc định), yêu thích; mọi thao tác kiểm tra đúng chủ dữ liệu |
| `shop/ProductService` | Tìm sản phẩm, chi tiết kèm màu/size, thêm/sửa sản phẩm và biến thể trong một transaction, xóa mềm, khôi phục |
| `shop/CategoryService` | Danh mục: lưu (tự sinh slug), chặn xóa danh mục còn hàng, khôi phục |
| `shop/AttributeService` | Màu và size: lưu, chặn xóa khi còn biến thể dùng, khôi phục |
| `shop/BannerService`, `shop/BlogService` | Banner (kiểm tra liên kết an toàn) và bài viết (slug duy nhất) |
| `cart/CartService` | Giỏ DB và giỏ session dùng chung quy tắc số lượng, tồn kho; gộp giỏ khi đăng nhập |
| `cart/VoucherService` | Kiểm tra voucher theo 7 bước, tính tiền giảm, phí ship, trạng thái voucher, quản lý của Admin |
| `order/OrderService` | Đặt hàng (một transaction: tạo đơn, trừ kho, tăng lượt voucher, xóa giỏ), hủy, đổi trạng thái có khóa dòng |
| `order/PaymentService` | payOS: tạo link, hủy link, hỏi trạng thái, ghi nhận tiền vào chống xử lý trùng |
| `order/PayOSClient` | Gọi HTTP tới API payOS (tạo link, hủy, hỏi trạng thái) |
| `order/OrderMailService` | Soạn và gửi mail cảm ơn đặt hàng |
| `order/ReviewService` | Đánh giá: chỉ khách đã mua mới viết được, thống kê sao, ẩn/hiện của Admin |
| `admin/StatisticService` | Gom số liệu dashboard |

### Tầng DAO (`dao/`): toàn bộ SQL, chỉ dùng `PreparedStatement`

| File | Bảng | Nhiệm vụ |
|---|---|---|
| `auth/UserDAO` | users | Tìm theo email/id, thêm, đổi mật khẩu, sửa hồ sơ, danh sách cho Admin |
| `auth/PasswordResetDAO` | users (reset_token_hash) | Lưu, kiểm tra, dùng một lần token đặt mật khẩu |
| `account/AddressDAO` | addresses | Sổ địa chỉ, đặt và bỏ mặc định |
| `account/WishlistDAO` | wishlists | Thêm, bỏ, kiểm tra yêu thích; danh sách sản phẩm yêu thích |
| `shop/ProductDAO` | products, product_variants | Tìm có lọc và thống kê, chi tiết, biến thể, trừ/cộng tồn kho trong transaction |
| `shop/CategoryDAO`, `ColorDAO`, `SizeDAO` | categories, colors, sizes | Đọc, lưu, xóa mềm, đếm sản phẩm đang dùng |
| `shop/BannerDAO`, `BlogDAO` | banners, blogs | Đọc và lưu banner, bài viết |
| `cart/CartDAO` | cart_items | Giỏ của user, cộng dồn (upsert), tồn kho bán được |
| `cart/VoucherDAO` | vouchers | Đọc, lưu, tăng/giảm lượt dùng trong transaction, đếm lượt của từng khách |
| `order/OrderDAO` | orders | Sinh mã đơn, thêm, khóa dòng (FOR UPDATE), đổi trạng thái, đánh dấu đã trả, tìm và đếm |
| `order/OrderDetailDAO` | order_details | Ghi và đọc chi tiết đơn, kiểm tra khách đã mua sản phẩm |
| `order/ReviewDAO` | reviews | Đánh giá của khách, danh sách hiện, thống kê, ẩn/hiện |
| `admin/StatisticDAO` | orders, order_details, users | Câu thống kê cho dashboard |

### Các package còn lại

| File | Nhiệm vụ |
|---|---|
| `model/*` (15 lớp) | Ánh xạ một dòng của từng bảng, kèm vài trường chỉ để hiển thị (Javadoc của lớp ghi rõ); `Cart` không có bảng riêng |
| `dto/DashboardStats` | Số liệu dashboard gửi sang JSP |
| `dto/RatingSummary` | Thống kê sao của một sản phẩm (số lượt mỗi mức, tổng, trung bình) |
| `constant/AppConstant` | Phí ship, số dòng mỗi trang, tên thuộc tính session |
| `constant/Role`, `OrderStatus`, `PaymentMethod`, `PaymentStatus`, `CancelledBy`, `DiscountType` | Enum kèm nhãn tiếng Việt (và lớp CSS cho trạng thái đơn) |
| `exception/ValidationException` | Lỗi nhập liệu hoặc quy tắc nghiệp vụ, kèm lỗi theo từng ô form |
| `exception/VoucherException` | Voucher không dùng được (câu báo cho khách) |
| `exception/DataAccessException` | Bọc SQLException để Service, Servlet không phải khai báo `throws SQLException` |
| `filter/EncodingFilter` | Đặt UTF-8 cho request |
| `filter/StaticCacheFilter` | Header cache cho file tĩnh `/assets/*` |
| `filter/AuthFilter` | Bắt đăng nhập cho trang của khách |
| `filter/AdminFilter` | Chỉ ADMIN vào `/admin/*` |
| `listener/AppStartupListener` | Lúc Tomcat khởi động: nạp danh mục cho menu và câu thông báo phí ship |
| `util/DBContext` | Mở kết nối PostgreSQL, `inTransaction` (commit/rollback dùng chung), nhận diện lỗi trùng khóa |
| `util/WebUtil` | Người dùng trong session, giỏ session, flash, đọc tham số an toàn (số, trang, enum) |
| `util/TextUtil` | Chuẩn hóa chuỗi nhập (trim, rỗng thành null) |
| `util/MoneyUtil` | Định dạng tiền VNĐ (`1.250.000đ`) cho mail và thông báo |
| `util/MailUtil` | Gửi mail SMTP, `sendAsync` gửi nền, chế độ `auth.devCode` ghi log thay vì gửi |
| `util/PasswordUtil` | Băm và kiểm tra mật khẩu (PBKDF2-SHA256, 600.000 vòng) |
| `util/SlugUtil` | Tạo slug không dấu cho URL |
| `util/Page` | Một trang kết quả kèm tổng số dòng, tổng số trang |
| `util/ImageUploadUtil` | Nhận ảnh upload (kiểm tra đuôi, dung lượng, chữ ký file), lưu lên Cloudinary hoặc thư mục web |
| `util/CloudinaryUtil` | Gọi API Cloudinary (ký SHA-1) |
| `util/PaymentConfig` | Đọc cấu hình payOS một lần (Singleton) |
| `util/PayOSSignature` | Ký và kiểm chữ ký HMAC-SHA256 của payOS |
| `util/QrSvg` | Vẽ mã QR thành SVG để trang tự hiện QR chuyển khoản |

### Giao diện, cấu hình, CSDL, kiểm thử

| Đường dẫn | Nhiệm vụ |
|---|---|
| `webapp/WEB-INF/views/<chức năng>/*.jsp` | Trang JSP, tên thư mục trùng tên chức năng; comment đầu file ghi route và thuộc tính request. File `_*.jsp(f)` là mảnh dùng chung (hộp thoại, giỏ trượt, gợi ý tìm kiếm) |
| `webapp/WEB-INF/views/error/` | Trang lỗi 403, 404, 500 (khai báo trong `web.xml`) |
| `webapp/WEB-INF/tags/*.tag` | Khung trang (`layout`, `admin-layout`, `account-layout`) và thành phần lặp lại (thẻ sản phẩm, giá, sao, phân trang, icon, ảnh) |
| `webapp/WEB-INF/web.xml` | Thứ tự filter, trang lỗi, cấm scriptlet trong JSP (`scripting-invalid`), thời hạn phiên |
| `webapp/META-INF/context.xml` | `RemoteIpValve`: Tomcat sau Caddy vẫn biết request gốc là https |
| `webapp/assets/` | CSS, JS (chung và theo trang), ảnh sản phẩm, banner, danh mục, logo |
| `webapp/index.jsp` | Trang gốc, chuyển sang `/home` |
| `resources/*.properties.example` | Mẫu cấu hình DB, mail, payOS, Cloudinary (file thật không commit) |
| `sql/saltair.sql` | Tạo 15 bảng PostgreSQL và nạp dữ liệu mẫu; Docker tự chạy khi volume CSDL còn trống |
| `test/java/.../util`, `.../service` | JUnit 5: tiện ích, tính tiền, voucher, thanh toán, đăng ký, mail (không cần database) |
| `test/java/.../ui` | Selenium + TestNG theo Page Object Model: `pages/` mô tả trang, `tests/` kịch bản, `support/Mailpit` đọc mail thử |
| `Dockerfile`, `docker-compose*.yml`, `docker/` | Đóng gói và chạy bằng Docker (chạy thử, môi trường test có Mailpit, production có Caddy) |
| `deploy/` | Caddyfile, `deploy.sh` (triển khai, tự rollback), `backup.sh` (sao lưu `pg_dump`), hướng dẫn máy chủ |
| `.github/workflows/ci.yml` | CI/CD: test và build, dựng Docker, Selenium, deploy |
| `docs/` | Ảnh chụp màn hình cho README, logo gốc (`docs/brand/`) |

Mỗi package Servlet có `package-info.java` ghi: chức năng, Servlet đã có khung, thư mục JSP tương ứng.

Tên package đã chốt: `model` (thay cho `entity`), `dao` (không dùng `repository`), chia tầng rồi chia theo chức năng.

## Quy ước sơ bộ


- Servlet đặt tên kết thúc bằng `Servlet`, DAO bằng `DAO`, Service bằng `Service`.
- JSP viết thường, nối bằng gạch ngang (`product-list.jsp`).
- URL: `/home`, `/about`, `/products`, `/product?slug=`, `/search/quick`, `/blog`, `/blog/detail?slug=`, `/cart`, `/checkout`, `/order-success?code=`, `/order-pay?code=`, `/orders`, `/order?code=`, `/profile`, `/addresses`, `/wishlist`, `/login`, `/register`, `/forgot-password`, `/reset-password`, `/logout`, `/api/payment/payos`, `/admin`, `/admin/*`.
- Mọi câu SQL dùng `PreparedStatement`.
- Không lưu và không ghi log mật khẩu gốc.
- Thông tin đăng nhập và role lưu trong `HttpSession`.

## Quy ước issue

- Issue chia ba cấp: **Epic** (mảng chức năng lớn, `[EPIC-NN]`), **User Story** (một chức năng nhìn từ phía người dùng, `[US-NN.NN]`), **Task** (nghiệm thu, hoàn thiện, chuẩn bị bảo vệ, `[TASK-NN.00.N][AREA]`). Story và Task được nối vào Epic bằng sub-issue.
- Tiêu đề, nhãn và đề mục viết tiếng Anh, nội dung viết tiếng Việt. Mẫu nằm ở `.github/ISSUE_TEMPLATE` (`epic.md`, `user-story.md`, `task.md`).
- Nhãn chia bốn nhóm: `type:` (epic, story, task), `area:` (backend, frontend, devops, qa, docs), `module:` (identity, catalog, order, admin, core), `priority:` (P0 đến P3); thêm `sprint-1` đến `sprint-4` theo sprint (cũng là milestone: Sprint 1 Foundation, Sprint 2 Core features, Sprint 3 Polish and deployment, Sprint 4 Acceptance and defense).
- User Story có tiêu chí nghiệm thu dạng Given/When/Then và Definition of Done; Task có checklist việc cần làm. Gặp lỗi thì mở issue riêng, tiêu đề `[Bug] ...`, nhãn `bug`.

## Còn cần chốt

- [x] Logo Saltair: web dùng `src/main/webapp/assets/brand/saltair-logo.png`; bản trắng và bản gốc (chưa trang nào dùng) để ở `docs/brand/`
- [x] Gắn logo vào ảnh sản phẩm (đã xong, ảnh ở `src/main/webapp/assets/images/`)
- [x] Màu nhấn cobalt, font Manrope, responsive điện thoại (điểm ngắt 990px và 750px)
- [x] Giao diện JSP của toàn bộ trang và khung file (Servlet, Service, DAO, Filter)
- [x] Database: PostgreSQL, tạo bảng và dữ liệu mẫu bằng `sql/saltair.sql`
- [ ] Code convention đầy đủ
- [x] Quy trình GitHub: chỉ dùng nhánh `main`; mỗi tính năng tách nhánh từ `main`, mở PR vào `main` (không dùng `develop`)
- [x] Phân công 3 thành viên: theo người được giao trên các issue GitHub, tổ chức thành Epic, User Story, Task (xem mục "Quy ước issue")

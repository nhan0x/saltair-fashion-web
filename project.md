# Fashion Web - JAV102

Website thương mại điện tử bán quần áo thời trang. Đồ án môn Java 1 (FPT Polytechnic), nhóm 6 người. Scale nhỏ, ưu tiên chạy ổn định.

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
- Mỗi sản phẩm có 2 đến 3 màu. Dữ liệu mẫu nằm ở migration `V2__du_lieu_mau.sql`, không nhập tay.
- Không có danh mục phụ kiện.
- Danh sách đầy đủ 24 sản phẩm (giá, màu) nằm trong migration `V2__du_lieu_mau.sql`.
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

- Mọi Servlet lấy dữ liệu thật qua Service -> DAO -> MySQL. Package `mock` và `DevPreviewFilter` đã xóa (#27).
- Chế độ demo (`demoMode`, `data-demo`) và mã giả lập đã bỏ.
- Trang nào cần dữ liệu gì: đọc comment đầu mỗi file JSP (route, thuộc tính request) và Javadoc của Servlet tương ứng (các `action` của form).
- Ảnh do Admin tải lên (danh mục, sản phẩm, banner, ảnh bìa blog) đi qua `util/ImageUploadUtil`:
  - Có `src/main/resources/cloudinary.properties` (sao chép từ `cloudinary.properties.example`, điền `cloud_name`, `api_key`, `api_secret`; file này không commit): ảnh lên Cloudinary, DB lưu URL https đã kèm thu nhỏ và nén, ảnh thumb sản phẩm 600px.
  - Không có: ảnh lưu vào `assets/images/...` của bản đang chạy, deploy lại sạch thì mất ảnh đã tải lên.
- Cách chạy: Java 17, Tomcat 11 (Jakarta), MySQL 8. Build bằng Maven (`mvn package`), deploy `target/saltair.war`, mở `/saltair/home`.
- File cấu hình nằm ở `src/main/resources/`, sao chép từ file `.example` cùng tên. Không commit file thật.

| File | Bắt buộc | Dùng cho | Khi thiếu |
|---|---|---|---|
| `db.properties` | Có | Kết nối MySQL | Không kết nối được database |
| `mail.properties` | Không | Mail: quên mật khẩu, báo đăng nhập trang quản trị, cảm ơn đặt hàng | Không gửi được mail, chỉ ghi log cảnh báo. `auth.devCode=true` thì chỉ ghi log, không gửi |
| `cloudinary.properties` | Không | Lưu ảnh tải lên | Ảnh lưu trong bản web đang chạy |
| `payment.properties` | Không | Chuyển khoản qua payOS | Khách chỉ thấy COD, webhook từ chối mọi yêu cầu |

- Database: Flyway tự chạy các file trong `db/migration/` khi Tomcat khởi động: V1 tạo bảng, V2 dữ liệu mẫu, V3 chuyển khoản ngân hàng, V4 payOS, V5 quên mật khẩu. **Không sửa file đã chạy**, muốn đổi bảng thì thêm file mới (`V6__...`).
- Tài khoản demo: xem phần chú thích đầu file `V2__du_lieu_mau.sql`.
- Kiểm thử: `mvn test` (JUnit 5, trong `src/test/java`). Hiện có test cho phần thanh toán (payOS, chữ ký, cấu hình, mã QR) và nội dung mail cảm ơn đặt hàng.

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
- Đăng ký bằng tài khoản Gmail (`@gmail.com`), họ tên, mật khẩu. Đăng nhập bằng email và mật khẩu
- Quên mật khẩu: nhập email để nhận link đặt lại mật khẩu qua mail, link hết hạn sau 30 phút và chỉ dùng được một lần
- Giỏ hàng lưu trong session, đăng nhập thì gộp vào giỏ của tài khoản
- Đặt hàng không cần đăng nhập: bắt buộc nhập email và địa chỉ. Đơn gắn vào tài khoản của email đó (chưa có thì tạo tài khoản chưa có mật khẩu). Không dùng được email của Admin hoặc tài khoản bị khóa. Trang kết quả đơn chỉ mở được trong phiên vừa đặt
- Muốn xem lại đơn: đăng ký bằng đúng email đã đặt hàng để đặt mật khẩu cho tài khoản đó. **Hạn chế đã biết:** chưa xác thực email, nên ai biết email cũng làm được việc này và xem được đơn cũ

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
- **Người dùng**: xem danh sách, tìm theo email hoặc họ tên, lọc theo role, khóa hoặc mở khóa tài khoản, đổi role (không tự khóa hoặc đổi role của chính mình)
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
- Mọi giao dịch được ghi nhận lưu vào bảng `payment_transactions`. Cùng một giao dịch gửi lại chỉ xử lý một lần.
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
- **Java 17**, Servlet 6.1 / JSP 4 (**Jakarta EE, `jakarta.*`**), JSTL 3 (`jakarta.tags.core`, `jakarta.tags.fmt`, `jakarta.tags.functions`), EL (không viết Java trong JSP; ngoại lệ hiện có: `index.jsp` và 3 trang lỗi dùng một dòng scriptlet)
- JDBC thuần với `PreparedStatement`
- Database: **MySQL 8**
- Maven (`pom.xml`, đóng gói WAR `saltair.war`), **Apache Tomcat 11**
- HTML5, CSS3, JavaScript thuần (không framework, không Bootstrap)
- Font Manrope (Google Fonts), bộ icon đường nét kiểu Lucide (sprite SVG nội bộ)
- Flyway 10 (migration database)
- Thư viện: Angus Mail (SMTP), Jackson (JSON của payOS), ZXing (mã QR)
- Dịch vụ ngoài: SMTP Gmail, Cloudinary, payOS
- JUnit 5 (kiểm thử)
- Git + GitHub
- Docker, Docker Compose (đóng gói và chạy thử)
- GitHub Actions (CI)

## Chạy bằng Docker và CI

Chạy Saltair (Tomcat 11 + MySQL 8) bằng một lệnh, không cần cài MySQL hay cấu hình database:

```
docker compose up --build
```

Mở `http://localhost:8080/saltair`. Cổng bận thì đổi: `APP_PORT=8081 docker compose up --build`. Lần đầu MySQL còn trống, Flyway tự tạo bảng và nạp dữ liệu mẫu. Dữ liệu giữ trong volume `db-data`; làm lại từ đầu bằng `docker compose down -v`.

- Có code mới: `git pull` rồi `docker compose up --build` (thiếu `--build` sẽ chạy lại image cũ).
- `Dockerfile` build 2 tầng: Maven ra file WAR, rồi chạy trên Tomcat. Image **không chứa mật khẩu**: các file `*.properties` được mount từ `docker/config/` vào `/config` lúc chạy (Tomcat đọc qua `bin/setenv.sh`).
- `docker/config/db.properties` đã điền sẵn cho compose (host `db`, MySQL không mở cổng ra ngoài) nên được commit.
- Mail, payOS, Cloudinary: thêm `mail.properties`, `payment.properties`, `cloudinary.properties` vào `docker/config/` (sao chép từ file `.example` trong `src/main/resources/`). Ba file này nằm trong `.gitignore`, không bị đẩy lên GitHub và `git pull` không ghi đè. Không có file thì tính năng đó tắt, app vẫn chạy. Sửa xong chạy `docker compose restart app`.
- CI (`.github/workflows/ci.yml`, GitHub Actions) chạy khi push lên `develop`/`main` và khi mở Pull Request: `mvn verify` (test và build WAR, không cần database), rồi dựng bằng `docker compose` và kiểm tra trang chủ, trang sản phẩm trả 200. Chưa có CD (tự deploy).

## Đăng nhập và bảo mật

- Đăng nhập bằng **email + mật khẩu** (không dùng mã 6 số). Mật khẩu 8 đến 64 ký tự, băm bằng PBKDF2-HMAC-SHA256 (600.000 vòng, salt riêng) trong `util/PasswordUtil`, lưu ở `users.password_hash`.
- Đăng ký bắt buộc email `@gmail.com`; đăng nhập không kiểm tra đuôi email, nên tài khoản mẫu như admin vẫn vào được.
- Sai email hay sai mật khẩu đều báo cùng một câu.
- Quên mật khẩu: link đặt lại gửi qua **email thật (SMTP Gmail)** bằng `util/MailUtil`. Token ngẫu nhiên, DB chỉ lưu băm SHA-256, bảng `password_reset_tokens` (V5). Cấu hình ở `mail.properties` (không commit). `auth.devCode=true` thì không gửi mail, link ghi vào log Tomcat.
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

**Luồng gọi bắt buộc:** `Servlet -> Service -> DAO -> MySQL`
- Servlet không gọi thẳng DAO, không viết SQL.
- Thao tác cần transaction (đặt hàng, đổi trạng thái đơn, thanh toán, lưu sản phẩm): Service mở `Connection`, commit hoặc rollback, và truyền `Connection` xuống DAO.
- DAO chỉ chứa SQL, không chứa nghiệp vụ.
- JSP chỉ hiển thị, không gọi DAO/Service.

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
      AdminOpsParams     hàm đọc tham số an toàn dùng chung cho Servlet admin
  service/               nghiệp vụ và transaction
    auth/  account/  shop/  cart/  order/  admin/
  dao/                   toàn bộ SQL (PreparedStatement)
    auth/  account/  shop/  cart/  order/  admin/
  model/                 16 lớp ánh xạ bảng (User, Product, Order...), dùng chung
  dto/                   đối tượng truyền dữ liệu (DashboardStats)
  exception/             ValidationException, VoucherException, DataAccessException
  filter/                EncodingFilter, StaticCacheFilter, AuthFilter, AdminFilter
  listener/              AppStartupListener (chạy migration, nạp menu và thanh thông báo)
  constant/              AppConstant và các enum (Role, OrderStatus, PaymentMethod, PaymentStatus, CancelledBy, DiscountType)
  util/                  DBContext, DBMigration, Page, WebUtil, SlugUtil, PasswordUtil, MailUtil, ImageUploadUtil, CloudinaryUtil, PaymentConfig, PayOSSignature, QrSvg

src/main/resources/      file cấu hình *.properties, db/migration/
src/test/java/           kiểm thử JUnit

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

Mỗi package Servlet có `package-info.java` ghi: chức năng, Servlet đã có khung, thư mục JSP tương ứng.

Tên package đã chốt: `model` (thay cho `entity`), `dao` (không dùng `repository`), chia tầng rồi chia theo chức năng.

## Quy ước sơ bộ


- Servlet đặt tên kết thúc bằng `Servlet`, DAO bằng `DAO`, Service bằng `Service`.
- JSP viết thường, nối bằng gạch ngang (`product-list.jsp`).
- URL: `/home`, `/about`, `/products`, `/product?slug=`, `/search/quick`, `/blog`, `/blog/detail?slug=`, `/cart`, `/checkout`, `/order-success?code=`, `/order-pay?code=`, `/orders`, `/order?code=`, `/profile`, `/addresses`, `/wishlist`, `/login`, `/register`, `/forgot-password`, `/reset-password`, `/logout`, `/api/payment/payos`, `/admin`, `/admin/*`.
- Mọi câu SQL dùng `PreparedStatement`.
- Không lưu và không ghi log mật khẩu gốc.
- Thông tin đăng nhập và role lưu trong `HttpSession`.

## Còn cần chốt

- [x] Logo Saltair: đã có, lưu ở `src/main/webapp/assets/brand/` (`saltair-logo.png`, `saltair-logo-white.png`, bản gốc `saltair-logo-original.webp`)
- [x] Gắn logo vào ảnh sản phẩm (đã xong, ảnh ở `src/main/webapp/assets/images/`)
- [x] Màu nhấn cobalt, font Manrope, responsive điện thoại (điểm ngắt 990px và 750px)
- [x] Giao diện JSP của toàn bộ trang và khung file (Servlet, Service, DAO, Filter)
- [x] Database: Flyway tự tạo bảng khi Tomcat khởi động, từ các file `src/main/resources/db/migration/V*.sql`
- [ ] Code convention đầy đủ
- [x] Quy trình GitHub: nhánh tách từ `develop`, mở PR vào `develop`
- [ ] Phân công 6 thành viên

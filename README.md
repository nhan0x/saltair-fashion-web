<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="src/main/webapp/assets/brand/saltair-logo-white.png">
  <img src="src/main/webapp/assets/brand/saltair-logo.png" alt="Saltair" width="120">
</picture>

# Saltair - Website bán thời trang

**Đồ basic cho những ngày nắng.**

Website thương mại điện tử bán quần áo thời trang basic, phong cách biển, unisex.
Viết bằng Java Servlet/JSP thuần, đồ án môn Java 1 (JAV102) tại FPT Polytechnic.

[![CI](https://github.com/nhan0x/saltair-fashion-web/actions/workflows/ci.yml/badge.svg)](https://github.com/nhan0x/saltair-fashion-web/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Tomcat 11](https://img.shields.io/badge/Tomcat-11-F8DC75?logo=apachetomcat&logoColor=black)
![MySQL 8](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)

</div>

---

## Giới thiệu

**Saltair** là thương hiệu giả lập, chỉ dùng để học và thi. Cửa hàng bán đồ basic thoải mái, dễ phối, gồm khoảng **24 sản phẩm** trong **4 danh mục** (áo thun và polo, áo nỉ và hoodie, áo khoác, quần), mỗi sản phẩm có 2 đến 3 màu và 4 size (S, M, L, XL).

Website có đủ luồng của một cửa hàng online: xem và tìm sản phẩm, giỏ hàng, mã giảm giá, đặt hàng (COD hoặc chuyển khoản qua payOS), theo dõi đơn, đánh giá sản phẩm, và trang quản trị cho Admin.

| Trang chủ | Danh sách sản phẩm | Chi tiết sản phẩm |
|---|---|---|
| ![Trang chủ](docs/screenshots/trang-chu.png) | ![Danh sách sản phẩm](docs/screenshots/san-pham.png) | ![Chi tiết sản phẩm](docs/screenshots/chi-tiet-san-pham.png) |

## Chức năng

**Khách (chưa đăng nhập)**
- Xem trang chủ, blog, trang giới thiệu. Xem danh sách sản phẩm có phân trang
- Lọc theo danh mục, khoảng giá, màu, size. Sắp xếp theo mới nhất, giá, bán chạy, đánh giá
- Tìm kiếm nhanh có gợi ý sản phẩm và danh mục
- Giỏ hàng lưu theo phiên, đăng nhập thì gộp vào giỏ của tài khoản
- Đặt hàng không cần đăng nhập (nhập email và địa chỉ)
- Đăng ký bằng Gmail, đăng nhập bằng email và mật khẩu, quên mật khẩu qua link gửi email

**Khách hàng (đã đăng nhập)**
- Hồ sơ cá nhân, đổi mật khẩu, sổ địa chỉ giao hàng, danh sách yêu thích
- Đặt hàng với mã giảm giá, thanh toán COD hoặc chuyển khoản qua payOS (mã QR)
- Lịch sử đơn hàng, hủy đơn khi còn chờ xác nhận, xác nhận đã nhận hàng
- Đánh giá sao và bình luận sản phẩm sau khi đơn hoàn thành
- Nhận email cảm ơn khi đặt hàng thành công

**Quản trị viên (Admin)**
- Quản lý sản phẩm (kèm biến thể màu và size, tồn kho), danh mục, màu, size, banner, blog
- Quản lý đơn hàng: lọc, xem chi tiết, cập nhật trạng thái, hủy đơn kèm lý do
- Quản lý người dùng: khóa hoặc mở khóa, đổi role
- Quản lý mã giảm giá và bình luận
- Thống kê doanh thu, top sản phẩm bán chạy. Thùng rác chung để khôi phục dữ liệu xóa mềm

Quy tắc chi tiết (voucher, phí ship, trạng thái đơn, thanh toán) nằm trong [`project.md`](project.md).

## Công nghệ

| Mảng | Công nghệ |
|---|---|
| Ngôn ngữ, nền tảng | Java 17, Jakarta EE (Servlet 6.1, JSP 4, JSTL 3), Apache Tomcat 11 |
| Kiến trúc | MVC + DAO + Service, render phía server, một codebase duy nhất (không Spring) |
| Dữ liệu | MySQL 8, JDBC thuần với `PreparedStatement`, script tạo CSDL `sql/saltair.sql` |
| Giao diện | HTML5, CSS3, JavaScript thuần (không framework), font Manrope |
| Dịch vụ ngoài | payOS (chuyển khoản), SMTP Gmail (email), Cloudinary (ảnh tải lên) |
| Thư viện | Angus Mail, Jackson, ZXing (vẽ mã QR) |
| Kiểm thử, CI | JUnit 5, Selenium + TestNG, GitHub Actions (chỉ CI) |
| Đóng gói | Maven (WAR) |

## Kiến trúc

```
Trình duyệt ─► Filter ─► Servlet (controller) ─► Service ─► DAO ─► MySQL
                              │
                              └─► JSP + JSTL (view)
```

```
src/main/java/com/fashionweb/
  controller/   Servlet, chia theo chức năng: auth, account, shop, cart, order, admin
  service/      Nghiệp vụ (đặt hàng, voucher, thanh toán, gửi mail...)
  dao/          Truy vấn JDBC
  model/ dto/   Đối tượng dữ liệu
  filter/       Mã hóa, phân quyền (AuthFilter, AdminFilter), cache tài nguyên tĩnh
  listener/     Nạp menu và thanh thông báo khi khởi động
  constant/     Hằng số và enum (trạng thái đơn, phương thức thanh toán...)
  util/         Kết nối DB, mail, mật khẩu, QR, upload ảnh...
sql/saltair.sql                    tạo database saltair (15 bảng MySQL) và nạp dữ liệu mẫu
src/main/webapp/                   JSP, CSS, JavaScript, ảnh
src/test/java/                     Kiểm thử JUnit 5
```

## Bắt đầu nhanh

Yêu cầu: JDK 17, Maven, Apache Tomcat 11, MySQL 8.0.16 trở lên (kèm MySQL Workbench, hoặc dùng lệnh `mysql`).

1. Tạo database: mở `sql/saltair.sql` trong MySQL Workbench rồi chạy toàn bộ, hoặc chạy lệnh `mysql -u root -p < sql/saltair.sql`. Script tạo database `saltair`, 15 bảng và dữ liệu mẫu. Script **xóa database `saltair` cũ** nếu có, nên chạy lại bất cứ lúc nào để về dữ liệu mẫu ban đầu.
2. Sao chép `src/main/resources/db.properties.example` thành `db.properties` (cùng thư mục) và điền tài khoản MySQL của máy bạn. File này nằm trong `.gitignore`.
3. Build: `mvn package`. Sẽ ra file `target/saltair.war`.
4. Triển khai WAR lên Tomcat 11 với context path `/saltair` (IntelliJ: cấu hình Tomcat chạy artifact WAR), rồi mở **http://localhost:8080/saltair**.

Gặp lỗi `Public Key Retrieval is not allowed` khi kết nối MySQL thì thêm `&allowPublicKeyRetrieval=true` vào cuối `db.url`.

## Tài khoản demo

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Admin | `admin@saltair.vn` | `Admin@123` |
| Khách hàng (có sẵn giỏ hàng, yêu thích, đơn ở nhiều trạng thái) | `khach@saltair.vn` | `Khach@123` |

Đăng nhập ở `/login` (Admin dùng chung form). Mã giảm giá để thử: `WELCOME10` (giảm 10%, tối đa 50.000đ, đơn từ 200.000đ) và `GIAM50K` (giảm 50.000đ, đơn từ 500.000đ).

## Cấu hình tùy chọn

Ứng dụng chạy được ngay không cần các cấu hình này. Mỗi file chỉ bật thêm một tính năng. Sao chép từ file `.example` cùng tên trong `src/main/resources/`, điền thông tin, và **không commit** (đã nằm trong `.gitignore`).

| File | Bật tính năng | Khi thiếu |
|---|---|---|
| `mail.properties` | Gửi email: quên mật khẩu, báo đăng nhập Admin, cảm ơn đặt hàng | Không gửi được mail, chỉ ghi cảnh báo vào log. Đặt `auth.devCode=true` để ghi link vào log thay vì gửi |
| `payment.properties` | Thanh toán chuyển khoản qua payOS | Khách chỉ thấy COD |
| `cloudinary.properties` | Lưu ảnh Admin tải lên trên Cloudinary | Ảnh lưu trong bản đang chạy, deploy lại sẽ mất |

## Kiểm thử và CI

```bash
mvn test      # JUnit 5, không cần database
```

Kiểm thử giao diện bằng Selenium (Page Object Model + TestNG, mã nguồn trong `src/test/java/com/fashionweb/ui`). Trước khi chạy cần:

1. Saltair chạy ở `http://localhost:8080/saltair` với dữ liệu mẫu của `sql/saltair.sql`.
2. [Mailpit](https://github.com/axllent/mailpit) (hộp thư giả, xem mail tại http://localhost:8025) chạy bằng lệnh
   `mailpit --smtp-auth-accept-any --smtp-auth-allow-insecure`, và `mail.properties` trỏ vào nó:
   `mail.host=localhost`, `mail.port=1025`, `auth.devCode=false` (username và password điền gì cũng được).

```bash
# Chạy bộ Selenium (cần Chrome). Thêm -Dheadless=true để chạy ẩn, -Dgroups=smoke để chỉ chạy nhóm smoke
mvn test -Pui
```

Bộ test gồm 19 lượt chạy (file [`testng-ui.xml`](testng-ui.xml)): smoke (trang chủ, phân trang, tìm kiếm, chặn /admin),
đăng nhập đúng và sai (DataProvider), đăng ký qua link trong mail, và luồng khách vãng lai đặt hàng → Admin giao hàng kèm
kiểm thử hồi quy BUG-S01. Ca nào thất bại thì ảnh chụp màn hình nằm ở `target/screenshots/`.

Workflow [`ci.yml`](.github/workflows/ci.yml) chỉ làm CI (không có bước triển khai), chạy khi push lên `main` và khi mở Pull Request vào `main`:
1. **Test và build WAR**: `mvn verify` biên dịch, chạy test JUnit, đóng gói WAR.
2. **Kiểm thử giao diện Selenium**: bật MySQL có sẵn trên máy ảo của GitHub, nạp `sql/saltair.sql`, chạy file WAR của bước 1 trên Tomcat 11 kèm Mailpit, kiểm tra trang chủ và trang sản phẩm trả về HTTP 200, rồi chạy bộ Selenium bằng Chrome headless. Báo cáo TestNG và ảnh lỗi lưu ở tab Artifacts (`selenium-report`).

## Quy trình làm việc nhóm

- Chỉ dùng một nhánh dài hạn là `main`, luôn ở trạng thái chạy được; nhóm không dùng nhánh `develop`. Mỗi tính năng hoặc lỗi cần sửa tách nhánh từ `main` (`feature/<số-issue>-<mô-tả>`, `fix/...`, `chore/...`, `docs/...`) rồi mở Pull Request vào `main`. CI xanh và có thành viên khác review thì merge.
- Commit theo dạng `feat(...)`, `fix(...)`, `chore(...)`, `docs(...)`.
- Có sẵn mẫu Pull Request và mẫu issue (Epic, User Story, Task) trong thư mục [`.github`](.github); cách tổ chức issue ở mục "Quy ước issue" của [`project.md`](project.md).

## Hạn chế đã biết

- Đơn chuyển khoản đã hủy hoặc chuyển dư tiền phải hoàn tiền thủ công.
- Trang Admin cập nhật trạng thái đơn không kiểm tra đơn chuyển khoản đã trả tiền hay chưa.
- Dự án chạy trên máy cá nhân (Tomcat + MySQL), chưa đưa lên máy chủ: Docker và triển khai tự động (CD) nằm ngoài phạm vi.
- Webhook payOS cần địa chỉ công khai nên khi chạy trên máy cá nhân payOS không gọi vào được; trang đặt hàng tự hỏi payOS mỗi vài giây để biết đã thanh toán chưa.

## Tài liệu và ghi chú

- [`project.md`](project.md): đặc tả đầy đủ (chức năng theo role, quy tắc voucher, phong cách giao diện, cấu trúc package).
- Đây là dự án học tập, thương hiệu Saltair là giả lập. Ảnh sản phẩm do AI tạo hoặc lấy từ nguồn miễn phí bản quyền. Dự án chưa chọn giấy phép mã nguồn mở.

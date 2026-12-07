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
![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)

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
| Dữ liệu | PostgreSQL 16, JDBC thuần với `PreparedStatement`, script tạo bảng `sql/saltair.sql` |
| Giao diện | HTML5, CSS3, JavaScript thuần (không framework), font Manrope |
| Dịch vụ ngoài | payOS (chuyển khoản), SMTP Gmail (email), Cloudinary (ảnh tải lên) |
| Thư viện | Angus Mail, Jackson, ZXing (vẽ mã QR) |
| Kiểm thử, CI | JUnit 5, GitHub Actions |
| Đóng gói | Maven (WAR), Docker, Docker Compose |

## Kiến trúc

```
Trình duyệt ─► Filter ─► Servlet (controller) ─► Service ─► DAO ─► PostgreSQL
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
sql/saltair.sql                    tạo 15 bảng PostgreSQL và nạp dữ liệu mẫu
src/main/webapp/                   JSP, CSS, JavaScript, ảnh
src/test/java/                     Kiểm thử JUnit 5
```

## Bắt đầu nhanh

### Cách 1: Docker (khuyên dùng, không cần cài PostgreSQL)

Yêu cầu: [Docker Desktop](https://www.docker.com/products/docker-desktop/).

```bash
git clone https://github.com/nhan0x/saltair-fashion-web.git
cd saltair-fashion-web
docker compose up --build
```

Mở **http://localhost:8080/saltair**. Lần đầu volume CSDL còn trống, PostgreSQL tự chạy `sql/saltair.sql` (tạo bảng và nạp dữ liệu mẫu).

- Cổng 8080 bận: `APP_PORT=8081 docker compose up --build`
- Có code mới: `git pull` rồi `docker compose up --build` (thiếu `--build` sẽ chạy lại image cũ)
- Dừng mà giữ dữ liệu: `docker compose stop`. Xóa sạch và làm lại từ đầu: `docker compose down -v`

### Cách 2: Chạy trực tiếp (IntelliJ + Tomcat)

Yêu cầu: JDK 17, Maven, Apache Tomcat 11, PostgreSQL 16.

1. Sao chép `src/main/resources/db.properties.example` thành `db.properties` (cùng thư mục) và điền thông tin PostgreSQL của máy bạn. File này nằm trong `.gitignore`.
2. Build: `mvn package`. Sẽ ra file `target/saltair.war`.
3. Triển khai WAR lên Tomcat 11 với context path `/saltair`, rồi mở **http://localhost:8080/saltair**.

Tạo database `saltair` (pgAdmin hoặc `CREATE DATABASE saltair ENCODING 'UTF8';`) rồi chạy toàn bộ `sql/saltair.sql` để tạo bảng và dữ liệu mẫu.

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

Khi chạy bằng Docker, đặt các file này vào thư mục `docker/config/` (xem [`docker/config/README.md`](docker/config/README.md)), rồi `docker compose restart app`. Các file chứa mật khẩu không nằm trong image Docker.

## Kiểm thử và CI

```bash
mvn test      # JUnit 5, không cần database
```

Kiểm thử giao diện bằng Selenium (Page Object Model + TestNG, mã nguồn trong `src/test/java/com/fashionweb/ui`):

```bash
# 1. Dựng Saltair kèm Mailpit (hộp thư giả, xem mail tại http://localhost:8025)
docker compose -f docker-compose.yml -f docker-compose.test.yml up -d --build
# 2. Chạy bộ Selenium (cần Chrome). Thêm -Dheadless=true để chạy ẩn, -Dgroups=smoke để chỉ chạy nhóm smoke
mvn test -Pui
```

Bộ test gồm 19 lượt chạy (file [`testng-ui.xml`](testng-ui.xml)): smoke (trang chủ, phân trang, tìm kiếm, chặn /admin),
đăng nhập đúng và sai (DataProvider), đăng ký qua link trong mail, và luồng khách vãng lai đặt hàng → Admin giao hàng kèm
kiểm thử hồi quy BUG-S01. Ca nào thất bại thì ảnh chụp màn hình nằm ở `target/screenshots/`.

Workflow [`ci.yml`](.github/workflows/ci.yml) chạy khi push lên `main` và khi mở Pull Request vào `main`:
1. `mvn verify`: biên dịch, chạy test, đóng gói WAR.
2. Dựng bằng `docker compose` và kiểm tra trang chủ, trang sản phẩm trả về HTTP 200.
3. Dựng Saltair + Mailpit rồi chạy bộ Selenium bằng Chrome headless; báo cáo TestNG và ảnh lỗi lưu ở tab Artifacts (`selenium-report`).
4. **CD**: chỉ khi push lên `main` và 3 job trên xanh, SSH vào máy chủ chạy [`deploy/deploy.sh`](deploy/deploy.sh).

## Triển khai lên máy chủ (CD)

Máy chủ chạy [`docker-compose.prod.yml`](docker-compose.prod.yml) chồng lên `docker-compose.yml`: Caddy làm reverse proxy,
tự xin và gia hạn chứng chỉ HTTPS cho tên miền; Tomcat chỉ nghe ở `127.0.0.1`; mật khẩu và cấu hình nằm trên máy chủ (file `.env`
và thư mục `CONFIG_DIR`), không nằm trong repo. Mỗi lần merge vào `main`, job `deploy` gọi `deploy/deploy.sh`: lấy đúng commit,
dựng lại, chờ web trả 200; web không lên thì tự quay về bản trước. Sao lưu CSDL hằng ngày bằng [`deploy/backup.sh`](deploy/backup.sh).

Cài máy chủ lần đầu, trỏ tên miền và khai báo secrets trên GitHub: xem [`deploy/README.md`](deploy/README.md).

## Quy trình làm việc nhóm

- Chỉ dùng một nhánh dài hạn là `main`, luôn ở trạng thái chạy được; nhóm không dùng nhánh `develop`. Mỗi tính năng hoặc lỗi cần sửa tách nhánh từ `main` (`feature/<số-issue>-<mô-tả>`, `fix/...`, `chore/...`, `docs/...`) rồi mở Pull Request vào `main`. CI xanh và có thành viên khác review thì merge; merge vào `main` là CD tự triển khai.
- Commit theo dạng `feat(...)`, `fix(...)`, `chore(...)`, `docs(...)`.
- Có sẵn mẫu Pull Request và mẫu issue (Epic, User Story, Task) trong thư mục [`.github`](.github); cách tổ chức issue ở mục "Quy ước issue" của [`project.md`](project.md).

## Hạn chế đã biết

- Đơn chuyển khoản đã hủy hoặc chuyển dư tiền phải hoàn tiền thủ công.
- Trang Admin cập nhật trạng thái đơn không kiểm tra đơn chuyển khoản đã trả tiền hay chưa.
- Webhook payOS cần địa chỉ công khai: trên máy chủ dùng `https://<tên miền>/saltair/api/payment/payos`. Khi chạy trên máy cá nhân, trang đặt hàng tự hỏi payOS mỗi vài giây để biết đã thanh toán chưa.
- Mỗi lần triển khai web gián đoạn khoảng một phút trong lúc Tomcat khởi động lại (chưa làm triển khai không gián đoạn).

## Tài liệu và ghi chú

- [`project.md`](project.md): đặc tả đầy đủ (chức năng theo role, quy tắc voucher, phong cách giao diện, cấu trúc package).
- Đây là dự án học tập, thương hiệu Saltair là giả lập. Ảnh sản phẩm do AI tạo hoặc lấy từ nguồn miễn phí bản quyền. Dự án chưa chọn giấy phép mã nguồn mở.

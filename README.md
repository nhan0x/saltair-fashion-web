# SALTAIR — Website Thời Trang Nam (Tách biệt Frontend & Backend)

Dự án thương mại điện tử **SALTAIR®** theo kiến trúc tách biệt hoàn toàn giữa **Frontend** (HTML/CSS/JS thuần, chia thư mục theo module, không dùng JSP) và **Backend** (Java 17 + Jakarta Servlet 6.1 REST API + MySQL 8).

## Cấu trúc thư mục

```text
saltair-fashion-web/
├── saltair-backend/           # Java 17 + Jakarta Servlet REST API (Maven WAR, không JSP)
│   ├── pom.xml
│   ├── sql/saltair.sql        # Schema & dữ liệu mẫu MySQL (15 bảng)
│   └── src/
│       ├── main/java/com/fashionweb/{api,model,service}/
│       ├── main/resources/    # db.properties, mail/payment/cloudinary.properties
│       └── main/webapp/       # WEB-INF/web.xml & assets/images/ (ảnh sản phẩm gốc)
├── docs/                      # Tài liệu dự án (ISSUE_TRACE.md: truy vết issue, PR)
└── saltair-frontend/          # Giao diện độc lập (HTML/CSS/JS thuần, chia theo module)
    ├── index.html             # Trang chủ (entry point)
    ├── shop/                  # Cửa hàng: collections, ao-nam, quan-nam, phu-kien, denim, do-thu-dong, hang-moi, ban-chay, sale, search, product-detail
    ├── collections/           # Bộ sưu tập: lookbook, collection-sportcation, collection-garfield, collection-disney
    ├── cart/                  # Giỏ hàng & Thanh toán: cart, checkout, order-pay (VietQR)
    ├── auth/                  # Xác thực: login, forgot-password, reset-password
    ├── account/               # Tài khoản khách: profile, orders, addresses, wishlist
    ├── blog/                  # Tạp chí thời trang: blog, blog-detail
    ├── info/                  # Cửa hàng & Chính sách: stores, membership, chinh-sach-*, quy-dinh-chung
    ├── admin/                 # Quản trị Admin (14 trang: index, products, product-form, categories, attributes, trash, orders, order-detail, vouchers, reviews, banners, blogs, blog-form, users)
    ├── css/
    ├── js/                    # config.js, api.js, store-api-bridge.js, customer-pages.js, main.js, products-data.js, admin/
    └── images/
```

## Hướng dẫn chạy mỗi ngày

### Chạy nhanh 1 click (tự động build, tải Maven/Tomcat nếu thiếu & đồng bộ CSDL MySQL)
- **Trên Windows (`.bat`):**
  - Double-click **`start-saltair.bat`** — tự tìm JDK/MySQL/Maven/Tomcat (tự tải Maven & Tomcat portable nếu máy chưa cài), tự nạp `saltair.sql` + dữ liệu thống kê demo vào MySQL nếu chưa có, rồi mở trình duyệt.
  - Tham số dòng lệnh tùy chọn: `start-saltair.bat rebuild` (build lại Java), `start-saltair.bat reseed` (nạp lại dữ liệu thống kê demo), `start-saltair.bat resetdb` (xóa và nạp lại toàn bộ `saltair.sql` + dữ liệu demo).
  - Double-click **`stop-saltair.bat`** để tắt cả Backend và Frontend.
- **Trên macOS (`.command`):**
  - Chạy trong Terminal tại thư mục gốc: `./start-saltair.command` (hỗ trợ `rebuild`, `reseed`, `resetdb`), hoặc **nhấn đúp** `start-saltair.command` trong Finder.
  - Dừng tất cả: `./stop-saltair.command` (hoặc nhấn đúp `stop-saltair.command`).

### 1. Chạy thủ công Backend (`saltair-backend`)
- Đảm bảo **MySQL 8** đang chạy và đã nạp `saltair-backend/sql/saltair.sql`.
- Mở thư mục `saltair-backend/` trong IntelliJ IDEA và chạy **Tomcat 11** tại context path `/saltair` (`http://localhost:8080/saltair`), **hoặc** build bằng Maven:
  ```bash
  cd saltair-backend
  mvn package
  # Deploy target/saltair.war lên Tomcat 11 (/saltair)
  ```

### 2. Chạy Frontend (`saltair-frontend`)
```bash
cd saltair-frontend
python3 -m http.server 5500
```
*(Hoặc dùng VS Code Live Server trên thư mục `saltair-frontend/` ở cổng `5500`.)*

### 3. Truy cập trên trình duyệt
- **Trang chủ (Storefront):** `http://localhost:5500/index.html`
- **Đăng nhập:** `http://localhost:5500/auth/login.html`
- **Trang Quản trị (Admin):** `http://localhost:5500/admin/index.html`

> Đổi URL Backend khi deploy bằng cách chỉnh `API_BASE` tại `saltair-frontend/js/config.js`.
>
> Giao diện chạy ở tên miền khác localhost thì khai cho Tomcat biến môi trường `CORS_ALLOWED_ORIGINS=https://<tên miền>` và `FRONTEND_BASE_URL=https://<tên miền>` (ví dụ trong `bin/setenv.sh`). Backend chỉ ghép liên kết trong mail đặt mật khẩu với địa chỉ được phép; thiếu hai biến này thì liên kết trỏ về `http://localhost:5500`.

## Tài khoản mẫu

| Vai trò | Email | Mật khẩu |
| :--- | :--- | :--- |
| **Admin** | `admin@saltair.vn` | `Admin@123` |
| **Khách hàng** | `khach@saltair.vn` | `Khach@123` |

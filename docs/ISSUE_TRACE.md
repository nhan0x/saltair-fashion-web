# Truy vết đóng issue theo hồi tố

Các issue trong file này được nhóm tạo **sau khi code đã hoàn thành** (chuẩn hóa lại ngày 06/12/2026 thành Epic / User Story / Task, xem mục 9.2 báo cáo). File này ghi lại **issue nào tương ứng với phần nào đã làm**, dẫn tới Pull Request đã merge trước đó (nếu xác định được), để đóng issue đúng theo Definition of Done (merge qua Pull Request) thay vì đóng tay không có truy vết.

Với các issue không xác định được một PR cụ thể, ghi rõ là triển khai trong giai đoạn phát triển ban đầu của dự án — trước khi nhóm áp dụng quy trình Pull Request chính thức (bắt đầu từ PR #92, xem mục 9.2 báo cáo) — thay vì suy đoán một PR không chắc chắn.

## EPIC-01 (#149): Foundation and shared environment

- **#113** [TASK-01.00.1][DEVOPS] Make sure the whole team can run the project and sync the repo — Xác nhận cả nhóm chạy được dự án thực hiện ở giai đoạn đầu; cấu hình sau đó đổi theo PR #148 (chuyển PostgreSQL 16 + Docker) rồi PR #158 (quay lại MySQL 8, bỏ Docker).
- **#115** [US-01.01] Initialize Maven project, 3-layer structure and GitHub workflow — Khởi tạo project Maven 3 tầng thực hiện ở giai đoạn đầu dự án, trước khi nhóm áp dụng quy trình Pull Request chính thức (từ PR #92); quy trình Git/GitHub sau đó được chuẩn hóa thêm ở PR #93 (đổi tầng repository thành dao), PR #148 (PostgreSQL, Selenium) và PR #157 (bỏ nhánh develop, chỉ còn main).
- **#116** [US-01.02] Database: table schema and init script — Thiết kế CSDL ban đầu dùng Flyway (V1–V5), trước PR #92. Gộp thành một script `sql/saltair.sql` ở PR #148 (PostgreSQL), sau đó quay lại MySQL 8 ở PR #158.
- **#117** [US-01.03] Shared layer: model, constant, exception, util, base filters — Dựng từ đầu dự án, trước PR #92; đổi tên tầng repository thành dao ở PR #93.
- **#118** [US-01.04] UI shell, Saltair branding and design system — Triển khai qua PR #62, #64, #66 (bố cục trang chủ, nút size, khối danh mục theo phong cách a-dam.com).
- **#119** [US-01.05] Sample data and product images for demo — Dữ liệu mẫu ban đầu ở migration V2; sinh thêm sản phẩm và ảnh ở PR #68 (prompt gen sản phẩm) và PR #71 (thêm 50 sản phẩm lô 02–06); dọn file thừa ở PR #100.
- **#120** [US-01.06] External services: mail, Cloudinary and payOS configuration — Cấu hình Cloudinary thêm ở PR #60; cấu hình mail và payOS thực hiện ở giai đoạn đầu dự án, trước PR #92.

## EPIC-02 (#150): Accounts and authorization

- **#110** [TASK-02.00.1][QA] Acceptance testing: accounts and authorization — Rà soát lại theo code hiện tại (bỏ cột `is_active`, đăng ký đổi sang gửi link đặt mật khẩu để sửa BUG-S01) trong đợt hoàn thiện trước bảo vệ, PR #148.
- **#111** [TASK-02.00.2][BACKEND] Polish: accounts and authorization (tests, docs, cleanup) — Các lớp test `PasswordUtilTest`, `AuthServiceTest`, `AuthServiceRegisterTest` được thêm trong đợt hoàn thiện trước bảo vệ, PR #148.
- **#112** [TASK-02.00.3][DOCS] Defense preparation: accounts and authorization — Tài liệu bảo vệ tổng hợp từ báo cáo mục 5.5; kịch bản demo "khóa tài khoản" cũ đã thay bằng tìm/lọc người dùng theo code hiện tại (PR #54, #148).
- **#121** [US-02.01] Register, log in and log out — Triển khai qua nhiều vòng lặp: PR #78, #79 (đăng nhập bằng mã 6 số), PR #96, #97, #98 (mật khẩu, giao diện dùng chung); lỗi BUG-S01 (đăng ký đặt sẵn mật khẩu cho khách vãng lai) được sửa bằng cách đổi sang gửi link đặt mật khẩu ở PR #148.
- **#122** [US-02.02] Forgot password and reset password by email — Triển khai ở PR #48 và PR #103; bảng `password_reset_tokens` (V5) sau đó gộp vào cột `reset_token_hash` của bảng `users`.
- **#123** [US-02.03] Authorization: AuthFilter, AdminFilter and admin session — Khách và Admin dùng chung một trang đăng nhập ở PR #98; `ApiAuthFilter`/`ApiAdminFilter` dựng ở giai đoạn đầu dự án, trước khi nhóm áp dụng quy trình Pull Request chính thức (trước PR #92).
- **#124** [US-02.04] Profile and change password — Triển khai ở giai đoạn phát triển ban đầu của dự án, trước PR #92; không có PR mã nguồn riêng vì issue được viết sau khi code đã có.
- **#125** [US-02.05] Shipping address book — Tương tự #124: triển khai ở giai đoạn đầu dự án, trước PR #92.
- **#135** [US-02.06] Wishlist — Triển khai ở giai đoạn đầu dự án, trước PR #92.

## EPIC-03 (#151): Storefront: browse, search and choose products

- **#107** [TASK-03.00.1][QA] Acceptance testing: storefront and content — Kiểm thử nghiệm thu dựa trên các chức năng đã triển khai ở PR #46, #62, #64, #66 (trang chủ, danh mục) và PR #76, #77 (tìm kiếm), PR #47 (blog).
- **#108** [TASK-03.00.2][BACKEND] Polish: storefront and content (data review, tests, docs) — `SlugUtilTest` và `PageTest` đã có sẵn trong `src/test/java` (thêm từ PR #80).
- **#109** [TASK-03.00.3][DOCS] Defense preparation: storefront and content — Tài liệu bảo vệ tổng hợp từ báo cáo mục 5.1.
- **#126** [US-03.01] Home page and about page — Triển khai ở PR #46 (dữ liệu thật), PR #62 (bố cục a-dam.com) và PR #66 (khối danh mục).
- **#127** [US-03.02] Product list: pagination, filter, sort and search — Triển khai ở PR #64 (nút size trên thẻ sản phẩm), PR #76 (endpoint tìm kiếm nhanh) và PR #77 (khung tìm kiếm trượt).
- **#128** [US-03.03] Product detail — Triển khai ở giai đoạn phát triển ban đầu của dự án, trước khi nhóm áp dụng quy trình Pull Request chính thức (trước PR #92).
- **#129** [US-03.04] Blog — Triển khai ở PR #47 (khách xem blog, Admin quản lý bài viết).

## EPIC-04 (#152): Cart, ordering and payment

- **#104** [TASK-04.00.1][QA] Acceptance testing: cart, orders and payment — Rà soát theo code hiện tại (bỏ cột `is_active` ở phần đặt hàng khi chưa đăng nhập) trong đợt hoàn thiện trước bảo vệ, PR #148.
- **#105** [TASK-04.00.2][BACKEND] Polish: cart, orders and payment (tests, real mail, known limitations) — `VoucherServiceTest`, `VoucherStatusTest` đã có sẵn (thêm từ PR #80); danh sách hạn chế cập nhật theo `README.md` hiện tại.
- **#106** [TASK-04.00.3][DOCS] Defense preparation: cart, orders and payment — Tài liệu bảo vệ tổng hợp từ báo cáo mục 5.2–5.4.
- **#130** [US-04.01] Shopping cart for guests and logged-in customers — Triển khai ở giai đoạn phát triển ban đầu của dự án, trước khi nhóm áp dụng quy trình Pull Request chính thức (trước PR #92).
- **#131** [US-04.02] Voucher: rules, discount calculation, shipping fee and admin page — Trang quản trị voucher triển khai ở PR #53; `VoucherServiceTest` thêm ở PR #80.
- **#132** [US-04.03] Checkout and guest checkout — Triển khai ở giai đoạn đầu dự án, trước PR #92; điều kiện "tài khoản bị khóa" cũ đã bỏ theo code hiện tại (không còn cột `is_active`).
- **#133** [US-04.04] Bank transfer via payOS: QR, webhook and transaction recording — Triển khai ở PR #101 (thanh toán chuyển khoản qua payOS) và PR #102 (sửa flow thanh toán QR); bảng `payment_transactions` (V3, V4) sau đó gộp vào cột `payment_tx_id` của bảng `orders`.
- **#134** [US-04.05] Customer orders: history, details, cancel and confirm received — Triển khai ở giai đoạn phát triển ban đầu của dự án, trước PR #92.
- **#141** [US-04.06] Product reviews and comment moderation — Khách viết/sửa/xóa đánh giá triển khai ở PR #44; Admin ẩn/hiện bình luận triển khai ở PR #52.
- **#143** [US-04.07] Thank-you email after a successful order — Triển khai cùng luồng thanh toán ở PR #101; hoàn thiện lại trong đợt dọn dữ liệu giả và kiểm thử toàn luồng ở PR #58.

## EPIC-05 (#153): Admin area

- **#136** [US-05.01] User management — Triển khai ở PR #54 (quản lý người dùng); chức năng khóa/mở khóa/đổi vai trò cũ đã bỏ theo code hiện tại (không còn cột `is_active`), chỉ còn xem/tìm/lọc.
- **#137** [US-05.02] Products and variants (color, size, stock) — Triển khai ở PR #45 (quản lý sản phẩm, biến thể và tồn kho).
- **#138** [US-05.03] Categories, colors, sizes and shared trash — Thùng rác chung triển khai ở PR #56; CRUD danh mục/màu/size triển khai ở giai đoạn phát triển ban đầu của dự án, trước PR #92.
- **#139** [US-05.04] Banners and blog — Quản lý banner triển khai ở PR #55; quản lý bài viết triển khai ở PR #47.
- **#140** [US-05.05] Order management — Triển khai ở PR #50 (danh sách, chi tiết đơn) và PR #51 (cập nhật trạng thái, hủy đơn).
- **#142** [US-05.06] Statistics dashboard — Triển khai ở PR #57 (dashboard thống kê từ DB); lỗi biểu đồ tràn khối khi chọn khoảng ngày dài được sửa trong đợt hoàn thiện trước bảo vệ, PR #148.

## EPIC-06 (#154): Polish, deployment and defense

- **#114** [TASK-06.00.1][DOCS] Shared slides and demo script for the defense — Nội dung slide cập nhật theo đợt hoàn thiện (CI/CD, Selenium), rồi rút gọn lại khi bỏ Docker và CD khỏi phạm vi ở PR #158.
- **#144** [US-06.01] Automated testing with JUnit 5 — Bộ JUnit ban đầu thêm ở PR #80; mở rộng và chuẩn hóa cấu trúc test ở PR #94; mở rộng thêm và thêm bộ Selenium trong đợt hoàn thiện trước bảo vệ, PR #148; CSDL chuyển về MySQL 8 ở PR #158.
- **#146** [US-06.03] CI with GitHub Actions — CI ban đầu triển khai ở giai đoạn đầu dự án; thêm job `ui-test` (Selenium) và `deploy` (CD) ở PR #148; bỏ nhánh `develop` ở PR #157; bỏ Docker và CD, chỉ còn 2 job ở PR #158.
- **#147** [US-06.04] README, About page and screenshots — Cập nhật README theo cấu hình MySQL 8 + Tomcat 11 sau khi bỏ Docker ở PR #158.

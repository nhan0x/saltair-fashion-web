# Graph Report - saltair-fashion-web  (2026-12-15)

## Corpus Check
- 160 files · ~260,755 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .properties 4, .example 4, (none) 2)

## Summary
- 1676 nodes · 5671 edges · 65 communities (33 shown, 32 thin omitted)
- Extraction: 79% EXTRACTED · 21% INFERRED · 0% AMBIGUOUS · INFERRED: 1203 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `9f8e5e6f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Admin HTTP Servlet Endpoints
- Backend JSON & Utilities
- Voucher & API Parsing Helpers
- Database & Seed Utilities
- User
- Product Reviews & Ratings
- Email & Money Utilities
- Blog Management
- Admin Dashboard Statistics
- org.junit.jupiter.api.Test
- Pagination & Slug Utilities
- Product
- Order Model & DAO
- GitHub Actions CI Pipeline
- Category Management
- Banner Management
- Cart Item & Operations
- PayOS Client & HTTP Integration
- Size
- java.sql.Connection
- Product Variants
- .doPost
- Order Pricing & Payment Method
- Statistics SQL Queries
- .isValid
- Product DAO & Storefront Service
- Customer Pages Frontend JS
- Outcome
- PayOS Webhook & Payment Config
- Payment Status & Admin Orders
- Storefront Main JS & Cart
- CORS Origin Validation
- Cart DAO & Stock Checks
- Storefront API Bridge JS
- OrderService.java
- .decide
- Cart Model & Summary
- PayOS HMAC Signature
- Admin Commerce Dashboard JS
- SeedDemoAnalytics
- Admin Catalog Frontend JS
- Admin Common Helpers JS
- Password Hashing Utility
- Admin Content Frontend JS
- Frontend API Client JS
- .store
- Daily Revenue Metrics
- .computeDiscount
- .decideRegister
- Maven Project Config
- ReviewSummaryTest.java
- epic.md
- SaltairStaticServer.java
- user-story.md
- pull_request_template.md
- Hướng dẫn chạy mỗi ngày
- task.md
- .doGet

## God Nodes (most connected - your core abstractions)
1. `Order` - 101 edges
2. `Product` - 100 edges
3. `ValidationException` - 74 edges
4. `Voucher` - 64 edges
5. `DashboardStats` - 52 edges
6. `User` - 52 edges
7. `Review` - 46 edges
8. `Blog` - 45 edges
9. `Address` - 43 edges
10. `CartItem` - 41 edges

## Surprising Connections (you probably didn't know these)
- `EPIC-04 (#152): Cart, ordering and payment` --references--> `VoucherServiceTest`  [INFERRED]
  ISSUE_TRACE.md → saltair-backend/src/test/java/com/fashionweb/service/customer/VoucherServiceTest.java
- `EPIC-02 (#150): Accounts and authorization` --references--> `AuthServiceRegisterTest`  [INFERRED]
  ISSUE_TRACE.md → saltair-backend/src/test/java/com/fashionweb/service/common/AuthServiceRegisterTest.java
- `EPIC-02 (#150): Accounts and authorization` --references--> `ApiAdminFilter`  [INFERRED]
  ISSUE_TRACE.md → saltair-backend/src/main/java/com/fashionweb/api/common/ApiAdminFilter.java
- `EPIC-04 (#152): Cart, ordering and payment` --references--> `VoucherStatusTest`  [INFERRED]
  ISSUE_TRACE.md → saltair-backend/src/test/java/com/fashionweb/service/customer/VoucherStatusTest.java
- `EPIC-02 (#150): Accounts and authorization` --references--> `ApiAuthFilter`  [INFERRED]
  ISSUE_TRACE.md → saltair-backend/src/main/java/com/fashionweb/api/common/ApiAuthFilter.java

## Import Cycles
- None detected.

## Communities (65 total, 32 thin omitted)

### Community 0 - "Admin HTTP Servlet Endpoints"
Cohesion: 0.09
Nodes (9): AdminOrderApiServlet, ApiAdminFilter, ApiAuthFilter, AuthApiServlet, CorsFilter, EncodingFilter, StaticCacheFilter, AccountApiServlet (+1 more)

### Community 1 - "Backend JSON & Utilities"
Cohesion: 0.05
Nodes (31): AdminAttributeApiServlet, AdminBannerApiServlet, AdminBlogApiServlet, AdminCategoryApiServlet, AdminDashboardApiServlet, AdminProductApiServlet, AdminReviewApiServlet, AdminTrashApiServlet (+23 more)

### Community 2 - "Voucher & API Parsing Helpers"
Cohesion: 0.08
Nodes (7): DiscountType, AMOUNT, PERCENT, Voucher, AdminVoucherService, VoucherDAO, VoucherStatusTest

### Community 4 - "User"
Cohesion: 0.06
Nodes (11): Role, ADMIN, CUSTOMER, User, UserService, AuthService, MailUtil, Authenticator (+3 more)

### Community 5 - "Product Reviews & Ratings"
Cohesion: 0.08
Nodes (3): Review, AdminReviewService, ReviewDAO

### Community 7 - "Blog Management"
Cohesion: 0.11
Nodes (4): Blog, AdminBlogService, BlogDAO, BlogService

### Community 9 - "org.junit.jupiter.api.Test"
Cohesion: 0.14
Nodes (4): AuthServiceTest, DBContextTest, ImageUploadUtilTest, TextUtilTest

### Community 14 - "GitHub Actions CI Pipeline"
Cohesion: 0.06
Nodes (35): concurrency, cancel-in-progress, group, CATALINA_HOME, MAILPIT_VERSION, TOMCAT_VERSION, jobs, test-and-build (+27 more)

### Community 15 - "Category Management"
Cohesion: 0.13
Nodes (3): Category, CategoryDAO, CategoryService

### Community 16 - "Banner Management"
Cohesion: 0.16
Nodes (4): Banner, AdminBannerService, BannerDAO, BannerService

### Community 18 - "PayOS Client & HTTP Integration"
Cohesion: 0.10
Nodes (4): PayOSClient, PaymentStatusInfo, PayOSException, PayOSClientTest

### Community 19 - "Size"
Cohesion: 0.08
Nodes (5): Color, Size, ColorDAO, SizeDAO, AttributeService

### Community 22 - ".doPost"
Cohesion: 0.11
Nodes (4): Address, AccountService, AddressDAO, WishlistDAO

### Community 23 - "Order Pricing & Payment Method"
Cohesion: 0.12
Nodes (4): CheckoutApiServlet, OrderMailService, PaymentService, PaymentLink

### Community 25 - ".isValid"
Cohesion: 0.15
Nodes (8): EPIC-01 (#149): Foundation and shared environment, EPIC-02 (#150): Accounts and authorization, EPIC-03 (#151): Storefront: browse, search and choose products, EPIC-04 (#152): Cart, ordering and payment, EPIC-05 (#153): Admin area, EPIC-06 (#154): Polish, deployment and defense, Truy vết đóng issue theo hồi tố, SlugUtilTest

### Community 27 - "Customer Pages Frontend JS"
Cohesion: 0.25
Nodes (21): computeTier(), emptyStateHtml(), esc(), fmtDate(), initAccountReviews(), initAccountShell(), initAddresses(), load() (+13 more)

### Community 28 - "Outcome"
Cohesion: 0.29
Nodes (7): Outcome, ALREADY_PAID, AMOUNT_TOO_LOW, CANCELLED, NO_ORDER, PAID, WRONG_METHOD

### Community 31 - "Payment Status & Admin Orders"
Cohesion: 0.14
Nodes (8): OrderStatus, CANCELLED, COMPLETED, PENDING, SHIPPING, AdminOrderService, OrderDAO, OrderService

### Community 32 - "Storefront Main JS & Cart"
Cohesion: 0.23
Nodes (14): addCurrentPDPToCart(), addItemToCart(), createProductCardHTML(), formatVND(), getBaseItems(), getCart(), openQuickView(), render() (+6 more)

### Community 33 - "CORS Origin Validation"
Cohesion: 0.18
Nodes (3): FrontendOrigins, FrontendOriginsTest, QrSvgTest

### Community 35 - "Storefront API Bridge JS"
Cohesion: 0.21
Nodes (10): cardHtmlFromApi(), esc(), hydrateCatalogPage(), hydrateHome(), hydrateLiveCart(), renderLive(), hydrateProductDetail(), findVariant() (+2 more)

### Community 36 - "OrderService.java"
Cohesion: 0.11
Nodes (10): CancelledBy, ADMIN, CUSTOMER, PaymentMethod, BANK_TRANSFER, COD, PaymentStatus, PAID (+2 more)

### Community 40 - "Admin Commerce Dashboard JS"
Cohesion: 0.20
Nodes (13): destroyChart(), fmtShortMoney(), initDashboard(), load(), initOrderDetail(), load(), initOrders(), load() (+5 more)

### Community 42 - "Admin Catalog Frontend JS"
Cohesion: 0.19
Nodes (11): initAttributes(), load(), render(), initCategories(), load(), render(), initProducts(), load() (+3 more)

### Community 43 - "Admin Common Helpers JS"
Cohesion: 0.22
Nodes (6): esc(), init(), paymentBadge(), renderSidebar(), showAlert(), statusBadge()

### Community 45 - "Admin Content Frontend JS"
Cohesion: 0.20
Nodes (9): initBanners(), load(), render(), initBlogs(), load(), initReviews(), load(), initUsers() (+1 more)

### Community 46 - "Frontend API Client JS"
Cohesion: 0.35
Nodes (9): base(), doneBar(), ensureDom(), hideOverlay(), labelForApi(), releaseAllButtons(), request(), showOverlay() (+1 more)

### Community 52 - ".decideRegister"
Cohesion: 0.24
Nodes (5): RegisterAction, ALREADY_REGISTERED, CREATE_AND_SEND_LINK, SEND_LINK, AuthServiceRegisterTest

### Community 57 - "epic.md"
Cohesion: 0.20
Nodes (9): Business Value, Dependencies, Epic Completion Criteria, Goal, References, Scope, Target Users, Tasks (+1 more)

### Community 59 - "user-story.md"
Cohesion: 0.22
Nodes (8): Acceptance Criteria, Business Rules, Context, Definition of Done, Implementation Notes, Links, Related Report Functions, User Story

### Community 60 - "pull_request_template.md"
Cohesion: 0.22
Nodes (8): Checklist chung, Checklist riêng dự án, Cách kiểm tra, Issue, Thay đổi dữ liệu / cấu hình, Tóm tắt, Đã làm, Ảnh chụp màn hình

### Community 61 - "Hướng dẫn chạy mỗi ngày"
Cohesion: 0.22
Nodes (8): 1. Chạy thủ công Backend (`saltair-backend`), 2. Chạy Frontend (`saltair-frontend`), 3. Truy cập trên trình duyệt, Chạy nhanh 1 click (tự động build, tải Maven/Tomcat nếu thiếu & đồng bộ CSDL MySQL), Cấu trúc thư mục, Hướng dẫn chạy mỗi ngày, SALTAIR — Website Thời Trang Nam (Tách biệt Frontend & Backend), Tài khoản mẫu

### Community 62 - "task.md"
Cohesion: 0.33
Nodes (5): Definition of Done, Description, Links, Notes, Work Items

## Knowledge Gaps
- **24 isolated node(s):** `AMOUNT`, `PERCENT`, `CANCELLED`, `COMPLETED`, `PENDING` (+19 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 284 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **32 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Product` connect `Product` to `Backend JSON & Utilities`, `Database & Seed Utilities`, `Admin Dashboard Statistics`, `.doPost`, `Size`, `Product Variants`, `.doPost`, `Product DAO & Storefront Service`, `Product Media & Metadata`, `.doGet`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **What connects `AMOUNT`, `PERCENT`, `CANCELLED` to the rest of the system?**
  _24 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Admin HTTP Servlet Endpoints` be split into smaller, more focused modules?**
  _Cohesion score 0.08805841924398626 - nodes in this community are weakly interconnected._
- **Why does `Order` connect `Order Model & DAO` to `Admin HTTP Servlet Endpoints`, `Backend JSON & Utilities`, `Database & Seed Utilities`, `OrderService.java`, `.decide`, `Email & Money Utilities`, `Pagination & Slug Utilities`, `java.sql.Connection`, `Order Pricing & Payment Method`, `Payment Status & Admin Orders`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **Should `Backend JSON & Utilities` be split into smaller, more focused modules?**
  _Cohesion score 0.05450861195542046 - nodes in this community are weakly interconnected._
- **Why does `ValidationException` connect `Backend JSON & Utilities` to `Admin HTTP Servlet Endpoints`, `Voucher & API Parsing Helpers`, `Cart DAO & Stock Checks`, `OrderService.java`, `Product Reviews & Ratings`, `Blog Management`, `Pagination & Slug Utilities`, `Category Management`, `Banner Management`, `Cart Item & Operations`, `Size`, `java.sql.Connection`, `.doPost`, `Order Pricing & Payment Method`, `Product Media & Metadata`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **Should `Voucher & API Parsing Helpers` be split into smaller, more focused modules?**
  _Cohesion score 0.07572298325722983 - nodes in this community are weakly interconnected._
# Graph Report - saltair-fashion-web  (2026-12-15)

## Corpus Check
- Large corpus: 1161 files · ~258,774 words. Semantic extraction will be expensive (many Claude tokens). Consider running on a subfolder.

## Summary
- 1606 nodes · 5578 edges · 56 communities (29 shown, 27 thin omitted)
- Extraction: 79% EXTRACTED · 21% INFERRED · 0% AMBIGUOUS · INFERRED: 1194 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Admin HTTP Servlet Endpoints
- Backend JSON & Utilities
- Voucher & API Parsing Helpers
- Database & Seed Utilities
- User & Auth Service
- Product Reviews & Ratings
- Email & Money Utilities
- Blog Management
- Admin Dashboard Statistics
- Validation & Service Tests
- Pagination & Slug Utilities
- Product Model & Admin CRUD
- Order Model & DAO
- Media Upload & Password Reset
- GitHub Actions CI Pipeline
- Category Management
- Banner Management
- Cart Item & Operations
- PayOS Client & HTTP Integration
- Color Attributes
- Admin Order Cancellation
- Product Variants
- Size Attributes
- Order Pricing & Payment Method
- Statistics SQL Queries
- Auth & CORS Servlet Filters
- Product DAO & Storefront Service
- Customer Pages Frontend JS
- PayOS Payment Attempt & Sync
- PayOS Webhook & Payment Config
- Payment Status & Admin Orders
- Storefront Main JS & Cart
- CORS Origin Validation
- Cart DAO & Stock Checks
- Storefront API Bridge JS
- Checkout API & Order Email
- Order Status & Payment Lifecycle
- Cart Model & Summary
- PayOS HMAC Signature
- Admin Commerce Dashboard JS
- Voucher Discount Calculation
- Admin Catalog Frontend JS
- Admin Common Helpers JS
- Password Hashing Utility
- Admin Content Frontend JS
- Frontend API Client JS
- Admin Product Inventory Service
- Daily Revenue Metrics
- QR SVG Generator
- Order Cancellation Attribution
- Wishlist DAO
- Maven Project Config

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
- `AdminBannerApiServlet` --references--> `AdminBannerService`  [EXTRACTED]
  saltair-backend/src/main/java/com/fashionweb/api/admin/AdminBannerApiServlet.java → saltair-backend/src/main/java/com/fashionweb/service/admin/AdminBannerService.java
- `AdminBlogApiServlet` --references--> `AdminBlogService`  [EXTRACTED]
  saltair-backend/src/main/java/com/fashionweb/api/admin/AdminBlogApiServlet.java → saltair-backend/src/main/java/com/fashionweb/service/admin/AdminBlogService.java
- `AdminDashboardApiServlet` --references--> `AdminOrderService`  [EXTRACTED]
  saltair-backend/src/main/java/com/fashionweb/api/admin/AdminDashboardApiServlet.java → saltair-backend/src/main/java/com/fashionweb/service/admin/AdminOrderService.java
- `AdminDashboardApiServlet` --references--> `AdminProductService`  [EXTRACTED]
  saltair-backend/src/main/java/com/fashionweb/api/admin/AdminDashboardApiServlet.java → saltair-backend/src/main/java/com/fashionweb/service/admin/AdminProductService.java
- `AdminOrderApiServlet` --references--> `AdminOrderService`  [EXTRACTED]
  saltair-backend/src/main/java/com/fashionweb/api/admin/AdminOrderApiServlet.java → saltair-backend/src/main/java/com/fashionweb/service/admin/AdminOrderService.java

## Import Cycles
- None detected.

## Communities (56 total, 27 thin omitted)

### Community 0 - "Admin HTTP Servlet Endpoints"
Cohesion: 0.06
Nodes (8): AdminOrderApiServlet, AuthApiServlet, AccountApiServlet, CartApiServlet, Address, ImageUploadUtil, AccountService, AddressDAO

### Community 1 - "Backend JSON & Utilities"
Cohesion: 0.07
Nodes (31): AdminAttributeApiServlet, AdminBannerApiServlet, AdminBlogApiServlet, AdminCategoryApiServlet, AdminDashboardApiServlet, AdminProductApiServlet, AdminReviewApiServlet, AdminTrashApiServlet (+23 more)

### Community 2 - "Voucher & API Parsing Helpers"
Cohesion: 0.07
Nodes (7): DiscountType, AMOUNT, PERCENT, Voucher, AdminVoucherService, VoucherDAO, VoucherStatusTest

### Community 3 - "Database & Seed Utilities"
Cohesion: 0.09
Nodes (5): SeedDemoAnalytics, VariantInfo, Page, DBContext, OrderDetailDAO

### Community 4 - "User & Auth Service"
Cohesion: 0.07
Nodes (11): User, UserService, AuthService, RegisterAction, ALREADY_REGISTERED, CREATE_AND_SEND_LINK, SEND_LINK, PasswordResetDAO (+3 more)

### Community 5 - "Product Reviews & Ratings"
Cohesion: 0.07
Nodes (5): Review, RatingSummary, AdminReviewService, ReviewDAO, ReviewSummaryTest

### Community 6 - "Email & Money Utilities"
Cohesion: 0.06
Nodes (4): OrderDetail, MailUtil, Authenticator, MoneyUtil

### Community 7 - "Blog Management"
Cohesion: 0.11
Nodes (4): Blog, AdminBlogService, BlogDAO, BlogService

### Community 9 - "Validation & Service Tests"
Cohesion: 0.12
Nodes (5): AuthServiceTest, DBContextTest, ImageUploadUtilTest, TextUtilTest, PaymentServiceTest

### Community 10 - "Pagination & Slug Utilities"
Cohesion: 0.11
Nodes (3): PageTest, MoneyUtilTest, SlugUtilTest

### Community 14 - "GitHub Actions CI Pipeline"
Cohesion: 0.06
Nodes (35): concurrency, cancel-in-progress, group, CATALINA_HOME, MAILPIT_VERSION, TOMCAT_VERSION, jobs, test-and-build (+27 more)

### Community 16 - "Banner Management"
Cohesion: 0.16
Nodes (4): Banner, AdminBannerService, BannerDAO, BannerService

### Community 18 - "PayOS Client & HTTP Integration"
Cohesion: 0.10
Nodes (4): PayOSClient, PaymentStatusInfo, PayOSException, PayOSClientTest

### Community 23 - "Order Pricing & Payment Method"
Cohesion: 0.13
Nodes (4): PaymentMethod, BANK_TRANSFER, COD, OrderMailServiceTest

### Community 25 - "Auth & CORS Servlet Filters"
Cohesion: 0.27
Nodes (5): ApiAdminFilter, ApiAuthFilter, CorsFilter, EncodingFilter, StaticCacheFilter

### Community 27 - "Customer Pages Frontend JS"
Cohesion: 0.25
Nodes (21): computeTier(), emptyStateHtml(), esc(), fmtDate(), initAccountReviews(), initAccountShell(), initAddresses(), load() (+13 more)

### Community 28 - "PayOS Payment Attempt & Sync"
Cohesion: 0.15
Nodes (9): PaymentService, Outcome, ALREADY_PAID, AMOUNT_TOO_LOW, CANCELLED, NO_ORDER, PAID, WRONG_METHOD (+1 more)

### Community 29 - "PayOS Webhook & Payment Config"
Cohesion: 0.18
Nodes (3): PaymentWebhookServlet, PaymentConfig, PaymentConfigTest

### Community 31 - "Payment Status & Admin Orders"
Cohesion: 0.20
Nodes (5): PaymentStatus, PAID, UNPAID, AdminOrderService, OrderDAO

### Community 32 - "Storefront Main JS & Cart"
Cohesion: 0.23
Nodes (14): addCurrentPDPToCart(), addItemToCart(), createProductCardHTML(), formatVND(), getBaseItems(), getCart(), openQuickView(), render() (+6 more)

### Community 35 - "Storefront API Bridge JS"
Cohesion: 0.21
Nodes (10): cardHtmlFromApi(), esc(), hydrateCatalogPage(), hydrateHome(), hydrateLiveCart(), renderLive(), hydrateProductDetail(), findVariant() (+2 more)

### Community 36 - "Checkout API & Order Email"
Cohesion: 0.23
Nodes (3): CheckoutApiServlet, OrderMailService, OrderService

### Community 37 - "Order Status & Payment Lifecycle"
Cohesion: 0.18
Nodes (5): OrderStatus, CANCELLED, COMPLETED, PENDING, SHIPPING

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

### Community 51 - "Order Cancellation Attribution"
Cohesion: 0.33
Nodes (3): CancelledBy, ADMIN, CUSTOMER

## Knowledge Gaps
- **24 isolated node(s):** `com.fashionweb:saltair-backend`, `CUSTOMER`, `ADMIN`, `PERCENT`, `AMOUNT` (+19 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 242 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **27 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Product` connect `Product Model & Admin CRUD` to `Admin HTTP Servlet Endpoints`, `Backend JSON & Utilities`, `Database & Seed Utilities`, `Admin Dashboard Statistics`, `Admin Product Inventory Service`, `Color Attributes`, `Product Variants`, `Size Attributes`, `Product DAO & Storefront Service`, `Product Media & Metadata`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **What connects `com.fashionweb:saltair-backend`, `CUSTOMER`, `ADMIN` to the rest of the system?**
  _24 weakly-connected nodes found - possible missing edges._
- **Should `Admin HTTP Servlet Endpoints` be split into smaller, more focused modules?**
  _Cohesion score 0.0585966009800855 - nodes in this community are weakly interconnected._
- **Why does `ValidationException` connect `Backend JSON & Utilities` to `Admin HTTP Servlet Endpoints`, `Voucher & API Parsing Helpers`, `Database & Seed Utilities`, `Cart DAO & Stock Checks`, `Product Reviews & Ratings`, `Blog Management`, `Validation & Service Tests`, `Category Management`, `Banner Management`, `Admin Product Inventory Service`, `Cart Item & Operations`, `Color Attributes`, `Admin Order Cancellation`, `Size Attributes`, `PayOS Payment Attempt & Sync`, `Product Media & Metadata`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `Backend JSON & Utilities` be split into smaller, more focused modules?**
  _Cohesion score 0.0662401705984273 - nodes in this community are weakly interconnected._
- **Why does `Order` connect `Order Model & DAO` to `Admin HTTP Servlet Endpoints`, `Backend JSON & Utilities`, `Database & Seed Utilities`, `Checkout API & Order Email`, `Order Status & Payment Lifecycle`, `Email & Money Utilities`, `Validation & Service Tests`, `Order Cancellation Attribution`, `Admin Order Cancellation`, `Order Pricing & Payment Method`, `PayOS Payment Attempt & Sync`, `Payment Status & Admin Orders`?**
  _High betweenness centrality (0.048) - this node is a cross-community bridge._
- **Should `Voucher & API Parsing Helpers` be split into smaller, more focused modules?**
  _Cohesion score 0.0727927927927928 - nodes in this community are weakly interconnected._
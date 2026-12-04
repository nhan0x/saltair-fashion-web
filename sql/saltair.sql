-- ============================================================================
-- SALTAIR - Script tạo CSDL và dữ liệu mẫu cho PostgreSQL (15 bảng, chuẩn 3NF)
-- Hướng dẫn:
--   1. Tạo database mới tên "saltair" trong pgAdmin / psql:
--        CREATE DATABASE saltair ENCODING 'UTF8';
--   2. Kết nối vào database "saltair" rồi chạy toàn bộ script này.
-- ============================================================================

DROP TABLE IF EXISTS blogs CASCADE;
DROP TABLE IF EXISTS banners CASCADE;
DROP TABLE IF EXISTS reviews CASCADE;
DROP TABLE IF EXISTS order_details CASCADE;
DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS vouchers CASCADE;
DROP TABLE IF EXISTS wishlists CASCADE;
DROP TABLE IF EXISTS cart_items CASCADE;
DROP TABLE IF EXISTS product_variants CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS sizes CASCADE;
DROP TABLE IF EXISTS colors CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS addresses CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- 1. Người dùng (đã bỏ is_active; gộp reset_token_hash & reset_expires_at cho Quên mật khẩu)
CREATE TABLE users (
  id               SERIAL       PRIMARY KEY,
  email            VARCHAR(150) NOT NULL UNIQUE,
  password_hash    VARCHAR(255) NULL,
  full_name        VARCHAR(100) NOT NULL,
  phone            VARCHAR(15)  NULL,
  role             VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER' CHECK (role IN ('CUSTOMER','ADMIN')),
  reset_token_hash CHAR(64)     NULL UNIQUE,
  reset_expires_at TIMESTAMP    NULL,
  created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Sổ địa chỉ giao hàng
CREATE TABLE addresses (
  id            SERIAL       PRIMARY KEY,
  user_id       INT          NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  receiver_name VARCHAR(100) NOT NULL,
  phone         VARCHAR(15)  NOT NULL,
  address_line  VARCHAR(255) NOT NULL,
  ward          VARCHAR(100) NULL,
  district      VARCHAR(100) NULL,
  city          VARCHAR(100) NOT NULL,
  is_default    BOOLEAN      NOT NULL DEFAULT FALSE,
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. Danh mục sản phẩm
CREATE TABLE categories (
  id          SERIAL       PRIMARY KEY,
  name        VARCHAR(100) NOT NULL,
  slug        VARCHAR(120) NOT NULL UNIQUE,
  image       VARCHAR(255) NULL,
  is_deleted  BOOLEAN      NOT NULL DEFAULT FALSE,
  deleted_at  TIMESTAMP    NULL,
  created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 4. Màu sắc
CREATE TABLE colors (
  id          SERIAL      PRIMARY KEY,
  name        VARCHAR(50) NOT NULL,
  code        VARCHAR(30) NOT NULL UNIQUE,
  hex_code    CHAR(7)     NOT NULL,
  is_deleted  BOOLEAN     NOT NULL DEFAULT FALSE,
  deleted_at  TIMESTAMP   NULL
);

-- 5. Kích cỡ
CREATE TABLE sizes (
  id          SERIAL      PRIMARY KEY,
  name        VARCHAR(20) NOT NULL UNIQUE,
  sort_order  INT         NOT NULL DEFAULT 0,
  is_deleted  BOOLEAN     NOT NULL DEFAULT FALSE,
  deleted_at  TIMESTAMP   NULL
);

-- 6. Sản phẩm
CREATE TABLE products (
  id           SERIAL        PRIMARY KEY,
  category_id  INT           NOT NULL REFERENCES categories (id),
  name         VARCHAR(150)  NOT NULL,
  slug         VARCHAR(170)  NOT NULL UNIQUE,
  description  TEXT          NULL,
  price        NUMERIC(12,0) NOT NULL CHECK (price > 0),
  image        VARCHAR(255)  NULL,
  image_thumb  VARCHAR(255)  NULL,
  is_featured  BOOLEAN       NOT NULL DEFAULT FALSE,
  is_deleted   BOOLEAN       NOT NULL DEFAULT FALSE,
  deleted_at   TIMESTAMP     NULL,
  created_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_products_deleted_created ON products (is_deleted, created_at);
CREATE INDEX idx_products_price ON products (price);

-- 7. Biến thể sản phẩm (Màu x Size + tồn kho)
CREATE TABLE product_variants (
  id          SERIAL PRIMARY KEY,
  product_id  INT    NOT NULL REFERENCES products (id),
  color_id    INT    NOT NULL REFERENCES colors (id),
  size_id     INT    NOT NULL REFERENCES sizes (id),
  stock       INT    NOT NULL DEFAULT 0 CHECK (stock >= 0),
  UNIQUE (product_id, color_id, size_id)
);

-- 8. Giỏ hàng (đã gộp bảng carts vào cart_items bằng user_id)
CREATE TABLE cart_items (
  id          SERIAL PRIMARY KEY,
  user_id     INT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  variant_id  INT    NOT NULL REFERENCES product_variants (id),
  quantity    INT    NOT NULL DEFAULT 1 CHECK (quantity > 0),
  UNIQUE (user_id, variant_id)
);

-- 9. Danh sách yêu thích
CREATE TABLE wishlists (
  user_id     INT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  product_id  INT       NOT NULL REFERENCES products (id),
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, product_id)
);

-- 10. Mã giảm giá (Voucher)
CREATE TABLE vouchers (
  id               SERIAL        PRIMARY KEY,
  code             VARCHAR(30)   NOT NULL UNIQUE,
  description      VARCHAR(255)  NULL,
  discount_type    VARCHAR(20)   NOT NULL CHECK (discount_type IN ('PERCENT','AMOUNT')),
  discount_value   NUMERIC(12,0) NOT NULL CHECK (discount_value > 0),
  max_discount     NUMERIC(12,0) NULL,
  min_order_amount NUMERIC(12,0) NOT NULL DEFAULT 0,
  category_id      INT           NULL REFERENCES categories (id),
  start_date       TIMESTAMP     NOT NULL,
  end_date         TIMESTAMP     NOT NULL,
  usage_limit      INT           NOT NULL,
  used_count       INT           NOT NULL DEFAULT 0,
  per_user_limit   INT           NOT NULL DEFAULT 1,
  is_active        BOOLEAN       NOT NULL DEFAULT TRUE,
  created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CHECK (discount_type <> 'PERCENT' OR discount_value <= 100),
  CHECK (end_date >= start_date),
  CHECK (usage_limit > 0 AND per_user_limit > 0),
  CHECK (used_count >= 0 AND used_count <= usage_limit)
);

-- 11. Đơn hàng (gộp payment_tx_id để chống xử lý trùng webhook payOS)
CREATE TABLE orders (
  id               SERIAL        PRIMARY KEY,
  order_code       VARCHAR(20)   NOT NULL UNIQUE,
  user_id          INT           NOT NULL REFERENCES users (id),
  receiver_name    VARCHAR(100)  NOT NULL,
  receiver_phone   VARCHAR(15)   NOT NULL,
  shipping_address VARCHAR(300)  NOT NULL,
  note             VARCHAR(500)  NULL,
  payment_method   VARCHAR(20)   NOT NULL DEFAULT 'COD' CHECK (payment_method IN ('COD','BANK_TRANSFER')),
  payment_status   VARCHAR(20)   NOT NULL DEFAULT 'UNPAID' CHECK (payment_status IN ('UNPAID','PAID')),
  payment_attempts INT           NOT NULL DEFAULT 0 CHECK (payment_attempts >= 0),
  payment_tx_id    VARCHAR(64)   NULL UNIQUE,
  status           VARCHAR(20)   NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','SHIPPING','COMPLETED','CANCELLED')),
  subtotal         NUMERIC(12,0) NOT NULL,
  discount_amount  NUMERIC(12,0) NOT NULL DEFAULT 0,
  shipping_fee     NUMERIC(12,0) NOT NULL DEFAULT 0,
  total_amount     NUMERIC(12,0) NOT NULL,
  voucher_id       INT           NULL REFERENCES vouchers (id),
  voucher_code     VARCHAR(30)   NULL,
  cancel_reason    VARCHAR(255)  NULL,
  cancelled_by     VARCHAR(20)   NULL CHECK (cancelled_by IN ('CUSTOMER','ADMIN')),
  created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  completed_at     TIMESTAMP     NULL,
  CHECK (subtotal >= 0 AND discount_amount >= 0 AND shipping_fee >= 0),
  CHECK (discount_amount <= subtotal),
  CHECK (total_amount = subtotal - discount_amount + shipping_fee)
);
CREATE INDEX idx_orders_user_created ON orders (user_id, created_at);
CREATE INDEX idx_orders_status_created ON orders (status, created_at);

-- 12. Chi tiết đơn hàng
CREATE TABLE order_details (
  id           SERIAL        PRIMARY KEY,
  order_id     INT           NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
  variant_id   INT           NOT NULL REFERENCES product_variants (id),
  product_id   INT           NOT NULL REFERENCES products (id),
  product_name VARCHAR(150)  NOT NULL,
  color_name   VARCHAR(50)   NOT NULL,
  size_name    VARCHAR(20)   NOT NULL,
  image        VARCHAR(255)  NULL,
  unit_price   NUMERIC(12,0) NOT NULL,
  quantity     INT           NOT NULL CHECK (quantity > 0),
  line_total   NUMERIC(12,0) NOT NULL CHECK (line_total = unit_price * quantity)
);

-- 13. Đánh giá sản phẩm
CREATE TABLE reviews (
  id          SERIAL        PRIMARY KEY,
  user_id     INT           NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  product_id  INT           NOT NULL REFERENCES products (id),
  rating      SMALLINT      NOT NULL CHECK (rating BETWEEN 1 AND 5),
  comment     VARCHAR(1000) NULL,
  is_hidden   BOOLEAN       NOT NULL DEFAULT FALSE,
  created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (user_id, product_id)
);
CREATE INDEX idx_reviews_product_hidden ON reviews (product_id, is_hidden);

-- 14. Banner trang chủ
CREATE TABLE banners (
  id          SERIAL       PRIMARY KEY,
  title       VARCHAR(150) NOT NULL,
  image       VARCHAR(255) NOT NULL,
  link_url    VARCHAR(255) NULL,
  sort_order  INT          NOT NULL DEFAULT 0,
  is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
  created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 15. Bài viết (Blog)
CREATE TABLE blogs (
  id            SERIAL       PRIMARY KEY,
  author_id     INT          NOT NULL REFERENCES users (id),
  title         VARCHAR(200) NOT NULL,
  slug          VARCHAR(220) NOT NULL UNIQUE,
  summary       VARCHAR(500) NULL,
  content       TEXT         NOT NULL,
  cover_image   VARCHAR(255) NULL,
  is_published  BOOLEAN      NOT NULL DEFAULT TRUE,
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_blogs_published_created ON blogs (is_published, created_at);

-- ============================================================================
-- DỮ LIỆU MẪU
-- Tài khoản demo (email / mật khẩu):
--   ADMIN    admin@saltair.vn / Admin@123
--   CUSTOMER khach@saltair.vn / Khach@123
--   CUSTOMER lan.tran@example.com, hoang.le@example.com, mai.pham@example.com, duc.vo@example.com / Khach@123
-- ============================================================================

INSERT INTO users (id, email, password_hash, full_name, phone, role, created_at, updated_at) VALUES
  (1, 'admin@saltair.vn', 'pbkdf2_sha256$600000$Dz71phgT78RxebdMVnPhSg==$mjC7HZIMgD8ZiSW7gH21XsS2uzKcQj2S+CBCgl/0DgM=', 'Quản trị Saltair', '0900000001', 'ADMIN', '2026-09-01 08:00:00', '2026-09-01 08:00:00'),
  (2, 'khach@saltair.vn', 'pbkdf2_sha256$600000$LePyNaHqIAe3wZyTY7+U5w==$edaJcFuLa/e4Ru77oSy9FURUhEmdafntQ/RgRP2vdj0=', 'Nguyễn Minh Anh', '0900000002', 'CUSTOMER', '2026-10-05 09:30:00', '2026-10-05 09:30:00'),
  (3, 'lan.tran@example.com', 'pbkdf2_sha256$600000$ayyBakEZugNAx6W0i5cGmg==$l+HWF2h7YXRoL1hZpTGyV3VOZ7T+LvVXtHJa6X/r4hM=', 'Trần Ngọc Lan', '0900000003', 'CUSTOMER', '2026-10-08 14:10:00', '2026-10-08 14:10:00'),
  (4, 'hoang.le@example.com', 'pbkdf2_sha256$600000$7/ibAbr8q7dRMOYAsz5ISA==$qs844zedKnLCLlaVCqv9BEcTY+sUuNpFgsdgjTDmPjc=', 'Lê Quốc Hoàng', '0900000004', 'CUSTOMER', '2026-10-12 19:45:00', '2026-10-12 19:45:00'),
  (5, 'mai.pham@example.com', 'pbkdf2_sha256$600000$2pyTtaABlRLERDE6wJxZ+A==$9VsIIKc8rzPk1fHo78J7rtcgy857YyT8NiKXkiYJEDk=', 'Phạm Thanh Mai', '0900000005', 'CUSTOMER', '2026-10-15 11:00:00', '2026-10-15 11:00:00'),
  (6, 'duc.vo@example.com', 'pbkdf2_sha256$600000$HKkNeSIHgn/lOTDWDNklmg==$+TR8iw2pi9ujDUDgtAyfuQykMMPnpMoWpPr2An+aw5A=', 'Võ Minh Đức', '0900000006', 'CUSTOMER', '2026-10-20 16:20:00', '2026-10-20 16:20:00');

INSERT INTO addresses (id, user_id, receiver_name, phone, address_line, ward, district, city, is_default, created_at) VALUES
  (1, 2, 'Nguyễn Minh Anh', '0900000002', '12 Nguyễn Huệ', 'Phường Bến Nghé', 'Quận 1', 'TP. Hồ Chí Minh', TRUE, '2026-10-05 09:40:00'),
  (2, 2, 'Nguyễn Minh Anh', '0900000002', '88 Trần Hưng Đạo', 'Phường 7', 'Quận 5', 'TP. Hồ Chí Minh', FALSE, '2026-10-18 20:00:00'),
  (3, 3, 'Trần Ngọc Lan', '0900000003', '45 Lê Lợi', 'Phường Bến Thành', 'Quận 1', 'TP. Hồ Chí Minh', TRUE, '2026-10-08 14:20:00'),
  (4, 4, 'Lê Quốc Hoàng', '0900000004', '27 Hai Bà Trưng', 'Phường Tân Định', 'Quận 1', 'TP. Hồ Chí Minh', TRUE, '2026-10-12 19:55:00'),
  (5, 5, 'Phạm Thanh Mai', '0900000005', '15 Phan Chu Trinh', 'Phường 12', 'Quận Bình Thạnh', 'TP. Hồ Chí Minh', TRUE, '2026-10-15 11:10:00'),
  (6, 6, 'Võ Minh Đức', '0900000006', '102 Nguyễn Thị Minh Khai', 'Phường Võ Thị Sáu', 'Quận 3', 'TP. Hồ Chí Minh', TRUE, '2026-10-20 16:30:00');

INSERT INTO categories (id, name, slug, image, created_at) VALUES
  (1, 'Áo thun và Polo', 'ao-thun-polo', 'assets/images/categories/ao-thun-polo.jpg', '2026-10-01 09:00:00'),
  (2, 'Áo nỉ và Hoodie', 'ao-ni-hoodie', 'assets/images/categories/ao-ni-hoodie.jpg', '2026-10-01 09:00:00'),
  (3, 'Áo khoác', 'ao-khoac', 'assets/images/categories/ao-khoac.jpg', '2026-10-01 09:00:00'),
  (4, 'Quần', 'quan', 'assets/images/categories/quan.jpg', '2026-10-01 09:00:00');

INSERT INTO colors (id, name, code, hex_code) VALUES
  (1, 'Trắng ngà', 'trang-nga', '#F3EFE6'),
  (2, 'Đen', 'den', '#111111'),
  (3, 'Xanh navy', 'xanh-navy', '#14213D'),
  (4, 'Xanh biển nhạt', 'xanh-bien-nhat', '#A9CCE3'),
  (5, 'Xám', 'xam', '#9CA3AF'),
  (6, 'Be cát', 'be-cat', '#D8C3A5');

INSERT INTO sizes (id, name, sort_order) VALUES
  (1, 'S', 1),
  (2, 'M', 2),
  (3, 'L', 3),
  (4, 'XL', 4);

INSERT INTO products (id, category_id, name, slug, description, price, image, image_thumb, is_featured, is_deleted, deleted_at, created_at, updated_at) VALUES
  (1, 1, 'Áo thun cổ tròn', 'ao-thun-co-tron', 'Áo thun cotton cổ tròn, tay ngắn, form regular dễ mặc hằng ngày.', 199000, 'assets/images/products/ao-thun-co-tron.jpg', 'assets/images/products/ao-thun-co-tron.jpg', TRUE, FALSE, NULL, '2026-10-01 10:00:00', '2026-10-01 10:00:00'),
  (2, 1, 'Áo thun oversize', 'ao-thun-oversize', 'Áo thun form rộng vai trễ, cotton dày dặn, đứng form.', 249000, 'assets/images/products/ao-thun-oversize.jpg', 'assets/images/products/ao-thun-oversize.jpg', FALSE, FALSE, NULL, '2026-10-02 10:00:00', '2026-10-02 10:00:00'),
  (3, 1, 'Áo thun kẻ sọc ngang', 'ao-thun-ke-soc-ngang', 'Áo thun kẻ sọc ngang mảnh, gợi nhớ phong cách thủy thủ.', 279000, 'assets/images/products/ao-thun-ke-soc-ngang.jpg', 'assets/images/products/ao-thun-ke-soc-ngang.jpg', FALSE, FALSE, NULL, '2026-10-03 10:00:00', '2026-10-03 10:00:00'),
  (4, 1, 'Áo polo', 'ao-polo', 'Áo polo vải pique thoáng khí, cổ bẻ nhỏ gọn, hai nút.', 329000, 'assets/images/products/ao-polo.jpg', 'assets/images/products/ao-polo.jpg', FALSE, FALSE, NULL, '2026-10-04 10:00:00', '2026-10-04 10:00:00'),
  (5, 1, 'Áo ba lỗ', 'ao-ba-lo', 'Áo ba lỗ gân cotton co giãn, mặc riêng hoặc lót trong.', 199000, 'assets/images/products/ao-ba-lo.jpg', 'assets/images/products/ao-ba-lo.jpg', TRUE, FALSE, NULL, '2026-10-05 10:00:00', '2026-10-05 10:00:00'),
  (6, 1, 'Áo thun dài tay', 'ao-thun-dai-tay', 'Áo thun dài tay cổ tròn, phù hợp những ngày gió biển.', 349000, 'assets/images/products/ao-thun-dai-tay.jpg', 'assets/images/products/ao-thun-dai-tay.jpg', FALSE, FALSE, NULL, '2026-10-06 10:00:00', '2026-10-06 10:00:00'),
  (7, 2, 'Hoodie cơ bản', 'hoodie-co-ban', 'Hoodie chui đầu có mũ dây rút và túi kangaroo, nỉ bông mềm.', 499000, 'assets/images/products/hoodie-co-ban.jpg', 'assets/images/products/hoodie-co-ban.jpg', FALSE, FALSE, NULL, '2026-10-07 10:00:00', '2026-10-07 10:00:00'),
  (8, 2, 'Áo nỉ cổ tròn', 'ao-ni-co-tron', 'Áo nỉ cổ tròn, bo gấu và tay, bề mặt nỉ lì.', 429000, 'assets/images/products/ao-ni-co-tron.jpg', 'assets/images/products/ao-ni-co-tron.jpg', FALSE, FALSE, NULL, '2026-10-08 10:00:00', '2026-10-08 10:00:00'),
  (9, 2, 'Hoodie khóa kéo', 'hoodie-zip', 'Hoodie khóa kéo hai túi trước, mũ dây rút.', 549000, 'assets/images/products/hoodie-zip.jpg', 'assets/images/products/hoodie-zip.jpg', TRUE, FALSE, NULL, '2026-10-09 10:00:00', '2026-10-09 10:00:00'),
  (10, 2, 'Áo len mỏng', 'ao-len-mong', 'Áo len mỏng dệt kim mịn, mặc layer rất nhẹ.', 399000, 'assets/images/products/ao-len-mong.jpg', 'assets/images/products/ao-len-mong.jpg', FALSE, FALSE, NULL, '2026-10-10 10:00:00', '2026-10-10 10:00:00'),
  (11, 2, 'Áo nỉ cổ lọ', 'ao-ni-co-lo', 'Áo nỉ cổ lọ thấp, ấm vừa phải cho buổi sáng se lạnh.', 459000, 'assets/images/products/ao-ni-co-lo.jpg', 'assets/images/products/ao-ni-co-lo.jpg', FALSE, FALSE, NULL, '2026-10-11 10:00:00', '2026-10-11 10:00:00'),
  (12, 2, 'Hoodie oversize', 'hoodie-oversize', 'Hoodie form rộng vai trễ, mũ dày giữ form.', 599000, 'assets/images/products/hoodie-oversize.jpg', 'assets/images/products/hoodie-oversize.jpg', FALSE, FALSE, NULL, '2026-10-12 10:00:00', '2026-10-12 10:00:00'),
  (13, 3, 'Áo khoác gió', 'ao-khoac-gio', 'Áo khoác gió nhẹ có mũ, khóa kéo, chống gió và mưa nhỏ.', 599000, 'assets/images/products/ao-khoac-gio.jpg', 'assets/images/products/ao-khoac-gio.jpg', TRUE, FALSE, NULL, '2026-10-13 10:00:00', '2026-10-13 10:00:00'),
  (14, 3, 'Áo khoác bomber', 'ao-khoac-bomber', 'Áo khoác bomber cổ, tay và gấu bo gân.', 699000, 'assets/images/products/ao-khoac-bomber.jpg', 'assets/images/products/ao-khoac-bomber.jpg', FALSE, FALSE, NULL, '2026-10-14 10:00:00', '2026-10-14 10:00:00'),
  (15, 3, 'Áo khoác jeans', 'ao-khoac-jeans', 'Áo khoác denim kiểu trucker, cài nút, hai túi ngực.', 799000, 'assets/images/products/ao-khoac-jeans.jpg', 'assets/images/products/ao-khoac-jeans.jpg', FALSE, FALSE, NULL, '2026-10-15 10:00:00', '2026-10-15 10:00:00'),
  (16, 3, 'Áo khoác linen', 'ao-khoac-linen', 'Áo khoác kiểu sơ mi bằng linen thoáng mát, hai túi ngực.', 749000, 'assets/images/products/ao-khoac-linen.jpg', 'assets/images/products/ao-khoac-linen.jpg', FALSE, FALSE, NULL, '2026-10-16 10:00:00', '2026-10-16 10:00:00'),
  (17, 3, 'Áo khoác dù', 'ao-khoac-du', 'Áo khoác dù nylon mỏng nhẹ, cổ đứng, khóa kéo.', 549000, 'assets/images/products/ao-khoac-du.jpg', 'assets/images/products/ao-khoac-du.jpg', TRUE, FALSE, NULL, '2026-10-17 10:00:00', '2026-10-17 10:00:00'),
  (18, 3, 'Áo khoác chống nắng', 'ao-khoac-chong-nang', 'Áo khoác mỏng chống nắng có mũ, gấp gọn bỏ túi.', 499000, 'assets/images/products/ao-khoac-chong-nang.jpg', 'assets/images/products/ao-khoac-chong-nang.jpg', FALSE, FALSE, NULL, '2026-10-18 10:00:00', '2026-10-18 10:00:00'),
  (19, 4, 'Quần short', 'quan-short', 'Quần short chino cotton, dài ngang trên gối.', 299000, 'assets/images/products/quan-short.jpg', 'assets/images/products/quan-short.jpg', FALSE, FALSE, NULL, '2026-10-19 10:00:00', '2026-10-19 10:00:00'),
  (20, 4, 'Quần dài ống suông', 'quan-ong-suong', 'Quần dài ống suông vải twill, lưng cài nút.', 449000, 'assets/images/products/quan-ong-suong.jpg', 'assets/images/products/quan-ong-suong.jpg', FALSE, FALSE, NULL, '2026-10-20 10:00:00', '2026-10-20 10:00:00'),
  (21, 4, 'Quần jogger', 'quan-jogger', 'Quần jogger nỉ, lưng thun dây rút, bo gấu.', 429000, 'assets/images/products/quan-jogger.jpg', 'assets/images/products/quan-jogger.jpg', TRUE, FALSE, NULL, '2026-10-21 10:00:00', '2026-10-21 10:00:00'),
  (22, 4, 'Quần kaki', 'quan-kaki', 'Quần kaki dáng slim-straight, vải đứng form.', 499000, 'assets/images/products/quan-kaki.jpg', 'assets/images/products/quan-kaki.jpg', FALSE, FALSE, NULL, '2026-10-22 10:00:00', '2026-10-22 10:00:00'),
  (23, 4, 'Quần short biển', 'quan-short-bien', 'Quần short biển khô nhanh, lưng dây rút.', 349000, 'assets/images/products/quan-short-bien.jpg', 'assets/images/products/quan-short-bien.jpg', FALSE, FALSE, NULL, '2026-10-23 10:00:00', '2026-10-23 10:00:00'),
  (24, 4, 'Quần linen', 'quan-linen', 'Quần linen ống rộng, lưng dây rút, rất thoáng.', 549000, 'assets/images/products/quan-linen.jpg', 'assets/images/products/quan-linen.jpg', FALSE, FALSE, NULL, '2026-10-24 10:00:00', '2026-10-24 10:00:00');

INSERT INTO product_variants (id, product_id, color_id, size_id, stock) VALUES
  (1, 1, 1, 1, 12), (2, 1, 1, 2, 0), (3, 1, 1, 3, 9), (4, 1, 1, 4, 16),
  (5, 1, 2, 1, 15), (6, 1, 2, 2, 5), (7, 1, 2, 3, 12), (8, 1, 2, 4, 0),
  (9, 1, 3, 1, 18), (10, 1, 3, 2, 8), (11, 1, 3, 3, 15), (12, 1, 3, 4, 5),
  (13, 2, 1, 1, 17), (14, 2, 1, 2, 7), (15, 2, 1, 3, 14), (16, 2, 1, 4, 0),
  (17, 2, 5, 1, 12), (18, 2, 5, 2, 0), (19, 2, 5, 3, 9), (20, 2, 5, 4, 16),
  (21, 2, 6, 1, 15), (22, 2, 6, 2, 5), (23, 2, 6, 3, 12), (24, 2, 6, 4, 0),
  (25, 3, 3, 1, 11), (26, 3, 3, 2, 18), (27, 3, 3, 3, 8), (28, 3, 3, 4, 15),
  (29, 3, 4, 1, 14), (30, 3, 4, 2, 0), (31, 3, 4, 3, 11), (32, 3, 4, 4, 18),
  (33, 4, 1, 1, 10), (34, 4, 1, 2, 17), (35, 4, 1, 3, 7), (36, 4, 1, 4, 14),
  (37, 4, 3, 1, 16), (38, 4, 3, 2, 6), (39, 4, 3, 3, 13), (40, 4, 3, 4, 0),
  (41, 4, 4, 1, 0), (42, 4, 4, 2, 9), (43, 4, 4, 3, 16), (44, 4, 4, 4, 6),
  (45, 5, 1, 1, 15), (46, 5, 1, 2, 5), (47, 5, 1, 3, 12), (48, 5, 1, 4, 0),
  (49, 5, 2, 1, 18), (50, 5, 2, 2, 8), (51, 5, 2, 3, 15), (52, 5, 2, 4, 5),
  (53, 5, 6, 1, 13), (54, 5, 6, 2, 0), (55, 5, 6, 3, 10), (56, 5, 6, 4, 17),
  (57, 6, 2, 1, 6), (58, 6, 2, 2, 13), (59, 6, 2, 3, 0), (60, 6, 2, 4, 10),
  (61, 6, 5, 1, 15), (62, 6, 5, 2, 5), (63, 6, 5, 3, 12), (64, 6, 5, 4, 0),
  (65, 6, 6, 1, 18), (66, 6, 6, 2, 8), (67, 6, 6, 3, 15), (68, 6, 6, 4, 5),
  (69, 7, 5, 1, 0), (70, 7, 5, 2, 10), (71, 7, 5, 3, 17), (72, 7, 5, 4, 7),
  (73, 7, 2, 1, 11), (74, 7, 2, 2, 18), (75, 7, 2, 3, 8), (76, 7, 2, 4, 15),
  (77, 7, 6, 1, 6), (78, 7, 6, 2, 13), (79, 7, 6, 3, 0), (80, 7, 6, 4, 10),
  (81, 8, 5, 1, 8), (82, 8, 5, 2, 15), (83, 8, 5, 3, 5), (84, 8, 5, 4, 12),
  (85, 8, 3, 1, 0), (86, 8, 3, 2, 9), (87, 8, 3, 3, 16), (88, 8, 3, 4, 6),
  (89, 8, 1, 1, 13), (90, 8, 1, 2, 0), (91, 8, 1, 3, 10), (92, 8, 1, 4, 17),
  (93, 9, 2, 1, 0), (94, 9, 2, 2, 11), (95, 9, 2, 3, 18), (96, 9, 2, 4, 8),
  (97, 9, 5, 1, 13), (98, 9, 5, 2, 0), (99, 9, 5, 3, 10), (100, 9, 5, 4, 17),
  (101, 9, 3, 1, 7), (102, 9, 3, 2, 14), (103, 9, 3, 3, 0), (104, 9, 3, 4, 11),
  (105, 10, 6, 1, 0), (106, 10, 6, 2, 11), (107, 10, 6, 3, 18), (108, 10, 6, 4, 8),
  (109, 10, 4, 1, 15), (110, 10, 4, 2, 5), (111, 10, 4, 3, 12), (112, 10, 4, 4, 0),
  (113, 10, 5, 1, 18), (114, 10, 5, 2, 8), (115, 10, 5, 3, 15), (116, 10, 5, 4, 5),
  (117, 11, 2, 1, 14), (118, 11, 2, 2, 0), (119, 11, 2, 3, 11), (120, 11, 2, 4, 18),
  (121, 11, 1, 1, 11), (122, 11, 1, 2, 18), (123, 11, 1, 3, 8), (124, 11, 1, 4, 15),
  (125, 11, 6, 1, 9), (126, 11, 6, 2, 16), (127, 11, 6, 3, 6), (128, 11, 6, 4, 13),
  (129, 12, 1, 1, 16), (130, 12, 1, 2, 6), (131, 12, 1, 3, 13), (132, 12, 1, 4, 0),
  (133, 12, 4, 1, 8), (134, 12, 4, 2, 15), (135, 12, 4, 3, 5), (136, 12, 4, 4, 12),
  (137, 12, 5, 1, 11), (138, 12, 5, 2, 18), (139, 12, 5, 3, 8), (140, 12, 5, 4, 15),
  (141, 13, 3, 1, 10), (142, 13, 3, 2, 17), (143, 13, 3, 3, 7), (144, 13, 3, 4, 14),
  (145, 13, 2, 1, 7), (146, 13, 2, 2, 14), (147, 13, 2, 3, 0), (148, 13, 2, 4, 11),
  (149, 13, 4, 1, 13), (150, 13, 4, 2, 0), (151, 13, 4, 3, 10), (152, 13, 4, 4, 17),
  (153, 14, 2, 1, 12), (154, 14, 2, 2, 0), (155, 14, 2, 3, 9), (156, 14, 2, 4, 16),
  (157, 14, 3, 1, 15), (158, 14, 3, 2, 5), (159, 14, 3, 3, 12), (160, 14, 3, 4, 0),
  (161, 14, 6, 1, 7), (162, 14, 6, 2, 14), (163, 14, 6, 3, 0), (164, 14, 6, 4, 11),
  (165, 15, 4, 1, 6), (166, 15, 4, 2, 13), (167, 15, 4, 3, 0), (168, 15, 4, 4, 10),
  (169, 15, 3, 1, 0), (170, 15, 3, 2, 10), (171, 15, 3, 3, 17), (172, 15, 3, 4, 7),
  (173, 16, 6, 1, 17), (174, 16, 6, 2, 7), (175, 16, 6, 3, 14), (176, 16, 6, 4, 0),
  (177, 16, 1, 1, 0), (178, 16, 1, 2, 9), (179, 16, 1, 3, 16), (180, 16, 1, 4, 6),
  (181, 17, 2, 1, 10), (182, 17, 2, 2, 17), (183, 17, 2, 3, 7), (184, 17, 2, 4, 14),
  (185, 17, 5, 1, 0), (186, 17, 5, 2, 9), (187, 17, 5, 3, 16), (188, 17, 5, 4, 6),
  (189, 17, 3, 1, 13), (190, 17, 3, 2, 0), (191, 17, 3, 3, 10), (192, 17, 3, 4, 17),
  (193, 18, 5, 1, 7), (194, 18, 5, 2, 14), (195, 18, 5, 3, 0), (196, 18, 5, 4, 11),
  (197, 18, 4, 1, 0), (198, 18, 4, 2, 11), (199, 18, 4, 3, 18), (200, 18, 4, 4, 8),
  (201, 18, 6, 1, 10), (202, 18, 6, 2, 17), (203, 18, 6, 3, 7), (204, 18, 6, 4, 14),
  (205, 19, 6, 1, 15), (206, 19, 6, 2, 5), (207, 19, 6, 3, 12), (208, 19, 6, 4, 0),
  (209, 19, 2, 1, 0), (210, 19, 2, 2, 10), (211, 19, 2, 3, 17), (212, 19, 2, 4, 7),
  (213, 19, 3, 1, 6), (214, 19, 3, 2, 13), (215, 19, 3, 3, 0), (216, 19, 3, 4, 10),
  (217, 20, 2, 1, 8), (218, 20, 2, 2, 15), (219, 20, 2, 3, 5), (220, 20, 2, 4, 12),
  (221, 20, 5, 1, 17), (222, 20, 5, 2, 7), (223, 20, 5, 3, 14), (224, 20, 5, 4, 0),
  (225, 20, 6, 1, 0), (226, 20, 6, 2, 10), (227, 20, 6, 3, 17), (228, 20, 6, 4, 7),
  (229, 21, 5, 1, 5), (230, 21, 5, 2, 12), (231, 21, 5, 3, 0), (232, 21, 5, 4, 9),
  (233, 21, 2, 1, 13), (234, 21, 2, 2, 0), (235, 21, 2, 3, 10), (236, 21, 2, 4, 17),
  (237, 21, 3, 1, 16), (238, 21, 3, 2, 6), (239, 21, 3, 3, 13), (240, 21, 3, 4, 0),
  (241, 22, 6, 1, 13), (242, 22, 6, 2, 0), (243, 22, 6, 3, 10), (244, 22, 6, 4, 17),
  (245, 22, 3, 1, 0), (246, 22, 3, 2, 11), (247, 22, 3, 3, 18), (248, 22, 3, 4, 8),
  (249, 22, 5, 1, 10), (250, 22, 5, 2, 17), (251, 22, 5, 3, 7), (252, 22, 5, 4, 14),
  (253, 23, 4, 1, 12), (254, 23, 4, 2, 0), (255, 23, 4, 3, 9), (256, 23, 4, 4, 16),
  (257, 23, 3, 1, 9), (258, 23, 3, 2, 16), (259, 23, 3, 3, 6), (260, 23, 3, 4, 13),
  (261, 23, 1, 1, 0), (262, 23, 1, 2, 10), (263, 23, 1, 3, 17), (264, 23, 1, 4, 7),
  (265, 24, 6, 1, 6), (266, 24, 6, 2, 13), (267, 24, 6, 3, 0), (268, 24, 6, 4, 10),
  (269, 24, 1, 1, 8), (270, 24, 1, 2, 15), (271, 24, 1, 3, 5), (272, 24, 1, 4, 12),
  (273, 24, 4, 1, 17), (274, 24, 4, 2, 7), (275, 24, 4, 3, 14), (276, 24, 4, 4, 0);

INSERT INTO cart_items (id, user_id, variant_id, quantity) VALUES
  (1, 2, 2, 1),
  (2, 2, 83, 2);

INSERT INTO wishlists (user_id, product_id, created_at) VALUES
  (2, 1, '2026-10-30 21:00:00'),
  (2, 7, '2026-10-31 08:00:00'),
  (2, 13, '2026-11-01 19:00:00'),
  (2, 19, '2026-11-02 13:00:00'),
  (3, 4, '2026-11-03 10:00:00'),
  (4, 15, '2026-11-04 22:00:00');

INSERT INTO vouchers (id, code, description, discount_type, discount_value, max_discount, min_order_amount, category_id, start_date, end_date, usage_limit, used_count, per_user_limit, is_active, created_at) VALUES
  (1, 'WELCOME10', 'Giảm 10% cho đơn đầu tiên, tối đa 50.000đ', 'PERCENT', 10, 50000, 200000, NULL, '2026-10-01 00:00:00', '2026-12-31 23:59:00', 500, 3, 1, TRUE, '2026-10-01 00:00:00'),
  (2, 'GIAM50K', 'Giảm 50.000đ cho đơn áo khoác từ 500.000đ', 'AMOUNT', 50000, NULL, 500000, 3, '2026-10-15 00:00:00', '2026-12-15 23:59:00', 200, 1, 1, TRUE, '2026-10-15 00:00:00'),
  (3, 'HETHAN20', 'Giảm 20% đã hết hạn', 'PERCENT', 20, 100000, 300000, NULL, '2026-09-01 00:00:00', '2026-10-01 23:59:00', 100, 41, 1, TRUE, '2026-09-01 00:00:00'),
  (4, 'HETLUOT', 'Voucher đã dùng hết lượt', 'AMOUNT', 30000, NULL, 0, NULL, '2026-10-01 00:00:00', '2026-12-31 23:59:00', 50, 50, 1, TRUE, '2026-10-01 00:00:00'),
  (5, 'TAMDUNG', 'Voucher đang tạm dừng', 'PERCENT', 5, 30000, 100000, 1, '2026-10-01 00:00:00', '2026-12-31 23:59:00', 100, 3, 2, FALSE, '2026-10-01 00:00:00');

INSERT INTO orders (id, order_code, user_id, receiver_name, receiver_phone, shipping_address, note, payment_method, payment_status, status, subtotal, discount_amount, shipping_fee, total_amount, voucher_id, voucher_code, cancel_reason, cancelled_by, created_at, updated_at, completed_at) VALUES
  (1, 'SA20261105001', 2, 'Nguyễn Minh Anh', '0900000002', '12 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh', NULL, 'COD', 'UNPAID', 'PENDING', 798000, 0, 30000, 828000, NULL, NULL, NULL, NULL, '2026-11-05 10:30:00', '2026-11-05 10:30:00', NULL),
  (2, 'SA20261103002', 2, 'Nguyễn Minh Anh', '0900000002', '12 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh', NULL, 'COD', 'UNPAID', 'SHIPPING', 948000, 50000, 0, 898000, 1, 'WELCOME10', NULL, NULL, '2026-11-03 10:30:00', '2026-11-03 10:30:00', NULL),
  (3, 'SA20261027003', 2, 'Nguyễn Minh Anh', '0900000002', '12 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh', 'Giao giờ hành chính giúp mình.', 'COD', 'PAID', 'COMPLETED', 1187000, 0, 30000, 1217000, NULL, NULL, NULL, NULL, '2026-10-27 10:30:00', '2026-10-27 10:30:00', '2026-10-30 10:30:00'),
  (4, 'SA20261019004', 2, 'Nguyễn Minh Anh', '0900000002', '12 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh', NULL, 'COD', 'PAID', 'COMPLETED', 699000, 50000, 0, 649000, 2, 'GIAM50K', NULL, NULL, '2026-10-19 10:30:00', '2026-10-19 10:30:00', '2026-10-22 10:30:00'),
  (5, 'SA20261024005', 2, 'Nguyễn Minh Anh', '0900000002', '12 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh', NULL, 'COD', 'UNPAID', 'CANCELLED', 349000, 0, 30000, 379000, NULL, NULL, 'Mình đặt nhầm size', 'CUSTOMER', '2026-10-24 10:30:00', '2026-10-24 10:30:00', NULL),
  (6, 'SA20261104006', 3, 'Trần Ngọc Lan', '0900000003', '45 Lê Lợi, Phường Bến Thành, Quận 1, TP. Hồ Chí Minh', 'Giao giờ hành chính giúp mình.', 'COD', 'UNPAID', 'PENDING', 1047000, 50000, 0, 997000, 1, 'WELCOME10', NULL, NULL, '2026-11-04 10:30:00', '2026-11-04 10:30:00', NULL),
  (7, 'SA20261022007', 3, 'Trần Ngọc Lan', '0900000003', '45 Lê Lợi, Phường Bến Thành, Quận 1, TP. Hồ Chí Minh', NULL, 'COD', 'PAID', 'COMPLETED', 799000, 0, 30000, 829000, NULL, NULL, NULL, NULL, '2026-10-22 10:30:00', '2026-10-22 10:30:00', '2026-10-25 10:30:00'),
  (8, 'SA20261102008', 4, 'Lê Quốc Hoàng', '0900000004', '27 Hai Bà Trưng, Phường Tân Định, Quận 1, TP. Hồ Chí Minh', NULL, 'COD', 'UNPAID', 'SHIPPING', 648000, 0, 30000, 678000, NULL, NULL, NULL, NULL, '2026-11-02 10:30:00', '2026-11-02 10:30:00', NULL),
  (9, 'SA20261016009', 4, 'Lê Quốc Hoàng', '0900000004', '27 Hai Bà Trưng, Phường Tân Định, Quận 1, TP. Hồ Chí Minh', 'Giao giờ hành chính giúp mình.', 'COD', 'PAID', 'COMPLETED', 798000, 50000, 0, 748000, 1, 'WELCOME10', NULL, NULL, '2026-10-16 10:30:00', '2026-10-16 10:30:00', '2026-10-19 10:30:00'),
  (10, 'SA20261030010', 6, 'Võ Minh Đức', '0900000006', '102 Nguyễn Thị Minh Khai, Phường Võ Thị Sáu, Quận 3, TP. Hồ Chí Minh', NULL, 'COD', 'PAID', 'COMPLETED', 549000, 0, 30000, 579000, NULL, NULL, NULL, NULL, '2026-10-30 10:30:00', '2026-10-30 10:30:00', '2026-11-02 10:30:00'),
  (11, 'SA20261028011', 6, 'Võ Minh Đức', '0900000006', '102 Nguyễn Thị Minh Khai, Phường Võ Thị Sáu, Quận 3, TP. Hồ Chí Minh', NULL, 'COD', 'UNPAID', 'CANCELLED', 549000, 50000, 0, 499000, 2, 'GIAM50K', 'Hết hàng màu đã chọn', 'ADMIN', '2026-10-28 10:30:00', '2026-10-28 10:30:00', NULL),
  (12, 'SA20261011012', 3, 'Trần Ngọc Lan', '0900000003', '45 Lê Lợi, Phường Bến Thành, Quận 1, TP. Hồ Chí Minh', 'Giao giờ hành chính giúp mình.', 'COD', 'PAID', 'COMPLETED', 478000, 0, 30000, 508000, NULL, NULL, NULL, NULL, '2026-10-11 10:30:00', '2026-10-11 10:30:00', '2026-10-14 10:30:00');

INSERT INTO order_details (id, order_id, variant_id, product_id, product_name, color_name, size_name, image, unit_price, quantity, line_total) VALUES
  (1, 1, 2, 1, 'Áo thun cổ tròn', 'Trắng ngà', 'M', 'assets/images/products/ao-thun-co-tron.jpg', 199000, 1, 199000),
  (2, 1, 143, 13, 'Áo khoác gió', 'Xanh navy', 'L', 'assets/images/products/ao-khoac-gio.jpg', 599000, 1, 599000),
  (3, 2, 70, 7, 'Hoodie cơ bản', 'Xám', 'M', 'assets/images/products/hoodie-co-ban.jpg', 499000, 1, 499000),
  (4, 2, 218, 20, 'Quần dài ống suông', 'Đen', 'M', 'assets/images/products/quan-ong-suong.jpg', 449000, 1, 449000),
  (5, 3, 34, 4, 'Áo polo', 'Trắng ngà', 'M', 'assets/images/products/ao-polo.jpg', 329000, 1, 329000),
  (6, 3, 235, 21, 'Quần jogger', 'Đen', 'L', 'assets/images/products/quan-jogger.jpg', 429000, 2, 858000),
  (7, 4, 155, 14, 'Áo khoác bomber', 'Đen', 'L', 'assets/images/products/ao-khoac-bomber.jpg', 699000, 1, 699000),
  (8, 5, 62, 6, 'Áo thun dài tay', 'Xám', 'M', 'assets/images/products/ao-thun-dai-tay.jpg', 349000, 1, 349000),
  (9, 6, 94, 9, 'Hoodie khóa kéo', 'Đen', 'M', 'assets/images/products/hoodie-zip.jpg', 549000, 1, 549000),
  (10, 6, 15, 2, 'Áo thun oversize', 'Trắng ngà', 'L', 'assets/images/products/ao-thun-oversize.jpg', 249000, 2, 498000),
  (11, 7, 166, 15, 'Áo khoác jeans', 'Xanh biển nhạt', 'M', 'assets/images/products/ao-khoac-jeans.jpg', 799000, 1, 799000),
  (12, 8, 255, 23, 'Quần short biển', 'Xanh biển nhạt', 'L', 'assets/images/products/quan-short-bien.jpg', 349000, 1, 349000),
  (13, 8, 207, 19, 'Quần short', 'Be cát', 'L', 'assets/images/products/quan-short.jpg', 299000, 1, 299000),
  (14, 9, 107, 10, 'Áo len mỏng', 'Be cát', 'L', 'assets/images/products/ao-len-mong.jpg', 399000, 2, 798000),
  (15, 10, 266, 24, 'Quần linen', 'Be cát', 'M', 'assets/images/products/quan-linen.jpg', 549000, 1, 549000),
  (16, 11, 183, 17, 'Áo khoác dù', 'Đen', 'L', 'assets/images/products/ao-khoac-du.jpg', 549000, 1, 549000),
  (17, 12, 26, 3, 'Áo thun kẻ sọc ngang', 'Xanh navy', 'M', 'assets/images/products/ao-thun-ke-soc-ngang.jpg', 279000, 1, 279000),
  (18, 12, 52, 5, 'Áo ba lỗ', 'Đen', 'XL', 'assets/images/products/ao-ba-lo.jpg', 199000, 1, 199000);

INSERT INTO reviews (id, user_id, product_id, rating, comment, is_hidden, created_at, updated_at) VALUES
  (1, 2, 4, 4, 'Polo gọn gàng, màu đẹp. Hơi ngắn so với mình một chút.', FALSE, '2026-10-24 12:00:00', '2026-10-24 12:00:00'),
  (2, 2, 21, 5, 'Jogger co giãn tốt, mặc ở nhà hay đi chơi đều ổn.', FALSE, '2026-10-25 09:30:00', '2026-10-25 09:30:00'),
  (3, 2, 14, 5, 'Bomber đẹp, bo gân chắc chắn. Giao hàng nhanh.', FALSE, '2026-10-22 18:00:00', '2026-10-22 18:00:00'),
  (4, 3, 15, 4, 'Áo khoác jeans dày vừa phải, màu xanh nhạt đẹp.', FALSE, '2026-10-23 11:15:00', '2026-10-23 11:15:00'),
  (5, 4, 10, 5, 'Áo len mỏng mịn, mặc layer rất nhẹ.', FALSE, '2026-10-27 20:05:00', '2026-10-27 20:05:00'),
  (6, 6, 24, 5, 'Quần linen mát thật sự, ngồi lâu không bí.', FALSE, '2026-11-02 14:40:00', '2026-11-02 14:40:00'),
  (7, 3, 3, 5, 'Sọc mảnh, vải dày dặn, giặt mấy lần vẫn đứng form.', FALSE, '2026-10-12 10:20:00', '2026-10-12 10:20:00'),
  (8, 3, 5, 4, 'Áo ba lỗ gân co giãn tốt, mặc lót hay mặc riêng đều ổn.', TRUE, '2026-10-13 08:50:00', '2026-10-13 08:50:00');

INSERT INTO banners (id, title, image, link_url, sort_order, is_active, created_at) VALUES
  (1, 'Basic cho ngày nắng.', 'assets/images/banners/hero-01.jpg', '/products?sort=newest', 1, TRUE, '2026-10-01 09:00:00'),
  (2, 'Áo khoác gió cho buổi sáng bên biển', 'assets/images/banners/hero-02.jpg', '/products?category=ao-khoac', 2, TRUE, '2026-10-01 09:00:00');

INSERT INTO blogs (id, author_id, title, slug, summary, content, cover_image, is_published, created_at, updated_at) VALUES
  (1, 1, 'Cách phối đồ basic cho ngày nắng', 'cach-phoi-do-basic-cho-ngay-nang', 'Vài công thức phối áo thun, quần short và áo khoác mỏng để mặc đẹp mà vẫn thoải mái.', E'Đồ basic không có nghĩa là nhàm chán. Chỉ cần chọn đúng tông màu và chất liệu, bạn đã có thể mặc đẹp cả tuần.\n\nCông thức 1: áo thun trắng ngà, quần short be cát và giày trắng. Nhẹ nhàng, hợp đi biển hoặc dạo phố.\n\nCông thức 2: áo polo xanh biển nhạt phối quần kaki xám. Gọn gàng cho những buổi gặp gỡ.\n\nCông thức 3: thêm một chiếc áo khoác gió mỏng khoác ngoài khi trời nhiều gió. Chọn màu navy để dễ phối với mọi món đồ khác.', 'assets/images/banners/hero-01.jpg', TRUE, '2026-10-20 09:00:00', '2026-10-20 09:00:00'),
  (2, 1, 'Chọn size thế nào cho vừa vặn', 'chon-size-the-nao-cho-vua-van', 'Hướng dẫn nhanh cách đo và chọn size S, M, L, XL cho đồ unisex.', E'Đồ unisex thường có form rộng hơn đồ thông thường. Nếu bạn thích mặc vừa người, hãy chọn đúng size thường mặc. Nếu thích form rộng thoải mái, hãy lên một size.\n\nNên đo vòng ngực và chiều dài áo một chiếc áo vừa người đang có, rồi đối chiếu với bảng size của từng sản phẩm.\n\nVới quần, vòng eo và chiều dài là hai số cần chú ý nhất.', 'assets/images/banners/story-01.jpg', TRUE, '2026-10-25 09:00:00', '2026-10-25 09:00:00'),
  (3, 1, 'Bảo quản áo thun để luôn như mới', 'bao-quan-ao-thun-de-luon-nhu-moi', 'Một vài thói quen giặt và phơi giúp áo giữ form và không phai màu.', E'Hãy lộn trái áo khi giặt, dùng nước mát và chế độ giặt nhẹ. Tránh vắt quá mạnh vì sẽ làm giãn cổ áo.\n\nPhơi áo ở nơi thoáng mát, không phơi trực tiếp dưới nắng gắt để màu không bị bạc. Với áo nỉ và hoodie, nên phơi ngang trên mặt phẳng để áo không bị chảy dài.', 'assets/images/banners/hero-02.jpg', TRUE, '2026-11-01 09:00:00', '2026-11-01 09:00:00'),
  (4, 1, 'Câu chuyện thương hiệu Saltair', 'cau-chuyen-thuong-hieu-saltair', 'Saltair bắt đầu từ mong muốn làm ra những món đồ basic mặc đẹp quanh năm.', E'Saltair lấy cảm hứng từ không khí mặn mòi của biển: nhẹ, thoáng và tự do. Chúng tôi tập trung vào những món đồ basic, ít chi tiết, chất liệu dễ chịu và màu sắc dễ phối.\n\nMỗi bộ sưu tập chỉ có một số mẫu chọn lọc, để bạn không phải đắn đo khi mở tủ đồ mỗi sáng.', 'assets/images/banners/story-01.jpg', TRUE, '2026-11-03 09:00:00', '2026-11-03 09:00:00');

-- Đồng bộ sequence SERIAL sau khi insert dữ liệu mẫu có sẵn id
SELECT setval(pg_get_serial_sequence('users', 'id'), COALESCE((SELECT MAX(id) FROM users), 1));
SELECT setval(pg_get_serial_sequence('addresses', 'id'), COALESCE((SELECT MAX(id) FROM addresses), 1));
SELECT setval(pg_get_serial_sequence('categories', 'id'), COALESCE((SELECT MAX(id) FROM categories), 1));
SELECT setval(pg_get_serial_sequence('colors', 'id'), COALESCE((SELECT MAX(id) FROM colors), 1));
SELECT setval(pg_get_serial_sequence('sizes', 'id'), COALESCE((SELECT MAX(id) FROM sizes), 1));
SELECT setval(pg_get_serial_sequence('products', 'id'), COALESCE((SELECT MAX(id) FROM products), 1));
SELECT setval(pg_get_serial_sequence('product_variants', 'id'), COALESCE((SELECT MAX(id) FROM product_variants), 1));
SELECT setval(pg_get_serial_sequence('cart_items', 'id'), COALESCE((SELECT MAX(id) FROM cart_items), 1));
SELECT setval(pg_get_serial_sequence('vouchers', 'id'), COALESCE((SELECT MAX(id) FROM vouchers), 1));
SELECT setval(pg_get_serial_sequence('orders', 'id'), COALESCE((SELECT MAX(id) FROM orders), 1));
SELECT setval(pg_get_serial_sequence('order_details', 'id'), COALESCE((SELECT MAX(id) FROM order_details), 1));
SELECT setval(pg_get_serial_sequence('reviews', 'id'), COALESCE((SELECT MAX(id) FROM reviews), 1));
SELECT setval(pg_get_serial_sequence('banners', 'id'), COALESCE((SELECT MAX(id) FROM banners), 1));
SELECT setval(pg_get_serial_sequence('blogs', 'id'), COALESCE((SELECT MAX(id) FROM blogs), 1));

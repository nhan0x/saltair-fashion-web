# Prompt tạo ảnh sản phẩm

Mỗi sản phẩm một prompt, viết bằng tiếng Anh vì công cụ tạo ảnh hiểu tiếng Anh tốt hơn. File này được sinh từ `san-pham-moi.csv`;
sửa CSV thì chạy `python3 prompt-gen-san-pham/cong-cu/sinh_prompt_anh.py` để cập nhật.

## Phong cách chung (giống 24 ảnh đang có trên web)

- Ảnh vuông 1:1, tối thiểu 1200x1200. Nền xám nhạt trơn `#EDEDED`, ánh sáng studio dịu, bóng đổ nhẹ.
- Kiểu ghost mannequin (ma-nơ-canh vô hình), nhìn thẳng mặt trước, sản phẩm nằm giữa và chiếm khoảng 75% khung.
- **Không có chữ, logo, nhãn, watermark** trên ảnh hay trên sản phẩm. Logo Saltair gắn sau bằng `cong-cu/GanLogo.java`
  (công cụ tạo ảnh vẽ chữ hay bị méo, và mỗi lần ra một kiểu logo khác).
- Góc dưới phải để trống, vì đó là chỗ đặt logo.

## Bảng màu (mã màu trong DB)

| Mã | Tên | Tiếng Anh trong prompt | Hex |
|---|---|---|---|
| `trang-nga` | Trắng ngà | ivory off-white | `#F3EFE6` |
| `den` | Đen | black | `#111111` |
| `xanh-navy` | Xanh navy | navy blue | `#14213D` |
| `xanh-bien-nhat` | Xanh biển nhạt | light sea blue | `#A9CCE3` |
| `xam` | Xám | heather gray | `#9CA3AF` |
| `be-cat` | Be cát | sand beige | `#D8C3A5` |

Ảnh chỉ cần màu chính (`main_color`). Các màu khác của sản phẩm vẫn chọn được ở trang chi tiết, dùng chung một ảnh.

## Kiểm tra ảnh trước khi gắn logo

Mở từng ảnh ra xem (với Claude Code: dùng công cụ Read đọc file ảnh). Tạo lại tối đa 3 lần nếu gặp một trong các lỗi sau:
- Sai loại đồ (ví dụ prompt là quần short nhưng ra quần dài) hoặc sai màu chính rõ rệt.
- Có chữ, logo, nhãn, watermark, người, móc treo, đồ trang trí.
- Nền không trơn hoặc không sáng, sản phẩm bị cắt mép hay méo, tay áo hoặc ống quần bị dị dạng.
Sau 3 lần vẫn lỗi: bỏ qua sản phẩm đó và ghi lý do vào `TIEN-DO.md`.

## Lô 01

### `ao-so-mi-khoac-flannel`: Áo sơ mi khoác flannel
Danh mục: Áo khoác · Màu chính: Xanh navy · Lưu ảnh gốc: `anh-goc/ao-so-mi-khoac-flannel.png`

```text
Studio e-commerce product photo of a brushed cotton flannel overshirt with two chest pockets, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-mang-to-ngan`: Áo măng tô ngắn
Danh mục: Áo khoác · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/ao-mang-to-ngan.png`

```text
Studio e-commerce product photo of a short single-breasted cotton trench coat, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-khoac-chay-bo`: Áo khoác chạy bộ
Danh mục: Áo khoác · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/ao-khoac-chay-bo.png`

```text
Studio e-commerce product photo of a lightweight hooded running windbreaker, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-ni-co-polo`: Áo nỉ cổ polo
Danh mục: Áo nỉ và Hoodie · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/ao-ni-co-polo.png`

```text
Studio e-commerce product photo of a fleece sweatshirt with a polo collar and button placket, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `hoodie-hai-lop`: Hoodie hai lớp dày
Danh mục: Áo nỉ và Hoodie · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/hoodie-hai-lop.png`

```text
Studio e-commerce product photo of a heavyweight pullover hoodie with a double-layer hood, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-thun-henley`: Áo thun henley
Danh mục: Áo thun và Polo · Màu chính: Trắng ngà · Lưu ảnh gốc: `anh-goc/ao-thun-henley.png`

```text
Studio e-commerce product photo of a short-sleeve cotton henley t-shirt with a three-button placket, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-thun-waffle`: Áo thun vải waffle
Danh mục: Áo thun và Polo · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/ao-thun-waffle.png`

```text
Studio e-commerce product photo of a crew-neck short-sleeve t-shirt in waffle-knit textured cotton, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-thun-croptop`: Áo thun croptop
Danh mục: Áo thun và Polo · Màu chính: Trắng ngà · Lưu ảnh gốc: `anh-goc/ao-thun-croptop.png`

```text
Studio e-commerce product photo of a cropped boxy short-sleeve cotton t-shirt, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-jeans-ong-dung`: Quần jeans ống đứng
Danh mục: Quần · Màu chính: Xanh navy · Lưu ảnh gốc: `anh-goc/quan-jeans-ong-dung.png`

```text
Studio e-commerce product photo of a straight-leg five-pocket denim jeans, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-short-cargo`: Quần short cargo
Danh mục: Quần · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/quan-short-cargo.png`

```text
Studio e-commerce product photo of a cotton cargo shorts with side flap pockets, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

## Lô 02

### `ao-khoac-varsity`: Áo khoác varsity
Danh mục: Áo khoác · Màu chính: Xanh navy · Lưu ảnh gốc: `anh-goc/ao-khoac-varsity.png`

```text
Studio e-commerce product photo of a varsity bomber jacket with ribbed collar cuffs and hem, no lettering, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-blazer-linen`: Áo blazer linen
Danh mục: Áo khoác · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/ao-blazer-linen.png`

```text
Studio e-commerce product photo of a unstructured two-button linen blazer, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-khoac-so-mi-day`: Áo khoác sơ mi dày
Danh mục: Áo khoác · Màu chính: Xám · Lưu ảnh gốc: `anh-goc/ao-khoac-so-mi-day.png`

```text
Studio e-commerce product photo of a heavyweight wool-blend shirt jacket with flap pockets, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-cardigan-len`: Áo cardigan len
Danh mục: Áo nỉ và Hoodie · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/ao-cardigan-len.png`

```text
Studio e-commerce product photo of a knitted button-front v-neck cardigan, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-gile-len`: Áo gile len
Danh mục: Áo nỉ và Hoodie · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/ao-gile-len.png`

```text
Studio e-commerce product photo of a knitted v-neck sweater vest, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-thun-tui-nguc`: Áo thun túi ngực
Danh mục: Áo thun và Polo · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/ao-thun-tui-nguc.png`

```text
Studio e-commerce product photo of a crew-neck cotton t-shirt with a single patch chest pocket, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-thun-raglan`: Áo thun tay raglan
Danh mục: Áo thun và Polo · Màu chính: Trắng ngà · Lưu ảnh gốc: `anh-goc/ao-thun-raglan.png`

```text
Studio e-commerce product photo of a crew-neck cotton t-shirt with raglan sleeves, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-thun-mac-nha`: Áo thun mặc nhà
Danh mục: Áo thun và Polo · Màu chính: Xám · Lưu ảnh gốc: `anh-goc/ao-thun-mac-nha.png`

```text
Studio e-commerce product photo of a soft lightweight lounge t-shirt with a relaxed fit, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-jeans-ong-rong`: Quần jeans ống rộng
Danh mục: Quần · Màu chính: Xanh biển nhạt · Lưu ảnh gốc: `anh-goc/quan-jeans-ong-rong.png`

```text
Studio e-commerce product photo of a wide-leg relaxed denim jeans, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-short-linen`: Quần short linen
Danh mục: Quần · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/quan-short-linen.png`

```text
Studio e-commerce product photo of a linen drawstring shorts, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

## Lô 03

### `ao-khoac-kaki`: Áo khoác kaki
Danh mục: Áo khoác · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/ao-khoac-kaki.png`

```text
Studio e-commerce product photo of a cotton twill chore jacket with three patch pockets, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-khoac-coach`: Áo khoác coach
Danh mục: Áo khoác · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/ao-khoac-coach.png`

```text
Studio e-commerce product photo of a nylon coach jacket with snap buttons and a turn-down collar, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-khoac-chong-nuoc`: Áo khoác chống nước
Danh mục: Áo khoác · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/ao-khoac-chong-nuoc.png`

```text
Studio e-commerce product photo of a waterproof hooded rain parka with taped seams, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-len-co-lo-mong`: Áo len cổ lọ mỏng
Danh mục: Áo nỉ và Hoodie · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/ao-len-co-lo-mong.png`

```text
Studio e-commerce product photo of a fine-knit turtleneck sweater, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-ni-oversize`: Áo nỉ oversize
Danh mục: Áo nỉ và Hoodie · Màu chính: Trắng ngà · Lưu ảnh gốc: `anh-goc/ao-ni-oversize.png`

```text
Studio e-commerce product photo of a oversized dropped-shoulder crew-neck sweatshirt, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-thun-co-tim`: Áo thun cổ tim
Danh mục: Áo thun và Polo · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/ao-thun-co-tim.png`

```text
Studio e-commerce product photo of a v-neck cotton jersey t-shirt with short sleeves, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-thun-linen`: Áo thun linen
Danh mục: Áo thun và Polo · Màu chính: Trắng ngà · Lưu ảnh gốc: `anh-goc/ao-thun-linen.png`

```text
Studio e-commerce product photo of a relaxed short-sleeve t-shirt in slubby linen-cotton blend, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-polo-len-dan`: Áo polo len đan
Danh mục: Áo thun và Polo · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/ao-polo-len-dan.png`

```text
Studio e-commerce product photo of a short-sleeve knitted polo shirt with an open johnny collar, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-ni-ong-dung`: Quần nỉ ống đứng
Danh mục: Quần · Màu chính: Xám · Lưu ảnh gốc: `anh-goc/quan-ni-ong-dung.png`

```text
Studio e-commerce product photo of a straight-leg fleece sweatpants with drawstring waist, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-du-gio`: Quần dù gió
Danh mục: Quần · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/quan-du-gio.png`

```text
Studio e-commerce product photo of a lightweight nylon track pants with elastic cuffs, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

## Lô 04

### `ao-khoac-phao-nhe`: Áo khoác phao nhẹ
Danh mục: Áo khoác · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/ao-khoac-phao-nhe.png`

```text
Studio e-commerce product photo of a lightweight quilted puffer jacket with stand collar, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-khoac-ni-khoa-keo`: Áo khoác nỉ khóa kéo
Danh mục: Áo khoác · Màu chính: Xám · Lưu ảnh gốc: `anh-goc/ao-khoac-ni-khoa-keo.png`

```text
Studio e-commerce product photo of a zip-up fleece track jacket with a stand collar, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `hoodie-croptop`: Hoodie croptop
Danh mục: Áo nỉ và Hoodie · Màu chính: Xám · Lưu ảnh gốc: `anh-goc/hoodie-croptop.png`

```text
Studio e-commerce product photo of a cropped pullover hoodie with drawstring hood, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-len-van-thung`: Áo len vặn thừng
Danh mục: Áo nỉ và Hoodie · Màu chính: Trắng ngà · Lưu ảnh gốc: `anh-goc/ao-len-van-thung.png`

```text
Studio e-commerce product photo of a chunky cable-knit crew-neck sweater, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-len-co-tron-mong`: Áo len cổ tròn mỏng
Danh mục: Áo nỉ và Hoodie · Màu chính: Xanh navy · Lưu ảnh gốc: `anh-goc/ao-len-co-tron-mong.png`

```text
Studio e-commerce product photo of a fine-knit merino-style crew-neck sweater, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-polo-ke-soc`: Áo polo kẻ sọc
Danh mục: Áo thun và Polo · Màu chính: Xanh navy · Lưu ảnh gốc: `anh-goc/ao-polo-ke-soc.png`

```text
Studio e-commerce product photo of a short-sleeve pique polo shirt with thin horizontal stripes and a ribbed collar, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-tank-top-the-thao`: Áo tank top thể thao
Danh mục: Áo thun và Polo · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/ao-tank-top-the-thao.png`

```text
Studio e-commerce product photo of a athletic tank top with deep armholes in breathable jersey, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-chino`: Quần chino
Danh mục: Quần · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/quan-chino.png`

```text
Studio e-commerce product photo of a slim straight cotton chino trousers, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-short-ni`: Quần short nỉ
Danh mục: Quần · Màu chính: Xám · Lưu ảnh gốc: `anh-goc/quan-short-ni.png`

```text
Studio e-commerce product photo of a fleece sweat shorts with drawstring waist, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-boi`: Quần bơi
Danh mục: Quần · Màu chính: Xanh biển nhạt · Lưu ảnh gốc: `anh-goc/quan-boi.png`

```text
Studio e-commerce product photo of a swim trunks with mesh lining and drawstring waist, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

## Lô 05

### `ao-gile-phao`: Áo gile phao
Danh mục: Áo khoác · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/ao-gile-phao.png`

```text
Studio e-commerce product photo of a quilted sleeveless puffer vest, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-khoac-anorak`: Áo khoác anorak
Danh mục: Áo khoác · Màu chính: Xanh biển nhạt · Lưu ảnh gốc: `anh-goc/ao-khoac-anorak.png`

```text
Studio e-commerce product photo of a pullover anorak with half zip, hood and kangaroo pocket, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `hoodie-ni-tam`: Hoodie nỉ tăm
Danh mục: Áo nỉ và Hoodie · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/hoodie-ni-tam.png`

```text
Studio e-commerce product photo of a pullover hoodie in fine ribbed fleece with kangaroo pocket, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-ni-tay-raglan`: Áo nỉ tay raglan
Danh mục: Áo nỉ và Hoodie · Màu chính: Xám · Lưu ảnh gốc: `anh-goc/ao-ni-tay-raglan.png`

```text
Studio e-commerce product photo of a crew-neck fleece sweatshirt with raglan sleeves, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `hoodie-zip-oversize`: Hoodie zip oversize
Danh mục: Áo nỉ và Hoodie · Màu chính: Xám · Lưu ảnh gốc: `anh-goc/hoodie-zip-oversize.png`

```text
Studio e-commerce product photo of a oversized full-zip hoodie with drawstring hood, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-polo-dai-tay`: Áo polo dài tay
Danh mục: Áo thun và Polo · Màu chính: Xanh navy · Lưu ảnh gốc: `anh-goc/ao-polo-dai-tay.png`

```text
Studio e-commerce product photo of a long-sleeve fine-knit polo shirt with a three-button placket, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-so-mi-co-cuba`: Áo sơ mi cổ Cuba
Danh mục: Áo thun và Polo · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/ao-so-mi-co-cuba.png`

```text
Studio e-commerce product photo of a short-sleeve camp-collar resort shirt with a straight hem, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-short-kaki`: Quần short kaki
Danh mục: Quần · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/quan-short-kaki.png`

```text
Studio e-commerce product photo of a cotton twill chino shorts with a 7-inch inseam, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-tay-au`: Quần tây âu
Danh mục: Quần · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/quan-tay-au.png`

```text
Studio e-commerce product photo of a tailored straight-leg trousers with front pleats, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-ngu-cotton`: Quần ngủ cotton
Danh mục: Quần · Màu chính: Xám · Lưu ảnh gốc: `anh-goc/quan-ngu-cotton.png`

```text
Studio e-commerce product photo of a soft cotton lounge pajama trousers with drawstring, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

## Lô 06

### `ao-khoac-harrington`: Áo khoác Harrington
Danh mục: Áo khoác · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/ao-khoac-harrington.png`

```text
Studio e-commerce product photo of a harrington jacket with stand collar and two-button throat tab, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-khoac-nhung-tam`: Áo khoác nhung tăm
Danh mục: Áo khoác · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/ao-khoac-nhung-tam.png`

```text
Studio e-commerce product photo of a corduroy trucker jacket with chest flap pockets, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-ni-khoa-nua`: Áo nỉ khóa nửa
Danh mục: Áo nỉ và Hoodie · Màu chính: Xanh navy · Lưu ảnh gốc: `anh-goc/ao-ni-khoa-nua.png`

```text
Studio e-commerce product photo of a half-zip sweatshirt with a stand collar, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-ni-mong`: Áo nỉ mỏng
Danh mục: Áo nỉ và Hoodie · Màu chính: Xanh biển nhạt · Lưu ảnh gốc: `anh-goc/ao-ni-mong.png`

```text
Studio e-commerce product photo of a lightweight french-terry crew-neck sweatshirt, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-ni-the-thao`: Áo nỉ thể thao
Danh mục: Áo nỉ và Hoodie · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/ao-ni-the-thao.png`

```text
Studio e-commerce product photo of a athletic crew-neck sweatshirt with ribbed cuffs and hem, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-polo-khoa-keo`: Áo polo cổ khóa kéo
Danh mục: Áo thun và Polo · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/ao-polo-khoa-keo.png`

```text
Studio e-commerce product photo of a short-sleeve pique polo shirt with a short zip placket instead of buttons, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `ao-so-mi-oxford`: Áo sơ mi Oxford
Danh mục: Áo thun và Polo · Màu chính: Xanh biển nhạt · Lưu ảnh gốc: `anh-goc/ao-so-mi-oxford.png`

```text
Studio e-commerce product photo of a long-sleeve button-down oxford cotton shirt, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-short-the-thao`: Quần short thể thao
Danh mục: Quần · Màu chính: Đen · Lưu ảnh gốc: `anh-goc/quan-short-the-thao.png`

```text
Studio e-commerce product photo of a lightweight athletic running shorts with elastic waistband, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-cargo`: Quần cargo
Danh mục: Quần · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/quan-cargo.png`

```text
Studio e-commerce product photo of a relaxed cotton cargo trousers with side flap pockets, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

### `quan-kaki-ong-rong`: Quần kaki ống rộng
Danh mục: Quần · Màu chính: Be cát · Lưu ảnh gốc: `anh-goc/quan-kaki-ong-rong.png`

```text
Studio e-commerce product photo of a wide-leg cotton twill trousers, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.
```

# Prompt bộ 4 ảnh cho khung ảnh trang chi tiết

Mỗi sản phẩm 4 ảnh dọc, hiện thành lưới 2 cột ở trang chi tiết: **2 ảnh đầu là ảnh sản phẩm, 2 ảnh sau là ảnh người mẫu mặc**.
File này được sinh từ `docs/product-catalog.csv` và `san-pham-moi.csv`; sửa CSV thì chạy
`python3 prompt-gen-san-pham/cong-cu/sinh_prompt_anh.py` để cập nhật.

## Phong cách chung

- Ảnh dọc **2:3**, tối thiểu 1200x1800. Ảnh 1 đến 3 nền xám nhạt trơn `#EDEDED`; ảnh 4 chụp ngoài trời gần biển, tông nhạt.
- Không chữ, logo, nhãn, watermark. Bộ ảnh này **không gắn logo** (`GanLogo.java` chỉ dùng cho ảnh chính vuông).
- Hai người mẫu cố định (một nam, một nữ) dùng luân phiên theo thứ tự sản phẩm để cả cửa hàng đồng bộ.
- Tạo **ảnh 1 trước**, rồi đưa ảnh 1 làm ảnh tham chiếu (image reference) khi tạo ảnh 2, 3, 4 để món đồ giống nhau giữa các ảnh.
- Chỉ cần màu chính của sản phẩm.

## Tên file

| Ảnh | Nội dung | Lưu ảnh gốc | Ảnh dùng trên web |
|---|---|---|---|
| 1 | Ảnh sản phẩm, mặt trước | `anh-goc/bo-4/<slug>-1.png` | `<slug>-1.jpg` |
| 2 | Ảnh sản phẩm, cận chất liệu | `anh-goc/bo-4/<slug>-2.png` | `<slug>-2.jpg` |
| 3 | Người mẫu mặc, chính diện, nền studio | `anh-goc/bo-4/<slug>-3.png` | `<slug>-3.jpg` |
| 4 | Người mẫu mặc, ngoài trời gần biển | `anh-goc/bo-4/<slug>-4.png` | `<slug>-4.jpg` |

## Kiểm tra ảnh

Mở từng ảnh ra xem. Tạo lại tối đa 3 lần nếu gặp một trong các lỗi sau:
- Sai loại đồ hoặc sai màu chính rõ rệt; món đồ ở ảnh 2, 3, 4 khác kiểu với ảnh 1 (khác cổ, túi, khóa, họa tiết).
- Có chữ, logo, nhãn, watermark; ảnh 1 và 2 có người, móc treo hay đồ trang trí.
- Ảnh người mẫu: bàn tay thừa hoặc thiếu ngón, mặt méo, tay chân dị dạng, món đồ bị che quá nửa, có người khác trong khung.
- Ảnh không đúng khổ dọc 2:3, sản phẩm bị cắt mép (trừ ảnh 2 là ảnh cận).
Sau 3 lần vẫn lỗi: bỏ ảnh đó, trang chi tiết tự hiện ít ô hơn.

## Sản phẩm gốc: Áo thun và Polo

### `ao-thun-co-tron`: Áo thun cổ tròn
Màu chính: Trắng ngà · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-co-tron-1`)

```text
Studio e-commerce product photo of a classic crew-neck cotton t-shirt with short sleeves, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-co-tron-2`)

```text
Close-up studio product photo of the same classic crew-neck cotton t-shirt with short sleeves, in ivory off-white color (#F3EFE6), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-co-tron-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a classic crew-neck cotton t-shirt with short sleeves, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-co-tron-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a classic crew-neck cotton t-shirt with short sleeves, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-thun-oversize`: Áo thun oversize
Màu chính: Trắng ngà · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-oversize-1`)

```text
Studio e-commerce product photo of a oversized boxy-fit cotton t-shirt with dropped shoulders, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-oversize-2`)

```text
Close-up studio product photo of the same oversized boxy-fit cotton t-shirt with dropped shoulders, in ivory off-white color (#F3EFE6), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-oversize-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a oversized boxy-fit cotton t-shirt with dropped shoulders, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-oversize-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a oversized boxy-fit cotton t-shirt with dropped shoulders, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-thun-ke-soc-ngang`: Áo thun kẻ sọc ngang
Màu chính: Xanh navy · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-ke-soc-ngang-1`)

```text
Studio e-commerce product photo of a crew-neck cotton t-shirt with thin off-white horizontal stripes, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-ke-soc-ngang-2`)

```text
Close-up studio product photo of the same crew-neck cotton t-shirt with thin off-white horizontal stripes, in navy blue color (#14213D), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-ke-soc-ngang-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a crew-neck cotton t-shirt with thin off-white horizontal stripes, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-ke-soc-ngang-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a crew-neck cotton t-shirt with thin off-white horizontal stripes, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-polo`: Áo polo
Màu chính: Trắng ngà · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-polo-1`)

```text
Studio e-commerce product photo of a short-sleeve pique polo shirt with a small collar and two-button placket, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-polo-2`)

```text
Close-up studio product photo of the same short-sleeve pique polo shirt with a small collar and two-button placket, in ivory off-white color (#F3EFE6), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-polo-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short-sleeve pique polo shirt with a small collar and two-button placket, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-polo-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short-sleeve pique polo shirt with a small collar and two-button placket, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-ba-lo`: Áo ba lỗ
Màu chính: Trắng ngà · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-ba-lo-1`)

```text
Studio e-commerce product photo of a ribbed cotton tank top, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-ba-lo-2`)

```text
Close-up studio product photo of the same ribbed cotton tank top, in ivory off-white color (#F3EFE6), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-ba-lo-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a ribbed cotton tank top, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-ba-lo-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a ribbed cotton tank top, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-thun-dai-tay`: Áo thun dài tay
Màu chính: Đen · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-dai-tay-1`)

```text
Studio e-commerce product photo of a long-sleeve crew-neck cotton t-shirt, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-dai-tay-2`)

```text
Close-up studio product photo of the same long-sleeve crew-neck cotton t-shirt, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-dai-tay-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a long-sleeve crew-neck cotton t-shirt, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-dai-tay-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a long-sleeve crew-neck cotton t-shirt, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

## Sản phẩm gốc: Áo nỉ và Hoodie

### `hoodie-co-ban`: Hoodie cơ bản
Màu chính: Xám · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`hoodie-co-ban-1`)

```text
Studio e-commerce product photo of a classic pullover hoodie with drawstring and kangaroo pocket, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`hoodie-co-ban-2`)

```text
Close-up studio product photo of the same classic pullover hoodie with drawstring and kangaroo pocket, in heather gray color (#9CA3AF), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`hoodie-co-ban-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a classic pullover hoodie with drawstring and kangaroo pocket, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`hoodie-co-ban-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a classic pullover hoodie with drawstring and kangaroo pocket, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-ni-co-tron`: Áo nỉ cổ tròn
Màu chính: Xám · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-ni-co-tron-1`)

```text
Studio e-commerce product photo of a crew-neck sweatshirt in brushed fleece with ribbed cuffs and hem, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-ni-co-tron-2`)

```text
Close-up studio product photo of the same crew-neck sweatshirt in brushed fleece with ribbed cuffs and hem, in heather gray color (#9CA3AF), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-ni-co-tron-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a crew-neck sweatshirt in brushed fleece with ribbed cuffs and hem, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-ni-co-tron-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a crew-neck sweatshirt in brushed fleece with ribbed cuffs and hem, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `hoodie-zip`: Hoodie khóa kéo
Màu chính: Đen · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`hoodie-zip-1`)

```text
Studio e-commerce product photo of a full-zip hoodie with drawstring and two front pockets, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`hoodie-zip-2`)

```text
Close-up studio product photo of the same full-zip hoodie with drawstring and two front pockets, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`hoodie-zip-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a full-zip hoodie with drawstring and two front pockets, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`hoodie-zip-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a full-zip hoodie with drawstring and two front pockets, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-len-mong`: Áo len mỏng
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-len-mong-1`)

```text
Studio e-commerce product photo of a lightweight fine-knit crew-neck sweater, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-len-mong-2`)

```text
Close-up studio product photo of the same lightweight fine-knit crew-neck sweater, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-len-mong-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a lightweight fine-knit crew-neck sweater, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-len-mong-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a lightweight fine-knit crew-neck sweater, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-ni-co-lo`: Áo nỉ cổ lọ
Màu chính: Đen · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-ni-co-lo-1`)

```text
Studio e-commerce product photo of a mock-neck sweatshirt with ribbed cuffs and hem, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-ni-co-lo-2`)

```text
Close-up studio product photo of the same mock-neck sweatshirt with ribbed cuffs and hem, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-ni-co-lo-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a mock-neck sweatshirt with ribbed cuffs and hem, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-ni-co-lo-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a mock-neck sweatshirt with ribbed cuffs and hem, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `hoodie-oversize`: Hoodie oversize
Màu chính: Trắng ngà · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`hoodie-oversize-1`)

```text
Studio e-commerce product photo of a oversized pullover hoodie with dropped shoulders, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`hoodie-oversize-2`)

```text
Close-up studio product photo of the same oversized pullover hoodie with dropped shoulders, in ivory off-white color (#F3EFE6), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`hoodie-oversize-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a oversized pullover hoodie with dropped shoulders, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`hoodie-oversize-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a oversized pullover hoodie with dropped shoulders, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

## Sản phẩm gốc: Áo khoác

### `ao-khoac-gio`: Áo khoác gió
Màu chính: Xanh navy · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-gio-1`)

```text
Studio e-commerce product photo of a lightweight windbreaker jacket with zip front and hood, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-gio-2`)

```text
Close-up studio product photo of the same lightweight windbreaker jacket with zip front and hood, in navy blue color (#14213D), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-gio-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a lightweight windbreaker jacket with zip front and hood, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-gio-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a lightweight windbreaker jacket with zip front and hood, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-bomber`: Áo khoác bomber
Màu chính: Đen · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-bomber-1`)

```text
Studio e-commerce product photo of a classic bomber jacket with ribbed collar cuffs and hem, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-bomber-2`)

```text
Close-up studio product photo of the same classic bomber jacket with ribbed collar cuffs and hem, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-bomber-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a classic bomber jacket with ribbed collar cuffs and hem, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-bomber-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a classic bomber jacket with ribbed collar cuffs and hem, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-jeans`: Áo khoác jeans
Màu chính: Xanh biển nhạt · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-jeans-1`)

```text
Studio e-commerce product photo of a denim trucker jacket with button front and chest pockets, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-jeans-2`)

```text
Close-up studio product photo of the same denim trucker jacket with button front and chest pockets, in light sea blue color (#A9CCE3), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-jeans-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a denim trucker jacket with button front and chest pockets, in light sea blue color (#A9CCE3), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-jeans-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a denim trucker jacket with button front and chest pockets, in light sea blue color (#A9CCE3), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-linen`: Áo khoác linen
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-linen-1`)

```text
Studio e-commerce product photo of a relaxed linen overshirt jacket with button front and chest pockets, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-linen-2`)

```text
Close-up studio product photo of the same relaxed linen overshirt jacket with button front and chest pockets, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-linen-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a relaxed linen overshirt jacket with button front and chest pockets, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-linen-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a relaxed linen overshirt jacket with button front and chest pockets, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-du`: Áo khoác dù
Màu chính: Đen · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-du-1`)

```text
Studio e-commerce product photo of a lightweight nylon parachute jacket with zip front and stand collar, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-du-2`)

```text
Close-up studio product photo of the same lightweight nylon parachute jacket with zip front and stand collar, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-du-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a lightweight nylon parachute jacket with zip front and stand collar, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-du-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a lightweight nylon parachute jacket with zip front and stand collar, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-chong-nang`: Áo khoác chống nắng
Màu chính: Xám · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-chong-nang-1`)

```text
Studio e-commerce product photo of a thin lightweight UV-protection zip jacket with hood, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-chong-nang-2`)

```text
Close-up studio product photo of the same thin lightweight UV-protection zip jacket with hood, in heather gray color (#9CA3AF), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-chong-nang-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a thin lightweight UV-protection zip jacket with hood, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-chong-nang-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a thin lightweight UV-protection zip jacket with hood, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

## Sản phẩm gốc: Quần

### `quan-short`: Quần short
Màu chính: Be cát · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-short-1`)

```text
Studio e-commerce product photo of a casual cotton chino shorts that end above the knee, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-short-2`)

```text
Close-up studio product photo of the same casual cotton chino shorts that end above the knee, in sand beige color (#D8C3A5), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-short-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a casual cotton chino shorts that end above the knee, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-short-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a casual cotton chino shorts that end above the knee, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-ong-suong`: Quần dài ống suông
Màu chính: Đen · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-ong-suong-1`)

```text
Studio e-commerce product photo of a straight-leg relaxed trousers in cotton twill, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-ong-suong-2`)

```text
Close-up studio product photo of the same straight-leg relaxed trousers in cotton twill, in black color (#111111), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-ong-suong-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a straight-leg relaxed trousers in cotton twill, in black color (#111111), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-ong-suong-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a straight-leg relaxed trousers in cotton twill, in black color (#111111), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-jogger`: Quần jogger
Màu chính: Xám · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-jogger-1`)

```text
Studio e-commerce product photo of a jogger sweatpants with elastic cuffs and drawstring waist, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-jogger-2`)

```text
Close-up studio product photo of the same jogger sweatpants with elastic cuffs and drawstring waist, in heather gray color (#9CA3AF), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-jogger-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a jogger sweatpants with elastic cuffs and drawstring waist, in heather gray color (#9CA3AF), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-jogger-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a jogger sweatpants with elastic cuffs and drawstring waist, in heather gray color (#9CA3AF), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-kaki`: Quần kaki
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-kaki-1`)

```text
Studio e-commerce product photo of a slim-straight khaki chino trousers, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-kaki-2`)

```text
Close-up studio product photo of the same slim-straight khaki chino trousers, in sand beige color (#D8C3A5), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-kaki-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a slim-straight khaki chino trousers, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-kaki-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a slim-straight khaki chino trousers, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-short-bien`: Quần short biển
Màu chính: Xanh biển nhạt · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-short-bien-1`)

```text
Studio e-commerce product photo of a quick-dry board shorts with drawstring waist, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-short-bien-2`)

```text
Close-up studio product photo of the same quick-dry board shorts with drawstring waist, in light sea blue color (#A9CCE3), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-short-bien-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a quick-dry board shorts with drawstring waist, in light sea blue color (#A9CCE3), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-short-bien-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a quick-dry board shorts with drawstring waist, in light sea blue color (#A9CCE3), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-linen`: Quần linen
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-linen-1`)

```text
Studio e-commerce product photo of a relaxed linen trousers with drawstring waist, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-linen-2`)

```text
Close-up studio product photo of the same relaxed linen trousers with drawstring waist, in sand beige color (#D8C3A5), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-linen-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a relaxed linen trousers with drawstring waist, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-linen-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a relaxed linen trousers with drawstring waist, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

## Sản phẩm mới: lô 01

### `ao-so-mi-khoac-flannel`: Áo sơ mi khoác flannel
Màu chính: Xanh navy · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-so-mi-khoac-flannel-1`)

```text
Studio e-commerce product photo of a brushed cotton flannel overshirt with two chest pockets, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-so-mi-khoac-flannel-2`)

```text
Close-up studio product photo of the same brushed cotton flannel overshirt with two chest pockets, in navy blue color (#14213D), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-so-mi-khoac-flannel-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a brushed cotton flannel overshirt with two chest pockets, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-so-mi-khoac-flannel-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a brushed cotton flannel overshirt with two chest pockets, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-mang-to-ngan`: Áo măng tô ngắn
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-mang-to-ngan-1`)

```text
Studio e-commerce product photo of a short single-breasted cotton trench coat, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-mang-to-ngan-2`)

```text
Close-up studio product photo of the same short single-breasted cotton trench coat, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-mang-to-ngan-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short single-breasted cotton trench coat, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-mang-to-ngan-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short single-breasted cotton trench coat, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-chay-bo`: Áo khoác chạy bộ
Màu chính: Đen · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-chay-bo-1`)

```text
Studio e-commerce product photo of a lightweight hooded running windbreaker, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-chay-bo-2`)

```text
Close-up studio product photo of the same lightweight hooded running windbreaker, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-chay-bo-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a lightweight hooded running windbreaker, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-chay-bo-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a lightweight hooded running windbreaker, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-ni-co-polo`: Áo nỉ cổ polo
Màu chính: Đen · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-ni-co-polo-1`)

```text
Studio e-commerce product photo of a fleece sweatshirt with a polo collar and button placket, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-ni-co-polo-2`)

```text
Close-up studio product photo of the same fleece sweatshirt with a polo collar and button placket, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-ni-co-polo-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a fleece sweatshirt with a polo collar and button placket, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-ni-co-polo-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a fleece sweatshirt with a polo collar and button placket, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `hoodie-hai-lop`: Hoodie hai lớp dày
Màu chính: Đen · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`hoodie-hai-lop-1`)

```text
Studio e-commerce product photo of a heavyweight pullover hoodie with a double-layer hood, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`hoodie-hai-lop-2`)

```text
Close-up studio product photo of the same heavyweight pullover hoodie with a double-layer hood, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`hoodie-hai-lop-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a heavyweight pullover hoodie with a double-layer hood, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`hoodie-hai-lop-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a heavyweight pullover hoodie with a double-layer hood, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-thun-henley`: Áo thun henley
Màu chính: Trắng ngà · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-henley-1`)

```text
Studio e-commerce product photo of a short-sleeve cotton henley t-shirt with a three-button placket, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-henley-2`)

```text
Close-up studio product photo of the same short-sleeve cotton henley t-shirt with a three-button placket, in ivory off-white color (#F3EFE6), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-henley-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short-sleeve cotton henley t-shirt with a three-button placket, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-henley-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short-sleeve cotton henley t-shirt with a three-button placket, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-thun-waffle`: Áo thun vải waffle
Màu chính: Be cát · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-waffle-1`)

```text
Studio e-commerce product photo of a crew-neck short-sleeve t-shirt in waffle-knit textured cotton, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-waffle-2`)

```text
Close-up studio product photo of the same crew-neck short-sleeve t-shirt in waffle-knit textured cotton, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-waffle-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a crew-neck short-sleeve t-shirt in waffle-knit textured cotton, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-waffle-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a crew-neck short-sleeve t-shirt in waffle-knit textured cotton, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-thun-croptop`: Áo thun croptop
Màu chính: Trắng ngà · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-croptop-1`)

```text
Studio e-commerce product photo of a cropped boxy short-sleeve cotton t-shirt, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-croptop-2`)

```text
Close-up studio product photo of the same cropped boxy short-sleeve cotton t-shirt, in ivory off-white color (#F3EFE6), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-croptop-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a cropped boxy short-sleeve cotton t-shirt, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-croptop-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a cropped boxy short-sleeve cotton t-shirt, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-jeans-ong-dung`: Quần jeans ống đứng
Màu chính: Xanh navy · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-jeans-ong-dung-1`)

```text
Studio e-commerce product photo of a straight-leg five-pocket denim jeans, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-jeans-ong-dung-2`)

```text
Close-up studio product photo of the same straight-leg five-pocket denim jeans, in navy blue color (#14213D), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-jeans-ong-dung-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a straight-leg five-pocket denim jeans, in navy blue color (#14213D), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-jeans-ong-dung-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a straight-leg five-pocket denim jeans, in navy blue color (#14213D), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-short-cargo`: Quần short cargo
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-short-cargo-1`)

```text
Studio e-commerce product photo of a cotton cargo shorts with side flap pockets, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-short-cargo-2`)

```text
Close-up studio product photo of the same cotton cargo shorts with side flap pockets, in sand beige color (#D8C3A5), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-short-cargo-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a cotton cargo shorts with side flap pockets, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-short-cargo-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a cotton cargo shorts with side flap pockets, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

## Sản phẩm mới: lô 02

### `ao-khoac-varsity`: Áo khoác varsity
Màu chính: Xanh navy · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-varsity-1`)

```text
Studio e-commerce product photo of a varsity bomber jacket with ribbed collar cuffs and hem, no lettering, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-varsity-2`)

```text
Close-up studio product photo of the same varsity bomber jacket with ribbed collar cuffs and hem, no lettering, in navy blue color (#14213D), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-varsity-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a varsity bomber jacket with ribbed collar cuffs and hem, no lettering, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-varsity-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a varsity bomber jacket with ribbed collar cuffs and hem, no lettering, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-blazer-linen`: Áo blazer linen
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-blazer-linen-1`)

```text
Studio e-commerce product photo of a unstructured two-button linen blazer, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-blazer-linen-2`)

```text
Close-up studio product photo of the same unstructured two-button linen blazer, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-blazer-linen-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a unstructured two-button linen blazer, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-blazer-linen-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a unstructured two-button linen blazer, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-so-mi-day`: Áo khoác sơ mi dày
Màu chính: Xám · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-so-mi-day-1`)

```text
Studio e-commerce product photo of a heavyweight wool-blend shirt jacket with flap pockets, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-so-mi-day-2`)

```text
Close-up studio product photo of the same heavyweight wool-blend shirt jacket with flap pockets, in heather gray color (#9CA3AF), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-so-mi-day-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a heavyweight wool-blend shirt jacket with flap pockets, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-so-mi-day-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a heavyweight wool-blend shirt jacket with flap pockets, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-cardigan-len`: Áo cardigan len
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-cardigan-len-1`)

```text
Studio e-commerce product photo of a knitted button-front v-neck cardigan, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-cardigan-len-2`)

```text
Close-up studio product photo of the same knitted button-front v-neck cardigan, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-cardigan-len-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a knitted button-front v-neck cardigan, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-cardigan-len-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a knitted button-front v-neck cardigan, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-gile-len`: Áo gile len
Màu chính: Be cát · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-gile-len-1`)

```text
Studio e-commerce product photo of a knitted v-neck sweater vest, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-gile-len-2`)

```text
Close-up studio product photo of the same knitted v-neck sweater vest, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-gile-len-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a knitted v-neck sweater vest, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-gile-len-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a knitted v-neck sweater vest, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-thun-tui-nguc`: Áo thun túi ngực
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-tui-nguc-1`)

```text
Studio e-commerce product photo of a crew-neck cotton t-shirt with a single patch chest pocket, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-tui-nguc-2`)

```text
Close-up studio product photo of the same crew-neck cotton t-shirt with a single patch chest pocket, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-tui-nguc-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a crew-neck cotton t-shirt with a single patch chest pocket, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-tui-nguc-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a crew-neck cotton t-shirt with a single patch chest pocket, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-thun-raglan`: Áo thun tay raglan
Màu chính: Trắng ngà · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-raglan-1`)

```text
Studio e-commerce product photo of a crew-neck cotton t-shirt with raglan sleeves, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-raglan-2`)

```text
Close-up studio product photo of the same crew-neck cotton t-shirt with raglan sleeves, in ivory off-white color (#F3EFE6), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-raglan-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a crew-neck cotton t-shirt with raglan sleeves, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-raglan-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a crew-neck cotton t-shirt with raglan sleeves, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-thun-mac-nha`: Áo thun mặc nhà
Màu chính: Xám · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-mac-nha-1`)

```text
Studio e-commerce product photo of a soft lightweight lounge t-shirt with a relaxed fit, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-mac-nha-2`)

```text
Close-up studio product photo of the same soft lightweight lounge t-shirt with a relaxed fit, in heather gray color (#9CA3AF), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-mac-nha-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a soft lightweight lounge t-shirt with a relaxed fit, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-mac-nha-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a soft lightweight lounge t-shirt with a relaxed fit, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-jeans-ong-rong`: Quần jeans ống rộng
Màu chính: Xanh biển nhạt · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-jeans-ong-rong-1`)

```text
Studio e-commerce product photo of a wide-leg relaxed denim jeans, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-jeans-ong-rong-2`)

```text
Close-up studio product photo of the same wide-leg relaxed denim jeans, in light sea blue color (#A9CCE3), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-jeans-ong-rong-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a wide-leg relaxed denim jeans, in light sea blue color (#A9CCE3), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-jeans-ong-rong-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a wide-leg relaxed denim jeans, in light sea blue color (#A9CCE3), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-short-linen`: Quần short linen
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-short-linen-1`)

```text
Studio e-commerce product photo of a linen drawstring shorts, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-short-linen-2`)

```text
Close-up studio product photo of the same linen drawstring shorts, in sand beige color (#D8C3A5), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-short-linen-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a linen drawstring shorts, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-short-linen-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a linen drawstring shorts, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

## Sản phẩm mới: lô 03

### `ao-khoac-kaki`: Áo khoác kaki
Màu chính: Be cát · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-kaki-1`)

```text
Studio e-commerce product photo of a cotton twill chore jacket with three patch pockets, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-kaki-2`)

```text
Close-up studio product photo of the same cotton twill chore jacket with three patch pockets, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-kaki-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a cotton twill chore jacket with three patch pockets, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-kaki-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a cotton twill chore jacket with three patch pockets, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-coach`: Áo khoác coach
Màu chính: Đen · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-coach-1`)

```text
Studio e-commerce product photo of a nylon coach jacket with snap buttons and a turn-down collar, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-coach-2`)

```text
Close-up studio product photo of the same nylon coach jacket with snap buttons and a turn-down collar, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-coach-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a nylon coach jacket with snap buttons and a turn-down collar, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-coach-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a nylon coach jacket with snap buttons and a turn-down collar, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-chong-nuoc`: Áo khoác chống nước
Màu chính: Đen · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-chong-nuoc-1`)

```text
Studio e-commerce product photo of a waterproof hooded rain parka with taped seams, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-chong-nuoc-2`)

```text
Close-up studio product photo of the same waterproof hooded rain parka with taped seams, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-chong-nuoc-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a waterproof hooded rain parka with taped seams, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-chong-nuoc-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a waterproof hooded rain parka with taped seams, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-len-co-lo-mong`: Áo len cổ lọ mỏng
Màu chính: Đen · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-len-co-lo-mong-1`)

```text
Studio e-commerce product photo of a fine-knit turtleneck sweater, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-len-co-lo-mong-2`)

```text
Close-up studio product photo of the same fine-knit turtleneck sweater, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-len-co-lo-mong-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a fine-knit turtleneck sweater, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-len-co-lo-mong-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a fine-knit turtleneck sweater, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-ni-oversize`: Áo nỉ oversize
Màu chính: Trắng ngà · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-ni-oversize-1`)

```text
Studio e-commerce product photo of a oversized dropped-shoulder crew-neck sweatshirt, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-ni-oversize-2`)

```text
Close-up studio product photo of the same oversized dropped-shoulder crew-neck sweatshirt, in ivory off-white color (#F3EFE6), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-ni-oversize-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a oversized dropped-shoulder crew-neck sweatshirt, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-ni-oversize-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a oversized dropped-shoulder crew-neck sweatshirt, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-thun-co-tim`: Áo thun cổ tim
Màu chính: Đen · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-co-tim-1`)

```text
Studio e-commerce product photo of a v-neck cotton jersey t-shirt with short sleeves, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-co-tim-2`)

```text
Close-up studio product photo of the same v-neck cotton jersey t-shirt with short sleeves, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-co-tim-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a v-neck cotton jersey t-shirt with short sleeves, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-co-tim-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a v-neck cotton jersey t-shirt with short sleeves, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-thun-linen`: Áo thun linen
Màu chính: Trắng ngà · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-thun-linen-1`)

```text
Studio e-commerce product photo of a relaxed short-sleeve t-shirt in slubby linen-cotton blend, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-thun-linen-2`)

```text
Close-up studio product photo of the same relaxed short-sleeve t-shirt in slubby linen-cotton blend, in ivory off-white color (#F3EFE6), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-thun-linen-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a relaxed short-sleeve t-shirt in slubby linen-cotton blend, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-thun-linen-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a relaxed short-sleeve t-shirt in slubby linen-cotton blend, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-polo-len-dan`: Áo polo len đan
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-polo-len-dan-1`)

```text
Studio e-commerce product photo of a short-sleeve knitted polo shirt with an open johnny collar, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-polo-len-dan-2`)

```text
Close-up studio product photo of the same short-sleeve knitted polo shirt with an open johnny collar, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-polo-len-dan-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short-sleeve knitted polo shirt with an open johnny collar, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-polo-len-dan-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short-sleeve knitted polo shirt with an open johnny collar, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-ni-ong-dung`: Quần nỉ ống đứng
Màu chính: Xám · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-ni-ong-dung-1`)

```text
Studio e-commerce product photo of a straight-leg fleece sweatpants with drawstring waist, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-ni-ong-dung-2`)

```text
Close-up studio product photo of the same straight-leg fleece sweatpants with drawstring waist, in heather gray color (#9CA3AF), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-ni-ong-dung-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a straight-leg fleece sweatpants with drawstring waist, in heather gray color (#9CA3AF), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-ni-ong-dung-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a straight-leg fleece sweatpants with drawstring waist, in heather gray color (#9CA3AF), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-du-gio`: Quần dù gió
Màu chính: Đen · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-du-gio-1`)

```text
Studio e-commerce product photo of a lightweight nylon track pants with elastic cuffs, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-du-gio-2`)

```text
Close-up studio product photo of the same lightweight nylon track pants with elastic cuffs, in black color (#111111), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-du-gio-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a lightweight nylon track pants with elastic cuffs, in black color (#111111), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-du-gio-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a lightweight nylon track pants with elastic cuffs, in black color (#111111), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

## Sản phẩm mới: lô 04

### `ao-khoac-phao-nhe`: Áo khoác phao nhẹ
Màu chính: Đen · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-phao-nhe-1`)

```text
Studio e-commerce product photo of a lightweight quilted puffer jacket with stand collar, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-phao-nhe-2`)

```text
Close-up studio product photo of the same lightweight quilted puffer jacket with stand collar, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-phao-nhe-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a lightweight quilted puffer jacket with stand collar, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-phao-nhe-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a lightweight quilted puffer jacket with stand collar, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-ni-khoa-keo`: Áo khoác nỉ khóa kéo
Màu chính: Xám · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-ni-khoa-keo-1`)

```text
Studio e-commerce product photo of a zip-up fleece track jacket with a stand collar, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-ni-khoa-keo-2`)

```text
Close-up studio product photo of the same zip-up fleece track jacket with a stand collar, in heather gray color (#9CA3AF), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-ni-khoa-keo-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a zip-up fleece track jacket with a stand collar, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-ni-khoa-keo-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a zip-up fleece track jacket with a stand collar, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `hoodie-croptop`: Hoodie croptop
Màu chính: Xám · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`hoodie-croptop-1`)

```text
Studio e-commerce product photo of a cropped pullover hoodie with drawstring hood, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`hoodie-croptop-2`)

```text
Close-up studio product photo of the same cropped pullover hoodie with drawstring hood, in heather gray color (#9CA3AF), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`hoodie-croptop-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a cropped pullover hoodie with drawstring hood, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`hoodie-croptop-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a cropped pullover hoodie with drawstring hood, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-len-van-thung`: Áo len vặn thừng
Màu chính: Trắng ngà · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-len-van-thung-1`)

```text
Studio e-commerce product photo of a chunky cable-knit crew-neck sweater, in ivory off-white color (#F3EFE6). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-len-van-thung-2`)

```text
Close-up studio product photo of the same chunky cable-knit crew-neck sweater, in ivory off-white color (#F3EFE6), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-len-van-thung-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a chunky cable-knit crew-neck sweater, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-len-van-thung-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a chunky cable-knit crew-neck sweater, in ivory off-white color (#F3EFE6), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-len-co-tron-mong`: Áo len cổ tròn mỏng
Màu chính: Xanh navy · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-len-co-tron-mong-1`)

```text
Studio e-commerce product photo of a fine-knit merino-style crew-neck sweater, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-len-co-tron-mong-2`)

```text
Close-up studio product photo of the same fine-knit merino-style crew-neck sweater, in navy blue color (#14213D), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-len-co-tron-mong-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a fine-knit merino-style crew-neck sweater, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-len-co-tron-mong-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a fine-knit merino-style crew-neck sweater, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-polo-ke-soc`: Áo polo kẻ sọc
Màu chính: Xanh navy · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-polo-ke-soc-1`)

```text
Studio e-commerce product photo of a short-sleeve pique polo shirt with thin horizontal stripes and a ribbed collar, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-polo-ke-soc-2`)

```text
Close-up studio product photo of the same short-sleeve pique polo shirt with thin horizontal stripes and a ribbed collar, in navy blue color (#14213D), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-polo-ke-soc-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short-sleeve pique polo shirt with thin horizontal stripes and a ribbed collar, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-polo-ke-soc-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short-sleeve pique polo shirt with thin horizontal stripes and a ribbed collar, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-tank-top-the-thao`: Áo tank top thể thao
Màu chính: Đen · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-tank-top-the-thao-1`)

```text
Studio e-commerce product photo of a athletic tank top with deep armholes in breathable jersey, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-tank-top-the-thao-2`)

```text
Close-up studio product photo of the same athletic tank top with deep armholes in breathable jersey, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-tank-top-the-thao-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a athletic tank top with deep armholes in breathable jersey, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-tank-top-the-thao-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a athletic tank top with deep armholes in breathable jersey, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-chino`: Quần chino
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-chino-1`)

```text
Studio e-commerce product photo of a slim straight cotton chino trousers, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-chino-2`)

```text
Close-up studio product photo of the same slim straight cotton chino trousers, in sand beige color (#D8C3A5), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-chino-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a slim straight cotton chino trousers, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-chino-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a slim straight cotton chino trousers, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-short-ni`: Quần short nỉ
Màu chính: Xám · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-short-ni-1`)

```text
Studio e-commerce product photo of a fleece sweat shorts with drawstring waist, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-short-ni-2`)

```text
Close-up studio product photo of the same fleece sweat shorts with drawstring waist, in heather gray color (#9CA3AF), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-short-ni-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a fleece sweat shorts with drawstring waist, in heather gray color (#9CA3AF), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-short-ni-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a fleece sweat shorts with drawstring waist, in heather gray color (#9CA3AF), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-boi`: Quần bơi
Màu chính: Xanh biển nhạt · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-boi-1`)

```text
Studio e-commerce product photo of a swim trunks with mesh lining and drawstring waist, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-boi-2`)

```text
Close-up studio product photo of the same swim trunks with mesh lining and drawstring waist, in light sea blue color (#A9CCE3), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-boi-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a swim trunks with mesh lining and drawstring waist, in light sea blue color (#A9CCE3), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-boi-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a swim trunks with mesh lining and drawstring waist, in light sea blue color (#A9CCE3), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

## Sản phẩm mới: lô 05

### `ao-gile-phao`: Áo gile phao
Màu chính: Đen · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-gile-phao-1`)

```text
Studio e-commerce product photo of a quilted sleeveless puffer vest, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-gile-phao-2`)

```text
Close-up studio product photo of the same quilted sleeveless puffer vest, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-gile-phao-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a quilted sleeveless puffer vest, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-gile-phao-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a quilted sleeveless puffer vest, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-anorak`: Áo khoác anorak
Màu chính: Xanh biển nhạt · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-anorak-1`)

```text
Studio e-commerce product photo of a pullover anorak with half zip, hood and kangaroo pocket, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-anorak-2`)

```text
Close-up studio product photo of the same pullover anorak with half zip, hood and kangaroo pocket, in light sea blue color (#A9CCE3), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-anorak-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a pullover anorak with half zip, hood and kangaroo pocket, in light sea blue color (#A9CCE3), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-anorak-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a pullover anorak with half zip, hood and kangaroo pocket, in light sea blue color (#A9CCE3), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `hoodie-ni-tam`: Hoodie nỉ tăm
Màu chính: Be cát · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`hoodie-ni-tam-1`)

```text
Studio e-commerce product photo of a pullover hoodie in fine ribbed fleece with kangaroo pocket, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`hoodie-ni-tam-2`)

```text
Close-up studio product photo of the same pullover hoodie in fine ribbed fleece with kangaroo pocket, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`hoodie-ni-tam-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a pullover hoodie in fine ribbed fleece with kangaroo pocket, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`hoodie-ni-tam-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a pullover hoodie in fine ribbed fleece with kangaroo pocket, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-ni-tay-raglan`: Áo nỉ tay raglan
Màu chính: Xám · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-ni-tay-raglan-1`)

```text
Studio e-commerce product photo of a crew-neck fleece sweatshirt with raglan sleeves, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-ni-tay-raglan-2`)

```text
Close-up studio product photo of the same crew-neck fleece sweatshirt with raglan sleeves, in heather gray color (#9CA3AF), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-ni-tay-raglan-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a crew-neck fleece sweatshirt with raglan sleeves, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-ni-tay-raglan-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a crew-neck fleece sweatshirt with raglan sleeves, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `hoodie-zip-oversize`: Hoodie zip oversize
Màu chính: Xám · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`hoodie-zip-oversize-1`)

```text
Studio e-commerce product photo of a oversized full-zip hoodie with drawstring hood, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`hoodie-zip-oversize-2`)

```text
Close-up studio product photo of the same oversized full-zip hoodie with drawstring hood, in heather gray color (#9CA3AF), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`hoodie-zip-oversize-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a oversized full-zip hoodie with drawstring hood, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`hoodie-zip-oversize-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a oversized full-zip hoodie with drawstring hood, in heather gray color (#9CA3AF), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-polo-dai-tay`: Áo polo dài tay
Màu chính: Xanh navy · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-polo-dai-tay-1`)

```text
Studio e-commerce product photo of a long-sleeve fine-knit polo shirt with a three-button placket, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-polo-dai-tay-2`)

```text
Close-up studio product photo of the same long-sleeve fine-knit polo shirt with a three-button placket, in navy blue color (#14213D), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-polo-dai-tay-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a long-sleeve fine-knit polo shirt with a three-button placket, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-polo-dai-tay-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a long-sleeve fine-knit polo shirt with a three-button placket, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-so-mi-co-cuba`: Áo sơ mi cổ Cuba
Màu chính: Be cát · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-so-mi-co-cuba-1`)

```text
Studio e-commerce product photo of a short-sleeve camp-collar resort shirt with a straight hem, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-so-mi-co-cuba-2`)

```text
Close-up studio product photo of the same short-sleeve camp-collar resort shirt with a straight hem, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-so-mi-co-cuba-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a short-sleeve camp-collar resort shirt with a straight hem, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-so-mi-co-cuba-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a short-sleeve camp-collar resort shirt with a straight hem, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-short-kaki`: Quần short kaki
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-short-kaki-1`)

```text
Studio e-commerce product photo of a cotton twill chino shorts with a 7-inch inseam, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-short-kaki-2`)

```text
Close-up studio product photo of the same cotton twill chino shorts with a 7-inch inseam, in sand beige color (#D8C3A5), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-short-kaki-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a cotton twill chino shorts with a 7-inch inseam, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-short-kaki-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a cotton twill chino shorts with a 7-inch inseam, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-tay-au`: Quần tây âu
Màu chính: Đen · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-tay-au-1`)

```text
Studio e-commerce product photo of a tailored straight-leg trousers with front pleats, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-tay-au-2`)

```text
Close-up studio product photo of the same tailored straight-leg trousers with front pleats, in black color (#111111), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-tay-au-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a tailored straight-leg trousers with front pleats, in black color (#111111), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-tay-au-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a tailored straight-leg trousers with front pleats, in black color (#111111), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-ngu-cotton`: Quần ngủ cotton
Màu chính: Xám · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-ngu-cotton-1`)

```text
Studio e-commerce product photo of a soft cotton lounge pajama trousers with drawstring, in heather gray color (#9CA3AF). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-ngu-cotton-2`)

```text
Close-up studio product photo of the same soft cotton lounge pajama trousers with drawstring, in heather gray color (#9CA3AF), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-ngu-cotton-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a soft cotton lounge pajama trousers with drawstring, in heather gray color (#9CA3AF), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-ngu-cotton-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a soft cotton lounge pajama trousers with drawstring, in heather gray color (#9CA3AF), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

## Sản phẩm mới: lô 06

### `ao-khoac-harrington`: Áo khoác Harrington
Màu chính: Be cát · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-harrington-1`)

```text
Studio e-commerce product photo of a harrington jacket with stand collar and two-button throat tab, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-harrington-2`)

```text
Close-up studio product photo of the same harrington jacket with stand collar and two-button throat tab, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-harrington-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a harrington jacket with stand collar and two-button throat tab, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-harrington-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a harrington jacket with stand collar and two-button throat tab, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-khoac-nhung-tam`: Áo khoác nhung tăm
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-khoac-nhung-tam-1`)

```text
Studio e-commerce product photo of a corduroy trucker jacket with chest flap pockets, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-khoac-nhung-tam-2`)

```text
Close-up studio product photo of the same corduroy trucker jacket with chest flap pockets, in sand beige color (#D8C3A5), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-khoac-nhung-tam-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a corduroy trucker jacket with chest flap pockets, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-khoac-nhung-tam-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a corduroy trucker jacket with chest flap pockets, in sand beige color (#D8C3A5), styled with plain navy blue straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-ni-khoa-nua`: Áo nỉ khóa nửa
Màu chính: Xanh navy · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-ni-khoa-nua-1`)

```text
Studio e-commerce product photo of a half-zip sweatshirt with a stand collar, in navy blue color (#14213D). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-ni-khoa-nua-2`)

```text
Close-up studio product photo of the same half-zip sweatshirt with a stand collar, in navy blue color (#14213D), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-ni-khoa-nua-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a half-zip sweatshirt with a stand collar, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-ni-khoa-nua-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a half-zip sweatshirt with a stand collar, in navy blue color (#14213D), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-ni-mong`: Áo nỉ mỏng
Màu chính: Xanh biển nhạt · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-ni-mong-1`)

```text
Studio e-commerce product photo of a lightweight french-terry crew-neck sweatshirt, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-ni-mong-2`)

```text
Close-up studio product photo of the same lightweight french-terry crew-neck sweatshirt, in light sea blue color (#A9CCE3), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-ni-mong-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a lightweight french-terry crew-neck sweatshirt, in light sea blue color (#A9CCE3), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-ni-mong-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a lightweight french-terry crew-neck sweatshirt, in light sea blue color (#A9CCE3), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-ni-the-thao`: Áo nỉ thể thao
Màu chính: Đen · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-ni-the-thao-1`)

```text
Studio e-commerce product photo of a athletic crew-neck sweatshirt with ribbed cuffs and hem, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-ni-the-thao-2`)

```text
Close-up studio product photo of the same athletic crew-neck sweatshirt with ribbed cuffs and hem, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-ni-the-thao-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a athletic crew-neck sweatshirt with ribbed cuffs and hem, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-ni-the-thao-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a athletic crew-neck sweatshirt with ribbed cuffs and hem, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-polo-khoa-keo`: Áo polo cổ khóa kéo
Màu chính: Đen · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-polo-khoa-keo-1`)

```text
Studio e-commerce product photo of a short-sleeve pique polo shirt with a short zip placket instead of buttons, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-polo-khoa-keo-2`)

```text
Close-up studio product photo of the same short-sleeve pique polo shirt with a short zip placket instead of buttons, in black color (#111111), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-polo-khoa-keo-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short-sleeve pique polo shirt with a short zip placket instead of buttons, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-polo-khoa-keo-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a short-sleeve pique polo shirt with a short zip placket instead of buttons, in black color (#111111), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `ao-so-mi-oxford`: Áo sơ mi Oxford
Màu chính: Xanh biển nhạt · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`ao-so-mi-oxford-1`)

```text
Studio e-commerce product photo of a long-sleeve button-down oxford cotton shirt, in light sea blue color (#A9CCE3). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`ao-so-mi-oxford-2`)

```text
Close-up studio product photo of the same long-sleeve button-down oxford cotton shirt, in light sea blue color (#A9CCE3), showing the collar, placket and chest area. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`ao-so-mi-oxford-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a long-sleeve button-down oxford cotton shirt, in light sea blue color (#A9CCE3), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`ao-so-mi-oxford-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a long-sleeve button-down oxford cotton shirt, in light sea blue color (#A9CCE3), styled with plain sand beige straight-leg trousers and clean white sneakers. Three-quarter shot from head to mid-thigh, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-short-the-thao`: Quần short thể thao
Màu chính: Đen · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-short-the-thao-1`)

```text
Studio e-commerce product photo of a lightweight athletic running shorts with elastic waistband, in black color (#111111). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-short-the-thao-2`)

```text
Close-up studio product photo of the same lightweight athletic running shorts with elastic waistband, in black color (#111111), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-short-the-thao-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a lightweight athletic running shorts with elastic waistband, in black color (#111111), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-short-the-thao-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a lightweight athletic running shorts with elastic waistband, in black color (#111111), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-cargo`: Quần cargo
Màu chính: Be cát · Người mẫu: Nam

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-cargo-1`)

```text
Studio e-commerce product photo of a relaxed cotton cargo trousers with side flap pockets, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-cargo-2`)

```text
Close-up studio product photo of the same relaxed cotton cargo trousers with side flap pockets, in sand beige color (#D8C3A5), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-cargo-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a relaxed cotton cargo trousers with side flap pockets, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-cargo-4`)

```text
Lifestyle fashion photo of a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression, wearing a relaxed cotton cargo trousers with side flap pockets, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

### `quan-kaki-ong-rong`: Quần kaki ống rộng
Màu chính: Be cát · Người mẫu: Nữ

**Ảnh 1. Ảnh sản phẩm, mặt trước** (`quan-kaki-ong-rong-1`)

```text
Studio e-commerce product photo of a wide-leg cotton twill trousers, in sand beige color (#D8C3A5). Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 2. Ảnh sản phẩm, cận chất liệu** (`quan-kaki-ong-rong-2`)

```text
Close-up studio product photo of the same wide-leg cotton twill trousers, in sand beige color (#D8C3A5), showing the waistband, front closure and pocket. Slight three-quarter angle, the fabric weave, seams and finishing clearly visible, the garment filling the whole frame edge to edge. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. No person, no model, no hanger, no props.
```

**Ảnh 3. Ảnh người mẫu mặc, chính diện** (`quan-kaki-ong-rong-3`)

```text
Fashion e-commerce lookbook photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a wide-leg cotton twill trousers, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, standing straight facing the camera, relaxed arms, the garment fully visible and fitting naturally. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props.
```

**Ảnh 4. Ảnh người mẫu mặc, ngoài trời** (`quan-kaki-ong-rong-4`)

```text
Lifestyle fashion photo of a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression, wearing a wide-leg cotton twill trousers, in sand beige color (#D8C3A5), styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers. Full-body shot from head to toe, walking slowly, body turned about 45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred in the background, muted airy color palette, shallow depth of field. Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment. Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs.
```

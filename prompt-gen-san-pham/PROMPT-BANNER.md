# Prompt tạo banner

Prompt viết bằng tiếng Anh vì công cụ tạo ảnh hiểu tiếng Anh tốt hơn. Banner **không có chữ**: tiêu đề và nút bấm do web chèn lên
(bảng `banners` có cột `title`, `link_url`), nên mỗi ảnh phải chừa một vùng trống, ít chi tiết để đặt chữ.

## Phong cách chung

- Tinh thần Saltair: đồ basic unisex, không khí biển nhẹ, thoáng, tự do. Ánh sáng tự nhiên buổi sáng hoặc cuối chiều, màu nhạt, ít bão hòa.
- Bảng màu trang phục: trắng ngà `#F3EFE6`, đen `#111111`, xanh navy `#14213D`, xanh biển nhạt `#A9CCE3`, xám `#9CA3AF`, be cát `#D8C3A5`.
- Người mẫu Việt Nam ngoài 20 tuổi, biểu cảm tự nhiên, không nhìn thẳng ống kính.
- Không chữ, logo, biển hiệu, watermark, thương hiệu khác trên trang phục.
- Lưu vào `src/main/webapp/assets/images/banners/` đúng tên file bên dưới (JPG, chất lượng 85).

## Kiểm tra ảnh

Tạo lại tối đa 3 lần nếu: có chữ hay logo; bàn tay, khuôn mặt dị dạng; vùng chừa cho chữ bị rối chi tiết; màu quá rực;
sai khổ ảnh; trang phục không phải đồ basic trơn màu.

## Hero trang chủ, bản ngang (21:9, tối thiểu 2520x1080)

Vùng trống đặt chữ nằm ở **nửa trái** ảnh.

### `hero-01.jpg`: Basic cho ngày nắng

```text
Wide cinematic fashion campaign photo, 21:9 aspect ratio, at least 2520x1080 px. Two Vietnamese models in their mid-20s, a man and a woman, walking side by side along a quiet sandy beach in soft morning sunlight, placed in the right third of the frame. He wears a plain ivory off-white cotton crew-neck t-shirt and sand beige chino shorts; she wears a plain light sea blue oversized t-shirt and ivory straight-leg trousers. Relaxed candid mood, looking toward the sea, light breeze in hair and fabric. The left half of the image is calm empty space: pale sky, soft horizon and smooth sand, low detail, suitable for overlaying a headline. Muted airy color palette, natural film-like tones, shallow depth of field. No text, no letters, no logo, no signs, no watermark, no brand marks, no other people.
```

### `hero-02.jpg`: Áo khoác gió cho buổi sáng bên biển

```text
Wide cinematic fashion campaign photo, 21:9 aspect ratio, at least 2520x1080 px. A Vietnamese man in his mid-20s standing on a wooden seaside pier at dawn, placed in the right third of the frame, wearing a plain navy blue lightweight hooded windbreaker over an ivory t-shirt and heather gray trousers, hands in jacket pockets, jacket moving slightly in the wind, looking out to sea. The left half of the image is calm empty space: misty pale blue sea and sky, low detail, suitable for overlaying a headline. Cool soft morning light, muted airy color palette, natural film-like tones. No text, no letters, no logo, no signs, no watermark, no brand marks, no other people.
```

### `hero-03.jpg`: Hoodie và áo nỉ cho ngày gió

```text
Wide cinematic fashion campaign photo, 21:9 aspect ratio, at least 2520x1080 px. A Vietnamese woman in her mid-20s sitting on low coastal rocks at golden hour, placed in the right third of the frame, wearing a plain sand beige oversized hoodie and black straight-leg trousers with white sneakers, knees up, relaxed smile, looking sideways at the sea. The left half of the image is calm empty space: warm hazy sky and out-of-focus sea, low detail, suitable for overlaying a headline. Warm soft backlight, muted color palette, natural film-like tones, shallow depth of field. No text, no letters, no logo, no signs, no watermark, no brand marks, no other people.
```

### `hero-04.jpg`: Bộ sưu tập mới (ảnh tĩnh vật)

```text
Wide still-life fashion photo, 21:9 aspect ratio, at least 2520x1080 px. Neatly folded stack of plain basic garments, an ivory t-shirt, a navy blue sweatshirt, a heather gray hoodie and sand beige chino trousers, arranged on a pale linen-covered surface in the right third of the frame, next to a small piece of driftwood and a smooth white stone. Soft window light from the left with gentle shadows. The left half of the image is an empty pale plaster wall, low detail, suitable for overlaying a headline. Muted warm neutral color palette, realistic fabric texture. No person, no text, no letters, no logo, no label, no tag, no watermark.
```

## Hero trang chủ, bản dọc cho điện thoại (4:5, tối thiểu 1200x1500)

Vùng trống đặt chữ nằm ở **một phần ba dưới** ảnh. Tên file thêm đuôi `-m`: `hero-01-m.jpg` đến `hero-04-m.jpg`.
Dùng lại đúng prompt bản ngang, chỉ thay câu khổ ảnh và câu vùng trống:

```text
Thay "Wide cinematic ..., 21:9 aspect ratio, at least 2520x1080 px." bằng:
"Vertical fashion campaign photo, 4:5 aspect ratio, at least 1200x1500 px."
Thay "placed in the right third of the frame" bằng: "placed in the upper two thirds of the frame, centered".
Thay câu "The left half of the image is calm empty space ..." bằng:
"The bottom third of the image is calm empty space: smooth sand or soft out-of-focus ground, low detail, suitable for overlaying a headline."
```

## Ảnh danh mục (vuông 1:1, tối thiểu 1200x1200)

Lưu vào `src/main/webapp/assets/images/categories/`.

### `ao-thun-polo.jpg`

```text
Square 1:1 fashion photo, at least 1200x1200 px. A Vietnamese man in his mid-20s from chest to waist, wearing a plain ivory off-white cotton pique polo shirt, one hand adjusting the collar, face cropped out above the chin. Seamless light gray background (#EDEDED), soft diffused studio light, realistic fabric texture, muted colors. No text, no letters, no logo, no watermark, no brand mark.
```

### `ao-ni-hoodie.jpg`

```text
Square 1:1 fashion photo, at least 1200x1200 px. A Vietnamese woman in her mid-20s from shoulders to hips, wearing a plain heather gray cotton fleece hoodie, both hands in the kangaroo pocket, face cropped out above the chin. Seamless light gray background (#EDEDED), soft diffused studio light, realistic fabric texture, muted colors. No text, no letters, no logo, no watermark, no brand mark.
```

### `ao-khoac.jpg`

```text
Square 1:1 fashion photo, at least 1200x1200 px. A Vietnamese man in his mid-20s from chest to hips, wearing a plain navy blue lightweight windbreaker half zipped over an ivory t-shirt, one hand holding the zipper, face cropped out above the chin. Seamless light gray background (#EDEDED), soft diffused studio light, realistic fabric texture, muted colors. No text, no letters, no logo, no watermark, no brand mark.
```

### `quan.jpg`

```text
Square 1:1 fashion photo, at least 1200x1200 px. A Vietnamese woman in her mid-20s from waist to ankles, wearing plain sand beige straight-leg chino trousers with white sneakers, one hand in the pocket, mid-step. Seamless light gray background (#EDEDED), soft diffused studio light, realistic fabric texture, muted colors. No text, no letters, no logo, no watermark, no brand mark.
```

## Ảnh câu chuyện thương hiệu (3:2, tối thiểu 1800x1200)

### `story-01.jpg`: Trang Giới thiệu và bài blog

```text
Documentary-style lifestyle photo, 3:2 aspect ratio, at least 1800x1200 px. Plain basic garments in ivory, navy blue and sand beige drying on a simple clothesline on a breezy seaside terrace in late afternoon light, the calm sea softly blurred behind. Fabric moving gently in the wind, warm natural light, muted airy color palette, realistic cotton texture. No person, no text, no letters, no logo, no label, no watermark.
```

### `story-02.jpg`: Chất liệu

```text
Macro lifestyle photo, 3:2 aspect ratio, at least 1800x1200 px. Close-up of hands of a Vietnamese tailor gently smoothing a folded ivory cotton jersey fabric on a pale wooden worktable, with a spool of navy thread and fabric scissors softly out of focus. Soft window light, warm neutral color palette, realistic fabric weave. Natural hands with five fingers. No face, no text, no letters, no logo, no label, no watermark.
```

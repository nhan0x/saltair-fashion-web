#!/usr/bin/env python3
"""Sinh lại hai file prompt tạo ảnh từ CSV:
- PROMPT-ANH.md: ảnh chính vuông 1:1 của 60 sản phẩm mới (san-pham-moi.csv).
- PROMPT-ANH-BO-4.md: bộ 4 ảnh dọc 2:3 cho khung ảnh trang chi tiết của cả 84 sản phẩm
  (docs/product-catalog.csv + san-pham-moi.csv): 2 ảnh sản phẩm, 2 ảnh người mẫu mặc.
Dùng: python3 prompt-gen-san-pham/cong-cu/sinh_prompt_anh.py"""
import csv
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

# mã màu trong DB -> (tiếng Anh cho prompt, hex, tên tiếng Việt)
COLOR = {
    'trang-nga': ('ivory off-white', '#F3EFE6', 'Trắng ngà'),
    'den': ('black', '#111111', 'Đen'),
    'xanh-navy': ('navy blue', '#14213D', 'Xanh navy'),
    'xanh-bien-nhat': ('light sea blue', '#A9CCE3', 'Xanh biển nhạt'),
    'xam': ('heather gray', '#9CA3AF', 'Xám'),
    'be-cat': ('sand beige', '#D8C3A5', 'Be cát'),
}
CAT = {'ao-thun-polo': 'Áo thun và Polo', 'ao-ni-hoodie': 'Áo nỉ và Hoodie', 'ao-khoac': 'Áo khoác', 'quan': 'Quần'}


def prompt(r):
    en, hexc, _ = COLOR[r['main_color']]
    return (f"Studio e-commerce product photo of a {r['item_en']}, in {en} color ({hexc}). "
            "Invisible ghost-mannequin front view, the garment centered and neatly shaped, filling about 75% of the frame, "
            "symmetric, nothing touching the edges. Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, "
            "a gentle natural shadow, realistic fabric texture and stitching, true-to-life color. Square 1:1, at least 1200x1200 px. "
            "Keep the bottom-right corner of the image empty. No person, no model, no hanger, no props, no text, no letters, "
            "no logo, no label, no tag, no watermark, no brand mark on the garment.")


# ---------- Bộ 4 ảnh cho khung ảnh trang chi tiết (PROMPT-ANH-BO-4.md) ----------

GALLERY_COMMON = ("Vertical 2:3 portrait format, at least 1200x1800 px. Realistic fabric texture and stitching, true-to-life color. "
                  "No text, no letters, no logo, no label, no tag, no watermark, no brand mark on the garment.")
STUDIO = ("Seamless plain light gray background (#EDEDED), soft even diffused studio lighting, a gentle natural shadow.")
# Hai người mẫu cố định, dùng luân phiên để cả cửa hàng nhìn đồng bộ (đồ Saltair là unisex).
MODELS = [
    ("a Vietnamese man in his mid-20s, slim athletic build, short neat black hair, calm natural expression", "Nam"),
    ("a Vietnamese woman in her mid-20s, slim build, shoulder-length straight black hair, calm natural expression", "Nữ"),
]


def is_bottom(r):
    return r['category_slug'] == 'quan'


def styling(r):
    """Đồ phối kèm trung tính để món chính nổi bật."""
    if is_bottom(r):
        return "styled with a plain ivory off-white crew-neck t-shirt tucked in and clean white sneakers"
    bottom = "navy blue" if r['main_color'] == 'be-cat' else "sand beige"
    return f"styled with plain {bottom} straight-leg trousers and clean white sneakers"


def gallery_prompts(r, index):
    en, hexc, _ = COLOR[r['main_color']]
    item = f"{r['item_en']}, in {en} color ({hexc})"
    model, _ = MODELS[index % len(MODELS)]
    crop = "full-body shot from head to toe" if is_bottom(r) else "three-quarter shot from head to mid-thigh"
    detail = ("the waistband, front closure and pocket" if is_bottom(r) else "the collar, placket and chest area")
    return [
        ("Ảnh sản phẩm, mặt trước",
         f"Studio e-commerce product photo of a {item}. Invisible ghost-mannequin front view, the garment centered and neatly shaped, "
         f"filling about 75% of the frame, symmetric, nothing touching the edges. {STUDIO} {GALLERY_COMMON} "
         "No person, no model, no hanger, no props."),
        ("Ảnh sản phẩm, cận chất liệu",
         f"Close-up studio product photo of the same {item}, showing {detail}. Slight three-quarter angle, the fabric weave, seams "
         f"and finishing clearly visible, the garment filling the whole frame edge to edge. {STUDIO} {GALLERY_COMMON} "
         "No person, no model, no hanger, no props."),
        ("Ảnh người mẫu mặc, chính diện",
         f"Fashion e-commerce lookbook photo of {model}, wearing a {item}, {styling(r)}. {crop.capitalize()}, standing straight facing "
         f"the camera, relaxed arms, the garment fully visible and fitting naturally. {STUDIO} {GALLERY_COMMON} "
         "Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no props."),
        ("Ảnh người mẫu mặc, ngoài trời",
         f"Lifestyle fashion photo of {model}, wearing a {item}, {styling(r)}. {crop.capitalize()}, walking slowly, body turned about "
         "45 degrees, looking away from the camera. Quiet seaside promenade in soft morning light, pale sand and calm sea softly blurred "
         f"in the background, muted airy color palette, shallow depth of field. {GALLERY_COMMON} "
         "Natural skin, natural hands with five fingers, no sunglasses, no jewelry, no other people, no signs."),
    ]


def all_products():
    """24 sản phẩm gốc (docs/product-catalog.csv) rồi 60 sản phẩm mới, mỗi dòng kèm khóa 'nhom' để chia mục."""
    rows = []
    with open(os.path.join(os.path.dirname(ROOT), 'docs', 'product-catalog.csv'), encoding='utf-8') as f:
        for r in csv.DictReader(f):
            r['nhom'] = 'Sản phẩm gốc: ' + CAT.get(r['category_slug'], r['category_slug'])
            rows.append(r)
    with open(os.path.join(ROOT, 'san-pham-moi.csv'), encoding='utf-8') as f:
        for r in csv.DictReader(f):
            r['nhom'] = 'Sản phẩm mới: lô ' + r['lo']
            rows.append(r)
    return rows


def write_gallery():
    rows = all_products()
    out = [
        "# Prompt bộ 4 ảnh cho khung ảnh trang chi tiết", "",
        "Mỗi sản phẩm 4 ảnh dọc, hiện thành lưới 2 cột ở trang chi tiết: **2 ảnh đầu là ảnh sản phẩm, 2 ảnh sau là ảnh người mẫu mặc**.",
        "File này được sinh từ `docs/product-catalog.csv` và `san-pham-moi.csv`; sửa CSV thì chạy",
        "`python3 prompt-gen-san-pham/cong-cu/sinh_prompt_anh.py` để cập nhật.", "",
        "## Phong cách chung", "",
        "- Ảnh dọc **2:3**, tối thiểu 1200x1800. Ảnh 1 đến 3 nền xám nhạt trơn `#EDEDED`; ảnh 4 chụp ngoài trời gần biển, tông nhạt.",
        "- Không chữ, logo, nhãn, watermark. Bộ ảnh này **không gắn logo** (`GanLogo.java` chỉ dùng cho ảnh chính vuông).",
        "- Hai người mẫu cố định (một nam, một nữ) dùng luân phiên theo thứ tự sản phẩm để cả cửa hàng đồng bộ.",
        "- Tạo **ảnh 1 trước**, rồi đưa ảnh 1 làm ảnh tham chiếu (image reference) khi tạo ảnh 2, 3, 4 để món đồ giống nhau giữa các ảnh.",
        "- Chỉ cần màu chính của sản phẩm.", "",
        "## Tên file", "",
        "| Ảnh | Nội dung | Lưu ảnh gốc | Ảnh dùng trên web |", "|---|---|---|---|",
        "| 1 | Ảnh sản phẩm, mặt trước | `anh-goc/bo-4/<slug>-1.png` | `<slug>-1.jpg` |",
        "| 2 | Ảnh sản phẩm, cận chất liệu | `anh-goc/bo-4/<slug>-2.png` | `<slug>-2.jpg` |",
        "| 3 | Người mẫu mặc, chính diện, nền studio | `anh-goc/bo-4/<slug>-3.png` | `<slug>-3.jpg` |",
        "| 4 | Người mẫu mặc, ngoài trời gần biển | `anh-goc/bo-4/<slug>-4.png` | `<slug>-4.jpg` |", "",
        "## Kiểm tra ảnh", "",
        "Mở từng ảnh ra xem. Tạo lại tối đa 3 lần nếu gặp một trong các lỗi sau:",
        "- Sai loại đồ hoặc sai màu chính rõ rệt; món đồ ở ảnh 2, 3, 4 khác kiểu với ảnh 1 (khác cổ, túi, khóa, họa tiết).",
        "- Có chữ, logo, nhãn, watermark; ảnh 1 và 2 có người, móc treo hay đồ trang trí.",
        "- Ảnh người mẫu: bàn tay thừa hoặc thiếu ngón, mặt méo, tay chân dị dạng, món đồ bị che quá nửa, có người khác trong khung.",
        "- Ảnh không đúng khổ dọc 2:3, sản phẩm bị cắt mép (trừ ảnh 2 là ảnh cận).",
        "Sau 3 lần vẫn lỗi: bỏ ảnh đó, trang chi tiết tự hiện ít ô hơn.", "",
    ]
    nhom = None
    for i, r in enumerate(rows):
        if r['nhom'] != nhom:
            nhom = r['nhom']
            out += [f"## {nhom}", ""]
        out += [f"### `{r['slug']}`: {r['name']}",
                f"Màu chính: {COLOR[r['main_color']][2]} · Người mẫu: {MODELS[i % len(MODELS)][1]}", ""]
        for n, (title, text) in enumerate(gallery_prompts(r, i), 1):
            out += [f"**Ảnh {n}. {title}** (`{r['slug']}-{n}`)", "", "```text", text, "```", ""]
    with open(os.path.join(ROOT, 'PROMPT-ANH-BO-4.md'), 'w', encoding='utf-8') as f:
        f.write('\n'.join(out))
    print(f"Đã sinh PROMPT-ANH-BO-4.md cho {len(rows)} sản phẩm, {len(rows) * 4} prompt")


def main():
    with open(os.path.join(ROOT, 'san-pham-moi.csv'), encoding='utf-8') as f:
        rows = list(csv.DictReader(f))
    out = [
        "# Prompt tạo ảnh sản phẩm", "",
        "Mỗi sản phẩm một prompt, viết bằng tiếng Anh vì công cụ tạo ảnh hiểu tiếng Anh tốt hơn. File này được sinh từ `san-pham-moi.csv`;",
        "sửa CSV thì chạy `python3 prompt-gen-san-pham/cong-cu/sinh_prompt_anh.py` để cập nhật.", "",
        "## Phong cách chung (giống 24 ảnh đang có trên web)", "",
        "- Ảnh vuông 1:1, tối thiểu 1200x1200. Nền xám nhạt trơn `#EDEDED`, ánh sáng studio dịu, bóng đổ nhẹ.",
        "- Kiểu ghost mannequin (ma-nơ-canh vô hình), nhìn thẳng mặt trước, sản phẩm nằm giữa và chiếm khoảng 75% khung.",
        "- **Không có chữ, logo, nhãn, watermark** trên ảnh hay trên sản phẩm. Logo Saltair gắn sau bằng `cong-cu/GanLogo.java`",
        "  (công cụ tạo ảnh vẽ chữ hay bị méo, và mỗi lần ra một kiểu logo khác).",
        "- Góc dưới phải để trống, vì đó là chỗ đặt logo.", "",
        "## Bảng màu (mã màu trong DB)", "",
        "| Mã | Tên | Tiếng Anh trong prompt | Hex |", "|---|---|---|---|",
    ]
    for k, (en, h, vn) in COLOR.items():
        out.append(f"| `{k}` | {vn} | {en} | `{h}` |")
    out += [
        "", "Ảnh chỉ cần màu chính (`main_color`). Các màu khác của sản phẩm vẫn chọn được ở trang chi tiết, dùng chung một ảnh.", "",
        "## Kiểm tra ảnh trước khi gắn logo", "",
        "Mở từng ảnh ra xem (với Claude Code: dùng công cụ Read đọc file ảnh). Tạo lại tối đa 3 lần nếu gặp một trong các lỗi sau:",
        "- Sai loại đồ (ví dụ prompt là quần short nhưng ra quần dài) hoặc sai màu chính rõ rệt.",
        "- Có chữ, logo, nhãn, watermark, người, móc treo, đồ trang trí.",
        "- Nền không trơn hoặc không sáng, sản phẩm bị cắt mép hay méo, tay áo hoặc ống quần bị dị dạng.",
        "Sau 3 lần vẫn lỗi: bỏ qua sản phẩm đó và ghi lý do vào `TIEN-DO.md`.", "",
    ]
    for lo in sorted({r['lo'] for r in rows}):
        out += [f"## Lô {lo}", ""]
        for r in (x for x in rows if x['lo'] == lo):
            out += [f"### `{r['slug']}`: {r['name']}",
                    f"Danh mục: {CAT.get(r['category_slug'], r['category_slug'])} · Màu chính: {COLOR[r['main_color']][2]}"
                    f" · Lưu ảnh gốc: `anh-goc/{r['slug']}.png`",
                    "", "```text", prompt(r), "```", ""]
    with open(os.path.join(ROOT, 'PROMPT-ANH.md'), 'w', encoding='utf-8') as f:
        f.write('\n'.join(out))
    print(f"Đã sinh PROMPT-ANH.md cho {len(rows)} sản phẩm")
    write_gallery()


if __name__ == '__main__':
    main()

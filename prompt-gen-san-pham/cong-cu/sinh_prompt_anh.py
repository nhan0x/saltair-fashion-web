#!/usr/bin/env python3
"""Sinh lại prompt-gen-san-pham/PROMPT-ANH.md từ san-pham-moi.csv (mỗi sản phẩm một prompt tạo ảnh).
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


if __name__ == '__main__':
    main()

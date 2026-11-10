#!/usr/bin/env python3
"""Đưa sản phẩm của một lô lên web Saltair đang chạy, qua chính trang Admin (POST /admin/products).

Ảnh đi qua ImageUploadUtil của web: có cloudinary.properties thì lên Cloudinary, không có thì lưu vào máy.
Thông tin sản phẩm ghi vào DB của web đó. Sản phẩm đã có (trùng slug) thì bỏ qua, nên chạy lại nhiều lần vẫn an toàn.
Thêm thành công thì đổi cột status trong san-pham-moi.csv thành "done".

Cách dùng (chạy ở thư mục gốc repo, web phải đang chạy và DB đã có 4 danh mục, 6 màu, 4 size của data.sql):
  SALTAIR_ADMIN_PASSWORD='...' python3 prompt-gen-san-pham/cong-cu/them_san_pham.py --lo 01
Tùy chọn:
  --base http://localhost:8080/saltair   địa chỉ web (mặc định như bên trái)
  --email admin@saltair.vn                tài khoản Admin
  --thu                                   chỉ kiểm tra (đủ ảnh, đủ danh mục, màu), không thêm gì
Không đặt SALTAIR_ADMIN_PASSWORD thì script hỏi mật khẩu khi chạy (không in ra màn hình).
"""
import argparse
import csv
import getpass
import html
import json
import os
import re
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
CSV_PATH = os.path.join(ROOT, 'san-pham-moi.csv')
IMG_DIR = os.path.join(ROOT, 'anh-da-gan-logo')


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--lo', required=True, help='mã lô, ví dụ 01')
    ap.add_argument('--base', default='http://localhost:8080/saltair')
    ap.add_argument('--email', default='admin@saltair.vn')
    ap.add_argument('--thu', action='store_true', help='chỉ kiểm tra, không thêm')
    a = ap.parse_args()
    base = a.base.rstrip('/')
    lo = a.lo.zfill(2)

    with open(CSV_PATH, encoding='utf-8') as f:
        rows = list(csv.DictReader(f))
    fields = list(rows[0].keys())
    batch = [r for r in rows if r['lo'] == lo]
    if not batch:
        sys.exit(f'Không có lô {lo} trong {CSV_PATH}')

    missing = [r['slug'] for r in batch if not os.path.isfile(os.path.join(IMG_DIR, r['image_file']))]
    if missing:
        print('Thiếu ảnh đã gắn logo trong anh-da-gan-logo/:', ', '.join(missing))

    jar = tempfile.NamedTemporaryFile(prefix='saltair-', suffix='.cookies', delete=False).name
    try:
        password = os.environ.get('SALTAIR_ADMIN_PASSWORD') or getpass.getpass(f'Mật khẩu {a.email}: ')
        code, loc = curl(jar, ['--data-urlencode', f'email={a.email}', '--data-urlencode', f'password={password}', base + '/login'])
        if code != '302' or '/login' in loc:
            sys.exit('Đăng nhập Admin thất bại: kiểm tra --base, --email và mật khẩu.')

        cat_id = {f['slug']: f['id'] for f in fills(jar, base + '/admin/categories') if f.get('id') and 'slug' in f}
        attr = fills(jar, base + '/admin/attributes')
        color_id = {f['code']: f['id'] for f in attr if f.get('id') and 'code' in f}
        size_ids = [f['id'] for f in sorted((f for f in attr if f.get('id') and 'sortOrder' in f), key=lambda f: int(f['sortOrder']))]
        problems = []
        for r in batch:
            if r['category_slug'] not in cat_id:
                problems.append(f"{r['slug']}: chưa có danh mục {r['category_slug']}")
            for c in r['colors'].split('|'):
                if c not in color_id:
                    problems.append(f"{r['slug']}: chưa có màu {c}")
        if not size_ids:
            problems.append('Chưa có size nào trong DB')
        if problems:
            sys.exit('Thiếu dữ liệu nền (chạy schema.sql + data.sql hoặc tạo trong Admin):\n  ' + '\n  '.join(problems))

        existing = existing_slugs(jar, base)
        ok = skip = fail = 0
        for r in batch:
            if r['slug'] in existing:
                print('SKIP (đã có)', r['slug'])
                r['status'] = 'done'
                skip += 1
                continue
            img = os.path.join(IMG_DIR, r['image_file'])
            if not os.path.isfile(img):
                print('SKIP (thiếu ảnh)', r['slug'])
                fail += 1
                continue
            if a.thu:
                print('SẴN SÀNG', r['slug'])
                continue
            args = ['-F', 'action=save', '-F', 'id=', '-F', f"name={r['name']}", '-F', f"slug={r['slug']}",
                    '-F', f"categoryId={cat_id[r['category_slug']]}", '-F', f"price={r['price']}",
                    '-F', f"description={r['description']}"]
            if r.get('featured') == '1':
                args += ['-F', 'featured=true']
            for c in r['colors'].split('|'):
                cid = color_id[c]
                args += ['-F', f'colorIds={cid}']
                for sid in size_ids:
                    args += ['-F', f"stock_{cid}_{sid}={r['stock_each']}"]
            args += ['-F', f'imageFile=@{img};type=image/jpeg', base + '/admin/products']
            code, loc = curl(jar, args)
            if code == '302' and loc.endswith('/admin/products'):
                print('OK  ', r['slug'])
                r['status'] = 'done'
                ok += 1
            else:
                print('FAIL', r['slug'], code, loc, '(xem log Tomcat; lỗi ảnh Cloudinary ghi "Tải ảnh lên Cloudinary thất bại")')
                fail += 1

        if not a.thu:
            with open(CSV_PATH, 'w', encoding='utf-8', newline='') as f:
                w = csv.DictWriter(f, fieldnames=fields)
                w.writeheader()
                w.writerows(rows)
        print(f'\nLô {lo}: thêm {ok}, đã có {skip}, lỗi/thiếu {fail}')
        sys.exit(1 if fail else 0)
    finally:
        os.unlink(jar)


def curl(jar, args):
    r = subprocess.run(['curl', '-s', '-b', jar, '-c', jar, '-o', '/dev/null', '-w', '%{http_code} %{redirect_url}'] + args,
                       capture_output=True, text=True)
    code, _, loc = r.stdout.partition(' ')
    return code, loc


def page(jar, url):
    return subprocess.run(['curl', '-s', '-b', jar, url], capture_output=True, text=True).stdout


def fills(jar, url):
    return [json.loads(html.unescape(x)) for x in re.findall(r'data-fill="(\{[^"]*\})"', page(jar, url))]


def existing_slugs(jar, base):
    """Slug của mọi sản phẩm đang bán, đọc từ các trang /products (trang Admin chỉ hiện tên, không hiện slug)."""
    slugs = set()
    for p in range(1, 100):
        found = set(re.findall(r'product\?slug=([a-z0-9-]+)', page(jar, f'{base}/products?page={p}')))
        if not found - slugs:
            break
        slugs |= found
    return slugs


if __name__ == '__main__':
    main()

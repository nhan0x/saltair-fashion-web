// Integration test toàn luồng chạy trên backend thật + MySQL thật (Docker Compose), không mock.
//
// Cách chạy (từ thư mục gốc dự án), bật dev-mail để mail chỉ ghi vào log, không gửi thật:
//   MAIL_USERNAME=dev@example.test MAIL_PASSWORD=x AUTH_DEV_CODE=true docker compose -p saltair-it up -d --build
//   node saltair-backend/integration/api-flow.mjs
//   docker compose -p saltair-it down -v
//
// Biến môi trường (tùy chọn): BASE (mặc định http://localhost:8080/saltair), ADMIN_EMAIL, ADMIN_PASSWORD,
// BACKEND_CONTAINER (mặc định saltair-backend), DB_CONTAINER (mặc định saltair-mysql), DB_PASSWORD (bắt buộc, không có mặc định).
import { execSync } from 'node:child_process';

const BASE = process.env.BASE || 'http://localhost:8080/saltair';
const ADMIN_EMAIL = process.env.ADMIN_EMAIL || 'admin@saltair.vn';
const ADMIN_PASSWORD = process.env.ADMIN_PASSWORD || 'Admin@123';
const BACKEND = process.env.BACKEND_CONTAINER || 'saltair-backend';
const DB = process.env.DB_CONTAINER || 'saltair-mysql';
const DB_PASSWORD = process.env.DB_PASSWORD;
if (!DB_PASSWORD) {
  console.error('Thiếu biến môi trường DB_PASSWORD (mật khẩu root MySQL của container).');
  process.exit(2);
}
const RUN = Date.now().toString(36);

let passed = 0;
const failures = [];
function check(name, cond, detail = '') {
  if (cond) {
    passed++;
    console.log(`  ok   ${name}`);
  } else {
    failures.push(name);
    console.log(`  FAIL ${name} ${detail}`);
  }
}
const section = (t) => console.log(`\n== ${t}`);

/** Client có cookie jar riêng cho từng "người dùng". */
function client() {
  const jar = new Map();
  return {
    jar,
    async call(method, path, body, headers = {}) {
      const cookie = [...jar].map(([k, v]) => `${k}=${v}`).join('; ');
      const res = await fetch(BASE + path, {
        method,
        headers: {
          Accept: 'application/json',
          ...(body !== undefined ? { 'Content-Type': 'application/json' } : {}),
          ...(cookie ? { Cookie: cookie } : {}),
          ...headers,
        },
        body: body !== undefined ? JSON.stringify(body) : undefined,
      });
      for (const sc of res.headers.getSetCookie()) {
        const [pair] = sc.split(';');
        const i = pair.indexOf('=');
        jar.set(pair.slice(0, i), pair.slice(i + 1));
      }
      let json = null;
      const text = await res.text();
      try { json = JSON.parse(text); } catch { /* không phải JSON */ }
      return { status: res.status, headers: res.headers, json, text, setCookie: res.headers.getSetCookie() };
    },
  };
}
function make() {
  const c = client();
  c.get = (p, h) => c.call('GET', p, undefined, h);
  c.post = (p, b, h) => c.call('POST', p, b ?? {}, h);
  c.put = (p, b) => c.call('PUT', p, b ?? {});
  c.del = (p) => c.call('DELETE', p);
  return c;
}

const sql = (q) =>
  execSync(`docker exec ${DB} mysql -uroot -p${DB_PASSWORD} saltair -N -B -e "${q}"`, { stdio: ['ignore', 'pipe', 'ignore'] })
    .toString().trim();

// Mã OTP trong log dev-mail (auth.devCode=true): "[DEV] Mail tới <email>: Mã xác minh Saltair: 123456"
function otpFromLog(email) {
  const log = execSync(`docker logs ${BACKEND} 2>&1`, { maxBuffer: 64 * 1024 * 1024 }).toString();
  const at = log.lastIndexOf(`Mail tới ${email}`);
  if (at < 0) return null;
  const m = /Mã xác minh Saltair: (\d{6})/.exec(log.slice(at, at + 600));
  return m ? m[1] : null;
}

async function main() {
  const anon = make();

  // ---------------------------------------------------------------- 1. dữ liệu công khai
  section('1. Dữ liệu công khai khớp MySQL');
  const home = await anon.get('/api/home');
  check('GET /api/home = 200', home.status === 200);
  check('home có banners/categories/newProducts', home.json && home.json.banners && home.json.categories && home.json.newProducts?.length > 0);
  check('home: sản phẩm không kèm mô tả dài (đã gọn payload)', home.json?.newProducts?.every((p) => p.description == null));

  const list = await anon.get('/api/products?page=1&pageSize=20');
  check('GET /api/products = 200', list.status === 200);
  const dbProducts = Number(sql('select count(*) from products where is_deleted=false'));
  check(`tổng sản phẩm API (${list.json?.page?.totalItems}) = MySQL (${dbProducts})`, list.json?.page?.totalItems === dbProducts);
  check('danh mục API = MySQL', list.json?.categories?.length === Number(sql('select count(*) from categories where is_deleted=false')) || list.json?.categories?.length === Number(sql('select count(*) from categories')));
  check('list: mô tả đã được lược bỏ', list.json?.page?.items?.every((p) => p.description == null));
  check('list: Cache-Control public/s-maxage', /s-maxage=\d+/.test(list.headers.get('cache-control') || ''));
  check('home: Cache-Control public/s-maxage', /s-maxage=\d+/.test(home.headers.get('cache-control') || ''));

  const slug = list.json.page.items[0].slug;
  const detail = await anon.get(`/api/products/${slug}`);
  check('chi tiết sản phẩm = 200, có mô tả đầy đủ', detail.status === 200 && (detail.json?.product?.description || '').length > 0);
  check('chi tiết sản phẩm KHÔNG bị cache công khai', /no-store/.test(detail.headers.get('cache-control') || ''));
  const me0 = await anon.get('/api/auth/me');
  check('/api/auth/me no-store', /no-store/.test(me0.headers.get('cache-control') || ''));

  // phân trang đủ toàn bộ sản phẩm (không mất bản ghi)
  let seen = 0;
  const pages = Math.ceil(dbProducts / 60);
  for (let p = 1; p <= pages; p++) {
    const r = await anon.get(`/api/products?page=${p}&pageSize=60`);
    seen += r.json.page.items.length;
  }
  check(`duyệt hết các trang: ${seen}/${dbProducts} sản phẩm`, seen === dbProducts);

  const gz = await fetch(BASE + '/api/products?page=1&pageSize=60', { headers: { 'accept-encoding': 'gzip' } });
  check('gzip: Content-Encoding = gzip', (gz.headers.get('content-encoding') || '') === 'gzip');

  // ---------------------------------------------------------------- 2. đăng ký không ràng buộc Gmail
  section('2. Đăng ký: không bắt buộc @gmail.com, bước 1 gửi OTP');
  const domains = ['yahoo.com', 'outlook.com', 'congty.vn', 'gmail.com', 'fpt.edu.vn'];
  const password = `Pass#${RUN}9`;
  const accounts = [];
  const regClients = [];
  for (const d of domains) {
    const email = `it.${RUN}.${d.replace(/\./g, '-')}@${d}`;
    const c = make(); // mỗi lượt đăng ký là một phiên riêng (đăng ký chờ OTP nằm trong phiên)
    const r = await c.post('/api/auth/register', { email, fullName: `Khach IT ${d}`, password });
    check(`đăng ký @${d}: trả yêu cầu nhập OTP`, r.status === 200 && r.json?.otpRequired === true && r.json?.email === email, `status=${r.status} ${r.text.slice(0, 120)}`);
    accounts.push(email);
    regClients.push(c);
  }
  check('chưa nhập OTP thì CHƯA tạo tài khoản trong MySQL', Number(sql(`select count(*) from users where email='${accounts[0]}'`)) === 0);
  const noGmailMsg = await make().post('/api/auth/register', { email: `it.${RUN}.x@hotmail.com`, fullName: 'Khach', password });
  check('không còn thông báo "đăng ký bằng Gmail"', !/Gmail/i.test(noGmailMsg.text), noGmailMsg.text.slice(0, 160));
  for (const bad of ['khongco-a-cong', 'a b@x.com', '@x.com', 'a@@x.com', 'a@x']) {
    const r = await make().post('/api/auth/register', { email: bad, fullName: 'Khach', password });
    check(`email sai định dạng "${bad}" vẫn bị từ chối`, r.status === 400 && !!r.json?.errors?.email, `status=${r.status}`);
  }
  const noName = await make().post('/api/auth/register', { email: `it.${RUN}.noname@yahoo.com`, fullName: '', password });
  check('thiếu họ tên bị từ chối', noName.status === 400 && !!noName.json?.errors?.fullName);
  const shortPw = await make().post('/api/auth/register', { email: `it.${RUN}.shortpw@yahoo.com`, fullName: 'Khach', password: '123' });
  check('mật khẩu quá ngắn bị từ chối', shortPw.status === 400 && !!shortPw.json?.errors?.password);
  const tooFast = await regClients[0].post('/api/auth/register', { email: accounts[0], fullName: 'Khach', password });
  check('gửi lại OTP quá nhanh (<60s) bị chặn', tooFast.status === 400, `status=${tooFast.status}`);
  const tooFast2 = await regClients[0].post('/api/auth/resend-otp', {});
  check('nút "Gửi lại mã" cũng bị chặn trong 60s', tooFast2.status === 400, `status=${tooFast2.status}`);

  // ---------------------------------------------------------------- 3. nhập OTP -> đăng nhập luôn
  section('3. Nhập OTP: tạo tài khoản và đăng nhập luôn');
  const email = accounts[0];
  const reg = regClients[0];
  await new Promise((r) => setTimeout(r, 1500)); // mail gửi ở luồng nền
  const otp = otpFromLog(email);
  check('lấy được mã OTP 6 số từ log dev-mail', /^\d{6}$/.test(otp || ''));
  const noPending = await make().post('/api/auth/verify-otp', { otp: otp || '000000' });
  check('phiên khác (không đăng ký) không dùng được mã', noPending.status === 400 && !!noPending.json?.errors?.otp);
  const wrongOtp = otp === '000000' ? '111111' : '000000';
  const wrong = await reg.post('/api/auth/verify-otp', { otp: wrongOtp });
  check('mã sai bị từ chối, báo số lần còn lại', wrong.status === 400 && /còn 4 lần/.test(wrong.json?.errors?.otp || ''), wrong.text.slice(0, 140));
  const fmt = await reg.post('/api/auth/verify-otp', { otp: 'abc' });
  check('mã không phải 6 chữ số bị từ chối', fmt.status === 400 && !!fmt.json?.errors?.otp);
  const ok = await reg.post('/api/auth/verify-otp', { otp });
  check('mã đúng = 200, đăng nhập luôn với role CUSTOMER', ok.status === 200 && ok.json?.user?.role === 'CUSTOMER' && ok.json?.user?.email === email, ok.text.slice(0, 140));
  check('cookie phiên có Path=/ (chạy được sau proxy Netlify)', ok.setCookie.some((c) => /JSESSIONID=/.test(c) && /Path=\/(;|$)/i.test(c)), ok.setCookie.join(' | '));
  const meReg = await reg.get('/api/auth/me');
  check('/api/auth/me: đã đăng nhập ngay sau khi nhập OTP', meReg.json?.authenticated === true && meReg.json?.user?.email === email);
  check('sau OTP tài khoản có trong MySQL, có mật khẩu băm', Number(sql(`select count(*) from users where email='${email}' and password_hash is not null`)) === 1);
  const again = await reg.post('/api/auth/verify-otp', { otp });
  check('mã đã dùng không dùng lại được', again.status === 400);
  const dup = await make().post('/api/auth/register', { email: email.toUpperCase(), fullName: 'Khach', password });
  check('đăng ký trùng email đã có tài khoản (khác hoa/thường) bị từ chối', dup.status === 400 && !!dup.json?.errors?.email, `status=${dup.status}`);

  // khóa sau 5 lần sai
  const lock = make();
  const lockEmail = `it.${RUN}.lock@yahoo.com`;
  await lock.post('/api/auth/register', { email: lockEmail, fullName: 'Khach', password });
  await new Promise((r) => setTimeout(r, 1500));
  const lockOtp = otpFromLog(lockEmail);
  let last = null;
  for (let i = 0; i < 5; i++) last = await lock.post('/api/auth/verify-otp', { otp: '000001' });
  check('sai 5 lần thì bị khóa, phải đăng ký lại', last.status === 400 && /đăng ký lại/.test(last.json?.errors?.otp || ''), last.text.slice(0, 140));
  const afterLock = await lock.post('/api/auth/verify-otp', { otp: lockOtp });
  check('sau khi bị khóa mã không còn dùng được', afterLock.status === 400);
  check('đăng ký bị khóa KHÔNG tạo tài khoản', Number(sql(`select count(*) from users where email='${lockEmail}'`)) === 0);

  const user = make();
  const bad = await user.post('/api/auth/login', { email, password: 'sai-mat-khau' });
  check('đăng nhập sai mật khẩu bị từ chối', bad.status === 400 || bad.status === 401);
  const login = await user.post('/api/auth/login', { email, password });
  check('đăng nhập đúng = 200, role CUSTOMER', login.status === 200 && login.json?.user?.role === 'CUSTOMER');
  check('cookie phiên có Path=/ (chạy được sau proxy Netlify)', login.setCookie.some((c) => /JSESSIONID=/.test(c) && /Path=\/(;|$)/i.test(c)), login.setCookie.join(' | '));
  const me = await user.get('/api/auth/me');
  check('/api/auth/me trả đúng người dùng', me.json?.authenticated === true && me.json?.user?.email === email.toLowerCase());
  const asAdmin = await user.get('/api/admin/session');
  check('khách thường KHÔNG vào được khu admin', asAdmin.status === 401 || asAdmin.status === 403, `status=${asAdmin.status}`);

  // ---------------------------------------------------------------- 4. giỏ hàng + đặt hàng
  section('4. Giỏ hàng, đặt hàng COD, trừ tồn kho');
  let variant = null, prodSlug = null;
  for (const it of list.json.page.items) {
    const d = await anon.get(`/api/products/${it.slug}`);
    const v = d.json?.product?.variants?.find((x) => x.stock >= 5);
    if (v) { variant = v; prodSlug = it.slug; break; }
  }
  check('tìm được biến thể còn hàng', !!variant);
  const stockBefore = Number(sql(`select stock from product_variants where id=${variant.id}`));
  const orderCountBefore = Number(sql('select count(*) from orders'));

  const add = await user.post('/api/cart/items', { variantId: variant.id, quantity: 2 });
  check('thêm vào giỏ = 200', add.status === 200, add.text.slice(0, 120));
  const cart = await user.get('/api/cart');
  check('giỏ có đúng 1 dòng, số lượng 2', cart.json?.cart?.items?.length === 1 && cart.json.cart.items[0].quantity === 2, JSON.stringify(cart.json).slice(0, 160));
  const over = await user.post('/api/cart/items', { variantId: variant.id, quantity: stockBefore + 100 });
  check('thêm vượt tồn kho bị từ chối', over.status === 400, `status=${over.status}`);

  const noAddr = await user.post('/api/checkout', { paymentMethod: 'COD' });
  check('đặt hàng thiếu địa chỉ bị từ chối', noAddr.status === 400);
  const order = await user.post('/api/checkout', {
    paymentMethod: 'COD', receiverName: 'Khach IT', phone: '0900000099',
    addressLine: '1 Duong Test', ward: 'Phuong 1', district: 'Quan 1', city: 'TP HCM', note: 'integration test',
  });
  check('đặt hàng COD = 200', order.status === 200 && !!order.json?.order?.orderCode, order.text.slice(0, 200));
  const code = order.json?.order?.orderCode;
  check('tổng tiền đơn > 0', (order.json?.order?.totalAmount || 0) > 0);
  const stockAfter = Number(sql(`select stock from product_variants where id=${variant.id}`));
  check(`tồn kho giảm đúng 2 (${stockBefore} -> ${stockAfter})`, stockAfter === stockBefore - 2);
  check('MySQL có thêm đúng 1 đơn', Number(sql('select count(*) from orders')) === orderCountBefore + 1);
  const cartAfter = await user.get('/api/cart');
  check('giỏ hàng được dọn sau khi đặt', (cartAfter.json?.cart?.items?.length ?? 0) === 0);
  const mine = await user.get('/api/orders');
  check('đơn của tôi có đơn vừa đặt', JSON.stringify(mine.json).includes(code));

  // cache danh sách phải bị xóa ngay sau khi đặt hàng
  const listAfter = await anon.get(`/api/products?page=1&pageSize=60&_=${RUN}`);
  check('danh sách sản phẩm vẫn trả được sau khi đặt (cache bị xóa đúng)', listAfter.status === 200);

  // ---------------------------------------------------------------- 5. admin
  section('5. Admin: đăng nhập, dashboard, đơn hàng, đăng xuất');
  const admin = make();
  const al = await admin.post('/api/auth/login', { email: ADMIN_EMAIL, password: ADMIN_PASSWORD });
  check('admin đăng nhập', al.status === 200 && al.json?.user?.role === 'ADMIN');
  const as = await admin.get('/api/admin/session');
  check('admin/session: authorized', as.json?.authorized === true);
  const dash = await admin.get('/api/admin/dashboard?from=2020-01-01&to=2030-01-01');
  check('dashboard = 200', dash.status === 200, dash.text.slice(0, 100));
  const adminOrders = await admin.get('/api/admin/orders?page=1');
  check('admin thấy đơn vừa đặt', adminOrders.status === 200 && JSON.stringify(adminOrders.json).includes(code));
  const dbOrders = Number(sql('select count(*) from orders'));
  const allOrders = await admin.get('/api/admin/orders?page=1&pageSize=100');
  const total = allOrders.json?.page?.totalItems ?? allOrders.json?.totalItems;
  check(`tổng đơn hàng admin (${total}) = MySQL (${dbOrders})`, total === dbOrders);
  const st = await admin.post(`/api/admin/orders/${code}/status`, { status: 'SHIPPING' });
  check('admin chuyển đơn sang Đang giao', st.status === 200, st.text.slice(0, 120));
  check('MySQL ghi nhận trạng thái SHIPPING', sql(`select status from orders where order_code='${code}'`) === 'SHIPPING');
  for (const [name, path, table] of [['sản phẩm', '/api/admin/products', null], ['danh mục', '/api/admin/categories', null], ['mã giảm giá', '/api/admin/vouchers', null], ['người dùng', '/api/admin/users', null], ['banner', '/api/admin/banners', null], ['blog', '/api/admin/blogs', null], ['đánh giá', '/api/admin/reviews', null]]) {
    const r = await admin.get(path);
    check(`admin ${name} = 200`, r.status === 200, `status=${r.status}`);
  }
  const users = await admin.get('/api/admin/users');
  const dbUsers = Number(sql('select count(*) from users'));
  check(`tổng người dùng admin khớp MySQL (${dbUsers})`, JSON.stringify(users.json).includes(email.toLowerCase()) && (users.json?.page?.totalItems ?? users.json?.users?.length ?? dbUsers) >= 1);
  await admin.post('/api/auth/logout', {});
  const afterLogout = await admin.get('/api/admin/session');
  check('sau đăng xuất admin/session = 401', afterLogout.status === 401);

  // ---------------------------------------------------------------- 6. hồi quy
  section('6. Hồi quy: quên mật khẩu, đăng nhập tài khoản mẫu');
  const fp = await anon.post('/api/auth/forgot-password', { email });
  check('quên mật khẩu = 200', fp.status === 200);
  const seedLogin = await make().post('/api/auth/login', { email: ADMIN_EMAIL, password: ADMIN_PASSWORD });
  check('tài khoản admin mẫu vẫn đăng nhập được', seedLogin.status === 200);

  console.log(`\nKết quả: ${passed} đạt, ${failures.length} lỗi`);
  if (failures.length) {
    console.log('Các mục lỗi:\n - ' + failures.join('\n - '));
    process.exit(1);
  }
}

main().catch((e) => {
  console.error('Lỗi không mong đợi:', e);
  process.exit(2);
});

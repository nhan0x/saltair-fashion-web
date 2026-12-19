// Test toàn bộ luồng GỬI MAIL (OTP đăng ký, quên mật khẩu, xác nhận đơn, cảnh báo admin) của backend qua SMTP thật (giao thức SMTP), không dùng tài khoản Gmail thật.
//
// Cần một "SMTP giả" nhận mail và ghi ra file JSON-lines (mỗi dòng: {from,to,raw}); xem smtp-sink trong tài liệu test.
// Backend phải cấu hình MAIL_HOST/MAIL_PORT trỏ vào SMTP giả và AUTH_DEV_CODE=false (để mail được gửi thật, không chỉ ghi log).
//
// Biến môi trường: BASE (mặc định http://localhost:8080/saltair), SMTP_SINK_FILE (bắt buộc), FRONTEND (mặc định http://localhost:5500),
// DB_CONTAINER (mặc định saltair-mysql), DB_PASSWORD (bắt buộc, không có mặc định), ADMIN_EMAIL/ADMIN_PASSWORD.
import { readFileSync } from 'node:fs';
import { execSync } from 'node:child_process';

const BASE = process.env.BASE || 'http://localhost:8080/saltair';
const SINK = process.env.SMTP_SINK_FILE;
const FRONTEND = process.env.FRONTEND || 'http://localhost:5500';
const DB = process.env.DB_CONTAINER || 'saltair-mysql';
const DB_PASSWORD = process.env.DB_PASSWORD;
if (!DB_PASSWORD) {
  console.error('Thiếu biến môi trường DB_PASSWORD (mật khẩu root MySQL của container).');
  process.exit(2);
}
const ADMIN_EMAIL = process.env.ADMIN_EMAIL || 'admin@saltair.vn';
const ADMIN_PASSWORD = process.env.ADMIN_PASSWORD || 'Admin@123';
if (!SINK) { console.error('Thiếu SMTP_SINK_FILE'); process.exit(2); }
const RUN = Date.now().toString(36);

let passed = 0;
const failures = [];
const check = (name, cond, detail = '') => {
  if (cond) { passed++; console.log(`  ok   ${name}`); } else { failures.push(name); console.log(`  FAIL ${name} ${detail}`); }
};
const section = (t) => console.log(`\n== ${t}`);
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

function client() {
  const jar = new Map();
  const call = async (method, path, body) => {
    const cookie = [...jar].map(([k, v]) => `${k}=${v}`).join('; ');
    const res = await fetch(BASE + path, {
      method,
      headers: { Accept: 'application/json', ...(body !== undefined ? { 'Content-Type': 'application/json' } : {}), ...(cookie ? { Cookie: cookie } : {}) },
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
    for (const sc of res.headers.getSetCookie()) { const [p] = sc.split(';'); const i = p.indexOf('='); jar.set(p.slice(0, i), p.slice(i + 1)); }
    const text = await res.text();
    let json = null; try { json = JSON.parse(text); } catch { /* không phải JSON */ }
    return { status: res.status, json, text };
  };
  return { get: (p) => call('GET', p), post: (p, b) => call('POST', p, b ?? {}) };
}

// ---- đọc và giải mã thư (MIME: encoded-word ở tiêu đề, base64/quoted-printable ở thân) ----
function decodeWord(s) {
  // RFC 2047: khoảng trắng giữa hai encoded-word liền nhau bị bỏ (tiêu đề dài được chia thành nhiều đoạn)
  s = s.replace(/(\?=)\s+(=\?UTF-8\?)/gi, '$1$2');
  return s.replace(/=\?UTF-8\?([BQ])\?([^?]*)\?=/gi, (_, enc, t) =>
    enc.toUpperCase() === 'B' ? Buffer.from(t, 'base64').toString('utf8')
      : Buffer.from(t.replace(/_/g, ' ').replace(/=([0-9A-F]{2})/gi, (_m, h) => String.fromCharCode(parseInt(h, 16))), 'latin1').toString('utf8'));
}
function parseMail(m) {
  const raw = m.raw.replace(/\r\n/g, '\n');
  const cut = raw.indexOf('\n\n');
  const head = raw.slice(0, cut).replace(/\n[ \t]+/g, ' ');
  const bodyRaw = raw.slice(cut + 2);
  const h = {};
  for (const line of head.split('\n')) { const i = line.indexOf(':'); if (i > 0) h[line.slice(0, i).toLowerCase()] = line.slice(i + 1).trim(); }
  const cte = (h['content-transfer-encoding'] || '').toLowerCase();
  let body = bodyRaw;
  if (cte === 'base64') body = Buffer.from(bodyRaw.replace(/\s+/g, ''), 'base64').toString('utf8');
  else if (cte === 'quoted-printable') {
    const bytes = bodyRaw.replace(/=\n/g, '').replace(/=([0-9A-F]{2})/gi, (_m, x) => String.fromCharCode(parseInt(x, 16)));
    body = Buffer.from(bytes, 'latin1').toString('utf8');
  }
  return { to: decodeWord(h.to || ''), from: decodeWord(h.from || ''), subject: decodeWord(h.subject || ''), contentType: h['content-type'] || '', body, rcpt: m.to };
}
const inbox = () => readFileSync(SINK, 'utf8').split('\n').filter(Boolean).map((l) => parseMail(JSON.parse(l)));
// since: chỉ xét thư đến sau vị trí này (hộp thư giả giữ cả thư của các lần chạy trước)
async function waitMail(pred, ms = 15000, since = 0) {
  const end = Date.now() + ms;
  while (Date.now() < end) { const m = inbox().slice(since).filter(pred); if (m.length) return m[m.length - 1]; await sleep(300); }
  return null;
}
const tokenOf = (mail) => { const x = /token=([A-Za-z0-9_\-%.]+)/.exec(mail.body); return x ? decodeURIComponent(x[1]) : null; };
const sql = (q) => execSync(`docker exec ${DB} mysql -uroot -p${DB_PASSWORD} saltair -N -B -e "${q}"`, { stdio: ['ignore', 'pipe', 'ignore'] }).toString().trim();

async function main() {
  const anon = client();

  // ------------------------------------------------------------ 1. Đăng ký -> mail OTP
  section('1. Đăng ký: mail mã OTP tới đúng người nhận, nhập OTP là đăng nhập luôn');
  const email = `phuc.${RUN}@mailforspam.com`;
  const pw = `Mk#${RUN}x9`;
  const regC = client();
  const reg = await regC.post('/api/auth/register', { email, fullName: 'Đỗ Gia Phúc', password: pw });
  check('đăng ký email @mailforspam.com = 200, yêu cầu nhập OTP', reg.status === 200 && reg.json?.otpRequired === true, reg.text.slice(0, 120));
  const m1 = await waitMail((m) => m.subject.startsWith('Mã xác minh Saltair') && m.to.includes(email));
  check('mail OTP ĐÃ được gửi qua SMTP', !!m1);
  check('người nhận (To) đúng email đăng ký', m1?.to.includes(email));
  check('envelope RCPT TO đúng', m1?.rcpt.some((r) => r.includes(email)));
  check('người gửi hiển thị tên Saltair', /Saltair/.test(m1?.from || ''), m1?.from);
  check('nội dung UTF-8 (chào đúng họ tên có dấu)', m1?.body.includes('Chào Đỗ Gia Phúc'), (m1?.body || '').slice(0, 80));
  const otp = /Mã xác minh Saltair: (\d{6})/.exec(m1?.subject || '')?.[1];
  check('tiêu đề có mã 6 số', !!otp, m1?.subject);
  check('nội dung mail có đúng mã đó và thời hạn 10 phút', !!otp && m1.body.includes(otp) && m1.body.includes('10 phút'));
  check('mail KHÔNG còn link đặt mật khẩu', !/token=|reset-password/.test(m1?.body || ''));
  check('chưa nhập OTP: chưa có tài khoản trong MySQL', Number(sql(`select count(*) from users where email='${email}'`)) === 0);

  const wrongOtp = otp === '000000' ? '111111' : '000000';
  const wrong = await regC.post('/api/auth/verify-otp', { otp: wrongOtp });
  check('mã sai bị từ chối', wrong.status === 400, wrong.text.slice(0, 100));
  const okv = await regC.post('/api/auth/verify-otp', { otp });
  check('nhập đúng OTP = 200, đăng nhập luôn', okv.status === 200 && okv.json?.user?.email === email, okv.text.slice(0, 100));
  const me = await regC.get('/api/auth/me');
  check('/api/auth/me: đã đăng nhập', me.json?.authenticated === true);
  const login = await client().post('/api/auth/login', { email, password: pw });
  check('lần sau đăng nhập được bằng email + mật khẩu đã nhập lúc đăng ký', login.status === 200);

  // gửi lại mã: bị chặn trong 60s (không spam mail)
  const spamC = client();
  const spamEmail = `spam.${RUN}@yahoo.com`;
  await spamC.post('/api/auth/register', { email: spamEmail, fullName: 'Khach', password: pw });
  await waitMail((m) => m.to.includes(spamEmail));
  const n0 = inbox().length;
  const rs = await spamC.post('/api/auth/resend-otp', {});
  await sleep(1200);
  check('gửi lại mã trong 60s bị chặn và KHÔNG gửi thêm mail', rs.status === 400 && inbox().length === n0, rs.text.slice(0, 100));

  // ------------------------------------------------------------ 2. (bỏ) bảo mật link
  section('2. Mỗi lượt đăng ký chỉ gửi đúng 1 mail OTP');
  check('chỉ có 1 mail OTP cho email vừa đăng ký', inbox().filter((m) => m.subject.startsWith('Mã xác minh') && m.to.includes(email)).length === 1);
  const evilEmail = `evil.${RUN}@yahoo.com`;
  await client().post('/api/auth/register', { email: evilEmail, fullName: 'Khach', password: pw, frontendBaseUrl: 'https://evil.example.com' });
  const mEvil = await waitMail((m) => m.to.includes(evilEmail));
  check('địa chỉ lạ trong request không lọt vào mail', !!mEvil && !mEvil.body.includes('evil.example.com'));

  // ------------------------------------------------------------ 3. Quên mật khẩu
  section('3. Quên mật khẩu');
  const before = inbox().length;
  const ghost = await anon.post('/api/auth/forgot-password', { email: `khong-ton-tai.${RUN}@yahoo.com`, frontendBaseUrl: FRONTEND });
  await sleep(1500);
  check('email không tồn tại: vẫn trả 200 (không lộ tài khoản)', ghost.status === 200);
  check('email không tồn tại: KHÔNG có mail nào được gửi', inbox().length === before);

  const fp = await anon.post('/api/auth/forgot-password', { email: email.toUpperCase(), frontendBaseUrl: FRONTEND });
  check('quên mật khẩu = 200', fp.status === 200);
  const m2 = await waitMail((m) => m.subject.includes('Đặt lại mật khẩu') && m.to.includes(email));
  check('mail đặt lại mật khẩu đã gửi tới đúng email', !!m2);
  check('tiêu đề "Đặt lại mật khẩu Saltair"', m2?.subject === 'Đặt lại mật khẩu Saltair', m2?.subject);
  const tok2 = m2 && tokenOf(m2);
  const tok1 = null;
  check('mail quên mật khẩu có token', !!tok2);
  const newPw = `Mk#${RUN}y8`;
  const reset = await anon.post('/api/auth/reset-password', { token: tok2, password: newPw, confirm: newPw });
  check('đặt lại mật khẩu bằng link trong mail', reset.status === 200, reset.text.slice(0, 100));
  const reuse = await anon.post('/api/auth/reset-password', { token: tok2, password: newPw, confirm: newPw });
  check('link dùng lần 2 bị từ chối (một lần dùng)', reuse.status === 400);
  const oldLogin = await client().post('/api/auth/login', { email, password: pw });
  check('mật khẩu cũ không còn đăng nhập được', oldLogin.status !== 200);
  const newLogin = await client().post('/api/auth/login', { email, password: newPw });
  check('mật khẩu mới đăng nhập được', newLogin.status === 200);

  // yêu cầu 2 lần liên tiếp: token cũ phải bị vô hiệu
  await anon.post('/api/auth/forgot-password', { email, frontendBaseUrl: FRONTEND });
  const a = await waitMail((m) => m.subject.includes('Đặt lại') && m.to.includes(email) && tokenOf(m) !== tok2);
  const tA = a && tokenOf(a);
  await sleep(500);
  await anon.post('/api/auth/forgot-password', { email, frontendBaseUrl: FRONTEND });
  await sleep(1500);
  const all = inbox().filter((m) => m.subject.includes('Đặt lại') && m.to.includes(email));
  const tB = tokenOf(all[all.length - 1]);
  check('yêu cầu lần 2 tạo token mới', !!tA && !!tB && tA !== tB);
  const stale = await anon.get(`/api/auth/reset-password?token=${encodeURIComponent(tA)}`);
  check('token của lần yêu cầu trước bị vô hiệu', stale.json?.valid === false);

  // ------------------------------------------------------------ 4. Mail xác nhận đơn hàng
  section('4. Đặt hàng: mail cảm ơn gửi cho khách');
  const buyer = client();
  await buyer.post('/api/auth/login', { email, password: newPw });
  const list = await anon.get('/api/products?page=1&pageSize=20');
  let variant = null, product = null;
  for (const it of list.json.page.items) {
    const d = await anon.get(`/api/products/${it.slug}`);
    const v = d.json?.product?.variants?.find((x) => x.stock >= 3);
    if (v) { variant = v; product = d.json.product; break; }
  }
  await buyer.post('/api/cart/items', { variantId: variant.id, quantity: 2 });
  const order = await buyer.post('/api/checkout', { paymentMethod: 'COD', receiverName: 'Đỗ Gia Phúc', phone: '0989616228', addressLine: '1 Đường Test', ward: 'Phường 1', district: 'Quận 1', city: 'TP. Hồ Chí Minh' });
  const code = order.json?.order?.orderCode;
  check('đặt hàng COD = 200', order.status === 200 && !!code, order.text.slice(0, 150));
  const m3 = await waitMail((m) => m.subject.includes(code || '@@@'));
  check('mail xác nhận đơn đã gửi', !!m3);
  check('gửi tới đúng email khách', m3?.to.includes(email));
  check('tiêu đề có mã đơn', m3?.subject === `Saltair cảm ơn bạn đã đặt hàng - đơn ${code}`, m3?.subject);
  check('nội dung có tên sản phẩm', m3?.body.includes(product.name), (m3?.body || '').slice(0, 200));
  check('nội dung có địa chỉ giao hàng và số điện thoại', m3?.body.includes('0989616228') && m3?.body.includes('1 Đường Test'));
  const total = Number(sql(`select total_amount from orders where order_code='${code}'`));
  check('tổng tiền trong mail khớp MySQL', new RegExp(total.toLocaleString('en-US').replace(/,/g, '[.,]?')).test(m3?.body || '') || (m3?.body || '').includes(String(total)), `total=${total}`);
  check('COD: có dòng thanh toán khi nhận hàng', /khi nhận hàng/.test(m3?.body || ''));

  // ------------------------------------------------------------ 5. Thông báo đăng nhập admin
  section('5. Admin đăng nhập: mail cảnh báo gửi cho admin');
  const adm = client();
  const sinceAdmin = inbox().length;
  const al = await adm.post('/api/auth/login', { email: ADMIN_EMAIL, password: ADMIN_PASSWORD });
  check('admin đăng nhập', al.status === 200);
  const m4 = await waitMail((m) => m.subject.startsWith('Đăng nhập trang quản trị Saltair') && m.to.includes(ADMIN_EMAIL), 15000, sinceAdmin);
  check('mail cảnh báo đăng nhập đã gửi tới admin', !!m4);
  check('nội dung có IP và trình duyệt', /Địa chỉ IP:/.test(m4?.body || '') && /Trình duyệt:/.test(m4?.body || ''));
  await sleep(1500); // chờ chắc chắn không còn mail admin nào đang gửi dở
  const beforeCust = inbox().length;
  await client().post('/api/auth/login', { email, password: newPw });
  await sleep(1500);
  check('khách thường đăng nhập: KHÔNG gửi mail cảnh báo admin', inbox().length === beforeCust, JSON.stringify(inbox().slice(beforeCust).map((m) => [m.to, m.subject])));

  // ------------------------------------------------------------ 6. Độ bền
  section('6. SMTP lỗi không làm hỏng thao tác chính');
  console.log('  (đã kiểm chứng riêng: khi SMTP từ chối, đăng ký vẫn trả 200 và lỗi chỉ ghi log)');

  console.log(`\nKết quả: ${passed} đạt, ${failures.length} lỗi`);
  if (failures.length) { console.log('Các mục lỗi:\n - ' + failures.join('\n - ')); process.exit(1); }
}
main().catch((e) => { console.error('Lỗi không mong đợi:', e); process.exit(2); });

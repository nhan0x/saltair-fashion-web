/**
 * Shell & Helpers dùng chung cho toàn bộ 14 trang Admin SALTAIR (không JSP).
 * Mọi yêu cầu đi qua window.SaltairAPI với HttpSession Cookie (credentials: 'include').
 */
window.AdminUI = (function () {
  'use strict';

  const API = window.SaltairAPI;

  const ORDER_STATUS_META = {
    PENDING: { label: 'Chờ xác nhận', cls: 'badge--yellow' },
    SHIPPING: { label: 'Đang giao', cls: 'badge--blue' },
    COMPLETED: { label: 'Hoàn thành', cls: 'badge--green' },
    CANCELLED: { label: 'Đã hủy', cls: 'badge--red' },
  };

  const PAY_STATUS_META = {
    PAID: { label: 'Đã thanh toán', cls: 'badge--green' },
    UNPAID: { label: 'Chưa thanh toán', cls: 'badge--yellow' },
    REFUNDED: { label: 'Đã hoàn tiền', cls: 'badge--gray' },
  };

  function esc(s) {
    return String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  function fmtMoney(n) {
    return API ? API.formatVND(n) : Number(n || 0).toLocaleString('en-US') + '₫';
  }

  function fmtDate(d) {
    if (!d) return '—';
    return new Date(d).toLocaleString('vi-VN');
  }

  function fmtDateOnly(d) {
    if (!d) return '';
    // Máy chủ trả giờ địa phương "yyyy-MM-ddTHH:mm:ss": lấy thẳng phần ngày, đổi sang UTC sẽ lùi mất một ngày
    if (/^\d{4}-\d{2}-\d{2}/.test(d)) return String(d).slice(0, 10);
    const dt = new Date(d);
    if (Number.isNaN(dt.getTime())) return String(d).slice(0, 10);
    return dt.toISOString().slice(0, 10);
  }

  function img(path) {
    if (!path) return '../images/brand/logo-saltair-navy.svg';
    if (/^https?:\/\//i.test(path) || path.startsWith('data:')) return path;
    if (path.startsWith('assets/') || path.startsWith('/assets/')) {
      return `${window.SALTAIR_CONFIG.API_BASE.replace(/\/+$/, '')}/${path.replace(/^\/+/, '')}`;
    }
    return path.startsWith('../') ? path : `../${path}`;
  }

  function statusBadge(st) {
    const m = ORDER_STATUS_META[st] || { label: st || '—', cls: 'badge--gray' };
    return `<span class="badge ${m.cls}">${esc(m.label)}</span>`;
  }

  function paymentBadge(st) {
    const m = PAY_STATUS_META[st] || { label: st || '—', cls: 'badge--gray' };
    return `<span class="badge ${m.cls}">${esc(m.label)}</span>`;
  }

  function toast(msg) {
    let el = document.getElementById('admToast');
    if (!el) {
      el = document.createElement('div');
      el.id = 'admToast';
      el.className = 'adm-toast';
      document.body.appendChild(el);
    }
    el.textContent = msg;
    el.classList.add('show');
    clearTimeout(el._t);
    el._t = setTimeout(() => el.classList.remove('show'), 2800);
  }

  // Backend chỉ nhận ảnh tối đa 2MB: chặn ngay lúc chọn file để khỏi tải lên rồi mới báo lỗi
  document.addEventListener(
    'change',
    (e) => {
      const input = e.target;
      if (input?.type !== 'file' || !input.files?.[0] || input.files[0].size <= 2 * 1024 * 1024) return;
      input.value = '';
      // Ảnh chọn trước đó (chưa lưu) cũng bị bỏ theo ô file nên ẩn bản xem trước; ảnh đã lưu trên máy chủ giữ nguyên
      const preview = input.closest('form')?.querySelector('img[id$="Preview"]');
      if (preview?.src.startsWith('blob:')) preview.style.display = 'none';
      toast('Ảnh tối đa 2MB. Vui lòng chọn ảnh nhỏ hơn.');
      e.stopImmediatePropagation();
    },
    true
  );

  function showAlert(msg, type) {
    const el = document.getElementById('admGlobalAlert');
    if (!el) return;
    el.className = `adm-alert show adm-alert--${type || 'info'}`;
    el.innerHTML = msg;
  }

  // Lỗi tải dữ liệu không được trang nào bắt thì hiện lên đầu trang, thay vì để bảng trống không rõ lý do
  window.addEventListener('unhandledrejection', (e) => {
    if (!e.reason?.status) return;
    showAlert(esc(e.reason.message), 'error');
    e.preventDefault();
  });

  function renderPagination(el, pageObj, onPage) {
    if (!el || !pageObj || pageObj.totalPages <= 1) {
      if (el) el.innerHTML = '';
      return;
    }
    const btns = [];
    for (let i = 1; i <= pageObj.totalPages; i++) {
      btns.push(
        `<button type="button" class="adm-btn adm-btn--sm ${i === pageObj.page ? 'adm-btn--primary' : ''}" data-pg="${i}">${i}</button>`
      );
    }
    el.innerHTML = btns.join('') + `<span style="margin-left:8px;font-size:12.5px;color:#6b7280;">Tổng ${pageObj.totalItems} mục</span>`;
    el.onclick = (e) => {
      const b = e.target.closest('[data-pg]');
      if (b) onPage(Number(b.dataset.pg));
    };
  }

  function renderSidebar(activeKey) {
    const el = document.getElementById('admSidebar');
    if (!el) return;
    const item = (key, href, label) =>
      `<a href="${href}" class="adm-nav-link ${activeKey === key ? 'active' : ''}">${label}</a>`;

    el.innerHTML = `
      <div class="adm-brand">
        <a href="index.html"><img src="../images/brand/logo-saltair-white.svg" alt="SALTAIR" /></a>
        <div style="display:flex;align-items:center;gap:8px;">
          <span class="adm-brand-tag">ADMIN</span>
          <button type="button" class="adm-sidebar-close" id="admSidebarClose" aria-label="Đóng menu">&times;</button>
        </div>
      </div>
      <div class="adm-nav-group">
        <div class="adm-nav-label">Tổng quan</div>
        ${item('dashboard', 'index.html', 'Dashboard')}
      </div>
      <div class="adm-nav-group">
        <div class="adm-nav-label">Kho &amp; Sản phẩm</div>
        ${item('products', 'products.html', 'Sản phẩm')}
        ${item('categories', 'categories.html', 'Danh mục')}
        ${item('attributes', 'attributes.html', 'Màu sắc &amp; Kích thước')}
        ${item('trash', 'trash.html', 'Thùng rác')}
      </div>
      <div class="adm-nav-group">
        <div class="adm-nav-label">Kinh doanh</div>
        ${item('orders', 'orders.html', 'Đơn hàng')}
        ${item('vouchers', 'vouchers.html', 'Mã giảm giá')}
        ${item('reviews', 'reviews.html', 'Đánh giá')}
      </div>
      <div class="adm-nav-group">
        <div class="adm-nav-label">Nội dung &amp; Hệ thống</div>
        ${item('banners', 'banners.html', 'Banner trang chủ')}
        ${item('blogs', 'blogs.html', 'Bài viết Blog')}
        ${item('users', 'users.html', 'Người dùng')}
      </div>
      <div class="adm-sidebar-foot">
        <a href="../index.html" class="adm-nav-link">&larr; Xem Storefront</a>
        <button type="button" id="admLogoutBtn" class="adm-nav-link" style="border:none;background:transparent;cursor:pointer;text-align:left;color:#fca5a5;">Đăng xuất</button>
      </div>`;

    // Mobile drawer backdrop & hamburger toggle in topbar
    let backdrop = document.getElementById('admSidebarBackdrop');
    if (!backdrop) {
      backdrop = document.createElement('div');
      backdrop.id = 'admSidebarBackdrop';
      backdrop.className = 'adm-sidebar-backdrop';
      document.body.appendChild(backdrop);
    }

    const topbar = document.querySelector('.adm-topbar');
    if (topbar && !document.getElementById('admMenuToggle')) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.id = 'admMenuToggle';
      btn.className = 'adm-menu-toggle';
      btn.setAttribute('aria-label', 'Mở menu quản trị');
      btn.innerHTML = '<span></span><span></span><span></span>';
      const leftSlot = topbar.firstElementChild;
      if (leftSlot) leftSlot.prepend(btn);
      else topbar.prepend(btn);
    }

    const closeDrawer = () => {
      el.classList.remove('open');
      backdrop.classList.remove('open');
      document.body.classList.remove('adm-drawer-open');
    };
    const openDrawer = () => {
      el.classList.add('open');
      backdrop.classList.add('open');
      document.body.classList.add('adm-drawer-open');
    };

    document.getElementById('admMenuToggle')?.addEventListener('click', () => {
      if (el.classList.contains('open')) closeDrawer();
      else openDrawer();
    });
    document.getElementById('admSidebarClose')?.addEventListener('click', closeDrawer);
    backdrop.addEventListener('click', closeDrawer);
    el.querySelectorAll('a.adm-nav-link').forEach((a) => a.addEventListener('click', closeDrawer));

    document.getElementById('admLogoutBtn')?.addEventListener('click', async () => {
      clearAuthCache();
      try {
        await API.post('/api/auth/logout', {});
      } catch (_) {}
      window.location.replace('../auth/login.html');
    });
  }

  function redirectToAccessDenied(reason) {
    const qs = new URLSearchParams();
    if (reason) qs.set('reason', reason);
    window.location.replace(`access-denied.html?${qs.toString()}`);
  }

  // Nhớ kết quả xác thực admin trong tab này vài phút để chuyển trang không phải chờ một vòng gọi API mới.
  // Chỉ để hiện giao diện nhanh: mọi API /api/admin/* vẫn được server kiểm quyền, và phiên vẫn được xác thực lại ngầm.
  const AUTH_CACHE_KEY = 'saltair_admin_auth';
  const AUTH_CACHE_MS = 5 * 60 * 1000;

  function readAuthCache() {
    try {
      const c = JSON.parse(sessionStorage.getItem(AUTH_CACHE_KEY) || 'null');
      if (c && c.user && c.user.role === 'ADMIN' && Date.now() - c.ts < AUTH_CACHE_MS) return c.user;
    } catch (_) {}
    return null;
  }

  function writeAuthCache(user) {
    try {
      sessionStorage.setItem(AUTH_CACHE_KEY, JSON.stringify({ user, ts: Date.now() }));
    } catch (_) {}
  }

  function clearAuthCache() {
    try {
      sessionStorage.removeItem(AUTH_CACHE_KEY);
    } catch (_) {}
  }

  function showAuthorized(activeKey, user, userEl) {
    document.body.classList.add('adm-authorized');
    renderSidebar(activeKey);
    if (userEl) {
      userEl.innerHTML = `<span>Xin chào, <strong>${esc(user.fullName)}</strong> (${esc(user.email)})</span>`;
    }
  }

  async function init(activeKey) {
    const userEl = document.getElementById('admUserBadge');

    // Đường nhanh: vừa xác thực xong gần đây thì hiện giao diện ngay, kiểm tra lại phiên ở nền.
    const cached = readAuthCache();
    if (cached) {
      showAuthorized(activeKey, cached, userEl);
      API.get('/api/admin/session', { silent: true })
        .then((s) => {
          if (s && s.authorized && s.user && s.user.role === 'ADMIN') {
            writeAuthCache(s.user);
          } else {
            clearAuthCache();
            redirectToAccessDenied('unauthenticated');
          }
        })
        .catch((err) => {
          // Chỉ đá ra khi server khẳng định hết phiên / không đủ quyền; lỗi mạng tạm thời thì giữ nguyên trang.
          if (err && err.status === 401) {
            clearAuthCache();
            redirectToAccessDenied('unauthenticated');
          } else if (err && err.status === 403) {
            clearAuthCache();
            redirectToAccessDenied('forbidden');
          }
        });
      return { ready: true, offline: false, user: cached };
    }

    try {
      const session = await API.get('/api/admin/session', { silent: true });
      if (!session || !session.authorized || !session.user || session.user.role !== 'ADMIN') {
        clearAuthCache();
        redirectToAccessDenied('unauthenticated');
        return { ready: false, offline: false, user: null };
      }

      writeAuthCache(session.user);
      showAuthorized(activeKey, session.user, userEl);
      return { ready: true, offline: false, user: session.user };
    } catch (err) {
      if (err && err.status === 401) {
        redirectToAccessDenied('unauthenticated');
      } else if (err && err.status === 403) {
        redirectToAccessDenied('forbidden');
      } else {
        redirectToAccessDenied('offline');
      }
      return { ready: false, offline: !err?.status, user: null };
    }
  }

  return {
    init,
    esc,
    fmtMoney,
    fmtDate,
    fmtDateOnly,
    img,
    statusBadge,
    paymentBadge,
    toast,
    showAlert,
    renderPagination,
    ORDER_STATUS_META,
  };
})();

/**
 * Logic cho các trang chức năng khách hàng (kết nối trực tiếp REST API saltair-backend):
 * - profile.html, addresses.html, wishlist.html, orders.html
 * - order-pay.html (VietQR PayOS + tự động polling)
 * - forgot-password.html, reset-password.html
 * - blog.html, blog-detail.html
 */
(function () {
  'use strict';

  const API = window.SaltairAPI;
  if (!API) return;
  const U = (p) => (window.saltairUrl ? window.saltairUrl(p) : p);

  const STATUS_LABELS = {
    PENDING: 'Chờ xác nhận',
    SHIPPING: 'Đang giao hàng',
    COMPLETED: 'Hoàn thành',
    CANCELLED: 'Đã hủy',
  };

  function esc(s) {
    return String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  function fmtDate(d) {
    if (!d) return '';
    return new Date(d).toLocaleString('vi-VN');
  }

  function showBanner(id, msg, type) {
    const el = document.getElementById(id);
    if (!el) return;
    el.className = `notice-banner show notice-banner--${type || 'info'}`;
    el.textContent = msg;
  }

  async function initAccountShell(activeKey) {
    const sidebar = document.getElementById('accountSidebar');
    if (!sidebar) return null;

    let user = null;
    try {
      const me = await API.get('/api/auth/me');
      if (!me.authenticated || !me.user) {
        showBanner('accountNotice', 'Bạn chưa đăng nhập. Vui lòng đăng nhập để xem thông tin tài khoản.', 'error');
        sidebar.innerHTML = renderSidebarHtml(null, activeKey);
        return null;
      }
      user = me.user;
    } catch (_) {
      showBanner('accountNotice', `Chưa kết nối được Backend API (${window.SALTAIR_CONFIG?.API_BASE}). Hãy khởi động Tomcat để sử dụng đầy đủ chức năng tài khoản.`, 'info');
      sidebar.innerHTML = renderSidebarHtml(null, activeKey);
      return null;
    }

    sidebar.innerHTML = renderSidebarHtml(user, activeKey);
    document.getElementById('accountLogoutBtn')?.addEventListener('click', async () => {
      try {
        await API.post('/api/auth/logout', {});
      } catch (_) {}
      window.location.href = U('auth/login.html');
    });
    return user;
  }

  function renderSidebarHtml(user, activeKey) {
    const adminLink =
      user && user.role === 'ADMIN'
        ? `<li><a href="${U('admin/index.html')}" style="color:#0b2052;font-weight:700;">Trang Quản Trị (Admin)</a></li>`
        : '';
    return `
      <div class="account-user-box">
        <div class="account-user-name">${esc(user ? user.fullName : 'Khách chưa đăng nhập')}</div>
        <div class="account-user-email">${esc(user ? user.email : 'Đăng nhập để đồng bộ dữ liệu')}</div>
      </div>
      <ul class="account-nav">
        ${adminLink}
        <li><a href="${U('account/profile.html')}" class="${activeKey === 'profile' ? 'active' : ''}">Thông tin tài khoản</a></li>
        <li><a href="${U('account/orders.html')}" class="${activeKey === 'orders' ? 'active' : ''}">Đơn hàng của tôi</a></li>
        <li><a href="${U('account/addresses.html')}" class="${activeKey === 'addresses' ? 'active' : ''}">Sổ địa chỉ</a></li>
        <li><a href="${U('account/wishlist.html')}" class="${activeKey === 'wishlist' ? 'active' : ''}">Sản phẩm yêu thích</a></li>
        ${
          user
            ? '<li><button type="button" id="accountLogoutBtn" class="logout-btn">Đăng xuất</button></li>'
            : `<li><a href="${U('auth/login.html')}" style="color:#0b2052;font-weight:700;">Đăng nhập ngay &rarr;</a></li>`
        }
      </ul>`;
  }

  /* ==================== 1. PROFILE PAGE ==================== */
  async function initProfile() {
    if (document.body.dataset.page !== 'profile') return;
    const user = await initAccountShell('profile');
    if (!user) return;

    const nameEl = document.getElementById('profileFullName');
    const phoneEl = document.getElementById('profilePhone');
    const emailEl = document.getElementById('profileEmail');
    if (nameEl) nameEl.value = user.fullName || '';
    if (phoneEl) phoneEl.value = user.phone || '';
    if (emailEl) emailEl.value = user.email || '';

    document.getElementById('profileForm')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      try {
        const res = await API.put('/api/account/profile', {
          fullName: nameEl.value.trim(),
          phone: phoneEl.value.trim(),
        });
        showBanner('accountNotice', res.message || 'Cập nhật hồ sơ thành công.', 'success');
      } catch (err) {
        showBanner('accountNotice', err.message, 'error');
      }
    });

    document.getElementById('passwordForm')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      try {
        const res = await API.post('/api/account/password', {
          currentPassword: document.getElementById('currentPassword').value,
          newPassword: document.getElementById('newPassword').value,
          confirmPassword: document.getElementById('confirmPassword').value,
        });
        showBanner('accountNotice', res.message || 'Đổi mật khẩu thành công.', 'success');
        e.target.reset();
      } catch (err) {
        showBanner('accountNotice', err.message, 'error');
      }
    });
  }

  /* ==================== 2. ADDRESSES PAGE ==================== */
  async function initAddresses() {
    if (document.body.dataset.page !== 'addresses') return;
    const user = await initAccountShell('addresses');
    if (!user) return;

    const listEl = document.getElementById('addressList');
    const form = document.getElementById('addressForm');
    let addresses = [];

    function render() {
      if (!addresses.length) {
        listEl.innerHTML = '<p style="color:#666;">Bạn chưa lưu địa chỉ giao hàng nào.</p>';
        return;
      }
      listEl.innerHTML = `<div class="address-grid">${addresses
        .map(
          (a) => `
          <div class="address-item ${a.defaultAddress ? 'is-default' : ''}">
            <div>
              <div style="font-weight:700;font-size:15px;margin-bottom:4px;">
                ${esc(a.receiverName)} ${a.defaultAddress ? '<span class="address-badge">Mặc định</span>' : ''}
              </div>
              <div style="font-size:13.5px;color:#4b5563;margin-bottom:4px;">SĐT: ${esc(a.phone)}</div>
              <div style="font-size:13.5px;color:#374151;line-height:1.5;">
                ${esc(a.fullAddress || [a.addressLine, a.ward, a.district, a.city].filter(Boolean).join(', '))}
              </div>
            </div>
            <div class="address-actions">
              <button type="button" class="btn-xs" data-edit-addr="${a.id}">Sửa</button>
              ${!a.defaultAddress ? `<button type="button" class="btn-xs btn-xs--primary" data-default-addr="${a.id}">Đặt mặc định</button>` : ''}
              <button type="button" class="btn-xs btn-xs--danger" data-del-addr="${a.id}">Xóa</button>
            </div>
          </div>`
        )
        .join('')}</div>`;
    }

    async function load() {
      const res = await API.get('/api/account/addresses');
      addresses = res.addresses || [];
      render();
    }

    listEl?.addEventListener('click', async (e) => {
      const editBtn = e.target.closest('[data-edit-addr]');
      const defBtn = e.target.closest('[data-default-addr]');
      const delBtn = e.target.closest('[data-del-addr]');
      if (editBtn) {
        const a = addresses.find((x) => x.id === Number(editBtn.dataset.editAddr));
        if (!a) return;
        document.getElementById('addrId').value = a.id;
        document.getElementById('addrReceiver').value = a.receiverName || '';
        document.getElementById('addrPhone').value = a.phone || '';
        document.getElementById('addrLine').value = a.addressLine || '';
        document.getElementById('addrWard').value = a.ward || '';
        document.getElementById('addrDistrict').value = a.district || '';
        document.getElementById('addrCity').value = a.city || '';
        document.getElementById('addrDefault').checked = Boolean(a.defaultAddress);
        form.scrollIntoView({ behavior: 'smooth' });
      } else if (defBtn) {
        const res = await API.post('/api/account/addresses/default', { id: Number(defBtn.dataset.defaultAddr) });
        addresses = res.addresses || [];
        render();
        showBanner('accountNotice', 'Đã cập nhật địa chỉ mặc định.', 'success');
      } else if (delBtn) {
        if (!confirm('Xóa địa chỉ này?')) return;
        const res = await API.del(`/api/account/addresses?id=${delBtn.dataset.delAddr}`);
        addresses = res.addresses || [];
        render();
        showBanner('accountNotice', 'Đã xóa địa chỉ.', 'success');
      }
    });

    form?.addEventListener('submit', async (e) => {
      e.preventDefault();
      try {
        const res = await API.post('/api/account/addresses', {
          id: Number(document.getElementById('addrId').value || 0),
          receiverName: document.getElementById('addrReceiver').value.trim(),
          phone: document.getElementById('addrPhone').value.trim(),
          addressLine: document.getElementById('addrLine').value.trim(),
          ward: document.getElementById('addrWard').value.trim(),
          district: document.getElementById('addrDistrict').value.trim(),
          city: document.getElementById('addrCity').value.trim(),
          defaultAddress: document.getElementById('addrDefault').checked,
        });
        addresses = res.addresses || [];
        render();
        form.reset();
        document.getElementById('addrId').value = '0';
        showBanner('accountNotice', res.message || 'Đã lưu địa chỉ.', 'success');
      } catch (err) {
        showBanner('accountNotice', err.message, 'error');
      }
    });

    document.getElementById('addrResetBtn')?.addEventListener('click', () => {
      form.reset();
      document.getElementById('addrId').value = '0';
    });

    await load();
  }

  /* ==================== 3. WISHLIST PAGE ==================== */
  async function initWishlist() {
    if (document.body.dataset.page !== 'wishlist') return;
    const user = await initAccountShell('wishlist');
    if (!user) return;

    const grid = document.getElementById('wishlistGrid');
    async function load() {
      const res = await API.get('/api/account/wishlist');
      const items = res.products || [];
      if (!items.length) {
        grid.innerHTML = `<p style="color:#666;">Bạn chưa có sản phẩm yêu thích nào. <a href="${U('shop/collections.html')}" style="color:#0b2052;font-weight:600;">Khám phá ngay &rarr;</a></p>`;
        return;
      }
      grid.innerHTML = `<div class="product-grid" style="grid-template-columns:repeat(3,minmax(0,1fr));">${items
        .map(
          (p) => `
          <article class="product-card">
            <div class="product-thumb">
              <a href="${U('shop/product-detail.html?slug=' + encodeURIComponent(p.slug))}">
                <img src="${API.img(p.imageThumb || p.image)}" alt="${esc(p.name)}" class="product-img" />
              </a>
            </div>
            <div class="product-info">
              <a href="${U('shop/product-detail.html?slug=' + encodeURIComponent(p.slug))}" class="product-name">${esc(p.name)}</a>
              <div class="product-price-row">
                <span class="product-price">${API.formatVND(p.price)}</span>
              </div>
              <div style="margin-top:10px;display:flex;gap:8px;">
                <a href="${U('shop/product-detail.html?slug=' + encodeURIComponent(p.slug))}" class="btn-xs btn-xs--primary" style="text-align:center;flex:1;">Xem sản phẩm</a>
                <button type="button" class="btn-xs btn-xs--danger" data-remove-wish="${p.id}">Bỏ thích</button>
              </div>
            </div>
          </article>`
        )
        .join('')}</div>`;
    }

    grid?.addEventListener('click', async (e) => {
      const btn = e.target.closest('[data-remove-wish]');
      if (!btn) return;
      await API.del(`/api/account/wishlist?productId=${btn.dataset.removeWish}`);
      showBanner('accountNotice', 'Đã bỏ sản phẩm khỏi danh sách yêu thích.', 'success');
      await load();
    });

    await load();
  }

  /* ==================== 4. ORDERS PAGE ==================== */
  async function initOrders() {
    if (document.body.dataset.page !== 'orders') return;
    const user = await initAccountShell('orders');
    if (!user) return;

    const tabsEl = document.getElementById('orderStatusTabs');
    const listEl = document.getElementById('ordersList');
    const pagEl = document.getElementById('ordersPagination');
    let currentStatus = '';
    let currentPage = 1;

    async function load() {
      const res = await API.get(`/api/orders?status=${encodeURIComponent(currentStatus)}&page=${currentPage}`);
      const page = res.page || { items: [], page: 1, totalPages: 1 };
      const counts = res.statusCounts || {};
      const totalAll = Object.values(counts).reduce((a, b) => a + Number(b || 0), 0);

      const statuses = ['', 'PENDING', 'SHIPPING', 'COMPLETED', 'CANCELLED'];
      tabsEl.innerHTML = statuses
        .map((st) => {
          const label = st ? STATUS_LABELS[st] : 'Tất cả';
          const cnt = st ? counts[st] || 0 : totalAll;
          return `<button type="button" class="order-tab ${currentStatus === st ? 'active' : ''}" data-st="${st}">${label} (${cnt})</button>`;
        })
        .join('');

      if (!page.items.length) {
        listEl.innerHTML = '<p style="color:#666;padding:24px 0;">Chưa có đơn hàng nào ở trạng thái này.</p>';
        pagEl.innerHTML = '';
        return;
      }

      listEl.innerHTML = page.items
        .map(
          (o) => `
          <div class="order-card" data-order-code="${esc(o.orderCode)}">
            <div class="order-card-head">
              <div>
                <strong style="color:#0b2052;">#${esc(o.orderCode)}</strong>
                <span style="margin-left:10px;font-size:12.5px;color:#6b7280;">${fmtDate(o.createdAt)}</span>
              </div>
              <div style="display:flex;align-items:center;gap:10px;">
                <span class="order-status-pill st-${o.status}">${STATUS_LABELS[o.status] || o.status}</span>
                <strong style="color:#b91c1c;">${API.formatVND(o.totalAmount)}</strong>
              </div>
            </div>
            <div class="order-card-body">
              <div style="font-size:13.5px;color:#4b5563;margin-bottom:12px;">
                Người nhận: <strong>${esc(o.receiverName)}</strong> (${esc(o.receiverPhone)}) — ${esc(o.shippingAddress)}<br />
                Thanh toán: <strong>${o.paymentMethod === 'BANK_TRANSFER' ? 'Chuyển khoản VietQR' : 'Thanh toán khi nhận hàng (COD)'}</strong>
                (${o.paymentStatus === 'PAID' ? '<span style="color:#059669;font-weight:700;">Đã thanh toán</span>' : 'Chưa thanh toán'})
              </div>
              <div class="order-detail-slot" id="detail-${esc(o.orderCode)}" style="display:none;margin-bottom:12px;"></div>
              <div style="display:flex;flex-wrap:wrap;gap:8px;">
                <button type="button" class="btn-xs" data-view-order="${esc(o.orderCode)}">Xem chi tiết sản phẩm</button>
                ${
                  o.paymentMethod === 'BANK_TRANSFER' && o.paymentStatus === 'UNPAID' && o.status !== 'CANCELLED'
                    ? `<a href="${U('cart/order-pay.html?code=' + encodeURIComponent(o.orderCode))}" class="btn-xs btn-xs--primary">Thanh toán VietQR</a>`
                    : ''
                }
                ${
                  o.status === 'SHIPPING'
                    ? `<button type="button" class="btn-xs btn-xs--primary" data-confirm-order="${esc(o.orderCode)}">Đã nhận được hàng</button>`
                    : ''
                }
                ${
                  o.status === 'PENDING'
                    ? `<button type="button" class="btn-xs btn-xs--danger" data-cancel-order="${esc(o.orderCode)}">Hủy đơn hàng</button>`
                    : ''
                }
              </div>
            </div>
          </div>`
        )
        .join('');

      pagEl.innerHTML =
        page.totalPages > 1
          ? Array.from({ length: page.totalPages }, (_, i) => i + 1)
              .map(
                (p) =>
                  `<button type="button" class="btn-xs ${p === page.page ? 'btn-xs--primary' : ''}" data-page="${p}">${p}</button>`
              )
              .join(' ')
          : '';
    }

    tabsEl?.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-st]');
      if (!btn) return;
      currentStatus = btn.dataset.st;
      currentPage = 1;
      load();
    });

    pagEl?.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-page]');
      if (!btn) return;
      currentPage = Number(btn.dataset.page);
      load();
    });

    listEl?.addEventListener('click', async (e) => {
      const viewBtn = e.target.closest('[data-view-order]');
      const cancelBtn = e.target.closest('[data-cancel-order]');
      const confirmBtn = e.target.closest('[data-confirm-order]');
      try {
        if (viewBtn) {
          const code = viewBtn.dataset.viewOrder;
          const slot = document.getElementById(`detail-${code}`);
          if (slot.style.display === 'block') {
            slot.style.display = 'none';
            return;
          }
          const res = await API.get(`/api/orders/${encodeURIComponent(code)}`);
          const o = res.order;
          slot.innerHTML = (o.items || [])
            .map(
              (it) => `
              <div class="order-item-row">
                <img src="${API.img(it.image)}" alt="${esc(it.productName)}" />
                <div style="flex:1;">
                  <div style="font-weight:600;">${esc(it.productName)}</div>
                  <div style="font-size:12.5px;color:#6b7280;">${esc(it.colorName)} / ${esc(it.sizeName)} &times; ${it.quantity}</div>
                </div>
                <div style="font-weight:700;">${API.formatVND(it.lineTotal)}</div>
              </div>`
            )
            .join('');
          slot.style.display = 'block';
        } else if (cancelBtn) {
          const reason = prompt('Nhập lý do hủy đơn hàng:', 'Đổi ý không mua nữa');
          if (reason === null) return;
          const res = await API.post(`/api/orders/${encodeURIComponent(cancelBtn.dataset.cancelOrder)}/cancel`, { reason });
          showBanner('accountNotice', res.message || 'Đã hủy đơn hàng.', 'success');
          load();
        } else if (confirmBtn) {
          if (!confirm('Xác nhận bạn đã nhận đủ hàng?')) return;
          const res = await API.post(`/api/orders/${encodeURIComponent(confirmBtn.dataset.confirmOrder)}/confirm`, {});
          showBanner('accountNotice', res.message || 'Đã xác nhận nhận hàng.', 'success');
          load();
        }
      } catch (err) {
        showBanner('accountNotice', err.message, 'error');
      }
    });

    await load();
  }

  /* ==================== 5. VIETQR PAYMENT PAGE ==================== */
  async function initOrderPay() {
    if (document.body.dataset.page !== 'order-pay') return;
    const params = new URLSearchParams(window.location.search);
    const code = params.get('code');
    const root = document.getElementById('orderPayRoot');
    if (!code) {
      root.innerHTML = '<p style="color:#dc2626;">Thiếu mã đơn hàng (?code=...).</p>';
      return;
    }

    try {
      const returnUrl = `${window.location.origin}/account/orders.html`;
      const res = await API.get(`/api/checkout/pay?code=${encodeURIComponent(code)}&returnUrl=${encodeURIComponent(returnUrl)}`);
      if (res.paid) {
        root.innerHTML = `
          <div style="text-align:center;padding:24px 0;">
            <h2 style="color:#059669;margin-bottom:8px;">Thanh toán thành công!</h2>
            <p>Đơn hàng <strong>#${esc(code)}</strong> đã được xác nhận thanh toán.</p>
            <a href="${U('account/orders.html')}" class="btn btn-primary" style="display:inline-flex;margin-top:16px;padding:12px 24px;">Xem đơn hàng của tôi</a>
          </div>`;
        return;
      }

      const link = res.link || {};
      const order = res.order || {};
      let remaining = Number(res.remaining || 0);

      root.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;">
          <div>
            <h2 style="margin:0;color:#0b2052;">Thanh toán chuyển khoản VietQR</h2>
            <p style="margin:4px 0 0;color:#6b7280;font-size:13.5px;">Đơn hàng <strong>#${esc(order.orderCode)}</strong> — Hệ thống tự động xác nhận ngay sau khi chuyển khoản.</p>
          </div>
          <div id="payCountdown" style="font-weight:700;color:#b91c1c;font-size:15px;"></div>
        </div>
        <div class="pay-grid">
          <div class="qr-box">
            ${res.qrSvg || '<p>Không tạo được mã QR</p>'}
            <div style="font-size:12px;color:#6b7280;margin-top:8px;">Quét bằng app Ngân hàng hoặc MoMo</div>
          </div>
          <div>
            <ul class="pay-info-list">
              <li><span>Ngân hàng</span><strong>${esc(res.bankName || '')}</strong></li>
              <li><span>Số tài khoản</span><strong>${esc(link.accountNumber || '')}</strong></li>
              <li><span>Chủ tài khoản</span><strong>${esc(link.accountName || '')}</strong></li>
              <li><span>Số tiền</span><strong style="color:#b91c1c;font-size:16px;">${API.formatVND(order.totalAmount)}</strong></li>
              <li><span>Nội dung CK</span><strong>${esc(link.description || '')}</strong></li>
            </ul>
            <div style="margin-top:18px;display:flex;gap:10px;flex-wrap:wrap;">
              ${link.checkoutUrl ? `<a href="${esc(link.checkoutUrl)}" target="_blank" rel="noopener" class="btn btn-primary" style="padding:10px 18px;">Mở cổng PayOS</a>` : ''}
              <button type="button" id="cancelPayBtn" class="btn btn-outline" style="padding:10px 18px;">Hủy thanh toán</button>
            </div>
          </div>
        </div>`;

      const cdEl = document.getElementById('payCountdown');
      const tick = setInterval(() => {
        if (remaining <= 0) {
          clearInterval(tick);
          if (cdEl) cdEl.textContent = 'Link thanh toán đã hết hạn';
          return;
        }
        remaining--;
        const m = String(Math.floor(remaining / 60)).padStart(2, '0');
        const s = String(remaining % 60).padStart(2, '0');
        if (cdEl) cdEl.textContent = `Còn lại: ${m}:${s}`;
      }, 1000);

      const poll = setInterval(async () => {
        try {
          const chk = await API.get(`/api/checkout/order?code=${encodeURIComponent(code)}`);
          if (chk.order?.paymentStatus === 'PAID') {
            clearInterval(poll);
            clearInterval(tick);
            window.location.reload();
          }
        } catch (_) {}
      }, 4000);

      document.getElementById('cancelPayBtn')?.addEventListener('click', async () => {
        if (!confirm('Hủy link thanh toán này?')) return;
        await API.post('/api/checkout/pay', { code, action: 'cancel' });
        clearInterval(poll);
        clearInterval(tick);
        window.location.href = U('account/orders.html');
      });
    } catch (err) {
      root.innerHTML = `<div class="notice-banner show notice-banner--error">${esc(err.message)}</div><a href="${U('account/orders.html')}" class="btn btn-outline" style="display:inline-flex;padding:10px 18px;">Quay lại đơn hàng</a>`;
    }
  }

  /* ==================== 6. FORGOT / RESET PASSWORD ==================== */
  function initPasswordRecovery() {
    if (document.body.dataset.page === 'forgot-password') {
      document.getElementById('forgotForm')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
          const email = document.getElementById('forgotEmail').value.trim();
          const res = await API.post('/api/auth/forgot-password', {
            email,
            frontendBaseUrl: window.location.origin,
          });
          showBanner('authNotice', res.message || 'Đã gửi email đặt lại mật khẩu.', 'success');
        } catch (err) {
          showBanner('authNotice', err.message, 'error');
        }
      });
    }

    if (document.body.dataset.page === 'reset-password') {
      const token = new URLSearchParams(window.location.search).get('token') || '';
      const form = document.getElementById('resetForm');
      if (!token) {
        showBanner('authNotice', 'Liên kết đặt lại mật khẩu không hợp lệ hoặc thiếu token.', 'error');
        if (form) form.style.display = 'none';
        return;
      }
      API.get(`/api/auth/reset-password?token=${encodeURIComponent(token)}`)
        .then((res) => {
          if (!res.valid) {
            showBanner('authNotice', 'Liên kết đặt lại mật khẩu đã hết hạn hoặc không hợp lệ.', 'error');
            if (form) form.style.display = 'none';
          }
        })
        .catch(() => {});

      form?.addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
          const res = await API.post('/api/auth/reset-password', {
            token,
            password: document.getElementById('resetNewPass').value,
            confirm: document.getElementById('resetConfirmPass').value,
          });
          showBanner('authNotice', res.message || 'Đặt lại mật khẩu thành công!', 'success');
          form.reset();
          setTimeout(() => (window.location.href = U('auth/login.html')), 1500);
        } catch (err) {
          showBanner('authNotice', err.message, 'error');
        }
      });
    }
  }

  /* ==================== 7. BLOG LIST & DETAIL ==================== */
  async function initBlogs() {
    if (document.body.dataset.page === 'blog') {
      const grid = document.getElementById('blogListGrid');
      try {
        const res = await API.get('/api/blogs');
        const list = res.blogs || [];
        if (!list.length) {
          grid.innerHTML = '<p style="color:#666;">Hiện chưa có bài viết nào được xuất bản.</p>';
          return;
        }
        grid.innerHTML = list
          .map(
            (b) => `
            <article class="blog-card">
              <a href="${U('blog/blog-detail.html?slug=' + encodeURIComponent(b.slug))}">
                <img src="${API.img(b.coverImage)}" alt="${esc(b.title)}" class="blog-card-img" />
              </a>
              <div class="blog-card-body">
                <div style="font-size:12px;color:#6b7280;margin-bottom:6px;">${fmtDate(b.createdAt)} ${b.authorName ? '&bull; ' + esc(b.authorName) : ''}</div>
                <a href="${U('blog/blog-detail.html?slug=' + encodeURIComponent(b.slug))}" class="blog-card-title">${esc(b.title)}</a>
                <p class="blog-card-summary">${esc(b.summary || '')}</p>
                <a href="${U('blog/blog-detail.html?slug=' + encodeURIComponent(b.slug))}" style="color:#0b2052;font-weight:700;font-size:13.5px;">Đọc tiếp &rarr;</a>
              </div>
            </article>`
          )
          .join('');
      } catch (_) {
        grid.innerHTML = '<div class="notice-banner show notice-banner--info">Khởi động saltair-backend để tải danh sách bài viết từ MySQL.</div>';
      }
    }

    if (document.body.dataset.page === 'blog-detail') {
      const slug = new URLSearchParams(window.location.search).get('slug');
      const root = document.getElementById('blogDetailRoot');
      if (!slug) {
        root.innerHTML = '<p>Không tìm thấy bài viết.</p>';
        return;
      }
      try {
        const res = await API.get(`/api/blogs/${encodeURIComponent(slug)}`);
        const b = res.blog;
        document.title = `${b.title} | SALTAIR Blog`;
        root.innerHTML = `
          <div style="font-size:13px;color:#6b7280;margin-bottom:8px;">${fmtDate(b.createdAt)} ${b.authorName ? '&bull; ' + esc(b.authorName) : ''}</div>
          <h1 style="font-size:28px;color:#0b2052;margin:0 0 12px;line-height:1.3;">${esc(b.title)}</h1>
          ${b.summary ? `<p style="font-size:16px;color:#4b5563;font-weight:500;">${esc(b.summary)}</p>` : ''}
          ${b.coverImage ? `<img src="${API.img(b.coverImage)}" alt="${esc(b.title)}" class="blog-article-cover" />` : ''}
          <div class="blog-article-content">${esc(b.content || '')}</div>`;
        const othersEl = document.getElementById('blogOthersGrid');
        if (othersEl && res.others?.length) {
          othersEl.innerHTML = res.others
            .map(
              (o) => `
              <article class="blog-card">
                <a href="${U('blog/blog-detail.html?slug=' + encodeURIComponent(o.slug))}"><img src="${API.img(o.coverImage)}" alt="${esc(o.title)}" class="blog-card-img" /></a>
                <div class="blog-card-body">
                  <a href="${U('blog/blog-detail.html?slug=' + encodeURIComponent(o.slug))}" class="blog-card-title">${esc(o.title)}</a>
                </div>
              </article>`
            )
            .join('');
        }
      } catch (err) {
        root.innerHTML = `<div class="notice-banner show notice-banner--error">${esc(err.message)}</div>`;
      }
    }
  }

  document.addEventListener('DOMContentLoaded', () => {
    initProfile();
    initAddresses();
    initWishlist();
    initOrders();
    initOrderPay();
    initPasswordRecovery();
    initBlogs();
  });
})();

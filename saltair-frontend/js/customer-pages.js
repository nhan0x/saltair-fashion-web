/**
 * Logic cho Member Portal (Tài khoản khách hàng SALTAIR) & các trang chức năng:
 * - account/profile.html   (Thông tin tài khoản)
 * - account/orders.html    (Lịch sử đơn hàng — kèm tìm kiếm & tab gạch chân)
 * - account/addresses.html (Địa chỉ đã lưu)
 * - account/loyalty.html   (Khách hàng thân thiết — hạng thành viên & ưu đãi)
 * - account/reviews.html   (Đánh giá đơn hàng)
 * - account/wishlist.html  (Sản phẩm yêu thích)
 * - cart/order-pay.html    (VietQR PayOS + tự động polling)
 * - auth/forgot-password.html, auth/reset-password.html
 * - blog/blog.html, blog/blog-detail.html
 */
(function () {
  'use strict';

  const API = window.SaltairAPI;
  if (!API) return;
  const U = (p) => (window.saltairUrl ? window.saltairUrl(p) : p);

  const STATUS_LABELS = {
    PENDING: 'Chờ xác nhận',
    SHIPPING: 'Đang giao hàng',
    COMPLETED: 'Đã giao',
    CANCELLED: 'Đã huỷ',
  };

  const TIERS = [
    { name: 'Member', min: 0, next: 'SALTAIR Silver', target: 2000000, perk: 'Tích điểm thành viên & ưu đãi sinh nhật 5%' },
    { name: 'SALTAIR Silver', min: 2000000, next: 'SALTAIR Gold', target: 5000000, perk: 'Giảm 5% toàn bộ đơn hàng & Freeship từ 99K' },
    { name: 'SALTAIR Gold', min: 5000000, next: 'SALTAIR VIP', target: 10000000, perk: 'Giảm 10% đơn hàng, quà sinh nhật & ưu tiên đổi trả' },
    { name: 'SALTAIR VIP', min: 10000000, next: null, target: 10000000, perk: 'Giảm tối đa 15%, Freeship mọi đơn & ưu đãi độc quyền' },
  ];

  function esc(s) {
    return String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  function fmtDate(d) {
    if (!d) return '';
    return new Date(d).toLocaleString('vi-VN');
  }

  function computeTier(spent) {
    let cur = TIERS[0];
    for (const t of TIERS) {
      if (spent >= t.min) cur = t;
    }
    const remaining = cur.next ? Math.max(0, cur.target - spent) : 0;
    const pct = cur.next ? Math.min(100, Math.round((spent / cur.target) * 100)) : 100;
    return { ...cur, spent, remaining, pct };
  }

  function showBanner(id, msg, type) {
    const el = document.getElementById(id);
    if (!el) return;
    el.className = `notice-banner show notice-banner--${type || 'info'}`;
    el.textContent = msg;
  }

  function emptyStateHtml(msg) {
    return `
      <div class="portal-empty-card">
        <div class="portal-empty-icon">
          <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="22 12 16 12 14 15 10 15 8 12 2 12"/>
            <path d="M5.45 5.11 2 12v6a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-6l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"/>
          </svg>
        </div>
        <p class="portal-empty-text">${esc(msg)}</p>
      </div>`;
  }

  async function initAccountShell(activeKey) {
    const sidebar = document.getElementById('accountSidebar');
    if (!sidebar) return null;

    let user = null;
    let totalSpent = 0;

    try {
      const me = await API.get('/api/auth/me');
      if (!me.authenticated || !me.user) {
        showBanner('accountNotice', 'Bạn chưa đăng nhập. Vui lòng đăng nhập để sử dụng đầy đủ tính năng tài khoản SALTAIR.', 'error');
        sidebar.innerHTML = renderSidebarHtml(null, activeKey, 0);
        return null;
      }
      user = me.user;
      try {
        // totalSpent do máy chủ cộng trên mọi đơn đã giao, không chỉ các đơn của trang đầu
        const ordRes = await API.get('/api/orders?status=COMPLETED&page=1');
        totalSpent = Number(ordRes.totalSpent || 0);
      } catch (_) {}
    } catch (_) {
      showBanner('accountNotice', `Chưa kết nối được Backend API (${window.SALTAIR_CONFIG?.API_BASE}). Hãy khởi động Tomcat để đồng bộ dữ liệu thật.`, 'info');
      sidebar.innerHTML = renderSidebarHtml(null, activeKey, 0);
      return null;
    }

    sidebar.innerHTML = renderSidebarHtml(user, activeKey, totalSpent);
    document.getElementById('accountLogoutBtn')?.addEventListener('click', async () => {
      try {
        await API.post('/api/auth/logout', {});
      } catch (_) {}
      window.location.href = U('auth/login.html');
    });

    const topRight = document.getElementById('portalTopbarRight');
    if (topRight && user) {
      topRight.innerHTML = `
        <span>${esc(user.fullName)}</span>
        ${user.role === 'ADMIN' ? `<a href="${U('admin/index.html')}" class="portal-topbar-link">Trang Quản Trị</a>` : ''}`;
    }

    return { user, totalSpent };
  }

  function renderSidebarHtml(user, activeKey, totalSpent) {
    const tier = computeTier(totalSpent || 0);
    const hintText = tier.next
      ? `Chi tiêu thêm <strong>${API.formatVND(tier.remaining)}</strong> để lên hạng <strong>${tier.next}</strong>`
      : `Bạn đang ở hạng cao nhất <strong>${tier.name}</strong>`;

    const navItems = [
      {
        key: 'profile',
        href: U('account/profile.html'),
        label: 'Thông tin tài khoản',
        icon: '<circle cx="12" cy="8" r="4"/><path d="M5 20a7 7 0 0 1 14 0"/>',
      },
      {
        key: 'orders',
        href: U('account/orders.html'),
        label: 'Lịch sử đơn hàng',
        icon: '<rect x="3" y="4" width="18" height="16" rx="2"/><line x1="7" y1="9" x2="17" y2="9"/><line x1="7" y1="13" x2="13" y2="13"/><line x1="7" y1="17" x2="11" y2="17"/>',
      },
      {
        key: 'addresses',
        href: U('account/addresses.html'),
        label: 'Địa chỉ đã lưu',
        icon: '<path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/><circle cx="12" cy="10" r="3"/>',
      },
      {
        key: 'loyalty',
        href: U('account/loyalty.html'),
        label: 'Khách hàng thân thiết',
        icon: '<rect x="3" y="8" width="18" height="4" rx="1"/><path d="M12 8v13"/><path d="M19 12v7a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2v-7"/><path d="M7.5 8a2.5 2.5 0 0 1 0-5A4.8 8 0 0 1 12 8a4.8 8 0 0 1 4.5-5 2.5 2.5 0 0 1 0 5"/>',
      },
      {
        key: 'reviews',
        href: U('account/reviews.html'),
        label: 'Đánh giá đơn hàng',
        icon: '<path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/><polygon points="12 7 13.09 9.26 15.5 9.6 13.75 11.3 14.18 13.7 12 12.55 9.82 13.7 10.25 11.3 8.5 9.6 10.91 9.26 12 7" fill="currentColor" stroke="none"/>',
      },
      {
        key: 'wishlist',
        href: U('account/wishlist.html'),
        label: 'Sản phẩm yêu thích',
        icon: '<path d="M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z"/>',
      },
    ];

    return `
      <div class="member-tier-card">
        <div class="member-tier-top">
          <div>
            <span class="member-tier-pill">${esc(tier.name)}</span>
            <div class="member-tier-name">${esc(user ? user.fullName : 'Khách chưa đăng nhập')}</div>
          </div>
          <div class="member-tier-emblem" title="${esc(tier.name)}">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="#ffffff"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
          </div>
        </div>
        <div class="member-spend-box">
          <div class="member-spend-label">Chi tiêu trong kỳ</div>
          <div class="member-spend-val">${API.formatVND(totalSpent || 0)}</div>
          <div class="member-progress-track">
            <div class="member-progress-fill" style="width:${tier.pct}%;"></div>
            <span class="member-progress-dot">&#9733;</span>
          </div>
          <div class="member-spend-hint">${hintText}</div>
        </div>
      </div>

      <ul class="portal-nav">
        ${navItems
          .map(
            (it) => `
          <li>
            <a href="${it.href}" class="${activeKey === it.key ? 'active' : ''}">
              <span class="portal-nav-left">
                <svg class="portal-nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">${it.icon}</svg>
                <span>${it.label}</span>
              </span>
              <span class="portal-nav-chevron">&rsaquo;</span>
            </a>
          </li>`
          )
          .join('')}
      </ul>

      <div class="portal-contact-list">
        <div class="portal-contact-row">
          <span class="portal-nav-left">
            <svg class="portal-nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="2" y="4" width="20" height="16" rx="2"/><path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7"/></svg>
            <span>Email liên hệ</span>
          </span>
          <a href="javascript:void(0)" class="portal-contact-val">cskh@saltair.vn</a>
        </div>
        <div class="portal-contact-row">
          <span class="portal-nav-left">
            <svg class="portal-nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="12" r="10"/><line x1="2" y1="12" x2="22" y2="12"/><path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/></svg>
            <span>Website</span>
          </span>
          <a href="javascript:void(0)" class="portal-contact-val">https://saltair.vn</a>
        </div>
      </div>

      <a href="${U('index.html')}" class="portal-home-btn">Trở lại trang chủ</a>
      ${
        user
          ? '<button type="button" id="accountLogoutBtn" class="portal-logout-btn">Đăng xuất</button>'
          : `<a href="${U('auth/login.html')}" class="portal-logout-btn" style="text-align:center;color:#0072e5;border-color:#bfdbfe;">Đăng nhập ngay</a>`
      }`;
  }

  /* ==================== 1. PROFILE PAGE ==================== */
  async function initProfile() {
    if (document.body.dataset.page !== 'profile') return;
    const ctx = await initAccountShell('profile');
    if (!ctx) return;
    const user = ctx.user;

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
    const ctx = await initAccountShell('addresses');
    if (!ctx) return;

    const listEl = document.getElementById('addressList');
    const form = document.getElementById('addressForm');
    let addresses = [];

    function render() {
      if (!addresses.length) {
        listEl.innerHTML = emptyStateHtml('Bạn chưa lưu địa chỉ giao hàng nào');
        return;
      }
      listEl.innerHTML = `<div class="address-grid">${addresses
        .map(
          (a) => `
          <div class="address-item ${a.defaultAddress ? 'is-default' : ''}">
            <div>
              <div style="font-weight:700;font-size:14.5px;margin-bottom:4px;">
                ${esc(a.receiverName)} ${a.defaultAddress ? '<span class="address-badge">Mặc định</span>' : ''}
              </div>
              <div style="font-size:13px;color:#4b5563;margin-bottom:4px;">SĐT: ${esc(a.phone)}</div>
              <div style="font-size:13px;color:#374151;line-height:1.5;">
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
      try {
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
          // Vừa xóa đúng địa chỉ đang sửa thì làm trống form, nếu không lần lưu sau sẽ báo lỗi
          if (document.getElementById('addrId').value === delBtn.dataset.delAddr) {
            form.reset();
            document.getElementById('addrId').value = '0';
          }
          showBanner('accountNotice', 'Đã xóa địa chỉ.', 'success');
        }
      } catch (err) {
        showBanner('accountNotice', err.message, 'error');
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
    const ctx = await initAccountShell('wishlist');
    if (!ctx) return;

    const grid = document.getElementById('wishlistGrid');
    async function load() {
      const res = await API.get('/api/account/wishlist');
      const items = res.products || [];
      if (!items.length) {
        grid.innerHTML = emptyStateHtml('Bạn chưa có sản phẩm yêu thích nào');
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
      try {
        await API.del(`/api/account/wishlist?productId=${btn.dataset.removeWish}`);
        showBanner('accountNotice', 'Đã bỏ sản phẩm khỏi danh sách yêu thích.', 'success');
        await load();
      } catch (err) {
        showBanner('accountNotice', err.message, 'error');
      }
    });

    await load();
  }

  /* ==================== 4. ORDERS PAGE (MATCHING REFERENCE) ==================== */
  async function initOrders() {
    if (document.body.dataset.page !== 'orders') return;
    const ctx = await initAccountShell('orders');
    if (!ctx) return;

    const tabsEl = document.getElementById('orderStatusTabs');
    const listEl = document.getElementById('ordersList');
    const pagEl = document.getElementById('ordersPagination');
    const searchEl = document.getElementById('orderSearchInput');
    let currentStatus = '';
    let currentPage = 1;
    let cachedItems = [];
    let requestNo = 0;

    function renderItems() {
      const q = (searchEl?.value || '').trim().toLowerCase();
      const filtered = q
        ? cachedItems.filter(
            (o) =>
              (o.orderCode || '').toLowerCase().includes(q) ||
              (o.receiverName || '').toLowerCase().includes(q) ||
              (o.shippingAddress || '').toLowerCase().includes(q)
          )
        : cachedItems;

      if (!filtered.length) {
        listEl.innerHTML = emptyStateHtml('Bạn chưa có đơn hàng nào');
        return;
      }

      listEl.innerHTML = filtered
        .map(
          (o) => `
          <div class="order-card" data-order-code="${esc(o.orderCode)}">
            <div class="order-card-head">
              <div>
                <strong style="color:#0072e5;">#${esc(o.orderCode)}</strong>
                <span style="margin-left:10px;font-size:12.5px;color:#6b7280;">${fmtDate(o.createdAt)}</span>
              </div>
              <div style="display:flex;align-items:center;gap:10px;">
                <span class="order-status-pill st-${o.status}">${STATUS_LABELS[o.status] || o.status}</span>
                <strong style="color:#b91c1c;">${API.formatVND(o.totalAmount)}</strong>
              </div>
            </div>
            <div class="order-card-body">
              <div style="font-size:13px;color:#4b5563;margin-bottom:12px;">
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
    }

    async function load() {
      const mine = ++requestNo;
      let res;
      try {
        res = await API.get(`/api/orders?status=${encodeURIComponent(currentStatus)}&page=${currentPage}`);
      } catch (err) {
        showBanner('accountNotice', err.message, 'error');
        return;
      }
      // Bấm sang tab khác trong lúc chờ thì bỏ kết quả cũ
      if (mine !== requestNo) return;
      const page = res.page || { items: [], page: 1, totalPages: 1 };
      cachedItems = page.items || [];
      const counts = res.statusCounts || {};
      const totalAll =
        counts.ALL !== undefined
          ? Number(counts.ALL)
          : ['PENDING', 'SHIPPING', 'COMPLETED', 'CANCELLED'].reduce((a, k) => a + Number(counts[k] || 0), 0);

      const statuses = ['', 'PENDING', 'SHIPPING', 'COMPLETED', 'CANCELLED'];
      tabsEl.innerHTML = statuses
        .map((st) => {
          const label = st ? STATUS_LABELS[st] : 'Tất cả';
          const cnt = st ? counts[st] || 0 : totalAll;
          return `<button type="button" class="order-tab ${currentStatus === st ? 'active' : ''}" data-st="${st}">${label}${cnt ? ` (${cnt})` : ''}</button>`;
        })
        .join('');

      renderItems();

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

    searchEl?.addEventListener('input', renderItems);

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

  /* ==================== 5. LOYALTY / KHÁCH HÀNG THÂN THIẾT ==================== */
  async function initLoyalty() {
    if (document.body.dataset.page !== 'loyalty') return;
    const ctx = await initAccountShell('loyalty');
    if (!ctx) return;

    const tier = computeTier(ctx.totalSpent);
    const tierBox = document.getElementById('loyaltyTiersGrid');
    if (tierBox) {
      tierBox.innerHTML = TIERS.map(
        (t) => `
        <div class="loyalty-tier-item ${t.name === tier.name ? 'current' : ''}">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;">
            <strong style="color:#0b2052;font-size:15px;">${esc(t.name)}</strong>
            ${t.name === tier.name ? '<span class="address-badge">Hạng hiện tại</span>' : `<span style="font-size:12px;color:#6b7280;">Từ ${API.formatVND(t.min)}</span>`}
          </div>
          <p style="margin:0;font-size:13px;color:#4b5563;line-height:1.5;">${esc(t.perk)}</p>
        </div>`
      ).join('');
    }

    const vBox = document.getElementById('loyaltyVouchersList');
    if (vBox) {
      try {
        const home = await API.get('/api/home');
        const vouchers = home.vouchers || [];
        if (!vouchers.length) {
          vBox.innerHTML = emptyStateHtml('Hiện chưa có mã ưu đãi thành viên nào');
        } else {
          vBox.innerHTML = `<div class="address-grid">${vouchers
            .map((v) => {
              const disc = v.discountType === 'PERCENT' ? `Giảm ${v.discountValue}%` : `Giảm ${API.formatVND(v.discountValue)}`;
              return `
                <div class="address-item">
                  <div>
                    <div style="font-weight:700;color:#0072e5;font-size:15px;margin-bottom:4px;">${esc(v.code)} — ${disc}</div>
                    <div style="font-size:13px;color:#4b5563;">${esc(v.description || '')}</div>
                  </div>
                  <div>
                    <button type="button" class="btn-xs btn-xs--primary" data-copy-v="${esc(v.code)}">Sao chép mã</button>
                  </div>
                </div>`;
            })
            .join('')}</div>`;
          vBox.onclick = (e) => {
            const b = e.target.closest('[data-copy-v]');
            if (!b) return;
            navigator.clipboard?.writeText(b.dataset.copyV).catch(() => {});
            showBanner('accountNotice', `Đã sao chép mã ưu đãi: ${b.dataset.copyV}`, 'success');
          };
        }
      } catch (_) {}
    }
  }

  /* ==================== 6. ORDER REVIEWS / ĐÁNH GIÁ ĐƠN HÀNG ==================== */
  async function initAccountReviews() {
    if (document.body.dataset.page !== 'account-reviews') return;
    const ctx = await initAccountShell('reviews');
    if (!ctx) return;

    const root = document.getElementById('accountReviewsRoot');
    try {
      const res = await API.get('/api/orders?status=COMPLETED&page=1');
      const completedOrders = res.page?.items || [];
      if (!completedOrders.length) {
        root.innerHTML = emptyStateHtml('Bạn chưa có đơn hàng đã giao nào để đánh giá');
        return;
      }

      // Fetch item details for completed orders
      const details = await Promise.all(
        completedOrders.slice(0, 6).map((o) => API.get(`/api/orders/${encodeURIComponent(o.orderCode)}`).catch(() => null))
      );

      const items = [];
      for (const d of details) {
        const ord = d?.order;
        if (!ord || !ord.items) continue;
        for (const it of ord.items) {
          items.push({ ...it, orderCode: ord.orderCode, createdAt: ord.createdAt });
        }
      }

      if (!items.length) {
        root.innerHTML = emptyStateHtml('Bạn chưa có sản phẩm nào để đánh giá');
        return;
      }

      root.innerHTML = items
        .map(
          (it) => `
          <div class="order-card">
            <div class="order-card-head">
              <span>Đơn hàng <strong style="color:#0072e5;">#${esc(it.orderCode)}</strong></span>
              <span style="font-size:12.5px;color:#6b7280;">${fmtDate(it.createdAt)}</span>
            </div>
            <div class="order-card-body">
              <div class="order-item-row" style="padding:0;">
                <img src="${API.img(it.image)}" alt="${esc(it.productName)}" />
                <div style="flex:1;">
                  <div style="font-weight:700;font-size:14.5px;margin-bottom:3px;">${esc(it.productName)}</div>
                  <div style="font-size:12.5px;color:#6b7280;">${esc(it.colorName)} / ${esc(it.sizeName)} &times; ${it.quantity} — ${API.formatVND(it.lineTotal)}</div>
                </div>
                <div>
                  ${
                    it.productSlug
                      ? `<a href="${U('shop/product-detail.html?slug=' + encodeURIComponent(it.productSlug))}#tab-danhgia" class="btn-xs btn-xs--primary">${it.reviewed ? 'Sửa đánh giá' : 'Viết đánh giá'}</a>`
                      : `<span class="badge badge--green">Đã hoàn thành</span>`
                  }
                </div>
              </div>
            </div>
          </div>`
        )
        .join('');
    } catch (err) {
      root.innerHTML = emptyStateHtml(err.message || 'Không thể tải danh sách đánh giá');
    }
  }

  /* ==================== 7. VIETQR PAYMENT PAGE ==================== */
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
          const chk = await API.get(`/api/checkout/order?code=${encodeURIComponent(code)}`, { silent: true });
          // Đã trả tiền hoặc đơn bị hủy: tải lại trang để hiện đúng trạng thái và ngừng hỏi máy chủ
          if (chk.order?.paymentStatus === 'PAID' || chk.order?.status === 'CANCELLED') {
            clearInterval(poll);
            clearInterval(tick);
            window.location.reload();
          }
        } catch (_) {}
      }, 4000);

      document.getElementById('cancelPayBtn')?.addEventListener('click', async () => {
        if (!confirm('Hủy link thanh toán này?')) return;
        try {
          await API.post('/api/checkout/pay', { code, action: 'cancel' });
        } catch (err) {
          alert(err.message);
          return;
        }
        clearInterval(poll);
        clearInterval(tick);
        window.location.href = U('account/orders.html');
      });
    } catch (err) {
      root.innerHTML = `<div class="notice-banner show notice-banner--error">${esc(err.message)}</div><a href="${U('account/orders.html')}" class="btn btn-outline" style="display:inline-flex;padding:10px 18px;">Quay lại đơn hàng</a>`;
    }
  }

  /* ==================== 8. FORGOT / RESET PASSWORD ==================== */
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

  /* ==================== 9. BLOG LIST & DETAIL ==================== */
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
    initLoyalty();
    initAccountReviews();
    initOrderPay();
    initPasswordRecovery();
    initBlogs();
  });
})();

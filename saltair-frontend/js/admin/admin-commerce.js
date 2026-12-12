/**
 * Admin Commerce Module: Dashboard, Orders, Order Detail, Vouchers
 */
(function () {
  'use strict';

  const API = window.SaltairAPI;
  const UI = window.AdminUI;
  if (!API || !UI) return;

  /* ==================== 1. DASHBOARD ==================== */
  async function initDashboard() {
    if (document.body.dataset.adminPage !== 'dashboard') return;
    const ctx = await UI.init('dashboard');
    if (!ctx.ready) return;

    const fromInput = document.getElementById('dashFrom');
    const toInput = document.getElementById('dashTo');

    async function load() {
      const q = new URLSearchParams();
      if (fromInput?.value) q.set('from', fromInput.value);
      if (toInput?.value) q.set('to', toInput.value);
      const data = await API.get(`/api/admin/dashboard?${q.toString()}`);
      if (fromInput && !fromInput.value) fromInput.value = data.from || '';
      if (toInput && !toInput.value) toInput.value = data.to || '';

      const st = data.stats || {};
      document.getElementById('kpiRevenue').textContent = UI.fmtMoney(st.totalRevenue);
      document.getElementById('kpiOrders').textContent = st.totalOrders ?? 0;
      document.getElementById('kpiPending').textContent = st.pendingOrders ?? 0;
      document.getElementById('kpiCustomers').textContent = st.totalCustomers ?? 0;

      // Daily revenue chart
      const chartEl = document.getElementById('revChart');
      const days = st.revenueByDay || [];
      const maxVal = Math.max(1, ...days.map((d) => Number(d.value || 0)));
      chartEl.innerHTML = days.length
        ? days
            .map((d) => {
              const pct = Math.max(3, Math.round((Number(d.value || 0) / maxVal) * 100));
              return `
                <div class="rev-bar-col" title="${UI.esc(d.label)}: ${UI.fmtMoney(d.value)}">
                  <div class="rev-bar" style="height:${pct}%;"></div>
                  <span class="rev-bar-lbl">${UI.esc(d.label)}</span>
                </div>`;
            })
            .join('')
        : '<p style="color:#6b7280;">Chưa có dữ liệu doanh thu trong khoảng thời gian này.</p>';

      // Status breakdown
      const statusBox = document.getElementById('dashStatusBreakdown');
      const bySt = st.ordersByStatus || {};
      statusBox.innerHTML = Object.entries(UI.ORDER_STATUS_META)
        .map(
          ([k, m]) => `
          <div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid #f1f5f9;">
            <span><span class="badge ${m.cls}">${m.label}</span></span>
            <strong>${bySt[k] || 0} đơn</strong>
          </div>`
        )
        .join('');

      // Top 5 best sellers (stats.topProducts: không tính đơn đã hủy, xếp theo số lượng bán)
      const topBody = document.getElementById('dashTopProducts');
      const top = st.topProducts || [];
      if (topBody) {
        topBody.innerHTML = top.length
          ? top
              .map(
                (p, i) => `
              <tr>
                <td style="font-weight:700;color:#0b2052;">${i + 1}</td>
                <td>
                  <div style="display:flex;align-items:center;gap:12px;">
                    <img src="${UI.img(p.imageThumb || p.image)}" class="adm-thumb" alt="" />
                    <a href="product-form.html?id=${p.id}" style="color:#0b2052;font-weight:600;">${UI.esc(p.name)}</a>
                  </div>
                </td>
                <td>${UI.esc(p.categoryName || '—')}</td>
                <td style="text-align:right;">${UI.fmtMoney(p.price)}</td>
                <td style="text-align:right;font-weight:700;">${p.soldCount ?? 0}</td>
              </tr>`
              )
              .join('')
          : '<tr><td colspan="5" style="color:#6b7280;">Chưa có sản phẩm nào được bán trong khoảng thời gian này.</td></tr>';
      }

      // Latest orders
      const latestBody = document.getElementById('dashLatestOrders');
      const latest = data.latestOrders || [];
      latestBody.innerHTML = latest.length
        ? latest
            .map(
              (o) => `
              <tr>
                <td><a href="order-detail.html?code=${encodeURIComponent(o.orderCode)}" style="color:#0b2052;font-weight:700;">#${UI.esc(o.orderCode)}</a></td>
                <td>${UI.esc(o.receiverName || o.customerName)}</td>
                <td>${UI.statusBadge(o.status)}</td>
                <td style="text-align:right;font-weight:700;">${UI.fmtMoney(o.totalAmount)}</td>
              </tr>`
            )
            .join('')
        : '<tr><td colspan="4" style="color:#6b7280;">Chưa có đơn hàng nào.</td></tr>';

      // Lowest stock
      const stockBody = document.getElementById('dashLowestStock');
      const low = data.lowestStock || [];
      stockBody.innerHTML = low.length
        ? low
            .map(
              (p) => `
              <tr>
                <td><a href="product-form.html?id=${p.id}" style="color:#0b2052;font-weight:600;">${UI.esc(p.name)}</a></td>
                <td>${UI.esc(p.categoryName || '')}</td>
                <td style="text-align:right;"><span class="badge ${p.stockTotal <= 5 ? 'badge--red' : 'badge--yellow'}">${p.stockTotal ?? 0}</span></td>
              </tr>`
            )
            .join('')
        : '<tr><td colspan="3" style="color:#6b7280;">Tồn kho ổn định.</td></tr>';
    }

    document.getElementById('dashFilterForm')?.addEventListener('submit', (e) => {
      e.preventDefault();
      load();
    });

    await load();
  }

  /* ==================== 2. ORDERS LIST ==================== */
  async function initOrders() {
    if (document.body.dataset.adminPage !== 'orders') return;
    const ctx = await UI.init('orders');
    if (!ctx.ready) return;

    const state = { q: '', status: '', payment: '', page: 1 };
    const tabsEl = document.getElementById('admOrderTabs');
    const tbody = document.getElementById('admOrdersBody');
    const pagEl = document.getElementById('admOrdersPag');

    async function load() {
      const qs = new URLSearchParams({
        q: state.q,
        status: state.status,
        payment: state.payment,
        page: String(state.page),
      });
      const res = await API.get(`/api/admin/orders?${qs.toString()}`);
      const page = res.page || { items: [], page: 1, totalPages: 1 };
      const counts = res.statusCounts || {};
      const allCnt =
        counts.ALL !== undefined
          ? Number(counts.ALL)
          : ['PENDING', 'SHIPPING', 'COMPLETED', 'CANCELLED'].reduce((a, k) => a + Number(counts[k] || 0), 0);

      const keys = ['', 'PENDING', 'SHIPPING', 'COMPLETED', 'CANCELLED'];
      tabsEl.innerHTML = keys
        .map((k) => {
          const lbl = k ? UI.ORDER_STATUS_META[k].label : 'Tất cả';
          const cnt = k ? counts[k] || 0 : allCnt;
          return `<button type="button" class="adm-tab ${state.status === k ? 'active' : ''}" data-st="${k}">${lbl} (${cnt})</button>`;
        })
        .join('');

      tbody.innerHTML = page.items.length
        ? page.items
            .map(
              (o) => `
              <tr>
                <td><a href="order-detail.html?code=${encodeURIComponent(o.orderCode)}" style="color:#0b2052;font-weight:700;">#${UI.esc(o.orderCode)}</a></td>
                <td>
                  <div style="font-weight:600;">${UI.esc(o.receiverName)}</div>
                  <div style="font-size:12px;color:#6b7280;">${UI.esc(o.receiverPhone)}</div>
                </td>
                <td>${UI.esc(o.paymentMethod)}<br />${UI.paymentBadge(o.paymentStatus)}</td>
                <td>${UI.statusBadge(o.status)}</td>
                <td style="font-weight:700;color:#b91c1c;">${UI.fmtMoney(o.totalAmount)}</td>
                <td style="font-size:12.5px;color:#6b7280;">${UI.fmtDate(o.createdAt)}</td>
                <td><a href="order-detail.html?code=${encodeURIComponent(o.orderCode)}" class="adm-btn adm-btn--sm">Chi tiết</a></td>
              </tr>`
            )
            .join('')
        : '<tr><td colspan="7" style="color:#6b7280;text-align:center;padding:24px;">Không có đơn hàng nào khớp bộ lọc.</td></tr>';

      UI.renderPagination(pagEl, page, (pg) => {
        state.page = pg;
        load();
      });
    }

    tabsEl?.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-st]');
      if (!btn) return;
      state.status = btn.dataset.st;
      state.page = 1;
      load();
    });

    document.getElementById('admOrderFilterForm')?.addEventListener('submit', (e) => {
      e.preventDefault();
      state.q = document.getElementById('ordSearchQ').value.trim();
      state.payment = document.getElementById('ordPaymentFilter').value;
      state.page = 1;
      load();
    });

    await load();
  }

  /* ==================== 3. ORDER DETAIL ==================== */
  async function initOrderDetail() {
    if (document.body.dataset.adminPage !== 'order-detail') return;
    const ctx = await UI.init('orders');
    if (!ctx.ready) return;

    const code = new URLSearchParams(window.location.search).get('code');
    const root = document.getElementById('admOrderDetailRoot');
    if (!code) {
      root.innerHTML = '<p style="color:#dc2626;">Thiếu mã đơn hàng (?code=...).</p>';
      return;
    }

    async function load() {
      const res = await API.get(`/api/admin/orders/${encodeURIComponent(code)}`);
      const o = res.order;
      document.getElementById('ordDetailHeading').textContent = `Đơn hàng #${o.orderCode}`;

      const nextOptions = ['PENDING', 'SHIPPING', 'COMPLETED']
        .map((st) => `<option value="${st}" ${o.status === st ? 'selected' : ''}>${UI.ORDER_STATUS_META[st].label}</option>`)
        .join('');

      root.innerHTML = `
        <div class="grid-2">
          <div class="adm-card">
            <h3 class="adm-card-title" style="margin-bottom:14px;">Thông tin giao hàng &amp; Khách hàng</h3>
            <p><strong>Người nhận:</strong> ${UI.esc(o.receiverName)}</p>
            <p><strong>Số điện thoại:</strong> ${UI.esc(o.receiverPhone)}</p>
            <p><strong>Địa chỉ:</strong> ${UI.esc(o.shippingAddress)}</p>
            <p><strong>Khách đặt:</strong> ${UI.esc(o.customerName || '—')} (${UI.esc(o.customerEmail || '—')})</p>
            <p><strong>Ghi chú:</strong> ${UI.esc(o.note || 'Không có')}</p>
            <p><strong>Ngày tạo:</strong> ${UI.fmtDate(o.createdAt)}</p>
            ${o.cancelReason ? `<p style="color:#dc2626;"><strong>Lý do hủy:</strong> ${UI.esc(o.cancelReason)} (${UI.esc(o.cancelledBy || '')})</p>` : ''}
          </div>

          <div class="adm-card">
            <h3 class="adm-card-title" style="margin-bottom:14px;">Trạng thái &amp; Thanh toán</h3>
            <p><strong>Trạng thái đơn:</strong> ${UI.statusBadge(o.status)}</p>
            <p><strong>Thanh toán:</strong> ${UI.esc(o.paymentMethod)} — ${UI.paymentBadge(o.paymentStatus)}</p>
            <p><strong>Tạm tính:</strong> ${UI.fmtMoney(o.subtotal)}</p>
            <p><strong>Giảm giá ${o.voucherCode ? '(' + UI.esc(o.voucherCode) + ')' : ''}:</strong> -${UI.fmtMoney(o.discountAmount)}</p>
            <p><strong>Phí vận chuyển:</strong> ${UI.fmtMoney(o.shippingFee)}</p>
            <p style="font-size:17px;"><strong>Tổng cộng:</strong> <span style="color:#b91c1c;font-weight:700;">${UI.fmtMoney(o.totalAmount)}</span></p>
            ${
              o.status !== 'CANCELLED' && o.status !== 'COMPLETED'
                ? `
                <div style="margin-top:16px;padding-top:14px;border-top:1px solid #e5e7eb;display:flex;flex-wrap:wrap;gap:10px;align-items:center;">
                  <select id="nextStatusSel" class="adm-select">${nextOptions}</select>
                  <button type="button" id="updateStatusBtn" class="adm-btn adm-btn--primary">Cập nhật trạng thái</button>
                  <button type="button" id="adminCancelBtn" class="adm-btn adm-btn--danger">Hủy đơn</button>
                </div>`
                : ''
            }
          </div>
        </div>

        <div class="adm-card">
          <h3 class="adm-card-title" style="margin-bottom:14px;">Danh sách sản phẩm (${(o.items || []).length})</h3>
          <div class="adm-table-wrap">
            <table class="adm-table">
              <thead><tr><th>Sản phẩm</th><th>Phân loại</th><th>Đơn giá</th><th>SL</th><th style="text-align:right;">Thành tiền</th></tr></thead>
              <tbody>
                ${(o.items || [])
                  .map(
                    (it) => `
                    <tr>
                      <td>
                        <div style="display:flex;align-items:center;gap:12px;">
                          <img src="${UI.img(it.image)}" class="adm-thumb" alt="" />
                          <strong>${UI.esc(it.productName)}</strong>
                        </div>
                      </td>
                      <td>${UI.esc(it.colorName)} / ${UI.esc(it.sizeName)}</td>
                      <td>${UI.fmtMoney(it.unitPrice)}</td>
                      <td>${it.quantity}</td>
                      <td style="text-align:right;font-weight:700;">${UI.fmtMoney(it.lineTotal)}</td>
                    </tr>`
                  )
                  .join('')}
              </tbody>
            </table>
          </div>
        </div>`;

      document.getElementById('updateStatusBtn')?.addEventListener('click', async () => {
        try {
          const st = document.getElementById('nextStatusSel').value;
          const r = await API.post(`/api/admin/orders/${encodeURIComponent(code)}/status`, { status: st });
          UI.toast(r.message || 'Đã cập nhật trạng thái.');
          await load();
        } catch (err) {
          alert(err.message);
        }
      });

      document.getElementById('adminCancelBtn')?.addEventListener('click', async () => {
        const reason = prompt('Nhập lý do hủy đơn hàng:', 'Hết hàng / Khách yêu cầu hủy');
        if (reason === null) return;
        try {
          const r = await API.post(`/api/admin/orders/${encodeURIComponent(code)}/cancel`, { reason });
          UI.toast(r.message || 'Đã hủy đơn hàng.');
          await load();
        } catch (err) {
          alert(err.message);
        }
      });
    }

    await load();
  }

  /* ==================== 4. VOUCHERS ==================== */
  async function initVouchers() {
    if (document.body.dataset.adminPage !== 'vouchers') return;
    const ctx = await UI.init('vouchers');
    if (!ctx.ready) return;

    const tbody = document.getElementById('admVouchersBody');
    const modal = document.getElementById('voucherModal');
    const form = document.getElementById('voucherForm');
    const catSel = document.getElementById('vCategoryId');
    let vouchers = [];

    function render() {
      tbody.innerHTML = vouchers.length
        ? vouchers
            .map((v) => {
              const disc = v.discountType === 'PERCENT' ? `${v.discountValue}%` : UI.fmtMoney(v.discountValue);
              return `
                <tr>
                  <td><strong style="color:#0b2052;">${UI.esc(v.code)}</strong><div style="font-size:12px;color:#6b7280;">${UI.esc(v.description || '')}</div></td>
                  <td><strong>${disc}</strong>${v.maxDiscount ? `<div style="font-size:12px;color:#6b7280;">Tối đa ${UI.fmtMoney(v.maxDiscount)}</div>` : ''}</td>
                  <td>Đơn từ ${UI.fmtMoney(v.minOrderAmount)}</td>
                  <td>${v.usedCount ?? 0} / ${v.usageLimit || '∞'}</td>
                  <td style="font-size:12.5px;">${UI.fmtDateOnly(v.startDate)} &rarr; ${UI.fmtDateOnly(v.endDate)}</td>
                  <td><span class="badge ${v.active ? 'badge--green' : 'badge--gray'}">${v.active ? 'Đang bật' : 'Tạm tắt'}</span></td>
                  <td>
                    <div style="display:flex;gap:6px;">
                      <button type="button" class="adm-btn adm-btn--sm" data-edit-v="${v.id}">Sửa</button>
                      <button type="button" class="adm-btn adm-btn--sm" data-toggle-v="${v.id}">${v.active ? 'Tắt' : 'Bật'}</button>
                      <button type="button" class="adm-btn adm-btn--sm adm-btn--danger" data-del-v="${v.id}">Xóa</button>
                    </div>
                  </td>
                </tr>`;
            })
            .join('')
        : '<tr><td colspan="7" style="text-align:center;color:#6b7280;padding:24px;">Chưa có mã giảm giá nào.</td></tr>';
    }

    async function load() {
      const res = await API.get('/api/admin/vouchers');
      vouchers = res.vouchers || [];
      if (catSel) {
        catSel.innerHTML =
          '<option value="">Tất cả danh mục</option>' +
          (res.categories || []).map((c) => `<option value="${c.id}">${UI.esc(c.name)}</option>`).join('');
      }
      render();
    }

    document.getElementById('openVoucherModalBtn')?.addEventListener('click', () => {
      form.reset();
      document.getElementById('vId').value = '0';
      document.getElementById('vActive').checked = true;
      modal.classList.add('open');
    });

    document.querySelectorAll('[data-close-modal]').forEach((b) =>
      b.addEventListener('click', () => modal.classList.remove('open'))
    );

    tbody?.addEventListener('click', async (e) => {
      const editBtn = e.target.closest('[data-edit-v]');
      const togBtn = e.target.closest('[data-toggle-v]');
      const delBtn = e.target.closest('[data-del-v]');
      try {
        if (editBtn) {
          const v = vouchers.find((x) => x.id === Number(editBtn.dataset.editV));
          if (!v) return;
          document.getElementById('vId').value = v.id;
          document.getElementById('vCode').value = v.code || '';
          document.getElementById('vDesc').value = v.description || '';
          document.getElementById('vType').value = v.discountType || 'AMOUNT';
          document.getElementById('vValue').value = v.discountValue ?? 0;
          document.getElementById('vMaxDiscount').value = v.maxDiscount ?? '';
          document.getElementById('vMinOrder').value = v.minOrderAmount ?? 0;
          document.getElementById('vCategoryId').value = v.categoryId ?? '';
          document.getElementById('vStartDate').value = UI.fmtDateOnly(v.startDate);
          document.getElementById('vEndDate').value = UI.fmtDateOnly(v.endDate);
          document.getElementById('vUsageLimit').value = v.usageLimit ?? 0;
          document.getElementById('vPerUserLimit').value = v.perUserLimit ?? 1;
          document.getElementById('vActive').checked = Boolean(v.active);
          modal.classList.add('open');
        } else if (togBtn) {
          const res = await API.post(`/api/admin/vouchers/${togBtn.dataset.toggleV}/toggle`, {});
          vouchers = res.vouchers || vouchers;
          render();
          UI.toast('Đã cập nhật trạng thái voucher.');
        } else if (delBtn) {
          if (!confirm('Xóa mã giảm giá này?')) return;
          const res = await API.del(`/api/admin/vouchers/${delBtn.dataset.delV}`);
          vouchers = res.vouchers || [];
          render();
          UI.toast('Đã xóa mã giảm giá.');
        }
      } catch (err) {
        alert(err.message);
      }
    });

    form?.addEventListener('submit', async (e) => {
      e.preventDefault();
      try {
        const res = await API.post('/api/admin/vouchers', {
          id: Number(document.getElementById('vId').value || 0),
          code: document.getElementById('vCode').value.trim(),
          description: document.getElementById('vDesc').value.trim(),
          discountType: document.getElementById('vType').value,
          discountValue: Number(document.getElementById('vValue').value || 0),
          maxDiscount: document.getElementById('vMaxDiscount').value.trim(),
          minOrderAmount: Number(document.getElementById('vMinOrder').value || 0),
          categoryId: document.getElementById('vCategoryId').value,
          startDate: document.getElementById('vStartDate').value,
          endDate: document.getElementById('vEndDate').value,
          usageLimit: Number(document.getElementById('vUsageLimit').value || 0),
          perUserLimit: Number(document.getElementById('vPerUserLimit').value || 1),
          active: document.getElementById('vActive').checked,
        });
        vouchers = res.vouchers || [];
        render();
        modal.classList.remove('open');
        UI.toast(res.message || 'Đã lưu mã giảm giá.');
      } catch (err) {
        alert(err.message);
      }
    });

    await load();
  }

  document.addEventListener('DOMContentLoaded', () => {
    initDashboard();
    initOrders();
    initOrderDetail();
    initVouchers();
  });
})();

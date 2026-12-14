/**
 * Admin Commerce Module: Dashboard, Orders, Order Detail, Vouchers
 */
(function () {
  'use strict';

  const API = window.SaltairAPI;
  const UI = window.AdminUI;
  if (!API || !UI) return;

  /* ==================== 1. DASHBOARD ==================== */
  const dashCharts = {};

  function destroyChart(key) {
    if (dashCharts[key]) {
      dashCharts[key].destroy();
      delete dashCharts[key];
    }
  }

  function fmtShortMoney(val) {
    const n = Number(val || 0);
    if (n >= 1_000_000_000) return (n / 1_000_000_000).toFixed(1).replace(/\.0$/, '') + ' tỷ';
    if (n >= 1_000_000) return (n / 1_000_000).toFixed(1).replace(/\.0$/, '') + ' tr';
    if (n >= 1_000) return Math.round(n / 1_000) + 'k';
    return String(n);
  }

  function renderTrendBadge(elId, current, previous) {
    const el = document.getElementById(elId);
    if (!el) return;
    const cur = Number(current || 0);
    const prev = Number(previous || 0);
    if (prev <= 0) {
      el.className = 'kpi-trend ' + (cur > 0 ? 'kpi-trend--up' : 'kpi-trend--flat');
      el.textContent = cur > 0 ? '↑ Mới' : '— 0%';
      return;
    }
    const pct = Math.round(((cur - prev) / prev) * 1000) / 10;
    if (pct > 0) {
      el.className = 'kpi-trend kpi-trend--up';
      el.textContent = `↑ +${pct}%`;
    } else if (pct < 0) {
      el.className = 'kpi-trend kpi-trend--down';
      el.textContent = `↓ ${pct}%`;
    } else {
      el.className = 'kpi-trend kpi-trend--flat';
      el.textContent = '0%';
    }
  }

  function toIsoDate(d) {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  async function initDashboard() {
    if (document.body.dataset.adminPage !== 'dashboard') return;
    const ctx = await UI.init('dashboard');
    if (!ctx.ready) return;

    if (window.Chart) {
      window.Chart.defaults.font.family = "'Montserrat', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif";
      window.Chart.defaults.font.size = 11.5;
      window.Chart.defaults.color = '#475569';
    }

    const fromInput = document.getElementById('dashFrom');
    const toInput = document.getElementById('dashTo');
    const presetBtns = document.querySelectorAll('#dashPresets .dash-preset-btn');

    const PALETTE = [
      '#0b2052', '#2563eb', '#059669', '#d97706', '#7c3aed',
      '#0d9488', '#e11d48', '#4f46e5', '#0284c7', '#ea580c',
    ];

    async function load() {
      const q = new URLSearchParams();
      if (fromInput?.value) q.set('from', fromInput.value);
      if (toInput?.value) q.set('to', toInput.value);
      const data = await API.get(`/api/admin/dashboard?${q.toString()}`);
      if (fromInput && !fromInput.value) fromInput.value = data.from || '';
      if (toInput && !toInput.value) toInput.value = data.to || '';

      const st = data.stats || {};

      // 8 KPI cards
      document.getElementById('kpiRevenue').textContent = UI.fmtMoney(st.totalRevenue);
      document.getElementById('kpiOrders').textContent = (st.totalOrders ?? 0).toLocaleString('vi-VN');
      document.getElementById('kpiAov').textContent = UI.fmtMoney(st.avgOrderValue);
      document.getElementById('kpiCompletionRate').textContent = `${st.completionRate ?? 0}% HT`;
      document.getElementById('kpiPending').textContent = (st.pendingOrders ?? 0).toLocaleString('vi-VN');
      document.getElementById('kpiCustomers').textContent = (st.totalCustomers ?? 0).toLocaleString('vi-VN');
      document.getElementById('kpiNewCustomers').textContent = `+${st.newCustomers ?? 0} mới`;
      document.getElementById('kpiItemsSold').textContent = (st.totalItemsSold ?? 0).toLocaleString('vi-VN');
      document.getElementById('kpiAvgRating').textContent = `${Number(st.avgRating || 0).toFixed(1)} ★`;
      document.getElementById('kpiReviewsCount').textContent = `${st.totalReviews ?? 0} đánh giá`;
      document.getElementById('kpiPrevRevenue').textContent = UI.fmtMoney(st.previousRevenue);
      document.getElementById('kpiPrevOrdersSub').textContent = `${st.previousOrders ?? 0} đơn hàng kỳ trước`;

      renderTrendBadge('kpiRevenueTrend', st.totalRevenue, st.previousRevenue);
      renderTrendBadge('kpiOrdersTrend', st.totalOrders, st.previousOrders);

      // Status breakdown (hỗ trợ cả ordersByStatusCode lẫn ordersByStatus nhãn tiếng Việt)
      const byCode = st.ordersByStatusCode || {};
      const byLabel = st.ordersByStatus || {};
      const statusEntries = Object.entries(UI.ORDER_STATUS_META).map(([code, meta]) => {
        const count = Number(byCode[code] ?? byLabel[meta.label] ?? byLabel[code] ?? 0);
        return { code, label: meta.label, cls: meta.cls, count };
      });
      const totalStatusOrders = statusEntries.reduce((a, b) => a + b.count, 0);

      const statusBox = document.getElementById('dashStatusBreakdown');
      if (statusBox) {
        statusBox.innerHTML = statusEntries
          .map((item) => {
            const pct = totalStatusOrders > 0 ? Math.round((item.count / totalStatusOrders) * 100) : 0;
            return `
              <div class="status-mini-item">
                <span class="badge ${item.cls}">${item.label}</span>
                <strong>${item.count} <span style="color:#6b7280;font-weight:500;">(${pct}%)</span></strong>
              </div>`;
          })
          .join('');
      }

      if (window.Chart) {
        // 1. Combo Area Line + Bar Chart: Doanh thu & Số đơn theo ngày
        const daily = st.revenueByDay || [];
        destroyChart('dailyCombo');
        const dailyCanvas = document.getElementById('chartDailyCombo');
        if (dailyCanvas) {
          const gCtx = dailyCanvas.getContext('2d');
          const grad = gCtx.createLinearGradient(0, 0, 0, 300);
          grad.addColorStop(0, 'rgba(11, 32, 82, 0.28)');
          grad.addColorStop(1, 'rgba(11, 32, 82, 0.01)');

          dashCharts.dailyCombo = new window.Chart(gCtx, {
            data: {
              labels: daily.map((d) => d.label),
              datasets: [
                {
                  type: 'line',
                  label: 'Doanh thu (VNĐ)',
                  data: daily.map((d) => Number(d.value || 0)),
                  yAxisID: 'y',
                  borderColor: '#0b2052',
                  backgroundColor: grad,
                  fill: true,
                  tension: 0.35,
                  borderWidth: 2.5,
                  pointRadius: daily.length > 45 ? 0 : 3,
                  pointHoverRadius: 5,
                  pointBackgroundColor: '#0b2052',
                  order: 1,
                },
                {
                  type: 'bar',
                  label: 'Số đơn hàng',
                  data: daily.map((d) => Number(d.orders || 0)),
                  yAxisID: 'y1',
                  backgroundColor: 'rgba(59, 130, 246, 0.28)',
                  hoverBackgroundColor: 'rgba(59, 130, 246, 0.55)',
                  borderColor: 'rgba(59, 130, 246, 0.65)',
                  borderWidth: 1,
                  borderRadius: 4,
                  maxBarThickness: 22,
                  order: 2,
                },
              ],
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              interaction: { mode: 'index', intersect: false },
              plugins: {
                legend: { position: 'top', align: 'end' },
                tooltip: {
                  callbacks: {
                    label: (c) =>
                      c.dataset.yAxisID === 'y'
                        ? ` Doanh thu: ${UI.fmtMoney(c.parsed.y)}`
                        : ` Số đơn: ${c.parsed.y} đơn`,
                  },
                },
              },
              scales: {
                x: { grid: { display: false }, ticks: { maxTicksLimit: window.innerWidth < 640 ? 6 : 12 } },
                y: {
                  position: 'left',
                  beginAtZero: true,
                  grid: { color: '#f1f5f9' },
                  ticks: { callback: (v) => fmtShortMoney(v) },
                },
                y1: {
                  position: 'right',
                  beginAtZero: true,
                  grid: { drawOnChartArea: false },
                  ticks: { precision: 0, callback: (v) => v + ' đơn' },
                },
              },
            },
          });
        }

        // 2. Doughnut Chart: Tỷ trọng trạng thái đơn hàng
        destroyChart('statusDoughnut');
        const statusCanvas = document.getElementById('chartStatusDoughnut');
        if (statusCanvas) {
          dashCharts.statusDoughnut = new window.Chart(statusCanvas, {
            type: 'doughnut',
            data: {
              labels: statusEntries.map((s) => s.label),
              datasets: [
                {
                  data: statusEntries.map((s) => s.count),
                  backgroundColor: ['#f59e0b', '#3b82f6', '#10b981', '#ef4444'],
                  borderWidth: 2,
                  borderColor: '#ffffff',
                  hoverOffset: 8,
                },
              ],
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              cutout: '64%',
              plugins: {
                legend: { display: false },
                tooltip: {
                  callbacks: {
                    label: (c) => {
                      const pct = totalStatusOrders > 0 ? Math.round((c.parsed / totalStatusOrders) * 100) : 0;
                      return ` ${c.label}: ${c.parsed} đơn (${pct}%)`;
                    },
                  },
                },
              },
            },
          });
        }

        // 3. Monthly Trend (Grouped Bar + Line): 6 tháng gần nhất
        const monthly = st.monthlyTrend || [];
        destroyChart('monthlyTrend');
        const monthlyCanvas = document.getElementById('chartMonthlyTrend');
        if (monthlyCanvas) {
          dashCharts.monthlyTrend = new window.Chart(monthlyCanvas, {
            data: {
              labels: monthly.map((m) => 'Tháng ' + m.label),
              datasets: [
                {
                  type: 'bar',
                  label: 'Doanh thu (VNĐ)',
                  data: monthly.map((m) => Number(m.value || 0)),
                  yAxisID: 'y',
                  backgroundColor: 'rgba(11, 32, 82, 0.85)',
                  hoverBackgroundColor: '#1d4ed8',
                  borderRadius: 6,
                  maxBarThickness: 38,
                  order: 2,
                },
                {
                  type: 'line',
                  label: 'Số đơn hàng',
                  data: monthly.map((m) => Number(m.count || 0)),
                  yAxisID: 'y1',
                  borderColor: '#f59e0b',
                  backgroundColor: '#f59e0b',
                  tension: 0.35,
                  borderWidth: 2.5,
                  pointRadius: 4,
                  order: 1,
                },
              ],
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              interaction: { mode: 'index', intersect: false },
              plugins: {
                legend: { position: 'top', align: 'end' },
                tooltip: {
                  callbacks: {
                    label: (c) =>
                      c.dataset.yAxisID === 'y'
                        ? ` Doanh thu: ${UI.fmtMoney(c.parsed.y)}`
                        : ` Tổng đơn: ${c.parsed.y} đơn`,
                  },
                },
              },
              scales: {
                x: { grid: { display: false } },
                y: {
                  position: 'left',
                  beginAtZero: true,
                  grid: { color: '#f1f5f9' },
                  ticks: { callback: (v) => fmtShortMoney(v) },
                },
                y1: {
                  position: 'right',
                  beginAtZero: true,
                  grid: { drawOnChartArea: false },
                  ticks: { precision: 0 },
                },
              },
            },
          });
        }

        // 4. Horizontal Bar Chart: Doanh thu theo Danh mục
        const cats = st.revenueByCategory || [];
        destroyChart('categoryBar');
        const catCanvas = document.getElementById('chartCategoryBar');
        if (catCanvas) {
          dashCharts.categoryBar = new window.Chart(catCanvas, {
            type: 'bar',
            data: {
              labels: cats.map((c) => c.label),
              datasets: [
                {
                  label: 'Doanh thu',
                  data: cats.map((c) => Number(c.value || 0)),
                  backgroundColor: cats.map((_, i) => PALETTE[i % PALETTE.length]),
                  borderRadius: 6,
                  maxBarThickness: 26,
                },
              ],
            },
            options: {
              indexAxis: 'y',
              responsive: true,
              maintainAspectRatio: false,
              plugins: {
                legend: { display: false },
                tooltip: {
                  callbacks: {
                    label: (c) => {
                      const item = cats[c.dataIndex];
                      return ` ${UI.fmtMoney(c.parsed.x)} (${item?.count ?? 0} sản phẩm)`;
                    },
                  },
                },
              },
              scales: {
                x: {
                  beginAtZero: true,
                  grid: { color: '#f1f5f9' },
                  ticks: { callback: (v) => fmtShortMoney(v) },
                },
                y: { grid: { display: false } },
              },
            },
          });
        }

        // 5. Pie Chart: Phương thức thanh toán
        const payStats = st.paymentMethodStats || [];
        const totalPayOrders = payStats.reduce((a, b) => a + Number(b.count || 0), 0);
        destroyChart('paymentPie');
        const payCanvas = document.getElementById('chartPaymentPie');
        if (payCanvas) {
          dashCharts.paymentPie = new window.Chart(payCanvas, {
            type: 'pie',
            data: {
              labels: payStats.map((p) => p.label),
              datasets: [
                {
                  data: payStats.map((p) => Number(p.count || 0)),
                  backgroundColor: ['#0b2052', '#10b981', '#f59e0b'],
                  borderWidth: 2,
                  borderColor: '#ffffff',
                  hoverOffset: 6,
                },
              ],
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              plugins: {
                legend: { position: 'bottom' },
                tooltip: {
                  callbacks: {
                    label: (c) => {
                      const item = payStats[c.dataIndex];
                      const pct = totalPayOrders > 0 ? Math.round((c.parsed / totalPayOrders) * 100) : 0;
                      return ` ${c.label}: ${c.parsed} đơn (${pct}%) — ${UI.fmtMoney(item?.value)}`;
                    },
                  },
                },
              },
            },
          });
        }
        const paySumEl = document.getElementById('dashPaymentSummary');
        if (paySumEl) {
          paySumEl.innerHTML = payStats
            .map((p) => {
              const pct = totalPayOrders > 0 ? Math.round((Number(p.count || 0) / totalPayOrders) * 100) : 0;
              return `
                <div class="payment-summary-row">
                  <span>${UI.esc(p.label)} (${pct}%)</span>
                  <strong>${UI.fmtMoney(p.value)}</strong>
                </div>`;
            })
            .join('');
        }

        // 6. Polar Area Chart: Phân bố Kích cỡ (Size)
        const sizes = st.sizeDistribution || [];
        destroyChart('sizePolar');
        const sizeCanvas = document.getElementById('chartSizePolar');
        if (sizeCanvas) {
          dashCharts.sizePolar = new window.Chart(sizeCanvas, {
            type: 'polarArea',
            data: {
              labels: sizes.map((s) => 'Size ' + s.label),
              datasets: [
                {
                  data: sizes.map((s) => Number(s.count || 0)),
                  backgroundColor: [
                    'rgba(11, 32, 82, 0.78)',
                    'rgba(37, 99, 235, 0.75)',
                    'rgba(5, 150, 105, 0.75)',
                    'rgba(217, 119, 6, 0.75)',
                    'rgba(124, 58, 237, 0.75)',
                    'rgba(13, 148, 136, 0.75)',
                    'rgba(225, 29, 72, 0.75)',
                    'rgba(79, 70, 229, 0.75)',
                  ],
                  borderWidth: 1.5,
                  borderColor: '#ffffff',
                },
              ],
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              plugins: {
                legend: { position: window.innerWidth < 640 ? 'bottom' : 'right', labels: { boxWidth: 12 } },
                tooltip: {
                  callbacks: {
                    label: (c) => {
                      const item = sizes[c.dataIndex];
                      return ` ${c.label}: ${c.parsed} chiếc (${UI.fmtMoney(item?.value)})`;
                    },
                  },
                },
              },
              scales: { r: { ticks: { display: false } } },
            },
          });
        }

        // 7. Rating Bar Chart: Phân bố đánh giá 5★ -> 1★
        const ratings = st.ratingDistribution || [];
        destroyChart('ratingBar');
        const ratingCanvas = document.getElementById('chartRatingBar');
        if (ratingCanvas) {
          dashCharts.ratingBar = new window.Chart(ratingCanvas, {
            type: 'bar',
            data: {
              labels: ratings.map((r) => r.label),
              datasets: [
                {
                  label: 'Số lượt đánh giá',
                  data: ratings.map((r) => Number(r.count || 0)),
                  backgroundColor: ['#10b981', '#22c55e', '#f59e0b', '#fb923c', '#ef4444'],
                  borderRadius: 6,
                  maxBarThickness: 24,
                },
              ],
            },
            options: {
              indexAxis: 'y',
              responsive: true,
              maintainAspectRatio: false,
              plugins: {
                legend: { display: false },
                tooltip: {
                  callbacks: { label: (c) => ` ${c.parsed.x} lượt đánh giá` },
                },
              },
              scales: {
                x: { beginAtZero: true, grid: { color: '#f1f5f9' }, ticks: { precision: 0 } },
                y: { grid: { display: false } },
              },
            },
          });
        }

        // 8. Smooth Line Chart: Tăng trưởng khách hàng mới 6 tháng
        const custGrowth = st.customerGrowth || [];
        destroyChart('customerLine');
        const custCanvas = document.getElementById('chartCustomerLine');
        if (custCanvas) {
          const cCtx = custCanvas.getContext('2d');
          const cGrad = cCtx.createLinearGradient(0, 0, 0, 230);
          cGrad.addColorStop(0, 'rgba(79, 70, 229, 0.28)');
          cGrad.addColorStop(1, 'rgba(79, 70, 229, 0.01)');

          dashCharts.customerLine = new window.Chart(cCtx, {
            type: 'line',
            data: {
              labels: custGrowth.map((c) => 'Tháng ' + c.label),
              datasets: [
                {
                  label: 'Khách đăng ký mới',
                  data: custGrowth.map((c) => Number(c.count || 0)),
                  borderColor: '#4f46e5',
                  backgroundColor: cGrad,
                  fill: true,
                  tension: 0.4,
                  borderWidth: 2.5,
                  pointRadius: 4,
                  pointBackgroundColor: '#4f46e5',
                },
              ],
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              plugins: {
                legend: { display: false },
                tooltip: {
                  callbacks: { label: (c) => ` +${c.parsed.y} khách hàng mới` },
                },
              },
              scales: {
                x: { grid: { display: false } },
                y: { beginAtZero: true, grid: { color: '#f1f5f9' }, ticks: { precision: 0 } },
              },
            },
          });
        }

        // 9. Radar Chart: Mức độ phủ bán hàng theo Danh mục (số lượng bán)
        destroyChart('categoryRadar');
        const radarCanvas = document.getElementById('chartCategoryRadar');
        if (radarCanvas) {
          dashCharts.categoryRadar = new window.Chart(radarCanvas, {
            type: 'radar',
            data: {
              labels: cats.map((c) => c.label),
              datasets: [
                {
                  label: 'Sản lượng bán (chiếc)',
                  data: cats.map((c) => Number(c.count || 0)),
                  borderColor: '#0d9488',
                  backgroundColor: 'rgba(13, 148, 136, 0.22)',
                  borderWidth: 2,
                  pointBackgroundColor: '#0d9488',
                  pointRadius: 3.5,
                },
              ],
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              plugins: {
                legend: { position: 'bottom' },
                tooltip: {
                  callbacks: { label: (c) => ` ${c.label}: ${c.parsed.r} sản phẩm` },
                },
              },
              scales: {
                r: {
                  beginAtZero: true,
                  grid: { color: '#e2e8f0' },
                  angleLines: { color: '#e2e8f0' },
                  ticks: { display: false },
                },
              },
            },
          });
        }
      }

      // Top 8 best sellers
      const topBody = document.getElementById('dashTopProducts');
      const top = st.topProducts || [];
      const maxSold = Math.max(1, ...top.map((p) => Number(p.soldCount || 0)));
      if (topBody) {
        topBody.innerHTML = top.length
          ? top
              .map((p, i) => {
                const sold = Number(p.soldCount || 0);
                const pct = Math.max(6, Math.round((sold / maxSold) * 100));
                const estRev = sold * Number(p.price || 0);
                return `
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
                <td style="text-align:right;font-weight:700;">${sold}</td>
                <td>
                  <div class="top-bar-track"><div class="top-bar-fill" style="width:${pct}%;"></div></div>
                </td>
                <td style="text-align:right;font-weight:700;color:#059669;">${UI.fmtMoney(estRev)}</td>
              </tr>`;
              })
              .join('')
          : '<tr><td colspan="7" style="color:#6b7280;">Chưa có sản phẩm nào được bán trong khoảng thời gian này.</td></tr>';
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
      presetBtns.forEach((b) => b.classList.remove('active'));
      load();
    });

    presetBtns.forEach((btn) => {
      btn.addEventListener('click', () => {
        const days = Number(btn.dataset.days || 30);
        const end = new Date();
        const start = new Date();
        start.setDate(end.getDate() - (days - 1));
        if (fromInput) fromInput.value = toIsoDate(start);
        if (toInput) toInput.value = toIsoDate(end);
        presetBtns.forEach((b) => b.classList.toggle('active', b === btn));
        load();
      });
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

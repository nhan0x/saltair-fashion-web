// Shared REST API client (HttpSession Cookie) + SALTAIR® 3-Layer Branded Loading UI
(function () {
  'use strict';

  /* ==================== SALTAIR® BRANDED LOADING UI ==================== */
  const LOADER_CSS = `
    #saltairTopBar {
      position: fixed;
      top: 0;
      left: 0;
      height: 3px;
      width: 0%;
      z-index: 99999;
      background: linear-gradient(90deg, #0b2052 0%, #0072e5 55%, #38bdf8 100%);
      box-shadow: 0 0 10px rgba(0, 114, 229, 0.55);
      opacity: 0;
      pointer-events: none;
      transition: width 0.28s cubic-bezier(0.22, 1, 0.36, 1), opacity 0.25s ease;
    }
    #saltairTopBar.active { opacity: 1; }

    #saltairOverlay {
      position: fixed;
      inset: 0;
      z-index: 99998;
      display: flex;
      align-items: center;
      justify-content: center;
      background: rgba(11, 24, 58, 0.28);
      backdrop-filter: blur(4px);
      -webkit-backdrop-filter: blur(4px);
      opacity: 0;
      visibility: hidden;
      pointer-events: none;
      transition: opacity 0.2s ease, visibility 0.2s ease;
    }
    #saltairOverlay.show {
      opacity: 1;
      visibility: visible;
      pointer-events: auto;
    }
    .saltair-loader-card {
      background: #ffffff;
      border: 1px solid rgba(11, 32, 82, 0.08);
      border-radius: 16px;
      padding: 26px 34px 22px;
      min-width: 240px;
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 14px;
      box-shadow: 0 20px 50px rgba(11, 32, 82, 0.18);
      transform: scale(0.96);
      transition: transform 0.2s ease;
    }
    #saltairOverlay.show .saltair-loader-card {
      transform: scale(1);
    }
    .saltair-loader-ring-wrap {
      position: relative;
      width: 54px;
      height: 54px;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    .saltair-loader-ring {
      position: absolute;
      inset: 0;
      border-radius: 50%;
      border: 3px solid #e5ecf6;
      border-top-color: #0b2052;
      border-right-color: #0072e5;
      animation: saltairSpin 0.8s linear infinite;
    }
    .saltair-loader-dot {
      width: 10px;
      height: 10px;
      border-radius: 50%;
      background: #0b2052;
      animation: saltairPulse 1.1s ease-in-out infinite;
    }
    .saltair-loader-logo {
      height: 20px;
      width: auto;
      display: block;
    }
    .saltair-loader-text {
      font-family: 'Montserrat', -apple-system, BlinkMacSystemFont, sans-serif;
      font-size: 13px;
      font-weight: 600;
      color: #334155;
      margin: 0;
      text-align: center;
    }

    /* Button inline loading spinner */
    .saltair-btn-loading {
      position: relative;
      pointer-events: none;
      opacity: 0.82 !important;
    }
    .saltair-btn-spinner {
      display: inline-block;
      width: 14px;
      height: 14px;
      margin-right: 8px;
      border: 2px solid currentColor;
      border-right-color: transparent;
      border-radius: 50%;
      vertical-align: -2px;
      animation: saltairSpin 0.7s linear infinite;
    }

    @keyframes saltairSpin {
      to { transform: rotate(360deg); }
    }
    @keyframes saltairPulse {
      0%, 100% { transform: scale(0.82); opacity: 0.6; }
      50% { transform: scale(1.15); opacity: 1; }
    }
  `;

  let barEl = null;
  let overlayEl = null;
  let textEl = null;
  let barTimer = null;
  let activeRequests = 0;
  let overlayCount = 0;
  let overlayShownAt = 0;
  const lockedButtons = new Map();

  function ensureDom() {
    if (!document.getElementById('saltairLoaderStyles')) {
      const style = document.createElement('style');
      style.id = 'saltairLoaderStyles';
      style.textContent = LOADER_CSS;
      document.head.appendChild(style);
    }
    if (!barEl && document.body) {
      barEl = document.createElement('div');
      barEl.id = 'saltairTopBar';
      document.body.appendChild(barEl);
    }
    if (!overlayEl && document.body) {
      const logoSrc = window.saltairUrl
        ? window.saltairUrl('images/brand/logo-saltair-navy.svg')
        : 'images/brand/logo-saltair-navy.svg';
      overlayEl = document.createElement('div');
      overlayEl.id = 'saltairOverlay';
      overlayEl.innerHTML = `
        <div class="saltair-loader-card" role="status" aria-live="polite">
          <img src="${logoSrc}" alt="SALTAIR" class="saltair-loader-logo" />
          <div class="saltair-loader-ring-wrap">
            <div class="saltair-loader-ring"></div>
            <div class="saltair-loader-dot"></div>
          </div>
          <p class="saltair-loader-text" id="saltairOverlayText">Đang tải dữ liệu...</p>
        </div>`;
      document.body.appendChild(overlayEl);
      textEl = document.getElementById('saltairOverlayText');
    }
  }

  function startBar() {
    ensureDom();
    if (!barEl) return;
    activeRequests++;
    clearTimeout(barTimer);
    barEl.classList.add('active');
    if (parseFloat(barEl.style.width || '0') < 25) {
      barEl.style.width = '32%';
    }
    barTimer = setTimeout(() => {
      if (activeRequests > 0 && barEl) barEl.style.width = '78%';
    }, 180);
  }

  function doneBar() {
    activeRequests = Math.max(0, activeRequests - 1);
    if (activeRequests > 0 || !barEl) return;
    clearTimeout(barTimer);
    barEl.style.width = '100%';
    barTimer = setTimeout(() => {
      if (!barEl) return;
      barEl.classList.remove('active');
      setTimeout(() => {
        if (activeRequests === 0 && barEl) barEl.style.width = '0%';
      }, 240);
    }, 160);
  }

  function showOverlay(msg) {
    ensureDom();
    if (!overlayEl) return;
    overlayCount++;
    overlayShownAt = Date.now();
    if (textEl) textEl.textContent = msg || 'Đang xử lý...';
    overlayEl.classList.add('show');
  }

  function hideOverlay() {
    overlayCount = Math.max(0, overlayCount - 1);
    if (overlayCount > 0 || !overlayEl) return;
    const elapsed = Date.now() - overlayShownAt;
    const delay = Math.max(0, 260 - elapsed);
    setTimeout(() => {
      if (overlayCount === 0 && overlayEl) {
        overlayEl.classList.remove('show');
      }
    }, delay);
  }

  function lockButton(btn) {
    if (!btn || lockedButtons.has(btn)) return;
    lockedButtons.set(btn, { html: btn.innerHTML, disabled: btn.disabled });
    btn.disabled = true;
    btn.classList.add('saltair-btn-loading');
    btn.innerHTML = `<span class="saltair-btn-spinner" aria-hidden="true"></span>${btn.innerHTML}`;
  }

  function releaseAllButtons() {
    lockedButtons.forEach((orig, btn) => {
      btn.innerHTML = orig.html;
      btn.disabled = orig.disabled;
      btn.classList.remove('saltair-btn-loading');
    });
    lockedButtons.clear();
  }

  function labelForApi(path, method) {
    if (method === 'GET') return null;
    if (path.includes('/api/auth/login')) return 'Đang đăng nhập SALTAIR...';
    if (path.includes('/api/auth/register')) return 'Đang đăng ký tài khoản...';
    if (path.includes('/api/auth/logout')) return 'Đang đăng xuất...';
    if (path.includes('/api/auth/forgot-password') || path.includes('/api/auth/reset-password')) {
      return 'Đang xử lý bảo mật...';
    }
    if (path.includes('/api/checkout')) return 'Đang xử lý đơn hàng SALTAIR...';
    if (path.includes('/api/admin/products')) return 'Đang lưu sản phẩm & hình ảnh...';
    if (path.includes('/api/admin/banners')) return 'Đang cập nhật banner...';
    if (path.includes('/api/admin/blogs')) return 'Đang lưu bài viết...';
    if (path.includes('/api/admin/categories')) return 'Đang lưu danh mục...';
    if (path.includes('/api/admin/orders')) return 'Đang cập nhật đơn hàng...';
    if (path.includes('/api/admin/vouchers')) return 'Đang lưu mã giảm giá...';
    if (path.includes('/api/account/')) return 'Đang cập nhật tài khoản...';
    if (path.includes('/api/orders/')) return 'Đang cập nhật đơn hàng...';
    if (path.includes('/api/reviews')) return 'Đang gửi đánh giá...';
    return null;
  }

  // Layer 1: Progress bar on internal page navigation
  document.addEventListener('click', (e) => {
    const a = e.target.closest('a[href]');
    if (!a) return;
    const href = a.getAttribute('href') || '';
    if (
      !href ||
      href.startsWith('#') ||
      href.startsWith('javascript:') ||
      href.startsWith('mailto:') ||
      href.startsWith('tel:') ||
      a.target === '_blank' ||
      e.metaKey ||
      e.ctrlKey ||
      e.shiftKey
    ) {
      return;
    }
    startBar();
    setTimeout(() => {
      activeRequests = 0;
      doneBar();
    }, 3500);
  });

  // Layer 3: Auto button spinner on form submit (anti-double-click)
  document.addEventListener(
    'submit',
    (e) => {
      const form = e.target;
      if (!form || form.tagName !== 'FORM') return;
      const btn =
        (e.submitter && e.submitter.tagName === 'BUTTON' ? e.submitter : null) ||
        form.querySelector('button[type="submit"]');
      if (!btn) return;
      // Skip pure GET search/filter forms that don't mutate state
      if ((form.getAttribute('method') || '').toLowerCase() === 'get') return;
      lockButton(btn);
      // Fallback release if form handler doesn't trigger a network request
      setTimeout(() => {
        if (activeRequests === 0) releaseAllButtons();
      }, 900);
    },
    true
  );

  window.SaltairLoader = {
    startBar,
    doneBar,
    show: showOverlay,
    hide: hideOverlay,
    lockButton,
    releaseAllButtons,
  };

  /* ==================== SHARED REST API CLIENT ==================== */
  window.SaltairAPI = (function () {
    function base() {
      return (window.SALTAIR_CONFIG?.API_BASE || 'http://localhost:8080/saltair').replace(/\/+$/, '');
    }

    async function request(path, options = {}) {
      const url = path.startsWith('http') ? path : `${base()}${path}`;
      const method = (options.method || 'GET').toUpperCase();
      const overlayMsg = options.silent ? null : options.loadingText || labelForApi(path, method);

      const opts = {
        credentials: 'include',
        ...options,
        headers: {
          Accept: 'application/json',
          ...(options.headers || {}),
        },
      };
      if (opts.body && !(opts.body instanceof FormData) && typeof opts.body === 'object') {
        opts.headers['Content-Type'] = 'application/json';
        opts.body = JSON.stringify(opts.body);
      }

      if (!options.silent) startBar();
      if (overlayMsg) showOverlay(overlayMsg);

      try {
        const res = await fetch(url, opts);
        let data = null;
        try {
          data = await res.json();
        } catch (_) {
          data = null;
        }

        if (!res.ok) {
          const err = new Error(data?.error || `Lỗi kết nối (${res.status})`);
          err.status = res.status;
          err.errors = data?.errors || null;
          err.data = data;
          throw err;
        }
        return data;
      } finally {
        if (!options.silent) doneBar();
        if (overlayMsg) hideOverlay();
        releaseAllButtons();
      }
    }

    return {
      get: (path, opts) => request(path, { method: 'GET', ...(opts || {}) }),
      post: (path, body, opts) => request(path, { method: 'POST', body, ...(opts || {}) }),
      put: (path, body, opts) => request(path, { method: 'PUT', body, ...(opts || {}) }),
      del: (path, opts) => request(path, { method: 'DELETE', ...(opts || {}) }),
      postForm: (path, formData, opts) => request(path, { method: 'POST', body: formData, ...(opts || {}) }),
      formatVND: (n) => Number(n || 0).toLocaleString('en-US') + '₫',
      img: (p) => window.resolveAssetUrl(p),
    };
  })();
})();

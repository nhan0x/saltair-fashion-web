// Shared REST API client (HttpSession Cookie) + SALTAIR® 3-Layer Branded Loading UI
(function () {
  'use strict';

  /* ==================== SALTAIR® LUXURY EDITORIAL LOADING UI ==================== */
  const LOADER_CSS = `
    #saltairTopBar {
      position: fixed;
      top: 0;
      left: 0;
      height: 2px;
      width: 0%;
      z-index: 99999;
      background: #0b2052;
      opacity: 0;
      pointer-events: none;
      transition: width 0.32s cubic-bezier(0.16, 1, 0.3, 1), opacity 0.28s ease;
    }
    #saltairTopBar::after {
      content: '';
      position: absolute;
      top: 0;
      right: 0;
      width: 80px;
      height: 100%;
      background: linear-gradient(90deg, transparent, rgba(255,255,255,0.65), transparent);
      opacity: 0.7;
    }
    #saltairTopBar.active { opacity: 1; }

    #saltairOverlay {
      position: fixed;
      inset: 0;
      z-index: 99998;
      display: flex;
      align-items: center;
      justify-content: center;
      background: rgba(255, 255, 255, 0.86);
      backdrop-filter: blur(18px) saturate(140%);
      -webkit-backdrop-filter: blur(18px) saturate(140%);
      opacity: 0;
      visibility: hidden;
      pointer-events: none;
      transition: opacity 0.28s cubic-bezier(0.16, 1, 0.3, 1), visibility 0.28s ease;
    }
    #saltairOverlay.show {
      opacity: 1;
      visibility: visible;
      pointer-events: auto;
    }
    .saltair-loader-stage {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 20px;
      transform: translateY(6px);
      opacity: 0;
      transition: transform 0.36s cubic-bezier(0.16, 1, 0.3, 1), opacity 0.32s ease;
    }
    #saltairOverlay.show .saltair-loader-stage {
      transform: translateY(0);
      opacity: 1;
    }
    .saltair-loader-brand {
      position: relative;
      overflow: hidden;
      padding: 4px 6px;
    }
    .saltair-loader-logo {
      height: 38px;
      width: auto;
      display: block;
      letter-spacing: 0.08em;
    }
    .saltair-loader-brand::after {
      content: '';
      position: absolute;
      inset: 0;
      background: linear-gradient(110deg, transparent 30%, rgba(255, 255, 255, 0.72) 50%, transparent 70%);
      transform: translateX(-120%);
      animation: saltairSheen 1.6s cubic-bezier(0.4, 0, 0.2, 1) infinite;
    }
    .saltair-loader-track {
      position: relative;
      width: 148px;
      height: 1.5px;
      background: rgba(11, 32, 82, 0.12);
      overflow: hidden;
      border-radius: 1px;
    }
    .saltair-loader-runner {
      position: absolute;
      top: 0;
      left: 0;
      height: 100%;
      width: 44%;
      background: #0b2052;
      animation: saltairGlide 1.15s cubic-bezier(0.65, 0, 0.35, 1) infinite;
    }
    .saltair-loader-text {
      font-family: 'Montserrat', -apple-system, BlinkMacSystemFont, sans-serif;
      font-size: 10.5px;
      font-weight: 600;
      letter-spacing: 0.2em;
      text-transform: uppercase;
      color: #64748b;
      margin: -4px 0 0;
      text-align: center;
    }

    /* Button inline loading spinner */
    .saltair-btn-loading {
      position: relative;
      pointer-events: none;
      opacity: 0.78 !important;
    }
    .saltair-btn-spinner {
      display: inline-block;
      width: 13px;
      height: 13px;
      margin-right: 8px;
      border: 1.5px solid currentColor;
      border-right-color: transparent;
      border-radius: 50%;
      vertical-align: -2px;
      animation: saltairSpin 0.65s linear infinite;
    }

    @keyframes saltairSpin {
      to { transform: rotate(360deg); }
    }
    @keyframes saltairGlide {
      0% { transform: translateX(-110%); }
      100% { transform: translateX(260%); }
    }
    @keyframes saltairSheen {
      0% { transform: translateX(-120%); }
      100% { transform: translateX(120%); }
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
        <div class="saltair-loader-stage" role="status" aria-live="polite">
          <div class="saltair-loader-brand">
            <img src="${logoSrc}" alt="SALTAIR" class="saltair-loader-logo" />
          </div>
          <div class="saltair-loader-track">
            <div class="saltair-loader-runner"></div>
          </div>
          <p class="saltair-loader-text" id="saltairOverlayText">SALTAIR STUDIO</p>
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
      // '' là hợp lệ (Netlify proxy cùng domain) nên dùng ?? thay vì || để không rơi về localhost
      return (window.SALTAIR_CONFIG?.API_BASE ?? 'http://localhost:8080/saltair').replace(/\/+$/, '');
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
          if (
            (res.status === 401 || res.status === 403) &&
            path.includes('/api/admin/') &&
            !path.includes('/api/admin/session') &&
            document.body?.hasAttribute('data-admin-page')
          ) {
            document.body.classList.remove('adm-authorized');
            try { sessionStorage.removeItem('saltair_admin_auth'); } catch (_) {}
            const reason = res.status === 403 ? 'forbidden' : 'expired';
            window.location.replace(`access-denied.html?reason=${reason}`);
          }
          // 413 do Tomcat trả khi tệp tải lên vượt giới hạn, không kèm JSON
          const fallback = res.status === 413 ? 'Tệp tải lên quá lớn (ảnh tối đa 2MB).' : `Lỗi kết nối (${res.status})`;
          const err = new Error(data?.error || fallback);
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

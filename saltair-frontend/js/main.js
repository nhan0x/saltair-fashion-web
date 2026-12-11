(function () {
  'use strict';

  const CART_KEY = 'saltair_clone_cart_v1';
  const CATALOG = window.SALTAIR_PRODUCTS || [];
  const U = (p) => (window.saltairUrl ? window.saltairUrl(p) : p);

  /* ==================== HELPERS ==================== */
  function formatVND(amount) {
    return Number(amount || 0).toLocaleString('en-US') + '₫';
  }

  function showToast(message) {
    const toast = document.getElementById('toastNotification');
    if (!toast) return;
    toast.textContent = message;
    toast.classList.add('show');
    clearTimeout(toast._timer);
    toast._timer = setTimeout(() => toast.classList.remove('show'), 2800);
  }

  /* Exact Top-Right Add-to-Cart Popover Card (step_60) */
  function showCartPopover(item) {
    let pop = document.getElementById('icdnCartPopover');
    if (!pop) {
      pop = document.createElement('div');
      pop.id = 'icdnCartPopover';
      pop.className = 'cart-popover';
      document.body.appendChild(pop);
    }
    pop.innerHTML = `
      <div class="cart-popover-head">
        <span>&#10004; Thêm vào giỏ hàng thành công</span>
        <button type="button" id="closeCartPopover" aria-label="Đóng" style="font-size:18px;line-height:1;color:#166534;">&times;</button>
      </div>
      <div class="cart-popover-body">
        <div class="cart-popover-item">
          <img src="${U(item.image)}" alt="${item.name}" />
          <div>
            <div class="cart-popover-name">${item.name}</div>
            <div class="cart-popover-variant">${item.variant || 'Tiêu chuẩn / L'}</div>
            <div class="cart-popover-price">${formatVND(item.price)}</div>
          </div>
        </div>
        <a href="${U('cart/cart.html')}" class="cart-popover-btn">Xem giỏ hàng</a>
      </div>
    `;
    pop.classList.add('show');
    const closeBtn = document.getElementById('closeCartPopover');
    if (closeBtn) closeBtn.onclick = () => pop.classList.remove('show');
    clearTimeout(pop._timer);
    pop._timer = setTimeout(() => pop.classList.remove('show'), 4200);
  }

  function getCart() {
    try {
      const raw = localStorage.getItem(CART_KEY);
      if (raw) return JSON.parse(raw);
    } catch (_) {}
    const seed = [
      {
        id: 'p01',
        name: 'Quần Short Nam Zephyr Form Regular',
        variant: 'Xám Đậm / L',
        price: 112000,
        comparePrice: 249000,
        qty: 1,
        image: 'images/products/p01-short-zephyr.jpg',
      },
      {
        id: 'p14',
        name: 'Áo Thun Nam Wellington Form Regular',
        variant: 'Nâu / L',
        price: 349000,
        comparePrice: 0,
        qty: 1,
        image: 'images/products/p14-aothun-wellington.jpg',
      },
    ];
    saveCart(seed);
    return seed;
  }

  function saveCart(items) {
    try {
      localStorage.setItem(CART_KEY, JSON.stringify(items));
    } catch (_) {}
    updateCartBadges();
  }

  function updateCartBadges() {
    const cart = getCart();
    const totalQty = cart.reduce((sum, item) => sum + (item.qty || 1), 0);
    document.querySelectorAll('#headerCartCount').forEach((el) => {
      el.textContent = totalQty;
    });
  }

  function addItemToCart(item) {
    const cart = getCart();
    const existing = cart.find(
      (c) => c.id === item.id && c.variant === item.variant
    );
    if (existing) {
      existing.qty += item.qty || 1;
    } else {
      cart.push({
        id: item.id,
        name: item.name,
        variant: item.variant || 'Tiêu chuẩn / L',
        price: Number(item.price) || 0,
        comparePrice: Number(item.comparePrice) || 0,
        qty: item.qty || 1,
        image: item.image,
      });
    }
    saveCart(cart);
    showCartPopover(item);
  }

  /* Exact SALTAIR Product Card HTML Generator (matching step_18 & step_22) */
  function createProductCardHTML(p, frameMode) {
    const isSale = p.comparePrice && p.comparePrice > p.price;
    const discountPct = isSale
      ? '-' + Math.round((1 - p.price / p.comparePrice) * 100) + '%'
      : '';

    let badgeLabel = p.badge || '';
    let badgeType = p.badgeType || 'new';
    if (isSale && !badgeLabel) {
      badgeLabel = 'SALE';
      badgeType = 'sale';
    }
    if (badgeLabel.startsWith('-')) {
      badgeLabel = 'SALE';
      badgeType = 'sale';
    }

    const badgeHtml = badgeLabel
      ? `<span class="product-badge product-badge--${badgeType}">${badgeLabel}</span>`
      : '';

    let frameSrc = '';
    if (frameMode === 'sale') frameSrc = U('images/brand/frame-1212-1.png');
    else if (frameMode === 'voucher') frameSrc = U('images/brand/frame-1212-2.png');
    const frameHtml = frameSrc
      ? `<img src="${frameSrc}" alt="" class="product-frame-overlay" />`
      : '';

    const gallery = p.gallery && p.gallery.length ? p.gallery : [p.image];
    const swatchesHtml = `<div class="product-swatches">${gallery
      .slice(0, 4)
      .map(
        (g, idx) =>
          `<button type="button" class="swatch-btn ${idx === 0 ? 'active' : ''}" data-img="${U(g)}" title="${(p.colors && p.colors[idx]) || ''}"><img src="${U(g)}" alt="" /></button>`
      )
      .join('')}</div>`;

    const compareHtml = isSale
      ? `<span class="product-compare">${formatVND(p.comparePrice)}</span><span class="product-discount-pill">${discountPct}</span>`
      : '';

    return `
      <article class="product-card" data-product-id="${p.id}" data-category="${p.category} ${p.subcat} ${(p.tags || []).join(' ')}" data-name="${p.name}" data-price="${p.price}" data-compare="${p.comparePrice || 0}" data-image="${p.image}">
        <div class="product-thumb">
          ${badgeHtml}
          <a href="${U('shop/product-detail.html?id=' + p.id)}">
            <img src="${U(p.image)}" alt="${p.name}" class="product-img" loading="lazy" />
          </a>
          ${frameHtml}
          <div class="product-actions">
            <button type="button" class="product-action-btn js-add-to-cart" title="Thêm vào giỏ"><img src="${U('images/brand/icon-bag.png')}" alt="Thêm vào giỏ" /></button>
            <button type="button" class="product-action-btn js-quick-view" data-id="${p.id}" title="Xem nhanh"><img src="${U('images/brand/icon-eye.png')}" alt="Xem nhanh" /></button>
          </div>
        </div>
        <div class="product-info">
          <a href="${U('shop/product-detail.html?id=' + p.id)}" class="product-name">${p.name}</a>
          <div class="product-price-row">
            <span class="product-price">${formatVND(p.price)}</span>
            ${compareHtml}
          </div>
          ${swatchesHtml}
        </div>
      </article>
    `;
  }

  /* ==================== QUICK-VIEW MODAL ==================== */
  function openQuickView(prodId) {
    const p = CATALOG.find((x) => x.id === prodId) || CATALOG[0];
    if (!p) return;
    let backdrop = document.getElementById('icdnQuickViewModal');
    if (!backdrop) {
      backdrop = document.createElement('div');
      backdrop.id = 'icdnQuickViewModal';
      backdrop.className = 'qv-backdrop';
      document.body.appendChild(backdrop);
      backdrop.addEventListener('click', (e) => {
        if (e.target === backdrop) backdrop.classList.remove('open');
      });
    }
    const sizes = p.sizes || ['S', 'M', 'L', 'XL'];
    const colors = p.colors || ['Mặc định'];
    const isSale = p.comparePrice && p.comparePrice > p.price;

    backdrop.innerHTML = `
      <div class="qv-dialog">
        <button type="button" class="qv-close" id="qvCloseBtn">&times;</button>
        <div style="border-radius:8px;overflow:hidden;background:#f4f4f5;aspect-ratio:3/4;">
          <img src="${U(p.image)}" alt="${p.name}" id="qvMainImg" style="width:100%;height:100%;object-fit:cover;" />
        </div>
        <div>
          <h2 style="font-size:19px;font-weight:700;color:#111;margin-bottom:6px;">${p.name}</h2>
          <div style="font-size:12.5px;color:#666;margin-bottom:10px;">Mã sản phẩm: <strong>${p.sku}</strong> &nbsp;|&nbsp; <span class="stock-badge">Còn hàng</span></div>
          <div style="display:flex;align-items:center;gap:10px;margin-bottom:14px;">
            <span style="font-size:21px;font-weight:700;color:var(--color-navy);">${formatVND(p.price)}</span>
            ${isSale ? `<span class="product-compare">${formatVND(p.comparePrice)}</span>` : ''}
          </div>
          <p style="font-size:13.5px;color:#444;margin-bottom:16px;line-height:1.6;">${p.desc || ''}</p>
          <div style="margin-bottom:14px;">
            <div style="font-size:13px;font-weight:600;margin-bottom:8px;">Màu sắc: <strong id="qvColorLabel">${colors[0]}</strong></div>
            <div style="display:flex;gap:8px;">
              ${colors.map((c, i) => `<button type="button" class="size-btn qv-color-opt ${i === 0 ? 'active' : ''}" data-c="${c}" style="height:34px;font-size:12.5px;">${c}</button>`).join('')}
            </div>
          </div>
          <div style="margin-bottom:18px;">
            <div style="font-size:13px;font-weight:600;margin-bottom:8px;">Kích thước: <strong id="qvSizeLabel">${sizes[0]}</strong></div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
              ${sizes.map((s, i) => `<button type="button" class="size-btn qv-size-opt ${i === 0 ? 'active' : ''}" data-s="${s}" style="height:36px;min-width:40px;">${s}</button>`).join('')}
            </div>
          </div>
          <div style="display:flex;gap:10px;">
            <button type="button" class="btn btn-primary" id="qvAddBtn" style="flex:1;height:44px;text-transform:uppercase;">Thêm vào giỏ</button>
            <a href="${U('shop/product-detail.html?id=' + p.id)}" class="btn btn-outline" style="height:44px;">Xem chi tiết</a>
          </div>
        </div>
      </div>
    `;
    backdrop.classList.add('open');

    document.getElementById('qvCloseBtn').onclick = () => backdrop.classList.remove('open');
    backdrop.querySelectorAll('.qv-color-opt').forEach((b) => {
      b.onclick = () => {
        backdrop.querySelectorAll('.qv-color-opt').forEach((x) => x.classList.remove('active'));
        b.classList.add('active');
        document.getElementById('qvColorLabel').textContent = b.dataset.c;
      };
    });
    backdrop.querySelectorAll('.qv-size-opt').forEach((b) => {
      b.onclick = () => {
        backdrop.querySelectorAll('.qv-size-opt').forEach((x) => x.classList.remove('active'));
        b.classList.add('active');
        document.getElementById('qvSizeLabel').textContent = b.dataset.s;
      };
    });
    document.getElementById('qvAddBtn').onclick = () => {
      const c = document.getElementById('qvColorLabel').textContent;
      const s = document.getElementById('qvSizeLabel').textContent;
      addItemToCart({
        id: p.id,
        name: p.name,
        price: p.price,
        comparePrice: p.comparePrice || 0,
        variant: `${c} / ${s}`,
        qty: 1,
        image: p.image,
      });
      backdrop.classList.remove('open');
    };
  }

  /* ==================== VIDEO LIGHTBOX DISABLED (NO EXTERNAL YOUTUBE) ==================== */
  document.querySelectorAll('.js-video-trigger').forEach((el) => {
    el.addEventListener('click', (e) => {
      e.preventDefault();
    });
  });

  /* ==================== HEADER SCROLL, OVERLAYS & FLOATING TOP ==================== */
  const header = document.getElementById('siteHeader');
  const backToTopBtn = document.getElementById('backToTopBtn');
  window.addEventListener('scroll', () => {
    if (header) header.classList.toggle('scrolled', window.scrollY > 12);
    if (backToTopBtn) backToTopBtn.classList.toggle('visible', window.scrollY > 300);
  });
  if (backToTopBtn) {
    backToTopBtn.addEventListener('click', () =>
      window.scrollTo({ top: 0, behavior: 'smooth' })
    );
  }

  const searchOverlay = document.getElementById('searchOverlay');
  const openSearchBtn = document.getElementById('openSearchBtn');
  const closeSearchBtn = document.getElementById('closeSearchBtn');
  if (searchOverlay && openSearchBtn) {
    openSearchBtn.addEventListener('click', () => {
      searchOverlay.classList.add('open');
      const input = searchOverlay.querySelector('input');
      if (input) setTimeout(() => input.focus(), 100);
    });
    if (closeSearchBtn) {
      closeSearchBtn.addEventListener('click', () =>
        searchOverlay.classList.remove('open')
      );
    }
    searchOverlay.addEventListener('click', (e) => {
      if (e.target === searchOverlay) searchOverlay.classList.remove('open');
    });
  }

  const mobileOverlay = document.getElementById('mobileDrawerOverlay');
  const openMobileBtn = document.getElementById('openMobileMenu');
  const closeMobileBtn = document.getElementById('closeMobileMenu');
  if (mobileOverlay && openMobileBtn) {
    openMobileBtn.addEventListener('click', () =>
      mobileOverlay.classList.add('open')
    );
    if (closeMobileBtn) {
      closeMobileBtn.addEventListener('click', () =>
        mobileOverlay.classList.remove('open')
      );
    }
    mobileOverlay.addEventListener('click', (e) => {
      if (e.target === mobileOverlay) mobileOverlay.classList.remove('open');
    });
  }

  /* ==================== HERO SLIDER ==================== */
  let heroTimer = null;
  window.initHeroSlider = function initHeroSlider() {
    const heroTrack = document.getElementById('heroTrack');
    if (!heroTrack) return;
    if (heroTimer) {
      clearInterval(heroTimer);
      heroTimer = null;
    }
    const slides = heroTrack.querySelectorAll('.hero-slide');
    const dotsWrap = document.getElementById('heroDots');
    const prevBtn = document.getElementById('heroPrev');
    const nextBtn = document.getElementById('heroNext');
    if (!slides.length) return;
    let current = 0;

    function goToSlide(idx) {
      const allSlides = heroTrack.querySelectorAll('.hero-slide');
      const allDots = document.querySelectorAll('#heroDots .hero-dot');
      if (!allSlides.length) return;
      current = ((idx % allSlides.length) + allSlides.length) % allSlides.length;
      heroTrack.style.transform = `translateX(-${current * 100}%)`;
      allDots.forEach((d, i) => d.classList.toggle('active', i === current));
    }

    if (prevBtn) prevBtn.onclick = () => goToSlide(current - 1);
    if (nextBtn) nextBtn.onclick = () => goToSlide(current + 1);
    if (dotsWrap) {
      dotsWrap.onclick = (e) => {
        const dot = e.target.closest('.hero-dot');
        if (dot) goToSlide(Number(dot.dataset.slide || 0));
      };
    }
    goToSlide(0);
    if (slides.length > 1) {
      heroTimer = setInterval(() => goToSlide(current + 1), 5500);
    }
  };
  window.initHeroSlider();

  /* ==================== JEANS OVERLAY TABS ==================== */
  const jeansTabBtns = document.querySelectorAll('.jeans-tab-btn');
  const homeJeansGrid = document.getElementById('homeJeansGrid');
  if (jeansTabBtns.length) {
    jeansTabBtns.forEach((btn) => {
      btn.addEventListener('click', () => {
        jeansTabBtns.forEach((b) => {
          b.classList.remove('active');
          const img = b.querySelector('img');
          if (img && img.dataset.inactive) img.src = img.dataset.inactive;
        });
        btn.classList.add('active');
        const activeImg = btn.querySelector('img');
        if (activeImg && activeImg.dataset.active) {
          activeImg.src = activeImg.dataset.active;
        }
        if (homeJeansGrid && CATALOG.length) {
          const allDenim = CATALOG.filter((p) => p.tags && p.tags.includes('denim'));
          const key = btn.dataset.jeansTab;
          let list = allDenim;
          if (key === 'cool') list = [...allDenim].reverse();
          else if (key === 'light') list = allDenim.slice(0, 5);
          else if (key === 'smart') list = allDenim.slice(2, 7);
          homeJeansGrid.innerHTML = list
            .slice(0, 5)
            .map((p) => createProductCardHTML(p, 'voucher'))
            .join('');
        }
      });
    });
  }

  /* ==================== GENERIC TAB GROUPS ==================== */
  document.querySelectorAll('[data-tab-group]').forEach((group) => {
    const triggers = group.querySelectorAll('[data-tab-target]');
    const panels = group.querySelectorAll('.tab-panel, .pdp-tab-content, .auth-panel');
    triggers.forEach((btn) => {
      btn.addEventListener('click', () => {
        const targetId = btn.dataset.tabTarget;
        triggers.forEach((t) => t.classList.remove('active'));
        panels.forEach((p) => p.classList.remove('active'));
        btn.classList.add('active');
        const targetEl = document.getElementById(targetId);
        if (targetEl) targetEl.classList.add('active');
      });
    });
  });

  /* ==================== DYNAMIC CATALOG GRIDS ==================== */
  document.querySelectorAll('[data-catalog-grid]').forEach((grid) => {
    if (!CATALOG.length) return;
    const baseFilter = grid.dataset.catalogGrid || 'all';
    const frameMode = grid.dataset.frameMode || (grid.dataset.saleFrame === 'true' ? 'sale' : '');
    const maxItems = Number(grid.dataset.maxItems || 0);
    const countEl = document.getElementById('visibleCount');
    const sortSelect = document.getElementById('sortSelect');
    const pills = document.querySelectorAll('#collectionPills .cat-pill');

    function getBaseItems() {
      if (baseFilter === 'all') return [...CATALOG];
      return CATALOG.filter(
        (p) =>
          p.category === baseFilter ||
          p.subcat === baseFilter ||
          (p.tags && p.tags.includes(baseFilter))
      );
    }

    let activeSubFilter = 'all';
    let sortMode = 'featured';

    const params = new URLSearchParams(window.location.search);
    const urlSub = params.get('sub') || params.get('cat');
    if (urlSub && pills.length) {
      const matchingPill = Array.from(pills).find((p) => p.dataset.filter === urlSub);
      if (matchingPill) {
        activeSubFilter = urlSub;
        pills.forEach((p) => p.classList.toggle('active', p === matchingPill));
      }
    }

    function render() {
      let items = getBaseItems();
      if (activeSubFilter !== 'all') {
        items = items.filter(
          (p) =>
            p.category === activeSubFilter ||
            p.subcat === activeSubFilter ||
            (p.tags && p.tags.includes(activeSubFilter))
        );
      }
      if (sortMode === 'price-asc') items.sort((a, b) => a.price - b.price);
      else if (sortMode === 'price-desc') items.sort((a, b) => b.price - a.price);
      else if (sortMode === 'name-asc') items.sort((a, b) => a.name.localeCompare(b.name, 'vi'));
      else if (sortMode === 'name-desc') items.sort((a, b) => b.name.localeCompare(a.name, 'vi'));

      const sliced = maxItems > 0 ? items.slice(0, maxItems) : items;
      grid.innerHTML = sliced.map((p) => createProductCardHTML(p, frameMode)).join('');
      if (countEl && grid.id !== 'homeJeansGrid') countEl.textContent = sliced.length;
    }

    if (grid.closest('main') && pills.length && !maxItems) {
      pills.forEach((pill) => {
        pill.addEventListener('click', () => {
          pills.forEach((p) => p.classList.remove('active'));
          pill.classList.add('active');
          activeSubFilter = pill.dataset.filter || 'all';
          render();
        });
      });
    }

    if (sortSelect && !maxItems) {
      sortSelect.addEventListener('change', () => {
        sortMode = sortSelect.value;
        render();
      });
    }

    render();
  });

  /* ==================== PRODUCT CARD SWATCHES, QUICK ADD & QUICK VIEW ==================== */
  document.addEventListener('click', (e) => {
    const swatch = e.target.closest('.swatch-btn');
    if (swatch) {
      const card = swatch.closest('.product-card');
      if (!card) return;
      const mainImg = card.querySelector('.product-img');
      if (mainImg && swatch.dataset.img) mainImg.src = swatch.dataset.img;
      card.querySelectorAll('.swatch-btn').forEach((s) => s.classList.remove('active'));
      swatch.classList.add('active');
      return;
    }

    const qvBtn = e.target.closest('.js-quick-view');
    if (qvBtn) {
      openQuickView(qvBtn.dataset.id);
      return;
    }

    const addBtn = e.target.closest('.js-add-to-cart');
    if (addBtn) {
      const card = addBtn.closest('.product-card');
      if (!card) return;
      addItemToCart({
        id: card.dataset.productId || 'item',
        name: card.dataset.name || 'Sản phẩm SALTAIR',
        price: Number(card.dataset.price) || 0,
        comparePrice: Number(card.dataset.compare) || 0,
        image: card.dataset.image || '',
        variant: 'Tiêu chuẩn / L',
        qty: 1,
      });
    }
  });

  /* ==================== DYNAMIC PRODUCT DETAIL PAGE ==================== */
  const pdpMainImage = document.getElementById('pdpMainImage');
  if (pdpMainImage) {
    const params = new URLSearchParams(window.location.search);
    const prodId = params.get('id') || 'p14';
    const product = CATALOG.find((p) => p.id === prodId) || CATALOG.find((p) => p.id === 'p14');

    const titleEl = document.getElementById('pdpProductName');
    const breadcrumbEl = document.getElementById('pdpBreadcrumbName');
    const skuEl = document.getElementById('pdpSku');
    const priceEl = document.getElementById('pdpProductPrice');
    const compareEl = document.getElementById('pdpComparePrice');
    const descEl = document.getElementById('pdpDynamicDesc');
    const thumbsWrap = document.getElementById('pdpThumbs');
    const colorWrap = document.getElementById('pdpColorList');
    const sizeWrap = document.getElementById('pdpSizeList');
    const colorLabel = document.getElementById('selectedColorLabel');
    const sizeLabel = document.getElementById('selectedSizeLabel');

    if (product) {
      document.title = `${product.name} | SALTAIR`;
      if (titleEl) titleEl.textContent = product.name;
      if (breadcrumbEl) breadcrumbEl.textContent = product.name;
      if (skuEl) skuEl.textContent = product.sku;
      if (priceEl) {
        priceEl.textContent = formatVND(product.price);
        priceEl.dataset.price = product.price;
      }
      if (compareEl) {
        if (product.comparePrice) {
          compareEl.textContent = formatVND(product.comparePrice);
          compareEl.style.display = 'inline';
        } else {
          compareEl.style.display = 'none';
        }
      }
      if (descEl) descEl.textContent = product.desc;
      pdpMainImage.src = U(product.image);
      pdpMainImage.alt = product.name;

      const imgs = (product.gallery && product.gallery.length ? product.gallery : [product.image]).map(U);
      if (thumbsWrap) {
        thumbsWrap.innerHTML = imgs
          .map(
            (src, i) =>
              `<button type="button" class="pdp-thumb-btn ${i === 0 ? 'active' : ''}" data-src="${src}"><img src="${src}" alt="Ảnh ${i + 1}" /></button>`
          )
          .join('');
      }
      if (colorWrap && product.colors) {
        if (colorLabel) colorLabel.textContent = product.colors[0];
        colorWrap.innerHTML = product.colors
          .map(
            (c, i) =>
              `<button type="button" class="pdp-color-btn ${i === 0 ? 'active' : ''}" data-color="${c}" data-img="${imgs[i] || imgs[0]}" title="${c}"><img src="${imgs[i] || imgs[0]}" alt="${c}" /></button>`
          )
          .join('');
      }
      if (sizeWrap && product.sizes) {
        const defaultIdx = product.sizes.includes('S') ? product.sizes.indexOf('S') : 0;
        if (sizeLabel) sizeLabel.textContent = product.sizes[defaultIdx];
        sizeWrap.innerHTML = product.sizes
          .map(
            (s, i) =>
              `<button type="button" class="size-btn ${i === defaultIdx ? 'active' : ''}" data-size="${s}">${s}</button>`
          )
          .join('');
      }
    }

    if (thumbsWrap) {
      thumbsWrap.addEventListener('click', (e) => {
        const btn = e.target.closest('.pdp-thumb-btn');
        if (!btn) return;
        thumbsWrap.querySelectorAll('.pdp-thumb-btn').forEach((b) => b.classList.remove('active'));
        btn.classList.add('active');
        pdpMainImage.src = btn.dataset.src;
      });
    }

    if (colorWrap) {
      colorWrap.addEventListener('click', (e) => {
        const btn = e.target.closest('.pdp-color-btn');
        if (!btn) return;
        colorWrap.querySelectorAll('.pdp-color-btn').forEach((b) => b.classList.remove('active'));
        btn.classList.add('active');
        if (colorLabel) colorLabel.textContent = btn.dataset.color || '';
        if (btn.dataset.img) pdpMainImage.src = btn.dataset.img;
      });
    }

    if (sizeWrap) {
      sizeWrap.addEventListener('click', (e) => {
        const btn = e.target.closest('.size-btn');
        if (!btn) return;
        sizeWrap.querySelectorAll('.size-btn').forEach((b) => b.classList.remove('active'));
        btn.classList.add('active');
        if (sizeLabel) sizeLabel.textContent = btn.dataset.size || '';
      });
    }

    const qtyInput = document.getElementById('pdpQty');
    const qtyMinus = document.getElementById('qtyMinus');
    const qtyPlus = document.getElementById('qtyPlus');
    if (qtyInput && qtyMinus && qtyPlus) {
      qtyMinus.addEventListener('click', () => {
        qtyInput.value = Math.max(1, Number(qtyInput.value) - 1);
      });
      qtyPlus.addEventListener('click', () => {
        qtyInput.value = Math.min(20, Number(qtyInput.value) + 1);
      });
    }

    document.querySelectorAll('.js-copy-voucher').forEach((btn) => {
      btn.addEventListener('click', () => {
        const code = btn.dataset.code || '';
        if (navigator.clipboard) navigator.clipboard.writeText(code).catch(() => {});
        showToast(`Đã sao chép mã giảm giá: ${code}`);
      });
    });

    const accordion = document.getElementById('storeAccordion');
    const accordionTrigger = document.getElementById('storeAccordionTrigger');
    if (accordion && accordionTrigger) {
      accordionTrigger.addEventListener('click', () => accordion.classList.toggle('open'));
    }

    function addCurrentPDPToCart() {
      addItemToCart({
        id: product ? product.id : 'p14',
        name: titleEl ? titleEl.textContent : 'Sản phẩm SALTAIR',
        price: Number(priceEl?.dataset.price || 349000),
        comparePrice: product ? product.comparePrice : 0,
        variant: `${colorLabel ? colorLabel.textContent : 'Mặc định'} / ${sizeLabel ? sizeLabel.textContent : 'L'}`,
        qty: qtyInput ? Number(qtyInput.value) : 1,
        image: pdpMainImage.getAttribute('src'),
      });
    }

    const pdpAddBtn = document.getElementById('pdpAddToCartBtn');
    const pdpBuyNowBtn = document.getElementById('pdpBuyNowBtn');
    if (pdpAddBtn) pdpAddBtn.addEventListener('click', addCurrentPDPToCart);
    if (pdpBuyNowBtn) pdpBuyNowBtn.addEventListener('click', addCurrentPDPToCart);
  }

  /* ==================== SEARCH PAGE ==================== */
  const searchResultsGrid = document.getElementById('searchResultsGrid');
  if (searchResultsGrid && CATALOG.length) {
    const searchInput = document.getElementById('searchPageInput');
    const searchForm = document.getElementById('searchPageForm');
    const searchHeading = document.getElementById('searchSummaryText');
    const emptyState = document.getElementById('searchEmptyState');

    function runSearch(query) {
      const q = (query || '').trim().toLowerCase();
      const results = q
        ? CATALOG.filter(
            (p) =>
              p.name.toLowerCase().includes(q) ||
              p.sku.toLowerCase().includes(q) ||
              p.category.toLowerCase().includes(q) ||
              p.subcat.toLowerCase().includes(q) ||
              (p.desc || '').toLowerCase().includes(q)
          )
        : CATALOG.slice(0, 15);

      if (searchHeading) {
        searchHeading.innerHTML = q
          ? `Tìm thấy <strong>${results.length}</strong> sản phẩm cho từ khóa "<strong>${query}</strong>"`
          : `Gợi ý <strong>${results.length}</strong> sản phẩm nổi bật tại SALTAIR`;
      }
      if (results.length) {
        searchResultsGrid.innerHTML = results.map((p) => createProductCardHTML(p, '')).join('');
        if (emptyState) emptyState.style.display = 'none';
      } else {
        searchResultsGrid.innerHTML = '';
        if (emptyState) emptyState.style.display = 'block';
      }
    }

    const params = new URLSearchParams(window.location.search);
    const initialQ = params.get('q') || '';
    if (searchInput) searchInput.value = initialQ;
    runSearch(initialQ);

    if (searchForm) {
      searchForm.addEventListener('submit', (e) => {
        e.preventDefault();
        runSearch(searchInput ? searchInput.value : '');
      });
    }
  }

  /* ==================== SALE COUNTDOWN ==================== */
  const cdHours = document.getElementById('cdHours');
  if (cdHours) {
    let remaining = 11 * 3600 + 42 * 60 + 18;
    function tick() {
      const h = Math.floor(remaining / 3600);
      const m = Math.floor((remaining % 3600) / 60);
      const s = remaining % 60;
      const cdH = document.getElementById('cdHours');
      const cdM = document.getElementById('cdMins');
      const cdS = document.getElementById('cdSecs');
      if (cdH) cdH.textContent = String(h).padStart(2, '0');
      if (cdM) cdM.textContent = String(m).padStart(2, '0');
      if (cdS) cdS.textContent = String(s).padStart(2, '0');
      remaining = remaining > 0 ? remaining - 1 : 12 * 3600;
    }
    tick();
    setInterval(tick, 1000);
  }

  /* ==================== STORE LOCATOR FILTER ==================== */
  const provinceFilter = document.getElementById('provinceFilter');
  const storesGrid = document.getElementById('storesGrid');
  const storeCountEl = document.getElementById('storeVisibleCount');
  if (provinceFilter && storesGrid) {
    const storeCards = storesGrid.querySelectorAll('.store-card');
    provinceFilter.addEventListener('change', () => {
      const val = provinceFilter.value;
      let count = 0;
      storeCards.forEach((card) => {
        const show = val === 'all' || card.dataset.province === val;
        card.style.display = show ? '' : 'none';
        if (show) count++;
      });
      if (storeCountEl) storeCountEl.textContent = count;
    });
  }

  /* ==================== ALL-IN-ONE CART PAGE (Exact match to step_62) ==================== */
  const cartContainer = document.getElementById('cartItemsContainer');
  if (cartContainer) {
    let appliedDiscount = 12000;
    let activeVoucherCode = 'D12';
    const vouchers = { D12: 12000, D50: 50000, D110: 110000, D210: 210000 };

    function renderCart() {
      const cart = getCart();
      const countTitle = document.getElementById('cartItemCountTitle');
      const subtotalEl = document.getElementById('cartSubtotal');
      const totalEl = document.getElementById('cartTotal');
      const fixedTotalEl = document.getElementById('cartFixedTotal');
      const fixedSavedEl = document.getElementById('cartFixedSaved');
      const discountRow = document.getElementById('cartDiscountRow');
      const discountAmtEl = document.getElementById('cartDiscountAmount');

      const totalQty = cart.reduce((s, i) => s + i.qty, 0);
      if (countTitle) countTitle.textContent = totalQty;

      if (!cart.length) {
        cartContainer.innerHTML =
          '<p style="padding:24px 0;color:#666;">Giỏ hàng của bạn đang trống. Hãy khám phá thêm sản phẩm SALTAIR!</p>';
      } else {
        cartContainer.innerHTML = cart
          .map(
            (item, idx) => `
          <div class="cart-item">
            <img src="${U(item.image)}" alt="${item.name}" class="cart-item-img" />
            <div>
              <a href="${U('shop/product-detail.html?id=' + item.id)}" class="cart-item-title">${item.name}</a>
              <div><span class="cart-return-tag">Đổi ý 15 ngày</span></div>
              <div class="cart-item-variant">${item.variant}</div>
              <div>
                <div class="qty-stepper" style="height:34px;border-color:#d1d5db;">
                  <button type="button" data-cart-dec="${idx}">-</button>
                  <input type="text" value="${item.qty}" readonly style="width:36px;" />
                  <button type="button" data-cart-inc="${idx}">+</button>
                </div>
              </div>
            </div>
            <div style="text-align:right;display:flex;flex-direction:column;justify-content:space-between;height:100%;">
              <button type="button" class="cart-remove-btn" data-cart-del="${idx}" title="Xóa">&times;</button>
              <div>
                <div class="cart-item-price">${formatVND(item.price * item.qty)}</div>
                ${item.comparePrice ? `<div class="product-compare">${formatVND(item.comparePrice * item.qty)}</div>` : ''}
              </div>
            </div>
          </div>
        `
          )
          .join('');
      }

      const subtotal = cart.reduce((s, i) => s + i.price * i.qty, 0);
      const compareSaved = cart.reduce(
        (s, i) => s + (i.comparePrice > i.price ? (i.comparePrice - i.price) * i.qty : 0),
        0
      );
      const finalTotal = Math.max(0, subtotal - appliedDiscount);
      const totalSaved = compareSaved + appliedDiscount;

      if (subtotalEl) subtotalEl.textContent = formatVND(subtotal);
      if (discountRow && discountAmtEl) {
        discountRow.style.display = appliedDiscount > 0 ? 'flex' : 'none';
        discountAmtEl.textContent = '-' + formatVND(appliedDiscount);
      }
      if (totalEl) totalEl.textContent = formatVND(finalTotal);
      if (fixedTotalEl) fixedTotalEl.textContent = formatVND(finalTotal);
      if (fixedSavedEl) fixedSavedEl.textContent = `Đã Giảm: ${formatVND(totalSaved)}`;
    }

    cartContainer.addEventListener('click', (e) => {
      const cart = getCart();
      if (e.target.dataset.cartInc !== undefined) {
        cart[Number(e.target.dataset.cartInc)].qty += 1;
        saveCart(cart);
        renderCart();
      } else if (e.target.dataset.cartDec !== undefined) {
        const i = Number(e.target.dataset.cartDec);
        cart[i].qty = Math.max(1, cart[i].qty - 1);
        saveCart(cart);
        renderCart();
      } else if (e.target.dataset.cartDel !== undefined) {
        cart.splice(Number(e.target.dataset.cartDel), 1);
        saveCart(cart);
        renderCart();
      }
    });

    document.querySelectorAll('.cart-voucher-card').forEach((card) => {
      card.addEventListener('click', () => {
        const code = card.dataset.voucher;
        if (vouchers[code]) {
          activeVoucherCode = code;
          appliedDiscount = vouchers[code];
          document.querySelectorAll('.cart-voucher-card').forEach((c) => c.classList.remove('active'));
          card.classList.add('active');
          renderCart();
          showToast(`Áp dụng voucher ${code} giảm ${formatVND(appliedDiscount)}`);
        }
      });
    });

    const applyVoucherBtn = document.getElementById('applyVoucherBtn');
    const voucherInput = document.getElementById('voucherInput');
    if (applyVoucherBtn && voucherInput) {
      applyVoucherBtn.addEventListener('click', () => {
        const code = voucherInput.value.trim().toUpperCase();
        if (vouchers[code]) {
          activeVoucherCode = code;
          appliedDiscount = vouchers[code];
          renderCart();
          showToast(`Áp dụng mã ${code} giảm ${formatVND(appliedDiscount)} thành công!`);
        } else {
          showToast('Mã giảm giá không hợp lệ. Thử: D12, D50, D110 hoặc D210');
        }
      });
    }

    document.querySelectorAll('.radio-option').forEach((opt) => {
      opt.addEventListener('click', () => {
        const group = opt.dataset.radioGroup;
        document.querySelectorAll(`.radio-option[data-radio-group="${group}"]`).forEach((o) => o.classList.remove('selected'));
        opt.classList.add('selected');
        const r = opt.querySelector('input[type="radio"]');
        if (r) r.checked = true;
      });
    });

    const cartOrderForm = document.getElementById('cartOrderForm');
    const modal = document.getElementById('orderSuccessModal');
    const codeEl = document.getElementById('orderSuccessCode');
    if (cartOrderForm && modal) {
      cartOrderForm.addEventListener('submit', (e) => {
        e.preventDefault();
        if (codeEl) codeEl.textContent = 'SLTR-' + Math.floor(100000 + Math.random() * 900000);
        modal.classList.add('open');
      });
    }
    renderCart();
  }

  /* ==================== CHECKOUT PAGE ==================== */
  const checkoutItemsEl = document.getElementById('checkoutItemsList');
  if (checkoutItemsEl) {
    let checkoutDiscount = 0;
    const vouchers = { D12: 12000, D50: 50000, D110: 110000, D210: 210000 };

    function renderCheckoutSummary() {
      const cart = getCart();
      checkoutItemsEl.innerHTML = cart
        .map(
          (i) => `
        <div class="checkout-mini-item">
          <img src="${U(i.image)}" alt="${i.name}" />
          <div class="checkout-mini-info">
            <div class="checkout-mini-name">${i.name}</div>
            <div class="checkout-mini-meta">${i.variant} &times; ${i.qty}</div>
          </div>
          <strong>${formatVND(i.price * i.qty)}</strong>
        </div>
      `
        )
        .join('');
      const subtotal = cart.reduce((s, i) => s + i.price * i.qty, 0);
      const total = Math.max(0, subtotal - checkoutDiscount);
      const subEl = document.getElementById('checkoutSubtotal');
      const totEl = document.getElementById('checkoutTotal');
      const discRow = document.getElementById('checkoutDiscountRow');
      const discAmt = document.getElementById('checkoutDiscountAmt');
      if (subEl) subEl.textContent = formatVND(subtotal);
      if (discRow && discAmt) {
        discRow.style.display = checkoutDiscount > 0 ? 'flex' : 'none';
        discAmt.textContent = '-' + formatVND(checkoutDiscount);
      }
      if (totEl) totEl.textContent = formatVND(total);
    }

    document.querySelectorAll('.radio-option').forEach((opt) => {
      opt.addEventListener('click', () => {
        const group = opt.dataset.radioGroup;
        document.querySelectorAll(`.radio-option[data-radio-group="${group}"]`).forEach((o) => o.classList.remove('selected'));
        opt.classList.add('selected');
        const radio = opt.querySelector('input[type="radio"]');
        if (radio) radio.checked = true;
      });
    });

    const voucherBtn = document.getElementById('checkoutVoucherBtn');
    const voucherInput = document.getElementById('checkoutVoucherInput');
    if (voucherBtn && voucherInput) {
      voucherBtn.addEventListener('click', () => {
        const code = voucherInput.value.trim().toUpperCase();
        if (vouchers[code]) {
          checkoutDiscount = vouchers[code];
          renderCheckoutSummary();
          showToast(`Đã áp dụng mã ${code} (-${formatVND(checkoutDiscount)})`);
        } else {
          showToast('Mã không hợp lệ. Thử: D12, D50, D110 hoặc D210');
        }
      });
    }

    const checkoutForm = document.getElementById('checkoutForm');
    const modal = document.getElementById('orderSuccessModal');
    const orderCodeEl = document.getElementById('orderSuccessCode');
    if (checkoutForm && modal) {
      checkoutForm.addEventListener('submit', (e) => {
        e.preventDefault();
        if (orderCodeEl) orderCodeEl.textContent = 'SLTR-' + Math.floor(100000 + Math.random() * 900000);
        modal.classList.add('open');
      });
    }
    renderCheckoutSummary();
  }

  /* ==================== AUTH & MEMBERSHIP FORMS ==================== */
  const loginForm = document.getElementById('loginForm');
  if (loginForm) {
    loginForm.addEventListener('submit', (e) => {
      e.preventDefault();
      showToast('Đăng nhập thành công! Chào mừng bạn quay trở lại SALTAIR.');
    });
  }
  const registerForm = document.getElementById('registerForm');
  if (registerForm) {
    registerForm.addEventListener('submit', (e) => {
      e.preventDefault();
      showToast('Đăng ký tài khoản SALTAIR Membership thành công!');
    });
  }

  const memberLookupForm = document.getElementById('memberLookupForm');
  const memberLookupResult = document.getElementById('memberLookupResult');
  if (memberLookupForm && memberLookupResult) {
    memberLookupForm.addEventListener('submit', (e) => {
      e.preventDefault();
      const phone = memberLookupForm.querySelector('input')?.value.trim() || '';
      memberLookupResult.style.display = 'block';
      memberLookupResult.innerHTML = `Số điện thoại <strong>${phone}</strong> — Hạng thành viên: <strong>SILVER MEMBER (Ưu đãi 5% + Quà sinh nhật)</strong>. Tích lũy thêm 2.500.000₫ để lên hạng GOLD (10%).`;
    });
  }

  const newsletterForm = document.getElementById('newsletterForm');
  if (newsletterForm) {
    newsletterForm.addEventListener('submit', (e) => {
      e.preventDefault();
      newsletterForm.reset();
      showToast('Đăng ký nhận tin khuyến mãi SALTAIR thành công!');
    });
  }

  updateCartBadges();
})();

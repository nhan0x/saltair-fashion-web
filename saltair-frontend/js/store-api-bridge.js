/**
 * Cầu nối dữ liệu thật từ saltair-backend (/api/*) vào giao diện Storefront SALTAIR.
 * Khi Backend Tomcat đang chạy tại SALTAIR_CONFIG.API_BASE:
 * - Tự động nạp dữ liệu sản phẩm, hình ảnh thật (assets/images/products hoặc Cloudinary),
 *   danh mục, banner, giỏ hàng, phiên đăng nhập và đơn hàng từ MySQL.
 * - Khi chưa bật Backend: giao diện vẫn hiển thị mượt dữ liệu mẫu cục bộ.
 */
(function () {
  'use strict';

  const API = window.SaltairAPI;
  if (!API) return;
  const U = (p) => (window.saltairUrl ? window.saltairUrl(p) : p);

  function esc(s) {
    return String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  function cardHtmlFromApi(p, frameMode) {
    const imgUrl = API.img(p.imageThumb || p.image);
    const hoverUrl = p.hoverImage ? API.img(p.hoverImage) : imgUrl;
    const badge = p.featured ? '<span class="product-badge product-badge--new">NỔI BẬT</span>' : '';
    const frameSrc =
      frameMode === 'sale'
        ? U('images/brand/frame-1212-1.png')
        : frameMode === 'voucher'
        ? U('images/brand/frame-1212-2.png')
        : '';
    const frameHtml = frameSrc ? `<img src="${frameSrc}" alt="" class="product-frame-overlay" />` : '';

    const swatches =
      p.colors && p.colors.length
        ? `<div class="product-swatches">${p.colors
            .slice(0, 5)
            .map(
              (c, idx) =>
                `<span class="swatch-btn ${idx === 0 ? 'active' : ''}" title="${c.name}" style="background:${c.hexCode || '#111'};padding:0;display:inline-block;"></span>`
            )
            .join('')}</div>`
        : '';

    const firstVariantId = p.variants && p.variants.length ? p.variants[0].id : 0;

    return `
      <article class="product-card" data-api-slug="${p.slug}" data-variant-id="${firstVariantId}" data-name="${p.name}" data-price="${p.price}" data-image="${imgUrl}">
        <div class="product-thumb">
          ${badge}
          <a href="${U('shop/product-detail.html?slug=' + encodeURIComponent(p.slug))}">
            <img src="${imgUrl}" data-hover="${hoverUrl}" alt="${p.name}" class="product-img" loading="lazy" />
          </a>
          ${frameHtml}
          <div class="product-actions">
            <a href="${U('shop/product-detail.html?slug=' + encodeURIComponent(p.slug))}" class="product-action-btn" title="Chọn size &amp; thêm giỏ"><img src="${U('images/brand/icon-bag.png')}" alt="Mua" /></a>
            <a href="${U('shop/product-detail.html?slug=' + encodeURIComponent(p.slug))}" class="product-action-btn" title="Xem chi tiết"><img src="${U('images/brand/icon-eye.png')}" alt="Xem" /></a>
          </div>
        </div>
        <div class="product-info">
          <a href="${U('shop/product-detail.html?slug=' + encodeURIComponent(p.slug))}" class="product-name">${p.name}</a>
          <div class="product-price-row">
            <span class="product-price">${API.formatVND(p.price)}</span>
          </div>
          ${swatches}
        </div>
      </article>
    `;
  }

  /* 1. Sync Auth Session & Header Account Link */
  async function syncAuthHeader() {
    try {
      const me = await API.get('/api/auth/me');
      window.SALTAIR_USER = me.user || null;
      document.querySelectorAll('#headerCartCount').forEach((el) => {
        el.textContent = me.cartCount ?? 0;
      });
      // Update header account link if logged in
      const accLink = document.querySelector('a[href$="login.html"].header-action-btn');
      if (accLink && me.authenticated && me.user) {
        accLink.href = me.user.role === 'ADMIN' ? U('admin/index.html') : U('account/profile.html');
        accLink.title = `${me.user.fullName} (${me.user.role})`;
      }
      return me;
    } catch (_) {
      // Backend offline -> fallback gracefully
      return null;
    }
  }

  /* 2. Hydrate Homepage from GET /api/home */
  async function hydrateHome() {
    if (!document.getElementById('heroSlider')) return;
    try {
      const data = await API.get('/api/home');
      // Hydrate Hero banners if DB has active banners
      if (data.banners && data.banners.length) {
        const track = document.getElementById('heroTrack');
        const dots = document.getElementById('heroDots');
        // Nếu ảnh banner trong HTML đã đúng thứ tự với dữ liệu API thì giữ nguyên, tránh tải lại ảnh hero lần 2
        const baseName = (u) => String(u || '').split('?')[0].split('/').pop();
        const sameHero =
          track &&
          (() => {
            const cur = [...track.querySelectorAll('.hero-slide img')].map((i) => baseName(i.getAttribute('src')));
            const next = data.banners.map((b) => baseName(b.image));
            return cur.length === next.length && cur.every((n, i) => n === next[i]);
          })();
        if (sameHero) {
          // Giữ ảnh, nhưng vẫn đồng bộ link và alt theo dữ liệu admin vừa sửa
          track.querySelectorAll('.hero-slide').forEach((a, i) => {
            const b = data.banners[i];
            a.setAttribute('href', U(b.linkUrl || 'shop/collections.html'));
            const im = a.querySelector('img');
            if (im) im.alt = b.title || 'SALTAIR';
          });
        }
        if (track && dots && !sameHero) {
          track.innerHTML = data.banners
            .map(
              (b) =>
                `<a href="${U(b.linkUrl || 'shop/collections.html')}" class="hero-slide"><img src="${API.img(b.image)}" alt="${b.title || 'SALTAIR'}" /></a>`
            )
            .join('');
          dots.innerHTML = data.banners
            .map(
              (_, i) =>
                `<button type="button" class="hero-dot ${i === 0 ? 'active' : ''}" data-slide="${i}" aria-label="Slide ${i + 1}"></button>`
            )
            .join('');
          if (typeof window.initHeroSlider === 'function') {
            window.initHeroSlider();
          }
        }
      }

      // Hydrate real product grids from MySQL (matching Admin categories & flags)
      const grids = {
        '[data-catalog-grid="sale"]': data.featuredProducts,
        '#homeJeansGrid': data.denimProducts?.length ? data.denimProducts : data.bestSellers,
        '#tab-dodong [data-catalog-grid]': data.winterProducts?.length ? data.winterProducts : data.featuredProducts,
        '#tab-banchay [data-catalog-grid]': data.bestSellers,
        '#tab-hangmoi [data-catalog-grid]': data.newProducts,
      };
      for (const [sel, list] of Object.entries(grids)) {
        const el = document.querySelector(sel);
        if (el && list && list.length) {
          const max = Number(el.dataset.maxItems || 10);
          const fm = el.dataset.frameMode || '';
          el.innerHTML = list.slice(0, max).map((p) => cardHtmlFromApi(p, fm)).join('');
        }
      }
      console.info('[SALTAIR] Đã kết nối dữ liệu thật từ Backend:', window.SALTAIR_CONFIG.API_BASE);
    } catch (_) {}
  }

  /* 3. Hydrate Collections / Category / Search pages from GET /api/products */
  async function hydrateCatalogPage() {
    const grid = document.querySelector('main [data-catalog-grid]:not([data-max-items])');
    const searchGrid = document.getElementById('searchResultsGrid');
    if (!grid && !searchGrid) return;

    try {
      const params = new URLSearchParams(window.location.search);
      const q = params.get('q') || '';
      const pageFile = (window.location.pathname.split('/').pop() || '').toLowerCase();
      const autoCatMap = {
        'ao-nam.html': 'ao-nam',
        'do-thu-dong.html': 'do-thu-dong',
        'denim.html': 'denim',
        'quan-nam.html': 'quan-nam',
        'phu-kien.html': 'phu-kien',
      };
      const cat = params.get('category') || params.get('cat') || autoCatMap[pageFile] || '';
      const sort = params.get('sort') || (pageFile === 'ban-chay.html' ? 'bestseller' : 'newest');
      const page = params.get('page') || '1';

      const res = await API.get(
        `/api/products?q=${encodeURIComponent(q)}&category=${encodeURIComponent(cat)}&sort=${encodeURIComponent(sort)}&page=${page}&pageSize=20`
      );
      const target = searchGrid || grid;
      if (res.page && res.page.items && res.page.items.length) {
        const fm = target.dataset.frameMode || '';
        target.innerHTML = res.page.items.map((p) => cardHtmlFromApi(p, fm)).join('');
        const countEl = document.getElementById('visibleCount');
        if (countEl) countEl.textContent = res.page.totalItems;
        const summary = document.getElementById('searchSummaryText');
        if (summary) {
          summary.innerHTML = q
            ? `Tìm thấy <strong>${res.page.totalItems}</strong> sản phẩm cho "<strong>${q}</strong>"`
            : `Hiển thị <strong>${res.page.totalItems}</strong> sản phẩm từ hệ thống SALTAIR`;
        }
        // Render pagination for all 327 products
        if (res.page.totalPages > 1) {
          let pag = document.getElementById('apiCatalogPagination');
          if (!pag) {
            pag = document.createElement('div');
            pag.id = 'apiCatalogPagination';
            pag.style.cssText = 'display:flex;justify-content:center;flex-wrap:wrap;gap:6px;margin:28px 0 12px;';
            target.parentNode.insertBefore(pag, target.nextSibling);
          }
          const cur = res.page.page;
          const total = res.page.totalPages;
          const makeUrl = (pg) => {
            const np = new URLSearchParams(window.location.search);
            np.set('page', String(pg));
            return `${window.location.pathname}?${np.toString()}`;
          };
          const links = [];
          if (cur > 1) links.push(`<a href="${makeUrl(cur - 1)}" style="padding:8px 14px;border:1px solid #d1d5db;border-radius:6px;font-size:13px;font-weight:600;">&lsaquo; Trước</a>`);
          for (let i = Math.max(1, cur - 3); i <= Math.min(total, cur + 3); i++) {
            const activeStyle = i === cur ? 'background:#001f5d;color:#fff;border-color:#001f5d;' : 'background:#fff;color:#111;border-color:#d1d5db;';
            links.push(`<a href="${makeUrl(i)}" style="padding:8px 13px;border:1px solid;border-radius:6px;font-size:13px;font-weight:600;${activeStyle}">${i}</a>`);
          }
          if (cur < total) links.push(`<a href="${makeUrl(cur + 1)}" style="padding:8px 14px;border:1px solid #d1d5db;border-radius:6px;font-size:13px;font-weight:600;">Tiếp &rsaquo;</a>`);
          pag.innerHTML = links.join('');
        }
      }
    } catch (_) {}
  }

  /* 4. Hydrate Product Detail Page from GET /api/products/{slug} */
  async function hydrateProductDetail() {
    const mainImg = document.getElementById('pdpMainImage');
    if (!mainImg) return;
    const params = new URLSearchParams(window.location.search);
    const slug = params.get('slug');
    if (!slug) return;

    try {
      const data = await API.get(`/api/products/${encodeURIComponent(slug)}`);
      const p = data.product;
      if (!p) return;

      document.title = `${p.name} | SALTAIR`;
      const setTxt = (id, v) => { const el = document.getElementById(id); if (el) el.textContent = v; };
      setTxt('pdpProductName', p.name);
      setTxt('pdpBreadcrumbName', p.name);
      setTxt('pdpSku', `SLTR-${p.id}`);
      const priceEl = document.getElementById('pdpProductPrice');
      if (priceEl) {
        priceEl.textContent = API.formatVND(p.price);
        priceEl.dataset.price = p.price;
      }
      const descEl = document.getElementById('pdpDynamicDesc');
      if (descEl) {
        const rawDesc = p.description || '';
        if (/<[a-z][\s\S]*>/i.test(rawDesc)) {
          descEl.innerHTML = rawDesc.replace(/<script[\s\S]*?<\/script>/gi, '');
        } else {
          descEl.textContent = rawDesc;
        }
      }

      const gallery = (data.gallery && data.gallery.length ? data.gallery : [p.image]).map(API.img);
      let galIdx = 0;
      mainImg.src = gallery[0];
      mainImg.alt = p.name || 'Sản phẩm SALTAIR';
      const thumbs = document.getElementById('pdpThumbs');
      function setGalleryIdx(nextIdx) {
        if (!gallery.length) return;
        galIdx = ((nextIdx % gallery.length) + gallery.length) % gallery.length;
        mainImg.src = gallery[galIdx];
        thumbs?.querySelectorAll('.pdp-thumb-btn').forEach((b, i) => b.classList.toggle('active', i === galIdx));
      }
      if (thumbs) {
        thumbs.innerHTML = gallery
          .map(
            (src, i) =>
              `<button type="button" class="pdp-thumb-btn ${i === 0 ? 'active' : ''}" data-idx="${i}" data-src="${src}"><img src="${src}" alt="Ảnh ${i + 1}" /></button>`
          )
          .join('');
        thumbs.onclick = (e) => {
          const b = e.target.closest('.pdp-thumb-btn');
          if (b) setGalleryIdx(Number(b.dataset.idx || 0));
        };
      }
      const prevImgBtn = document.getElementById('pdpPrevImg');
      const nextImgBtn = document.getElementById('pdpNextImg');
      if (prevImgBtn) prevImgBtn.onclick = () => setGalleryIdx(galIdx - 1);
      if (nextImgBtn) nextImgBtn.onclick = () => setGalleryIdx(galIdx + 1);

      // Highlight matching Fit bar (Slim / Skinny / Regular / Straight)
      const fitBar = document.getElementById('pdpFitBar');
      if (fitBar) {
        const lowerName = (p.name || '').toLowerCase();
        let activeFit = 'regular';
        if (lowerName.includes('slim')) activeFit = 'slim';
        else if (lowerName.includes('skinny')) activeFit = 'skinny';
        else if (lowerName.includes('straight') || lowerName.includes('suông') || lowerName.includes('baggy') || lowerName.includes('loose')) activeFit = 'straight';
        fitBar.querySelectorAll('.pdp-fit-col').forEach((col) => {
          col.classList.toggle('active', col.dataset.fit === activeFit);
        });
      }

      // Wire real variants (colorId + sizeId -> variantId + stock)
      let selectedColorId = p.colors && p.colors.length ? p.colors[0].id : 0;
      let selectedSizeId = p.sizes && p.sizes.length ? p.sizes[0].id : 0;

      const colorWrap = document.getElementById('pdpColorList');
      const sizeWrap = document.getElementById('pdpSizeList');
      const colorLabel = document.getElementById('selectedColorLabel');
      const sizeLabel = document.getElementById('selectedSizeLabel');

      if (colorWrap && p.colors && p.colors.length) {
        if (colorLabel) colorLabel.textContent = p.colors[0].name;
        colorWrap.innerHTML = p.colors
          .map(
            (c, i) =>
              `<button type="button" class="pdp-color-btn ${i === 0 ? 'active' : ''}" data-cid="${c.id}" data-cname="${c.name}" title="${c.name}" style="background:${c.hexCode || '#111'};"></button>`
          )
          .join('');
        colorWrap.addEventListener('click', (e) => {
          const btn = e.target.closest('[data-cid]');
          if (!btn) return;
          selectedColorId = Number(btn.dataset.cid);
          if (colorLabel) colorLabel.textContent = btn.dataset.cname;
          colorWrap.querySelectorAll('.pdp-color-btn').forEach((b) => b.classList.remove('active'));
          btn.classList.add('active');
        });
      }

      if (sizeWrap && p.sizes && p.sizes.length) {
        if (sizeLabel) sizeLabel.textContent = p.sizes[0].name;
        sizeWrap.innerHTML = p.sizes
          .map(
            (s, i) =>
              `<button type="button" class="size-btn ${i === 0 ? 'active' : ''}" data-sid="${s.id}" data-sname="${s.name}">${s.name}</button>`
          )
          .join('');
        sizeWrap.addEventListener('click', (e) => {
          const btn = e.target.closest('[data-sid]');
          if (!btn) return;
          selectedSizeId = Number(btn.dataset.sid);
          if (sizeLabel) sizeLabel.textContent = btn.dataset.sname;
          sizeWrap.querySelectorAll('.size-btn').forEach((b) => b.classList.remove('active'));
          btn.classList.add('active');
        });
      }

      function findVariant() {
        if (!p.variants || !p.variants.length) return null;
        return (
          p.variants.find((v) => v.colorId === selectedColorId && v.sizeId === selectedSizeId) ||
          p.variants.find((v) => v.stock > 0) ||
          p.variants[0]
        );
      }

      function refreshStockBadge() {
        const badgeEl = document.querySelector('.pdp-title-row .stock-badge');
        if (!badgeEl) return;
        const v = findVariant();
        if (v && v.stock > 0) {
          badgeEl.textContent = `Còn hàng (${v.stock})`;
          badgeEl.style.background = '';
          badgeEl.style.color = '';
        } else {
          badgeEl.textContent = 'Tạm hết phân loại này';
          badgeEl.style.background = '#fee2e2';
          badgeEl.style.color = '#b91c1c';
        }
      }
      refreshStockBadge();
      colorWrap?.addEventListener('click', refreshStockBadge);
      sizeWrap?.addEventListener('click', refreshStockBadge);

      // Hydrate active Admin vouchers on PDP
      if (data.vouchers && data.vouchers.length) {
        const vRow = document.querySelector('.voucher-row');
        if (vRow) {
          vRow.innerHTML = data.vouchers
            .slice(0, 5)
            .map((v) => {
              const lbl = v.discountType === 'PERCENT' ? `GIẢM ${v.discountValue}%` : `GIẢM ${Math.round(v.discountValue / 1000)}K`;
              return `<button type="button" class="voucher-pill js-copy-voucher" data-code="${esc(v.code)}" title="${esc(v.description || '')}">${esc(v.code)} (${lbl})</button>`;
            })
            .join('');
          vRow.onclick = (e) => {
            const btn = e.target.closest('.js-copy-voucher');
            if (!btn) return;
            navigator.clipboard?.writeText(btn.dataset.code).catch(() => {});
            alert(`Đã sao chép mã giảm giá: ${btn.dataset.code}`);
          };
        }
        const pList = document.querySelector('.pdp-promo-list');
        if (pList) {
          pList.innerHTML = data.vouchers
            .slice(0, 5)
            .map(
              (v) =>
                `<li><span class="pdp-promo-ticket-icon">%</span><span>Nhập mã <strong>${esc(v.code)}</strong> — ${esc(v.description || '')}</span></li>`
            )
            .join('');
        }
      }

      // Hydrate related products from MySQL
      const relGrid = document.querySelector('main section:last-of-type .product-grid');
      if (relGrid && data.related && data.related.length) {
        relGrid.innerHTML = data.related.slice(0, 5).map((rp) => cardHtmlFromApi(rp, 'voucher')).join('');
      }

      // Override Add-to-Cart button to call REAL POST /api/cart/items
      const addBtn = document.getElementById('pdpAddToCartBtn');
      if (addBtn) {
        const clone = addBtn.cloneNode(true);
        addBtn.parentNode.replaceChild(clone, addBtn);
        clone.addEventListener('click', async () => {
          const v = findVariant();
          if (!v) return alert('Sản phẩm tạm hết biến thể.');
          const qty = Number(document.getElementById('pdpQty')?.value || 1);
          try {
            const res = await API.post('/api/cart/items', { variantId: v.id, quantity: qty });
            document.querySelectorAll('#headerCartCount').forEach((el) => (el.textContent = res.cartCount));
            alert(`Đã thêm "${p.name}" vào giỏ hàng!`);
          } catch (err) {
            alert(err.message);
          }
        });
      }

      const buyNowBtn = document.getElementById('pdpBuyNowBtn');
      if (buyNowBtn) {
        const bClone = buyNowBtn.cloneNode(true);
        buyNowBtn.parentNode.replaceChild(bClone, buyNowBtn);
        bClone.addEventListener('click', async (e) => {
          e.preventDefault();
          const v = findVariant();
          if (!v) return alert('Sản phẩm tạm hết biến thể.');
          const qty = Number(document.getElementById('pdpQty')?.value || 1);
          try {
            await API.post('/api/cart/items', { variantId: v.id, quantity: qty });
            window.location.href = U('cart/cart.html');
          } catch (err) {
            alert(err.message);
          }
        });
      }

      // Wire Wishlist toggle
      const wishBtn = document.getElementById('pdpWishlistBtn');
      if (wishBtn) {
        let inWish = Boolean(data.inWishlist);
        const renderWish = () => {
          wishBtn.innerHTML = inWish ? '&#9829;' : '&#9825;';
          wishBtn.style.color = inWish ? '#e11d48' : '';
          wishBtn.style.borderColor = inWish ? '#e11d48' : '';
          wishBtn.title = inWish ? 'Bỏ khỏi yêu thích' : 'Thêm vào yêu thích';
        };
        renderWish();
        wishBtn.addEventListener('click', async () => {
          try {
            if (inWish) {
              await API.del(`/api/account/wishlist?productId=${p.id}`);
              inWish = false;
            } else {
              await API.post('/api/account/wishlist', { productId: p.id });
              inWish = true;
            }
            renderWish();
          } catch (err) {
            if (err.status === 401) {
              if (confirm('Vui lòng đăng nhập để lưu sản phẩm yêu thích. Chuyển đến trang đăng nhập?')) {
                window.location.href = U('auth/login.html');
              }
            } else {
              alert(err.message);
            }
          }
        });
      }

      // Wire Product Reviews
      const revListEl = document.getElementById('pdpReviewList');
      const revCountEl = document.getElementById('pdpReviewCount');
      const revFormWrap = document.getElementById('pdpReviewFormWrap');
      function renderReviews(list) {
        if (revCountEl) revCountEl.textContent = (list || []).length;
        if (!revListEl) return;
        if (!list || !list.length) {
          revListEl.innerHTML = '<p style="color:#666;">Chưa có đánh giá nào cho sản phẩm này.</p>';
          return;
        }
        revListEl.innerHTML = list
          .map((r) => {
            const stars = '★'.repeat(r.rating || 5) + '☆'.repeat(Math.max(0, 5 - (r.rating || 5)));
            const dt = r.createdAt ? new Date(r.createdAt).toLocaleDateString('vi-VN') : '';
            return `
              <div style="border-bottom:1px solid #eee;padding:14px 0;">
                <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:4px;">
                  <strong>${esc(r.userName || 'Khách hàng')}</strong>
                  <span style="font-size:12px;color:#888;">${dt}</span>
                </div>
                <div style="color:#f59e0b;letter-spacing:2px;margin-bottom:6px;">${stars}</div>
                <p style="margin:0;color:#333;line-height:1.6;">${esc(r.comment || '')}</p>
              </div>`;
          })
          .join('');
      }
      renderReviews(data.reviews || []);

      if (revFormWrap && data.canReview) {
        revFormWrap.style.display = 'block';
        const my = data.myReview;
        revFormWrap.innerHTML = `
          <form id="pdpReviewForm" style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:8px;padding:16px;">
            <h4 style="margin:0 0 10px;font-size:15px;">${my ? 'Cập nhật đánh giá của bạn' : 'Viết đánh giá sản phẩm'}</h4>
            <div style="display:flex;gap:12px;align-items:center;margin-bottom:10px;">
              <label style="font-size:13px;font-weight:600;">Số sao:</label>
              <select id="pdpReviewRating" class="form-control" style="width:auto;height:36px;">
                ${[5, 4, 3, 2, 1].map((s) => `<option value="${s}" ${(my?.rating || 5) === s ? 'selected' : ''}>${s} sao</option>`).join('')}
              </select>
            </div>
            <textarea id="pdpReviewComment" class="form-control" rows="3" placeholder="Chia sẻ cảm nhận về chất liệu, phom dáng..." required>${esc(my?.comment || '')}</textarea>
            <div style="margin-top:10px;display:flex;gap:10px;">
              <button type="submit" class="btn btn-primary" style="height:38px;padding:0 18px;">${my ? 'Lưu đánh giá' : 'Gửi đánh giá'}</button>
              ${my ? '<button type="button" id="pdpDeleteReviewBtn" class="btn btn-outline" style="height:38px;padding:0 16px;">Xóa đánh giá</button>' : ''}
            </div>
          </form>`;
        document.getElementById('pdpReviewForm')?.addEventListener('submit', async (e) => {
          e.preventDefault();
          try {
            const res = await API.post('/api/reviews', {
              productId: p.id,
              rating: Number(document.getElementById('pdpReviewRating').value),
              comment: document.getElementById('pdpReviewComment').value.trim(),
            });
            renderReviews(res.reviews || []);
            alert(res.message || 'Đã gửi đánh giá.');
          } catch (err) {
            alert(err.message);
          }
        });
        document.getElementById('pdpDeleteReviewBtn')?.addEventListener('click', async () => {
          if (!confirm('Xóa đánh giá của bạn?')) return;
          try {
            const res = await API.del(`/api/reviews?productId=${p.id}`);
            renderReviews(res.reviews || []);
            document.getElementById('pdpReviewComment').value = '';
          } catch (err) {
            alert(err.message);
          }
        });
      }
    } catch (_) {}
  }

  /* 5. Wire Real Login & Register Forms on login.html */
  document.addEventListener('click', (e) => {
    const btn = e.target.closest('[data-toggle-password]');
    if (!btn) return;
    const field = btn.closest('.password-field');
    const input = field?.querySelector('input');
    if (!input) return;
    const showing = input.type === 'text';
    input.type = showing ? 'password' : 'text';
    const eye = btn.querySelector('.icon-eye');
    const eyeOff = btn.querySelector('.icon-eye-off');
    if (eye) eye.style.display = showing ? '' : 'none';
    if (eyeOff) eyeOff.style.display = showing ? 'none' : '';
    btn.setAttribute('aria-label', showing ? 'Hiện mật khẩu' : 'Ẩn mật khẩu');
  });

  function wireAuthForms() {
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
      const clone = loginForm.cloneNode(true);
      loginForm.parentNode.replaceChild(clone, loginForm);
      clone.addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('loginPhone')?.value.trim();
        const password = document.getElementById('loginPassword')?.value;
        try {
          const res = await API.post('/api/auth/login', { email, password });
          if (res.user?.role === 'ADMIN') {
            window.location.href = U('admin/index.html');
          } else {
            window.location.href = U('account/profile.html');
          }
        } catch (err) {
          alert(err.message || 'Email hoặc mật khẩu không đúng.');
        }
      });
    }

    const regForm = document.getElementById('registerForm');
    if (regForm) {
      const clone = regForm.cloneNode(true);
      regForm.parentNode.replaceChild(clone, regForm);
      const otpForm = document.getElementById('registerOtpForm');
      const otpInput = document.getElementById('registerOtpInput');
      const resendBtn = document.getElementById('registerOtpResend');
      let timer = null;

      // Đếm ngược nút "Gửi lại mã" (server cũng chặn gửi lại trong 60 giây)
      function startResendCountdown(seconds) {
        clearInterval(timer);
        let left = seconds;
        const tick = () => {
          resendBtn.disabled = left > 0;
          resendBtn.style.opacity = left > 0 ? '0.5' : '1';
          resendBtn.textContent = left > 0 ? `Gửi lại mã (${left}s)` : 'Gửi lại mã';
          if (left-- <= 0) clearInterval(timer);
        };
        tick();
        timer = setInterval(tick, 1000);
      }

      function showOtpStep(res) {
        document.getElementById('registerOtpEmail').textContent = res.email;
        clone.style.display = 'none';
        otpForm.style.display = '';
        otpInput.value = '';
        otpInput.focus();
        startResendCountdown(res.resendAfterSeconds || 60);
      }

      clone.addEventListener('submit', async (e) => {
        e.preventDefault();
        const inputs = clone.querySelectorAll('input');
        const fullName = `${inputs[0]?.value || ''} ${inputs[1]?.value || ''}`.trim();
        const email = clone.querySelector('input[type="email"]')?.value.trim();
        const password = document.getElementById('registerPassword')?.value;
        try {
          showOtpStep(await API.post('/api/auth/register', { email, fullName, password }));
        } catch (err) {
          alert(err.message || 'Không thể đăng ký.');
        }
      });

      otpForm?.addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
          await API.post('/api/auth/verify-otp', { otp: otpInput.value.trim() });
          window.location.href = U('account/profile.html');
        } catch (err) {
          alert(err.message || 'Mã không đúng.');
          otpInput.select();
        }
      });

      resendBtn?.addEventListener('click', async () => {
        try {
          const res = await API.post('/api/auth/resend-otp', {});
          startResendCountdown(res.resendAfterSeconds || 60);
          alert('Đã gửi lại mã mới tới ' + res.email + '.');
        } catch (err) {
          alert(err.message || 'Không gửi lại được mã.');
        }
      });

      document.getElementById('registerOtpBack')?.addEventListener('click', () => {
        clearInterval(timer);
        otpForm.style.display = 'none';
        clone.style.display = '';
      });
    }
  }

  /* 6. Wire Real Cart & Checkout on cart.html when Backend is live */
  async function hydrateLiveCart() {
    if (!document.getElementById('cartItemsContainer')) return;
    try {
      let state = await API.get('/api/cart');
      let appliedVoucher = null;
      let discountAmount = 0;

      // Clone checkout form FIRST so container & voucher buttons inside it aren't detached later
      const origForm = document.getElementById('cartOrderForm');
      let liveForm = origForm;
      if (origForm) {
        liveForm = origForm.cloneNode(true);
        origForm.parentNode.replaceChild(liveForm, origForm);
      }

      const container = document.getElementById('cartItemsContainer');
      if (!container) return;

      function renderLive() {
        const cart = state.cart || { items: [], subtotal: 0, itemCount: 0 };
        const countEl = document.getElementById('cartItemCountTitle');
        if (countEl) countEl.textContent = cart.itemCount || 0;
        document.querySelectorAll('#headerCartCount').forEach((el) => (el.textContent = cart.itemCount || 0));

        if (!cart.items || !cart.items.length) {
          container.innerHTML = '<p style="padding:24px 0;color:#666;">Giỏ hàng của bạn đang trống.</p>';
        } else {
          container.innerHTML = cart.items
            .map(
              (item) => `
            <div class="cart-item">
              <img src="${API.img(item.image)}" alt="${esc(item.productName)}" class="cart-item-img" />
              <div>
                <a href="${U('shop/product-detail.html?slug=' + encodeURIComponent(item.productSlug))}" class="cart-item-title">${esc(item.productName)}</a>
                <div><span class="cart-return-tag">Đổi ý 15 ngày</span></div>
                <div class="cart-item-variant">${esc(item.colorName)} / ${esc(item.sizeName)}</div>
                <div class="qty-stepper" style="height:34px;border-color:#d1d5db;">
                  <button type="button" data-live-dec="${item.id}" data-vid="${item.variantId}" data-q="${item.quantity}">-</button>
                  <input type="text" value="${item.quantity}" readonly style="width:36px;" />
                  <button type="button" data-live-inc="${item.id}" data-vid="${item.variantId}" data-q="${item.quantity}">+</button>
                </div>
              </div>
              <div style="text-align:right;display:flex;flex-direction:column;justify-content:space-between;height:100%;">
                <button type="button" class="cart-remove-btn" data-live-del="${item.id}" data-vid="${item.variantId}">&times;</button>
                <div class="cart-item-price">${API.formatVND(item.lineTotal)}</div>
              </div>
            </div>`
            )
            .join('');
        }

        const ship = state.shippingFee ?? 30000;
        const total = Math.max(0, (cart.subtotal || 0) - discountAmount + (cart.items?.length ? ship : 0));
        const setTxt = (id, v) => { const el = document.getElementById(id); if (el) el.textContent = v; };
        setTxt('cartSubtotal', API.formatVND(cart.subtotal || 0));
        setTxt('cartDiscountAmount', '-' + API.formatVND(discountAmount));
        setTxt('cartTotal', API.formatVND(total));
        setTxt('cartFixedTotal', API.formatVND(total));
        setTxt('cartFixedSaved', `Đã Giảm: ${API.formatVND(discountAmount)}`);
      }

      container.addEventListener('click', async (e) => {
        const inc = e.target.closest('[data-live-inc]');
        const dec = e.target.closest('[data-live-dec]');
        const del = e.target.closest('[data-live-del]');
        try {
          if (inc) {
            state = await API.put('/api/cart/items', {
              itemId: Number(inc.dataset.liveInc),
              variantId: Number(inc.dataset.vid),
              quantity: Number(inc.dataset.q) + 1,
            });
            renderLive();
          } else if (dec) {
            const nextQ = Math.max(1, Number(dec.dataset.q) - 1);
            state = await API.put('/api/cart/items', {
              itemId: Number(dec.dataset.liveDec),
              variantId: Number(dec.dataset.vid),
              quantity: nextQ,
            });
            renderLive();
          } else if (del) {
            state = await API.del(`/api/cart/items?itemId=${del.dataset.liveDel}&variantId=${del.dataset.vid}`);
            renderLive();
          }
        } catch (err) {
          alert(err.message);
        }
      });

      const vBtn = document.getElementById('applyVoucherBtn');
      if (vBtn) {
        const vClone = vBtn.cloneNode(true);
        vBtn.parentNode.replaceChild(vClone, vBtn);
        vClone.addEventListener('click', async () => {
          const code = document.getElementById('voucherInput')?.value.trim();
          try {
            const res = await API.post('/api/cart/voucher', { code });
            appliedVoucher = res.voucher;
            discountAmount = res.discountAmount;
            renderLive();
            alert(`Áp dụng voucher ${res.voucher.code} thành công (-${API.formatVND(discountAmount)})`);
          } catch (err) {
            alert(err.message);
          }
        });
      }

      if (liveForm) {
        // Check login state: require login before placing order
        let currentUser = null;
        try {
          const me = await API.get('/api/auth/me', { silent: true });
          currentUser = me && me.user ? me.user : null;
        } catch (_) {}

        if (!currentUser) {
          const notice = document.createElement('div');
          notice.style.cssText = 'margin:0 0 18px;padding:14px 16px;border-radius:10px;background:#f0f6ff;border:1px solid #bfdbfe;color:#0b2052;display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;font-size:13.5px;';
          notice.innerHTML = `
            <span>Vui lòng <strong>đăng nhập tài khoản SALTAIR</strong> để tiến hành đặt hàng (giỏ hàng của bạn sẽ được giữ nguyên sau khi đăng nhập).</span>
            <a href="${U('auth/login.html?next=cart/cart.html')}" class="btn btn-primary" style="padding:8px 16px;font-size:12.5px;white-space:nowrap;">Đăng nhập ngay</a>`;
          liveForm.prepend(notice);
        }

        // Load saved addresses for logged-in user & auto-fill default address
        let savedAddresses = [];
        let selectedAddressId = 0;
        const inputs = liveForm.querySelectorAll('input[type="text"], input[type="tel"]');
        const citySelect = liveForm.querySelector('select');

        function fillFormFromAddress(a) {
          if (!a) return;
          if (inputs[0]) inputs[0].value = a.receiverName || '';
          if (inputs[1]) inputs[1].value = a.phone || '';
          if (inputs[2]) inputs[2].value = a.addressLine || '';
          if (inputs[3]) inputs[3].value = a.district || '';
          if (inputs[4]) inputs[4].value = a.ward || '';
          if (citySelect && a.city) {
            const target = a.city.trim().toLowerCase();
            let matched = false;
            for (const opt of citySelect.options) {
              if (opt.textContent.trim().toLowerCase() === target) {
                citySelect.value = opt.value;
                matched = true;
                break;
              }
            }
            if (!matched) {
              const opt = document.createElement('option');
              opt.value = a.city;
              opt.textContent = a.city;
              citySelect.appendChild(opt);
              citySelect.value = a.city;
            }
          }
        }

        if (currentUser) {
          try {
            const addrRes = await API.get('/api/account/addresses', { silent: true });
            savedAddresses = addrRes?.addresses || [];
          } catch (_) {}

          if (savedAddresses.length) {
            const defAddr = savedAddresses.find((a) => a.defaultAddress) || savedAddresses[0];
            selectedAddressId = defAddr.id;
            fillFormFromAddress(defAddr);

            const pickerWrap = document.createElement('div');
            pickerWrap.id = 'savedAddressPicker';
            pickerWrap.style.cssText = 'margin:0 0 18px;';
            const renderPicker = () => {
              pickerWrap.innerHTML = `
                <div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:10px;">
                  <span style="font-size:13.5px;font-weight:700;color:#0b2052;">Địa chỉ giao hàng đã lưu</span>
                  <a href="${U('account/addresses.html')}" style="font-size:12.5px;color:#0072e5;font-weight:600;text-decoration:underline;">Quản lý địa chỉ</a>
                </div>
                <div style="display:grid;gap:10px;">
                  ${savedAddresses
                    .map(
                      (a) => `
                    <label data-pick-addr="${a.id}" style="display:flex;align-items:flex-start;gap:10px;padding:12px 14px;border-radius:10px;border:1.5px solid ${selectedAddressId === a.id ? '#0b2052' : '#e2e8f0'};background:${selectedAddressId === a.id ? '#f8fafc' : '#fff'};cursor:pointer;transition:border-color .15s ease;">
                      <input type="radio" name="savedAddressPick" value="${a.id}" ${selectedAddressId === a.id ? 'checked' : ''} style="margin-top:3px;accent-color:#0b2052;" />
                      <div style="flex:1;min-width:0;">
                        <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;font-size:13.5px;font-weight:700;color:#0f172a;">
                          <span>${esc(a.receiverName)}</span>
                          <span style="font-weight:500;color:#475569;">| ${esc(a.phone)}</span>
                          ${a.defaultAddress ? '<span style="font-size:11px;font-weight:600;padding:2px 8px;border-radius:99px;background:#dbeafe;color:#1d4ed8;">Mặc định</span>' : ''}
                        </div>
                        <div style="font-size:12.5px;color:#475569;margin-top:3px;line-height:1.45;">
                          ${esc(a.fullAddress || [a.addressLine, a.ward, a.district, a.city].filter(Boolean).join(', '))}
                        </div>
                      </div>
                    </label>`
                    )
                    .join('')}
                  <label data-pick-addr="0" style="display:flex;align-items:center;gap:10px;padding:10px 14px;border-radius:10px;border:1.5px dashed ${selectedAddressId === 0 ? '#0b2052' : '#cbd5e1'};background:${selectedAddressId === 0 ? '#f8fafc' : '#fff'};cursor:pointer;font-size:13px;font-weight:600;color:#0b2052;">
                    <input type="radio" name="savedAddressPick" value="0" ${selectedAddressId === 0 ? 'checked' : ''} style="accent-color:#0b2052;" />
                    <span>+ Giao đến địa chỉ khác</span>
                  </label>
                </div>`;
            };
            renderPicker();

            pickerWrap.addEventListener('change', (e) => {
              const radio = e.target.closest('input[name="savedAddressPick"]');
              if (!radio) return;
              const id = Number(radio.value);
              selectedAddressId = id;
              if (id > 0) {
                const found = savedAddresses.find((a) => a.id === id);
                fillFormFromAddress(found);
              } else {
                for (let i = 0; i <= 4; i++) {
                  if (inputs[i]) inputs[i].value = '';
                }
                if (inputs[0]) inputs[0].focus();
              }
              renderPicker();
            });

            // If user manually edits any address field, switch to custom address mode
            for (let i = 0; i <= 4; i++) {
              inputs[i]?.addEventListener('input', () => {
                if (selectedAddressId !== 0) {
                  selectedAddressId = 0;
                  renderPicker();
                }
              });
            }
            citySelect?.addEventListener('change', () => {
              if (selectedAddressId !== 0) {
                selectedAddressId = 0;
                renderPicker();
              }
            });

            const firstFormGroup = liveForm.querySelector('.form-group');
            if (firstFormGroup && firstFormGroup.parentNode) {
              firstFormGroup.parentNode.insertBefore(pickerWrap, firstFormGroup);
            }
          } else {
            // No saved address yet: at least prefill user's fullName & phone
            if (inputs[0] && !inputs[0].value) inputs[0].value = currentUser.fullName || '';
            if (inputs[1] && !inputs[1].value) inputs[1].value = currentUser.phone || '';
          }
        }

        // Sync radio selection styling & fixed bottom bar badge/label
        const payRadios = liveForm.querySelectorAll('input[name="payMethod"], input[name="paymentMethod"]');
        const syncPayBar = () => {
          const checked = liveForm.querySelector('input[name="paymentMethod"]:checked, input[name="payMethod"]:checked');
          const isQR = !!(checked && (checked.value === 'vnpay' || checked.value === 'BANK_TRANSFER' || checked.value === 'payos'));
          liveForm.querySelectorAll('label.radio-option[data-radio-group="payment"]').forEach((lbl) => {
            const inp = lbl.querySelector('input[type="radio"]');
            lbl.classList.toggle('selected', !!(inp && inp.checked));
          });
          const badgeEl = document.getElementById('cartFixedPayBadge');
          const labelEl = document.getElementById('cartFixedPayLabel');
          if (badgeEl) badgeEl.textContent = isQR ? 'VietQR' : 'COD';
          if (labelEl) labelEl.textContent = isQR ? 'Chuyển khoản ngân hàng VietQR (PayOS)' : 'Thanh toán khi giao hàng (COD)';
        };
        payRadios.forEach((r) => r.addEventListener('change', syncPayBar));
        syncPayBar();

        liveForm.addEventListener('submit', async (e) => {
          e.preventDefault();
          if (!currentUser) {
            alert('Vui lòng đăng nhập để tiến hành đặt hàng.');
            window.location.href = U('auth/login.html?next=cart/cart.html');
            return;
          }
          const city = citySelect?.selectedOptions[0]?.textContent || 'TP. Hồ Chí Minh';
          const checkedPay = liveForm.querySelector('input[name="paymentMethod"]:checked, input[name="payMethod"]:checked');
          const payMethod = (checkedPay && (checkedPay.value === 'vnpay' || checkedPay.value === 'BANK_TRANSFER' || checkedPay.value === 'payos'))
            ? 'BANK_TRANSFER'
            : 'COD';
          const fallbackItems = (state.cart?.items || []).map((it) => ({
            variantId: it.variantId,
            quantity: it.quantity,
          }));
          try {
            const payload = {
              addressId: selectedAddressId || 0,
              receiverName: inputs[0]?.value.trim(),
              phone: inputs[1]?.value.trim(),
              addressLine: inputs[2]?.value.trim(),
              district: inputs[3]?.value.trim(),
              ward: inputs[4]?.value.trim(),
              city,
              note: inputs[5]?.value.trim(),
              voucherCode: appliedVoucher ? appliedVoucher.code : null,
              paymentMethod: payMethod,
              items: fallbackItems,
            };
            const res = await API.post('/api/checkout', payload);
            if (payMethod === 'BANK_TRANSFER' && res.paymentEnabled) {
              window.location.href = U(`cart/order-pay.html?code=${encodeURIComponent(res.order.orderCode)}`);
            } else {
              const codeEl = document.getElementById('orderSuccessCode');
              if (codeEl) codeEl.textContent = res.order.orderCode;
              document.getElementById('orderSuccessModal')?.classList.add('open');
            }
          } catch (err) {
            if (window.API && API.hideLoading) API.hideLoading();
            setTimeout(() => alert(err.message), 50);
          }
        });
      }

      renderLive();
    } catch (_) {}
  }

  document.addEventListener('DOMContentLoaded', () => {
    syncAuthHeader();
    hydrateHome();
    hydrateCatalogPage();
    hydrateProductDetail();
    wireAuthForms();
    hydrateLiveCart();
  });
})();

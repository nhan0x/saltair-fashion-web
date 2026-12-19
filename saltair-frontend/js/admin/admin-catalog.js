/**
 * Admin Catalog Module: Products, Product Form (Multipart + Variant Matrix), Categories, Attributes, Trash
 */
(function () {
  'use strict';

  const API = window.SaltairAPI;
  const UI = window.AdminUI;
  if (!API || !UI) return;

  /* ==================== 1. PRODUCTS LIST ==================== */
  async function initProducts() {
    if (document.body.dataset.adminPage !== 'products') return;
    const ctx = await UI.init('products');
    if (!ctx.ready) return;

    const state = { q: '', category: '', page: 1 };
    const tbody = document.getElementById('admProductsBody');
    const pagEl = document.getElementById('admProductsPag');
    const catSel = document.getElementById('prodCatFilter');
    let catsLoaded = false;

    async function load() {
      const qs = new URLSearchParams({ q: state.q, category: state.category, page: String(state.page) });
      const res = await API.get(`/api/admin/products?${qs.toString()}`);
      if (!catsLoaded && catSel) {
        catSel.innerHTML =
          '<option value="">Tất cả danh mục</option>' +
          (res.categories || []).map((c) => `<option value="${UI.esc(c.slug)}">${UI.esc(c.name)}</option>`).join('');
        catsLoaded = true;
      }

      const page = res.page || { items: [], page: 1, totalPages: 1 };
      tbody.innerHTML = page.items.length
        ? page.items
            .map(
              (p) => `
              <tr>
                <td>
                  <div style="display:flex;align-items:center;gap:12px;">
                    <img src="${UI.img(p.imageThumb || p.image)}" class="adm-thumb" alt="" />
                    <div>
                      <strong style="color:#0b2052;">${UI.esc(p.name)}</strong>
                      <div style="font-size:12px;color:#6b7280;">/${UI.esc(p.slug)}</div>
                    </div>
                  </div>
                </td>
                <td>${UI.esc(p.categoryName || '—')}</td>
                <td style="font-weight:700;">${UI.fmtMoney(p.price)}</td>
                <td><span class="badge ${(p.stockTotal || 0) <= 5 ? 'badge--red' : 'badge--green'}">${p.stockTotal ?? 0}</span></td>
                <td>${p.featured ? '<span class="badge badge--blue">Nổi bật</span>' : '<span class="badge badge--gray">Thường</span>'}</td>
                <td>
                  <div style="display:flex;gap:6px;">
                    <a href="product-form.html?id=${p.id}" class="adm-btn adm-btn--sm">Sửa</a>
                    <button type="button" class="adm-btn adm-btn--sm adm-btn--danger" data-del-prod="${p.id}">Xóa</button>
                  </div>
                </td>
              </tr>`
            )
            .join('')
        : '<tr><td colspan="6" style="text-align:center;color:#6b7280;padding:24px;">Không tìm thấy sản phẩm nào.</td></tr>';

      UI.renderPagination(pagEl, page, (pg) => {
        state.page = pg;
        load();
      });
    }

    document.getElementById('admProdFilterForm')?.addEventListener('submit', (e) => {
      e.preventDefault();
      state.q = document.getElementById('prodSearchQ').value.trim();
      state.category = catSel.value;
      state.page = 1;
      load();
    });

    tbody?.addEventListener('click', async (e) => {
      const btn = e.target.closest('[data-del-prod]');
      if (!btn) return;
      if (!confirm('Chuyển sản phẩm này vào Thùng rác?')) return;
      try {
        const res = await API.del(`/api/admin/products/${btn.dataset.delProd}`);
        UI.toast(res.message || 'Đã chuyển vào thùng rác.');
        load();
      } catch (err) {
        alert(err.message);
      }
    });

    await load();
  }

  /* ==================== 2. PRODUCT FORM (CREATE / EDIT) ==================== */
  async function initProductForm() {
    if (document.body.dataset.adminPage !== 'product-form') return;
    const ctx = await UI.init('products');
    if (!ctx.ready) return;

    const id = Number(new URLSearchParams(window.location.search).get('id') || 0);
    const titleEl = document.getElementById('prodFormTitle');
    if (titleEl) titleEl.textContent = id > 0 ? `Chỉnh sửa sản phẩm #${id}` : 'Thêm sản phẩm mới';

    const data = id > 0 ? await API.get(`/api/admin/products/${id}`) : await API.get('/api/admin/products/meta');
    const categories = data.categories || [];
    const colors = data.colors || [];
    const sizes = data.sizes || [];
    const p = data.product || null;
    const stockMap = data.stockMap || {};

    const catSel = document.getElementById('pfCategoryId');
    catSel.innerHTML =
      '<option value="">-- Chọn danh mục --</option>' +
      categories.map((c) => `<option value="${c.id}" ${p?.categoryId === c.id ? 'selected' : ''}>${UI.esc(c.name)}</option>`).join('');

    if (p) {
      document.getElementById('pfId').value = p.id;
      document.getElementById('pfName').value = p.name || '';
      document.getElementById('pfSlug').value = p.slug || '';
      document.getElementById('pfPrice').value = p.price ?? 0;
      document.getElementById('pfDesc').value = p.description || '';
      document.getElementById('pfFeatured').checked = Boolean(p.featured);
      if (p.image) {
        const prev = document.getElementById('pfImagePreview');
        prev.src = UI.img(p.image);
        prev.style.display = 'block';
      }
    }

    // Build Color x Size stock matrix
    const matrixWrap = document.getElementById('variantMatrixWrap');
    if (colors.length && sizes.length) {
      matrixWrap.innerHTML = `
        <div class="adm-table-wrap">
          <table class="adm-table">
            <thead>
              <tr>
                <th>Màu sắc \\ Kích thước</th>
                ${sizes.map((s) => `<th style="text-align:center;">${UI.esc(s.name)}</th>`).join('')}
              </tr>
            </thead>
            <tbody>
              ${colors
                .map(
                  (c) => `
                  <tr>
                    <td><span class="color-dot" style="background:${UI.esc(c.hexCode || '#111')};"></span><strong>${UI.esc(c.name)}</strong></td>
                    ${sizes
                      .map((s) => {
                        const val = stockMap[`${c.id}_${s.id}`] ?? '';
                        return `<td style="text-align:center;">
                          <input type="number" min="0" class="adm-input variant-stock-input"
                            data-cid="${c.id}" data-sid="${s.id}" value="${val}" placeholder="0"
                            style="width:76px;text-align:center;height:34px;" />
                        </td>`;
                      })
                      .join('')}
                  </tr>`
                )
                .join('')}
            </tbody>
          </table>
        </div>`;
    } else {
      matrixWrap.innerHTML = '<p style="color:#6b7280;">Hãy tạo Màu sắc và Kích thước trong mục Thuộc tính trước.</p>';
    }

    document.getElementById('pfImageFile')?.addEventListener('change', (e) => {
      const f = e.target.files?.[0];
      if (!f) return;
      const prev = document.getElementById('pfImagePreview');
      prev.src = URL.createObjectURL(f);
      prev.style.display = 'block';
    });

    document.getElementById('productForm')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const fd = new FormData();
      fd.append('id', document.getElementById('pfId').value || '0');
      fd.append('name', document.getElementById('pfName').value.trim());
      fd.append('slug', document.getElementById('pfSlug').value.trim());
      fd.append('categoryId', catSel.value);
      fd.append('price', document.getElementById('pfPrice').value);
      fd.append('description', document.getElementById('pfDesc').value);
      fd.append('featured', document.getElementById('pfFeatured').checked ? 'true' : 'false');

      const file = document.getElementById('pfImageFile').files?.[0];
      if (file) fd.append('imageFile', file);

      const variants = [];
      document.querySelectorAll('.variant-stock-input').forEach((inp) => {
        if (inp.value !== '') {
          variants.push({
            colorId: Number(inp.dataset.cid),
            sizeId: Number(inp.dataset.sid),
            stock: Number(inp.value),
          });
        }
      });
      fd.append('variantsJson', JSON.stringify(variants));

      try {
        const res = await API.postForm('/api/admin/products', fd);
        UI.toast(res.message || 'Đã lưu sản phẩm.');
        setTimeout(() => (window.location.href = 'products.html'), 700);
      } catch (err) {
        alert(err.message);
      }
    });
  }

  /* ==================== 3. CATEGORIES ==================== */
  async function initCategories() {
    if (document.body.dataset.adminPage !== 'categories') return;
    const ctx = await UI.init('categories');
    if (!ctx.ready) return;

    const tbody = document.getElementById('admCatsBody');
    const form = document.getElementById('catForm');
    let categories = [];

    function render() {
      tbody.innerHTML = categories.length
        ? categories
            .map(
              (c) => `
              <tr>
                <td><img src="${UI.img(c.image)}" class="adm-thumb" alt="" /></td>
                <td><strong>${UI.esc(c.name)}</strong></td>
                <td><code>${UI.esc(c.slug)}</code></td>
                <td>
                  <div style="display:flex;gap:6px;">
                    <button type="button" class="adm-btn adm-btn--sm" data-edit-cat="${c.id}">Sửa</button>
                    <button type="button" class="adm-btn adm-btn--sm adm-btn--danger" data-del-cat="${c.id}">Xóa</button>
                  </div>
                </td>
              </tr>`
            )
            .join('')
        : '<tr><td colspan="4" style="text-align:center;color:#6b7280;padding:24px;">Chưa có danh mục nào.</td></tr>';
    }

    async function load() {
      const res = await API.get('/api/admin/categories');
      categories = res.categories || [];
      render();
    }

    tbody?.addEventListener('click', async (e) => {
      const editBtn = e.target.closest('[data-edit-cat]');
      const delBtn = e.target.closest('[data-del-cat]');
      if (editBtn) {
        const c = categories.find((x) => x.id === Number(editBtn.dataset.editCat));
        if (!c) return;
        form.reset(); // bỏ ảnh đã chọn cho dòng khác, nếu không lưu sẽ ghi nhầm ảnh đó vào danh mục này
        document.getElementById('catId').value = c.id;
        document.getElementById('catName').value = c.name || '';
        document.getElementById('catSlug').value = c.slug || '';
        const prev = document.getElementById('catImagePreview');
        if (prev) {
          if (c.image) prev.src = UI.img(c.image);
          prev.style.display = c.image ? 'block' : 'none';
        }
      } else if (delBtn) {
        if (!confirm('Xóa mềm danh mục này?')) return;
        try {
          const res = await API.del(`/api/admin/categories/${delBtn.dataset.delCat}`);
          categories = res.categories || [];
          render();
          UI.toast('Đã chuyển danh mục vào Thùng rác.');
        } catch (err) {
          alert(err.message);
        }
      }
    });

    form?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const fd = new FormData();
      fd.append('id', document.getElementById('catId').value || '0');
      fd.append('name', document.getElementById('catName').value.trim());
      fd.append('slug', document.getElementById('catSlug').value.trim());
      const f = document.getElementById('catImageFile').files?.[0];
      if (f) fd.append('imageFile', f);
      try {
        const res = await API.postForm('/api/admin/categories', fd);
        categories = res.categories || [];
        render();
        form.reset();
        document.getElementById('catId').value = '0';
        const prev = document.getElementById('catImagePreview');
        if (prev) prev.style.display = 'none';
        UI.toast(res.message || 'Đã lưu danh mục.');
      } catch (err) {
        alert(err.message);
      }
    });

    document.getElementById('catImageFile')?.addEventListener('change', (e) => {
      const f = e.target.files?.[0];
      const prev = document.getElementById('catImagePreview');
      if (f && prev) {
        prev.src = URL.createObjectURL(f);
        prev.style.display = 'block';
      }
    });

    document.getElementById('catResetBtn')?.addEventListener('click', () => {
      form.reset();
      document.getElementById('catId').value = '0';
      const prev = document.getElementById('catImagePreview');
      if (prev) prev.style.display = 'none';
    });

    await load();
  }

  /* ==================== 4. ATTRIBUTES (COLORS & SIZES) ==================== */
  async function initAttributes() {
    if (document.body.dataset.adminPage !== 'attributes') return;
    const ctx = await UI.init('attributes');
    if (!ctx.ready) return;

    const colorsBody = document.getElementById('admColorsBody');
    const sizesBody = document.getElementById('admSizesBody');
    let colors = [];
    let sizes = [];

    function render() {
      colorsBody.innerHTML = colors
        .map(
          (c) => `
          <tr>
            <td><span class="color-dot" style="background:${UI.esc(c.hexCode || '#111')};"></span><strong>${UI.esc(c.name)}</strong></td>
            <td><code>${UI.esc(c.code || '')}</code> / ${UI.esc(c.hexCode || '')}</td>
            <td>
              <button type="button" class="adm-btn adm-btn--sm" data-edit-col="${c.id}">Sửa</button>
              <button type="button" class="adm-btn adm-btn--sm adm-btn--danger" data-del-col="${c.id}">Xóa</button>
            </td>
          </tr>`
        )
        .join('');

      sizesBody.innerHTML = sizes
        .map(
          (s) => `
          <tr>
            <td><strong>${UI.esc(s.name)}</strong></td>
            <td>${s.sortOrder ?? 0}</td>
            <td>
              <button type="button" class="adm-btn adm-btn--sm" data-edit-sz="${s.id}">Sửa</button>
              <button type="button" class="adm-btn adm-btn--sm adm-btn--danger" data-del-sz="${s.id}">Xóa</button>
            </td>
          </tr>`
        )
        .join('');
    }

    async function load() {
      const res = await API.get('/api/admin/attributes');
      colors = res.colors || [];
      sizes = res.sizes || [];
      render();
    }

    document.getElementById('colorForm')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      try {
        const res = await API.post('/api/admin/attributes/colors', {
          id: Number(document.getElementById('colId').value || 0),
          name: document.getElementById('colName').value.trim(),
          code: document.getElementById('colCode').value.trim(),
          hexCode: document.getElementById('colHex').value.trim(),
        });
        colors = res.colors || [];
        render();
        e.target.reset();
        document.getElementById('colId').value = '0';
        UI.toast('Đã lưu màu sắc.');
      } catch (err) {
        alert(err.message);
      }
    });

    document.getElementById('sizeForm')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      try {
        const res = await API.post('/api/admin/attributes/sizes', {
          id: Number(document.getElementById('szId').value || 0),
          name: document.getElementById('szName').value.trim(),
          sortOrder: Number(document.getElementById('szOrder').value || 0),
        });
        sizes = res.sizes || [];
        render();
        e.target.reset();
        document.getElementById('szId').value = '0';
        UI.toast('Đã lưu kích thước.');
      } catch (err) {
        alert(err.message);
      }
    });

    colorsBody?.addEventListener('click', async (e) => {
      const editBtn = e.target.closest('[data-edit-col]');
      const delBtn = e.target.closest('[data-del-col]');
      if (editBtn) {
        const c = colors.find((x) => x.id === Number(editBtn.dataset.editCol));
        if (!c) return;
        document.getElementById('colId').value = c.id;
        document.getElementById('colName').value = c.name || '';
        document.getElementById('colCode').value = c.code || '';
        document.getElementById('colHex').value = c.hexCode || '#111111';
      } else if (delBtn) {
        if (!confirm('Xóa mềm màu sắc này?')) return;
        try {
          const res = await API.del(`/api/admin/attributes/colors/${delBtn.dataset.delCol}`);
          colors = res.colors || [];
          render();
          UI.toast('Đã chuyển màu vào Thùng rác.');
        } catch (err) {
          alert(err.message);
        }
      }
    });

    sizesBody?.addEventListener('click', async (e) => {
      const editBtn = e.target.closest('[data-edit-sz]');
      const delBtn = e.target.closest('[data-del-sz]');
      if (editBtn) {
        const s = sizes.find((x) => x.id === Number(editBtn.dataset.editSz));
        if (!s) return;
        document.getElementById('szId').value = s.id;
        document.getElementById('szName').value = s.name || '';
        document.getElementById('szOrder').value = s.sortOrder ?? 0;
      } else if (delBtn) {
        if (!confirm('Xóa mềm kích thước này?')) return;
        try {
          const res = await API.del(`/api/admin/attributes/sizes/${delBtn.dataset.delSz}`);
          sizes = res.sizes || [];
          render();
          UI.toast('Đã chuyển kích thước vào Thùng rác.');
        } catch (err) {
          alert(err.message);
        }
      }
    });

    await load();
  }

  /* ==================== 5. TRASH ==================== */
  async function initTrash() {
    if (document.body.dataset.adminPage !== 'trash') return;
    const ctx = await UI.init('trash');
    if (!ctx.ready) return;

    const root = document.getElementById('admTrashRoot');

    function section(title, type, items, renderName) {
      return `
        <div class="adm-card">
          <h3 class="adm-card-title" style="margin-bottom:12px;">${title} (${(items || []).length})</h3>
          ${
            items && items.length
              ? `<table class="adm-table">
                  <tbody>
                    ${items
                      .map(
                        (it) => `
                        <tr>
                          <td>${renderName(it)}</td>
                          <td style="text-align:right;">
                            <button type="button" class="adm-btn adm-btn--sm adm-btn--primary" data-restore-type="${type}" data-restore-id="${it.id}">Khôi phục</button>
                          </td>
                        </tr>`
                      )
                      .join('')}
                  </tbody>
                </table>`
              : '<p style="color:#6b7280;margin:0;">Trống.</p>'
          }
        </div>`;
    }

    function render(data) {
      root.innerHTML =
        section('Sản phẩm đã xóa', 'product', data.products, (p) => `<strong>${UI.esc(p.name)}</strong> (${UI.fmtMoney(p.price)})`) +
        section('Danh mục đã xóa', 'category', data.categories, (c) => `<strong>${UI.esc(c.name)}</strong> (<code>${UI.esc(c.slug)}</code>)`) +
        section('Màu sắc đã xóa', 'color', data.colors, (c) => `<span class="color-dot" style="background:${UI.esc(c.hexCode || '#111')};"></span><strong>${UI.esc(c.name)}</strong>`) +
        section('Kích thước đã xóa', 'size', data.sizes, (s) => `<strong>${UI.esc(s.name)}</strong>`);
    }

    const initial = await API.get('/api/admin/trash');
    render(initial);

    root?.addEventListener('click', async (e) => {
      const btn = e.target.closest('[data-restore-id]');
      if (!btn) return;
      try {
        const res = await API.post('/api/admin/trash', {
          type: btn.dataset.restoreType,
          id: Number(btn.dataset.restoreId),
        });
        render(res);
        UI.toast(res.message || 'Đã khôi phục thành công.');
      } catch (err) {
        alert(err.message);
      }
    });
  }

  document.addEventListener('DOMContentLoaded', () => {
    initProducts();
    initProductForm();
    initCategories();
    initAttributes();
    initTrash();
  });
})();

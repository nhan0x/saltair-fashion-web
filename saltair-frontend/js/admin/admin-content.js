/**
 * Admin Content & Users Module: Reviews, Banners, Blogs, Blog Form, Users
 */
(function () {
  'use strict';

  const API = window.SaltairAPI;
  const UI = window.AdminUI;
  if (!API || !UI) return;

  /* ==================== 1. REVIEWS ==================== */
  async function initReviews() {
    if (document.body.dataset.adminPage !== 'reviews') return;
    const ctx = await UI.init('reviews');
    if (!ctx.ready) return;

    const state = { productId: '', status: '', page: 1 };
    const tbody = document.getElementById('admReviewsBody');
    const pagEl = document.getElementById('admReviewsPag');
    const prodSel = document.getElementById('revProdFilter');
    let prodsLoaded = false;

    async function load() {
      const qs = new URLSearchParams({
        productId: state.productId,
        status: state.status,
        page: String(state.page),
      });
      const res = await API.get(`/api/admin/reviews?${qs.toString()}`);
      if (!prodsLoaded && prodSel) {
        prodSel.innerHTML =
          '<option value="">Tất cả sản phẩm</option>' +
          (res.products || []).map((p) => `<option value="${p.id}">${UI.esc(p.name)}</option>`).join('');
        prodsLoaded = true;
      }

      const page = res.page || { items: [], page: 1, totalPages: 1 };
      tbody.innerHTML = page.items.length
        ? page.items
            .map(
              (r) => `
              <tr>
                <td><strong>${UI.esc(r.productName || '#' + r.productId)}</strong></td>
                <td>${UI.esc(r.userName || 'Khách hàng')}</td>
                <td style="color:#f59e0b;letter-spacing:1px;">${'★'.repeat(r.rating || 5)}</td>
                <td style="max-width:340px;">${UI.esc(r.comment || '')}</td>
                <td><span class="badge ${r.hidden ? 'badge--red' : 'badge--green'}">${r.hidden ? 'Đang ẩn' : 'Hiển thị'}</span></td>
                <td>
                  <button type="button" class="adm-btn adm-btn--sm" data-toggle-rev="${r.id}">${r.hidden ? 'Hiện lại' : 'Ẩn đánh giá'}</button>
                </td>
              </tr>`
            )
            .join('')
        : '<tr><td colspan="6" style="text-align:center;color:#6b7280;padding:24px;">Chưa có đánh giá nào.</td></tr>';

      UI.renderPagination(pagEl, page, (pg) => {
        state.page = pg;
        load();
      });
    }

    document.getElementById('admRevFilterForm')?.addEventListener('submit', (e) => {
      e.preventDefault();
      state.productId = prodSel.value;
      state.status = document.getElementById('revStatusFilter').value;
      state.page = 1;
      load();
    });

    tbody?.addEventListener('click', async (e) => {
      const btn = e.target.closest('[data-toggle-rev]');
      if (!btn) return;
      try {
        await API.post(`/api/admin/reviews/${btn.dataset.toggleRev}/toggle`, {});
        UI.toast('Đã cập nhật hiển thị đánh giá.');
        load();
      } catch (err) {
        alert(err.message);
      }
    });

    await load();
  }

  /* ==================== 2. BANNERS ==================== */
  async function initBanners() {
    if (document.body.dataset.adminPage !== 'banners') return;
    const ctx = await UI.init('banners');
    if (!ctx.ready) return;

    const tbody = document.getElementById('admBannersBody');
    const form = document.getElementById('bannerForm');
    let banners = [];

    function render() {
      tbody.innerHTML = banners.length
        ? banners
            .map(
              (b) => `
              <tr>
                <td><img src="${UI.img(b.image)}" class="adm-thumb adm-thumb--wide" alt="" /></td>
                <td>
                  <strong>${UI.esc(b.title)}</strong>
                  <div style="font-size:12px;color:#6b7280;">${UI.esc(b.linkUrl || '—')}</div>
                </td>
                <td>${b.sortOrder ?? 0}</td>
                <td><span class="badge ${b.active ? 'badge--green' : 'badge--gray'}">${b.active ? 'Đang bật' : 'Tắt'}</span></td>
                <td>
                  <div style="display:flex;gap:6px;">
                    <button type="button" class="adm-btn adm-btn--sm" data-edit-ban="${b.id}">Sửa</button>
                    <button type="button" class="adm-btn adm-btn--sm" data-toggle-ban="${b.id}" data-next="${!b.active}">${b.active ? 'Tắt' : 'Bật'}</button>
                    <button type="button" class="adm-btn adm-btn--sm adm-btn--danger" data-del-ban="${b.id}">Xóa</button>
                  </div>
                </td>
              </tr>`
            )
            .join('')
        : '<tr><td colspan="5" style="text-align:center;color:#6b7280;padding:24px;">Chưa có banner nào.</td></tr>';
    }

    async function load() {
      const res = await API.get('/api/admin/banners');
      banners = res.banners || [];
      render();
    }

    tbody?.addEventListener('click', async (e) => {
      const editBtn = e.target.closest('[data-edit-ban]');
      const togBtn = e.target.closest('[data-toggle-ban]');
      const delBtn = e.target.closest('[data-del-ban]');
      try {
        if (editBtn) {
          const b = banners.find((x) => x.id === Number(editBtn.dataset.editBan));
          if (!b) return;
          form.reset(); // bỏ ảnh đã chọn cho banner khác
          document.getElementById('banId').value = b.id;
          document.getElementById('banTitle').value = b.title || '';
          document.getElementById('banLink').value = b.linkUrl || '';
          document.getElementById('banOrder').value = b.sortOrder ?? 0;
          document.getElementById('banActive').checked = Boolean(b.active);
          const prev = document.getElementById('banImagePreview');
          if (prev) {
            if (b.image) prev.src = UI.img(b.image);
            prev.style.display = b.image ? 'block' : 'none';
          }
        } else if (togBtn) {
          const res = await API.post(`/api/admin/banners/${togBtn.dataset.toggleBan}/toggle`, {
            active: togBtn.dataset.next === 'true',
          });
          banners = res.banners || [];
          render();
          UI.toast('Đã cập nhật trạng thái banner.');
        } else if (delBtn) {
          if (!confirm('Xóa banner này?')) return;
          const res = await API.del(`/api/admin/banners/${delBtn.dataset.delBan}`);
          banners = res.banners || [];
          render();
          UI.toast('Đã xóa banner.');
        }
      } catch (err) {
        alert(err.message);
      }
    });

    form?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const fd = new FormData();
      fd.append('id', document.getElementById('banId').value || '0');
      fd.append('title', document.getElementById('banTitle').value.trim());
      fd.append('linkUrl', document.getElementById('banLink').value.trim());
      fd.append('sortOrder', document.getElementById('banOrder').value || '0');
      fd.append('active', document.getElementById('banActive').checked ? 'true' : 'false');
      const f = document.getElementById('banImageFile').files?.[0];
      if (f) fd.append('imageFile', f);
      try {
        const res = await API.postForm('/api/admin/banners', fd);
        banners = res.banners || [];
        render();
        form.reset();
        document.getElementById('banId').value = '0';
        document.getElementById('banActive').checked = true;
        const prev = document.getElementById('banImagePreview');
        if (prev) prev.style.display = 'none';
        UI.toast(res.message || 'Đã lưu banner.');
      } catch (err) {
        alert(err.message);
      }
    });

    document.getElementById('banImageFile')?.addEventListener('change', (e) => {
      const f = e.target.files?.[0];
      const prev = document.getElementById('banImagePreview');
      if (f && prev) {
        prev.src = URL.createObjectURL(f);
        prev.style.display = 'block';
      }
    });

    document.getElementById('banResetBtn')?.addEventListener('click', () => {
      form.reset();
      document.getElementById('banId').value = '0';
      document.getElementById('banActive').checked = true;
      const prev = document.getElementById('banImagePreview');
      if (prev) prev.style.display = 'none';
    });

    await load();
  }

  /* ==================== 3. BLOGS LIST ==================== */
  async function initBlogs() {
    if (document.body.dataset.adminPage !== 'blogs') return;
    const ctx = await UI.init('blogs');
    if (!ctx.ready) return;

    const state = { q: '', page: 1 };
    const tbody = document.getElementById('admBlogsBody');
    const pagEl = document.getElementById('admBlogsPag');

    async function load() {
      const qs = new URLSearchParams({ q: state.q, page: String(state.page) });
      const res = await API.get(`/api/admin/blogs?${qs.toString()}`);
      const page = res.page || { items: [], page: 1, totalPages: 1 };
      tbody.innerHTML = page.items.length
        ? page.items
            .map(
              (b) => `
              <tr>
                <td>
                  <div style="display:flex;align-items:center;gap:12px;">
                    <img src="${UI.img(b.coverImage)}" class="adm-thumb adm-thumb--wide" alt="" />
                    <div>
                      <strong>${UI.esc(b.title)}</strong>
                      <div style="font-size:12px;color:#6b7280;">/${UI.esc(b.slug)}</div>
                    </div>
                  </div>
                </td>
                <td>${UI.esc(b.authorName || 'Admin')}</td>
                <td><span class="badge ${b.published ? 'badge--green' : 'badge--gray'}">${b.published ? 'Đã xuất bản' : 'Bản nháp'}</span></td>
                <td style="font-size:12.5px;color:#6b7280;">${UI.fmtDate(b.createdAt)}</td>
                <td>
                  <div style="display:flex;gap:6px;">
                    <a href="blog-form.html?id=${b.id}" class="adm-btn adm-btn--sm">Sửa</a>
                    <button type="button" class="adm-btn adm-btn--sm" data-toggle-blog="${b.id}">${b.published ? 'Gỡ xuống' : 'Xuất bản'}</button>
                    <button type="button" class="adm-btn adm-btn--sm adm-btn--danger" data-del-blog="${b.id}">Xóa</button>
                  </div>
                </td>
              </tr>`
            )
            .join('')
        : '<tr><td colspan="5" style="text-align:center;color:#6b7280;padding:24px;">Chưa có bài viết nào.</td></tr>';

      UI.renderPagination(pagEl, page, (pg) => {
        state.page = pg;
        load();
      });
    }

    document.getElementById('admBlogFilterForm')?.addEventListener('submit', (e) => {
      e.preventDefault();
      state.q = document.getElementById('blogSearchQ').value.trim();
      state.page = 1;
      load();
    });

    tbody?.addEventListener('click', async (e) => {
      const togBtn = e.target.closest('[data-toggle-blog]');
      const delBtn = e.target.closest('[data-del-blog]');
      try {
        if (togBtn) {
          await API.post(`/api/admin/blogs/${togBtn.dataset.toggleBlog}/toggle`, {});
          UI.toast('Đã cập nhật trạng thái xuất bản.');
          load();
        } else if (delBtn) {
          if (!confirm('Xóa bài viết này?')) return;
          await API.del(`/api/admin/blogs/${delBtn.dataset.delBlog}`);
          UI.toast('Đã xóa bài viết.');
          load();
        }
      } catch (err) {
        alert(err.message);
      }
    });

    await load();
  }

  /* ==================== 4. BLOG FORM ==================== */
  async function initBlogForm() {
    if (document.body.dataset.adminPage !== 'blog-form') return;
    const ctx = await UI.init('blogs');
    if (!ctx.ready) return;

    const id = Number(new URLSearchParams(window.location.search).get('id') || 0);
    const titleEl = document.getElementById('blogFormTitle');
    if (titleEl) titleEl.textContent = id > 0 ? `Chỉnh sửa bài viết #${id}` : 'Viết bài Blog mới';

    if (id > 0) {
      const res = await API.get(`/api/admin/blogs/${id}`);
      const b = res.blog;
      if (b) {
        document.getElementById('bfId').value = b.id;
        document.getElementById('bfTitle').value = b.title || '';
        document.getElementById('bfSlug').value = b.slug || '';
        document.getElementById('bfSummary').value = b.summary || '';
        document.getElementById('bfContent').value = b.content || '';
        document.getElementById('bfPublished').checked = Boolean(b.published);
        if (b.coverImage) {
          const prev = document.getElementById('bfCoverPreview');
          prev.src = UI.img(b.coverImage);
          prev.style.display = 'block';
        }
      }
    }

    document.getElementById('bfImageFile')?.addEventListener('change', (e) => {
      const f = e.target.files?.[0];
      if (!f) return;
      const prev = document.getElementById('bfCoverPreview');
      prev.src = URL.createObjectURL(f);
      prev.style.display = 'block';
    });

    document.getElementById('blogForm')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const fd = new FormData();
      fd.append('id', document.getElementById('bfId').value || '0');
      fd.append('title', document.getElementById('bfTitle').value.trim());
      fd.append('slug', document.getElementById('bfSlug').value.trim());
      fd.append('summary', document.getElementById('bfSummary').value.trim());
      fd.append('content', document.getElementById('bfContent').value);
      fd.append('published', document.getElementById('bfPublished').checked ? 'true' : 'false');
      const f = document.getElementById('bfImageFile').files?.[0];
      if (f) fd.append('imageFile', f);
      try {
        const res = await API.postForm('/api/admin/blogs', fd);
        UI.toast(res.message || 'Đã lưu bài viết.');
        setTimeout(() => (window.location.href = 'blogs.html'), 700);
      } catch (err) {
        alert(err.message);
      }
    });
  }

  /* ==================== 5. USERS ==================== */
  async function initUsers() {
    if (document.body.dataset.adminPage !== 'users') return;
    const ctx = await UI.init('users');
    if (!ctx.ready) return;

    const state = { q: '', role: '', page: 1 };
    const tbody = document.getElementById('admUsersBody');
    const pagEl = document.getElementById('admUsersPag');

    async function load() {
      const qs = new URLSearchParams({ q: state.q, role: state.role, page: String(state.page) });
      const res = await API.get(`/api/admin/users?${qs.toString()}`);
      const page = res.page || { items: [], page: 1, totalPages: 1 };
      tbody.innerHTML = page.items.length
        ? page.items
            .map(
              (u) => `
              <tr>
                <td>#${u.id}</td>
                <td><strong>${UI.esc(u.fullName)}</strong></td>
                <td>${UI.esc(u.email)}</td>
                <td>${UI.esc(u.phone || '—')}</td>
                <td><span class="badge ${u.role === 'ADMIN' ? 'badge--blue' : 'badge--gray'}">${UI.esc(u.role)}</span></td>
                <td>${u.orderCount ?? 0} đơn</td>
                <td style="font-size:12.5px;color:#6b7280;">${UI.fmtDate(u.createdAt)}</td>
              </tr>`
            )
            .join('')
        : '<tr><td colspan="7" style="text-align:center;color:#6b7280;padding:24px;">Không tìm thấy người dùng nào.</td></tr>';

      UI.renderPagination(pagEl, page, (pg) => {
        state.page = pg;
        load();
      });
    }

    document.getElementById('admUserFilterForm')?.addEventListener('submit', (e) => {
      e.preventDefault();
      state.q = document.getElementById('userSearchQ').value.trim();
      state.role = document.getElementById('userRoleFilter').value;
      state.page = 1;
      load();
    });

    await load();
  }

  document.addEventListener('DOMContentLoaded', () => {
    initReviews();
    initBanners();
    initBlogs();
    initBlogForm();
    initUsers();
  });
})();

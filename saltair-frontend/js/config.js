// Cấu hình kết nối duy nhất giữa Frontend (saltair-frontend) và Backend (saltair-backend)
window.SALTAIR_CONFIG = {
  // Localhost dùng http://localhost:8080/saltair; khi deploy Netlify dùng cùng domain (proxy qua netlify.toml)
  API_BASE:
    localStorage.getItem('saltair_api_base') ||
    (/^(localhost|127\.0\.0\.1)$/i.test(window.location.hostname) || window.location.protocol === 'file:'
      ? 'http://localhost:8080/saltair'
      : ''),
};

// Tự động nhận biết độ sâu thư mục module (depth 1: shop/, collections/, cart/, auth/, account/, blog/, info/, admin/)
window.SALTAIR_ROOT = (function () {
  const path = window.location.pathname || '';
  return /\/(shop|collections|cart|auth|account|blog|info|admin)\/[^/]*$/i.test(path) ? '../' : '';
})();

// Tạo đường dẫn tương đối chuẩn từ gốc saltair-frontend/ cho cả link HTML và ảnh cục bộ
window.saltairUrl = function (relPath) {
  if (!relPath) return window.SALTAIR_ROOT + 'index.html';
  if (/^(https?:|data:|javascript:|#|mailto:|tel:)/i.test(relPath)) return relPath;
  const clean = String(relPath).replace(/^(\.\.\/)+/, '').replace(/^\.\//, '').replace(/^\/+/, '');
  return window.SALTAIR_ROOT + clean;
};

// Khai báo favicon một chỗ cho mọi trang; không có thì trình duyệt xin /favicon.ico và nhận 404
if (!document.querySelector('link[rel="icon"]')) {
  const icon = document.createElement('link');
  icon.rel = 'icon';
  icon.href = window.saltairUrl('images/brand/logo-saltair-navy.svg');
  document.head.appendChild(icon);
}

window.resolveAssetUrl = function (path) {
  if (!path) return window.saltairUrl('images/brand/logo-saltair-navy.svg');
  if (/^https?:\/\//i.test(path) || path.startsWith('data:')) return path;
  if (path.startsWith('assets/') || path.startsWith('/assets/')) {
    const clean = path.replace(/^\/+/, '');
    return `${window.SALTAIR_CONFIG.API_BASE.replace(/\/+$/, '')}/${clean}`;
  }
  return window.saltairUrl(path);
};

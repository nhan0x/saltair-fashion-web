// Shared REST API client dùng Session Cookie (credentials: 'include')
window.SaltairAPI = (function () {
  function base() {
    return (window.SALTAIR_CONFIG?.API_BASE || 'http://localhost:8080/saltair').replace(/\/+$/, '');
  }

  async function request(path, options = {}) {
    const url = path.startsWith('http') ? path : `${base()}${path}`;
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
  }

  return {
    get: (path) => request(path, { method: 'GET' }),
    post: (path, body) => request(path, { method: 'POST', body }),
    put: (path, body) => request(path, { method: 'PUT', body }),
    del: (path) => request(path, { method: 'DELETE' }),
    postForm: (path, formData) => request(path, { method: 'POST', body: formData }),
    formatVND: (n) => Number(n || 0).toLocaleString('en-US') + '₫',
    img: (p) => window.resolveAssetUrl(p),
  };
})();

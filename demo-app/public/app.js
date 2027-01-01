// Shared client script for every Lumen Market page.
(function () {
  const TOKEN_KEY = 'lumen.token';
  const USER_KEY = 'lumen.user';
  const page = document.body.dataset.page;

  const money = (cents) => `$${(cents / 100).toFixed(2)}`;
  const $ = (sel, root = document) => root.querySelector(sel);
  const token = () => localStorage.getItem(TOKEN_KEY);

  async function api(path, options = {}) {
    const headers = { 'Content-Type': 'application/json' };
    if (token()) headers.Authorization = `Bearer ${token()}`;
    const res = await fetch(path, { ...options, headers });
    const body = await res.json().catch(() => ({}));
    if (res.status === 401 && page !== 'login') {
      localStorage.removeItem(TOKEN_KEY);
      location.href = `/login.html?next=${encodeURIComponent(location.pathname + location.search)}`;
    }
    return { ok: res.ok, status: res.status, body };
  }

  function el(tag, attrs = {}, children = []) {
    const node = document.createElement(tag);
    for (const [k, v] of Object.entries(attrs)) {
      if (k === 'text') node.textContent = v;
      else if (k.startsWith('on')) node.addEventListener(k.slice(2), v);
      else node.setAttribute(k, v);
    }
    for (const c of [].concat(children)) if (c) node.append(c);
    return node;
  }

  function toast(message, kind = 'info') {
    const t = el('div', {
      class: `toast toast-${kind}`,
      role: 'status',
      'data-testid': 'toast',
      text: message,
    });
    document.body.append(t);
    setTimeout(() => t.remove(), 2500);
  }

  async function refreshCartBadge() {
    const badge = $('[data-testid="cart-count"]');
    if (!badge || !token()) return;
    const { ok, body } = await api('/api/cart');
    if (ok) badge.textContent = String(body.itemCount);
  }

  function renderHeader() {
    const header = $('#site-header');
    if (!header) return;
    const user = JSON.parse(localStorage.getItem(USER_KEY) || 'null');
    header.append(
      el('a', { href: '/products.html', class: 'brand', 'data-testid': 'brand', text: 'Lumen Market' }),
      el('nav', { 'aria-label': 'Main' }, [
        el('a', { href: '/products.html', text: 'Shop' }),
        el('a', { href: '/orders.html', 'data-testid': 'nav-orders', text: 'Orders' }),
        el('a', { href: '/cart.html', 'data-testid': 'nav-cart' }, [
          'Cart (',
          el('span', { 'data-testid': 'cart-count', text: '0' }),
          ')',
        ]),
      ]),
      el('div', { class: 'account' }, [
        el('span', { 'data-testid': 'user-name', text: user ? user.name : '' }),
        el('button', {
          type: 'button',
          class: 'link',
          'data-testid': 'logout',
          text: 'Sign out',
          onclick: () => {
            localStorage.removeItem(TOKEN_KEY);
            localStorage.removeItem(USER_KEY);
            location.href = '/login.html';
          },
        }),
      ]),
    );
    refreshCartBadge();
  }

  // ---------- pages ----------
  const pages = {
    login() {
      const form = $('#login-form');
      const error = $('[data-testid="login-error"]');
      form.addEventListener('submit', async (e) => {
        e.preventDefault();
        error.hidden = true;
        const { ok, body } = await api('/api/auth/login', {
          method: 'POST',
          body: JSON.stringify({ email: form.email.value, password: form.password.value }),
        });
        if (!ok) {
          error.textContent = body.error || 'Sign in failed';
          error.hidden = false;
          return;
        }
        localStorage.setItem(TOKEN_KEY, body.token);
        localStorage.setItem(USER_KEY, JSON.stringify(body.user));
        const next = new URLSearchParams(location.search).get('next');
        location.href = next && next.startsWith('/') ? next : '/products.html';
      });
    },

    async products() {
      const grid = $('[data-testid="product-grid"]');
      const empty = $('[data-testid="empty-results"]');
      const search = $('[data-testid="search-input"]');
      const category = $('[data-testid="category-filter"]');
      const sort = $('[data-testid="sort-select"]');

      async function load() {
        const params = new URLSearchParams();
        if (search.value) params.set('q', search.value);
        if (category.value) params.set('category', category.value);
        if (sort.value) params.set('sort', sort.value);
        const errorBox = $('[data-testid="products-error"]');
        const { ok, body } = await api(`/api/products?${params}`);
        errorBox.hidden = ok;
        if (!ok) {
          grid.replaceChildren();
          empty.hidden = true;
          $('[data-testid="result-count"]').textContent = '';
          return;
        }
        grid.replaceChildren(
          ...body.items.map((p) =>
            el('article', { class: 'card', 'data-testid': 'product-card', 'data-product-id': p.id }, [
              el('h3', { 'data-testid': 'product-name', text: p.name }),
              el('p', { class: 'muted', 'data-testid': 'product-category', text: p.category }),
              el('p', { class: 'price', 'data-testid': 'product-price', text: money(p.price) }),
              el('p', { class: 'muted', 'data-testid': 'product-stock', text: `${p.stock} in stock` }),
              el('button', {
                type: 'button',
                'data-testid': 'add-to-cart',
                text: 'Add to cart',
                onclick: async () => {
                  const r = await api('/api/cart/items', {
                    method: 'POST',
                    body: JSON.stringify({ productId: p.id, quantity: 1 }),
                  });
                  if (r.ok) {
                    $('[data-testid="cart-count"]').textContent = String(r.body.itemCount);
                    toast(`${p.name} added to cart`, 'success');
                  } else {
                    toast(r.body.error, 'error');
                  }
                },
              }),
            ]),
          ),
        );
        empty.hidden = body.items.length > 0;
        $('[data-testid="result-count"]').textContent = `${body.total} products`;
      }

      let timer;
      search.addEventListener('input', () => {
        clearTimeout(timer);
        timer = setTimeout(load, 200);
      });
      category.addEventListener('change', load);
      $('[data-testid="products-retry"]').addEventListener('click', load);
      sort.addEventListener('change', load);
      await load();
    },

    async cart() {
      const list = $('[data-testid="cart-items"]');
      const empty = $('[data-testid="cart-empty"]');
      const summary = $('[data-testid="cart-summary"]');

      function render(cart) {
        list.replaceChildren(
          ...cart.items.map((i) =>
            el('li', { class: 'line', 'data-testid': 'cart-line', 'data-product-id': i.productId }, [
              el('span', { class: 'grow', 'data-testid': 'line-name', text: i.name }),
              el('label', {}, [
                'Qty ',
                el('input', {
                  type: 'number',
                  min: '1',
                  max: '10',
                  value: String(i.quantity),
                  'data-testid': 'line-quantity',
                  'aria-label': `Quantity for ${i.name}`,
                  onchange: async (e) => {
                    const r = await api(`/api/cart/items/${i.productId}`, {
                      method: 'PUT',
                      body: JSON.stringify({ quantity: Number(e.target.value) }),
                    });
                    if (r.ok) render(r.body);
                    else toast(r.body.error, 'error');
                  },
                }),
              ]),
              el('span', { 'data-testid': 'line-total', text: money(i.lineTotal) }),
              el('button', {
                type: 'button',
                class: 'link',
                'data-testid': 'line-remove',
                text: 'Remove',
                onclick: async () => {
                  const r = await api(`/api/cart/items/${i.productId}`, { method: 'DELETE' });
                  if (r.ok) render(r.body);
                },
              }),
            ]),
          ),
        );
        $('[data-testid="cart-subtotal"]').textContent = money(cart.subtotal);
        $('[data-testid="cart-count"]').textContent = String(cart.itemCount);
        empty.hidden = cart.items.length > 0;
        summary.hidden = cart.items.length === 0;
      }

      const { body } = await api('/api/cart');
      render(body);
    },

    async checkout() {
      const form = $('#checkout-form');
      const { body: cart } = await api('/api/cart');
      $('[data-testid="checkout-subtotal"]').textContent = money(cart.subtotal);
      if (!cart.items.length) {
        $('[data-testid="checkout-error"]').textContent = 'Your cart is empty';
        $('[data-testid="checkout-error"]').hidden = false;
      }
      form.addEventListener('submit', async (e) => {
        e.preventDefault();
        form.querySelectorAll('.field-error').forEach((n) => (n.textContent = ''));
        $('[data-testid="checkout-error"]').hidden = true;
        const shipping = Object.fromEntries(new FormData(form));
        const r = await api('/api/orders', { method: 'POST', body: JSON.stringify({ shipping }) });
        if (r.ok) {
          location.href = `/order.html?id=${encodeURIComponent(r.body.id)}`;
          return;
        }
        if (r.body.details) {
          for (const [field, msg] of Object.entries(r.body.details)) {
            const slot = $(`[data-testid="error-${field}"]`);
            if (slot) slot.textContent = msg;
          }
        } else {
          $('[data-testid="checkout-error"]').textContent = r.body.error;
          $('[data-testid="checkout-error"]').hidden = false;
        }
      });
    },

    async order() {
      const id = new URLSearchParams(location.search).get('id');
      const { ok, body } = await api(`/api/orders/${encodeURIComponent(id)}`);
      if (!ok) {
        $('[data-testid="order-heading"]').textContent = 'Order not found';
        return;
      }
      $('[data-testid="order-id"]').textContent = body.id;
      $('[data-testid="order-status"]').textContent = body.status;
      $('[data-testid="order-subtotal"]').textContent = money(body.subtotal);
      $('[data-testid="order-shipping"]').textContent = money(body.shippingCost);
      $('[data-testid="order-tax"]').textContent = money(body.tax);
      $('[data-testid="order-total"]').textContent = money(body.total);
    },

    async orders() {
      const { body } = await api('/api/orders');
      const tbody = $('[data-testid="orders-table"] tbody');
      tbody.replaceChildren(
        ...body.items.map((o) =>
          el('tr', { 'data-testid': 'order-row' }, [
            el('td', {}, [el('a', { href: `/order.html?id=${o.id}`, text: o.id })]),
            el('td', { text: o.status }),
            el('td', { text: String(o.items.reduce((n, i) => n + i.quantity, 0)) }),
            el('td', { text: money(o.total) }),
          ]),
        ),
      );
      $('[data-testid="orders-empty"]').hidden = body.items.length > 0;
    },
  };

  const protectedPage = page !== 'login';
  if (protectedPage && !token()) {
    location.href = `/login.html?next=${encodeURIComponent(location.pathname + location.search)}`;
    return;
  }
  renderHeader();
  if (pages[page]) pages[page]();
})();

// Lumen Market: a small demo store used as the system under test.
// Plain Node.js (no dependencies) so it starts in under a second locally and in CI.
'use strict';

const http = require('node:http');
const fs = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');
const { PRODUCTS, SEED_USERS } = require('./data');

const PORT = Number(process.env.PORT || 3100);
const TEST_HOOKS = process.env.TEST_HOOKS === '1';
const PUBLIC_DIR = path.join(__dirname, 'public');

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.svg': 'image/svg+xml',
};

let state;
function resetState() {
  state = {
    users: new Map(SEED_USERS.map((u) => [u.email, { ...u }])),
    sessions: new Map(), // token -> email
    carts: new Map(), // email -> Map(productId -> quantity)
    orders: [], // { id, email, ... }
    nextOrder: 1001,
  };
}
resetState();

// ---------- helpers ----------
function send(res, status, body) {
  res.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8' });
  res.end(JSON.stringify(body));
}
function fail(res, status, error, details) {
  send(res, status, details ? { error, details } : { error });
}
function readJson(req) {
  return new Promise((resolve) => {
    let raw = '';
    req.on('data', (chunk) => {
      raw += chunk;
      if (raw.length > 1e6) req.destroy();
    });
    req.on('end', () => {
      if (!raw) return resolve({});
      try {
        resolve(JSON.parse(raw));
      } catch {
        resolve(null);
      }
    });
  });
}
function currentUser(req) {
  const header = req.headers.authorization || '';
  const token = header.startsWith('Bearer ') ? header.slice(7) : '';
  const email = state.sessions.get(token);
  return email ? state.users.get(email) : null;
}
function publicUser(u) {
  return { email: u.email, name: u.name };
}
function cartOf(email) {
  if (!state.carts.has(email)) state.carts.set(email, new Map());
  return state.carts.get(email);
}
function cartView(email) {
  const items = [...cartOf(email)].map(([productId, quantity]) => {
    const p = PRODUCTS.find((x) => x.id === productId);
    return { productId, name: p.name, unitPrice: p.price, quantity, lineTotal: p.price * quantity };
  });
  const subtotal = items.reduce((sum, i) => sum + i.lineTotal, 0);
  return { items, itemCount: items.reduce((n, i) => n + i.quantity, 0), subtotal };
}
const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const SHIPPING_FLAT = 599; // cents
const TAX_RATE = 0.08;

// ---------- API ----------
async function api(req, res, url) {
  const route = `${req.method} ${url.pathname}`;
  const parts = url.pathname.split('/').filter(Boolean); // ['api', ...]

  if (route === 'GET /api/health') return send(res, 200, { status: 'ok' });

  if (route === 'POST /api/test/reset') {
    if (!TEST_HOOKS) return fail(res, 404, 'Not found');
    resetState();
    return send(res, 200, { reset: true });
  }

  if (route === 'POST /api/auth/register') {
    const body = await readJson(req);
    if (!body) return fail(res, 400, 'Invalid JSON');
    const details = {};
    if (!body.email || !EMAIL_RE.test(body.email)) details.email = 'A valid email is required';
    if (!body.password || String(body.password).length < 8)
      details.password = 'Password must be at least 8 characters';
    if (!body.name || !String(body.name).trim()) details.name = 'Name is required';
    if (Object.keys(details).length) return fail(res, 400, 'Validation failed', details);
    if (state.users.has(body.email)) return fail(res, 409, 'Email already registered');
    const user = {
      email: body.email,
      password: String(body.password),
      name: String(body.name).trim(),
      locked: false,
    };
    state.users.set(user.email, user);
    return send(res, 201, { user: publicUser(user) });
  }

  if (route === 'POST /api/auth/login') {
    const body = await readJson(req);
    if (!body) return fail(res, 400, 'Invalid JSON');
    const user = state.users.get(body.email);
    if (!user || user.password !== body.password) return fail(res, 401, 'Email or password is incorrect');
    if (user.locked) return fail(res, 403, 'This account is locked');
    const token = `tok_${crypto.randomBytes(16).toString('hex')}`;
    state.sessions.set(token, user.email);
    return send(res, 200, { token, user: publicUser(user) });
  }

  if (route === 'GET /api/products') {
    const q = (url.searchParams.get('q') || '').toLowerCase().trim();
    const category = url.searchParams.get('category') || '';
    const sort = url.searchParams.get('sort') || '';
    let items = PRODUCTS.filter(
      (p) => (!q || p.name.toLowerCase().includes(q)) && (!category || p.category === category),
    );
    if (sort === 'price-asc') items = [...items].sort((a, b) => a.price - b.price);
    if (sort === 'price-desc') items = [...items].sort((a, b) => b.price - a.price);
    return send(res, 200, { items, total: items.length });
  }

  if (req.method === 'GET' && parts[1] === 'products' && parts.length === 3) {
    const p = PRODUCTS.find((x) => x.id === parts[2]);
    return p ? send(res, 200, p) : fail(res, 404, 'Product not found');
  }

  // Everything below needs a signed-in user.
  const user = currentUser(req);
  if (!user) return fail(res, 401, 'Sign in required');

  if (route === 'GET /api/me') return send(res, 200, publicUser(user));

  if (route === 'GET /api/cart') return send(res, 200, cartView(user.email));

  if (route === 'POST /api/cart/items') {
    const body = await readJson(req);
    if (!body) return fail(res, 400, 'Invalid JSON');
    const p = PRODUCTS.find((x) => x.id === body.productId);
    if (!p) return fail(res, 404, 'Product not found');
    const qty = Number(body.quantity ?? 1);
    if (!Number.isInteger(qty) || qty < 1 || qty > 10)
      return fail(res, 400, 'Quantity must be between 1 and 10');
    const cart = cartOf(user.email);
    const next = (cart.get(p.id) || 0) + qty;
    if (next > p.stock) return fail(res, 409, `Only ${p.stock} in stock`);
    cart.set(p.id, next);
    return send(res, 200, cartView(user.email));
  }

  if (req.method === 'PUT' && parts[1] === 'cart' && parts[2] === 'items' && parts[3]) {
    const body = await readJson(req);
    if (!body) return fail(res, 400, 'Invalid JSON');
    const cart = cartOf(user.email);
    if (!cart.has(parts[3])) return fail(res, 404, 'Item not in cart');
    const qty = Number(body.quantity);
    if (!Number.isInteger(qty) || qty < 1 || qty > 10)
      return fail(res, 400, 'Quantity must be between 1 and 10');
    cart.set(parts[3], qty);
    return send(res, 200, cartView(user.email));
  }

  if (req.method === 'DELETE' && parts[1] === 'cart' && parts[2] === 'items' && parts[3]) {
    const cart = cartOf(user.email);
    if (!cart.delete(parts[3])) return fail(res, 404, 'Item not in cart');
    return send(res, 200, cartView(user.email));
  }

  if (route === 'POST /api/orders') {
    const body = await readJson(req);
    if (!body) return fail(res, 400, 'Invalid JSON');
    const cart = cartView(user.email);
    if (!cart.items.length) return fail(res, 400, 'Your cart is empty');
    const s = body.shipping || {};
    const details = {};
    for (const field of ['fullName', 'address', 'city']) {
      if (!s[field] || !String(s[field]).trim()) details[field] = 'Required';
    }
    if (!/^\d{5}$/.test(String(s.zip || ''))) details.zip = 'Enter a 5-digit ZIP code';
    if (Object.keys(details).length) return fail(res, 400, 'Validation failed', details);
    const tax = Math.round(cart.subtotal * TAX_RATE);
    const order = {
      id: `ORD-${state.nextOrder++}`,
      email: user.email,
      status: 'CONFIRMED',
      items: cart.items,
      subtotal: cart.subtotal,
      shippingCost: SHIPPING_FLAT,
      tax,
      total: cart.subtotal + SHIPPING_FLAT + tax,
      shipping: { fullName: s.fullName, address: s.address, city: s.city, zip: String(s.zip) },
      createdAt: new Date().toISOString(),
    };
    state.orders.push(order);
    cartOf(user.email).clear();
    const { email, ...view } = order;
    return send(res, 201, view);
  }

  if (route === 'GET /api/orders') {
    const items = state.orders
      .filter((o) => o.email === user.email)
      .map(({ email, ...o }) => o)
      .reverse();
    return send(res, 200, { items, total: items.length });
  }

  if (req.method === 'GET' && parts[1] === 'orders' && parts[2]) {
    const order = state.orders.find((o) => o.id === parts[2] && o.email === user.email);
    if (!order) return fail(res, 404, 'Order not found');
    const { email, ...view } = order;
    return send(res, 200, view);
  }

  return fail(res, 404, 'Not found');
}

// ---------- static pages ----------
function serveStatic(res, pathname) {
  const file = pathname === '/' ? '/products.html' : pathname;
  const resolved = path.normalize(path.join(PUBLIC_DIR, file));
  if (!resolved.startsWith(PUBLIC_DIR)) return fail(res, 403, 'Forbidden');
  fs.readFile(resolved, (err, data) => {
    if (err) {
      res.writeHead(404, { 'Content-Type': 'text/plain' });
      return res.end('Not found');
    }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(resolved)] || 'application/octet-stream' });
    res.end(data);
  });
}

const server = http.createServer((req, res) => {
  const url = new URL(req.url, `http://${req.headers.host || 'localhost'}`);
  if (url.pathname.startsWith('/api/')) {
    api(req, res, url).catch((e) => fail(res, 500, e.message));
  } else {
    serveStatic(res, url.pathname);
  }
});

server.listen(PORT, () => {
  console.log(`Lumen Market running on http://localhost:${PORT}${TEST_HOOKS ? ' (test hooks on)' : ''}`);
});

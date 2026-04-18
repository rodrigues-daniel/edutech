const THEME_KEY = 'et-theme';
const USER_KEY  = 'et-user';
const SESS_KEY  = 'et-session';

function applyTheme(t) {
  document.getElementById('theme-css').href = '/css/' + t + '.css';
  document.documentElement.dataset.theme = t;
  localStorage.setItem(THEME_KEY, t);
  const btn = document.getElementById('btn-theme');
  if (btn) btn.textContent = t === 'light' ? '◑' : '◐';
}
function toggleTheme() {
  applyTheme(localStorage.getItem(THEME_KEY) === 'dark' ? 'light' : 'dark');
}
function initTheme() {
  applyTheme(localStorage.getItem(THEME_KEY) || 'light');
}

function uid() {
  let v = localStorage.getItem(USER_KEY);
  if (!v) { v = 'u' + Date.now(); localStorage.setItem(USER_KEY, v); }
  return v;
}
function sid() {
  let v = localStorage.getItem(SESS_KEY);
  if (!v) { v = 's' + Date.now() + Math.random().toString(36).slice(2,6); localStorage.setItem(SESS_KEY, v); }
  return v;
}

const _routes = {};
function route(hash, fn) { _routes[hash] = fn; }
function go(hash) { location.hash = hash; }

function handleRoute() {
  const h = location.hash.replace('#','') || 'dashboard';
  const el = document.getElementById('view');
  if (!el) return;
  const fn = _routes[h];
  if (fn) fn(el); else el.innerHTML = '<p style="padding:40px;color:var(--text2)">Página não encontrada.</p>';
  document.querySelectorAll('[data-route]').forEach(n =>
    n.classList.toggle('active', n.dataset.route === h));
}
window.addEventListener('hashchange', handleRoute);

async function api(path, opts = {}) {
  const r = await fetch('/api' + path, {
    headers: { 'Content-Type': 'application/json' },
    ...opts
  });
  if (!r.ok) { const e = await r.json().catch(() => ({})); throw new Error(e.message || r.statusText); }
  return r.json();
}
const POST   = (p, b)  => api(p, { method: 'POST',   body: JSON.stringify(b) });
const DELETE = (p)     => api(p, { method: 'DELETE' });

function toast(msg, type = 'info') {
  let c = document.getElementById('toasts');
  if (!c) { c = document.createElement('div'); c.id = 'toasts'; document.body.appendChild(c); }
  const t = document.createElement('div');
  t.className = 'toast toast-' + type;
  t.textContent = msg;
  c.appendChild(t);
  requestAnimationFrame(() => t.classList.add('in'));
  setTimeout(() => { t.classList.remove('in'); setTimeout(() => t.remove(), 280); }, 3400);
}

function spin(el) {
  el.innerHTML = '<div class="spin-wrap"><span class="spinner"></span></div>';
}

function esc(s) {
  return String(s ?? '').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}

function badge(diff) {
  const m = { EASY: ['Fácil','ok'], MEDIUM: ['Médio','warn'], HARD: ['Difícil','danger'] };
  const [l, c] = m[diff] || ['—',''];
  return `<span class="badge badge-${c}">${l}</span>`;
}

function fmtDate(s) {
  if (!s) return '—';
  return new Date(s).toLocaleDateString('pt-BR', { day:'2-digit', month:'short', year:'numeric' });
}

document.addEventListener('DOMContentLoaded', () => {
  initTheme();
  document.getElementById('btn-theme')?.addEventListener('click', toggleTheme);
});
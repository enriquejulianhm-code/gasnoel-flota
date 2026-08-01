// Utilidades compartidas del cliente. El JWT viaja en una cookie HttpOnly,
// por lo que fetch (same-origin) lo envia automaticamente.
const CTX = (window.CTX !== undefined) ? window.CTX : (document.body.getAttribute('data-ctx') || '');
const API = CTX + '/api';

async function api(path, opts = {}) {
  const res = await fetch(API + path, {
    headers: { 'Content-Type': 'application/json' },
    credentials: 'same-origin',
    ...opts
  });
  if (res.status === 401) { window.location = CTX + '/login.jsp'; return; }
  let data = null;
  try { data = await res.json(); } catch (e) { /* sin cuerpo */ }
  if (!res.ok) throw new Error((data && data.error) || 'Error ' + res.status);
  return data;
}

async function logout() {
  try { await api('/auth/logout', { method: 'POST' }); } catch (e) {}
  window.location = CTX + '/login.jsp';
}

// Usuario en sesion (cacheado).
let ME = null;
async function me() {
  if (!ME) ME = await api('/auth/me');
  return ME;
}
async function isAdmin() {
  return (await me()).rol === 'ADMINISTRADOR';
}

function esc(s) {
  if (s === null || s === undefined) return '';
  return String(s).replace(/[&<>"']/g, c =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

function fmtFecha(iso) {
  if (!iso) return '';
  const d = new Date(iso);
  if (isNaN(d)) return iso;
  return d.toLocaleString('es-MX', { dateStyle: 'short', timeStyle: 'short' });
}

// Badges con clases de Bootstrap
function semaforoBadge(color) {
  const map = { VERDE: 'text-bg-success', AMARILLO: 'text-bg-warning', ROJO: 'text-bg-danger' };
  return `<span class="badge ${map[color] || 'text-bg-secondary'}">${color}</span>`;
}

function estadoBadge(estado) {
  const map = {
    DISPONIBLE: 'text-bg-success', RESERVADO: 'text-bg-primary', EN_USO: 'text-bg-warning',
    EN_TALLER: 'text-bg-danger', INACTIVO: 'text-bg-secondary',
    PENDIENTE: 'text-bg-warning', APROBADA: 'text-bg-primary', RECHAZADA: 'text-bg-danger',
    CERRADA: 'text-bg-secondary'
  };
  return `<span class="badge ${map[estado] || 'text-bg-secondary'}">${estado}</span>`;
}

// Mensajes tipo alerta de Bootstrap
function showMsg(id, texto, tipo) {
  const el = document.getElementById(id);
  if (!el) return;
  el.textContent = texto;
  el.className = 'alert py-2 mb-3 ' + (tipo === 'err' ? 'alert-danger' : 'alert-success');
}

// Toggle de la barra lateral en pantallas chicas
document.addEventListener('DOMContentLoaded', () => {
  const btn = document.getElementById('btnSidebar');
  const side = document.getElementById('sidebar');
  if (btn && side) btn.addEventListener('click', () => side.classList.toggle('show'));
});

let ADMIN = false;
let vehiculos = [];

async function cargar() {
  ADMIN = window.ES_ADMIN === true;
  const flota = await api('/vehiculos');
  vehiculos = flota.map(vw => vw.vehiculo);
  document.getElementById('s_veh').innerHTML = vehiculos
    .filter(v => v.estado !== 'INACTIVO' && v.estado !== 'EN_TALLER')
    .map(v => `<option value="${v.id}">${esc(v.numeroEconomico)} - ${esc(v.marca)} ${esc(v.modelo)}</option>`).join('');

  const sol = await api('/solicitudes');
  const t = document.getElementById('tbl');
  if (!sol.length) { t.innerHTML = '<tr><td colspan="10" class="text-muted">Sin solicitudes</td></tr>'; return; }
  t.innerHTML = sol.map(s => `<tr>
    <td>${s.id}</td><td>${esc(s.vehiculoEconomico)}</td><td>${esc(s.solicitanteNombre)}</td>
    <td>${esc(s.proposito)}</td><td>${esc(s.destino)}</td>
    <td>${fmtFecha(s.fechaSalida)}</td><td>${fmtFecha(s.fechaRegreso)}</td>
    <td>${s.kmRecorridos ?? ''}</td><td>${estadoBadge(s.estado)}</td>
    <td>${acciones(s)}</td></tr>`).join('');
}

function acciones(s) {
  let b = '';
  if (ADMIN && s.estado === 'PENDIENTE') {
    b += `<button class="btn btn-sm btn-success" onclick="accion(${s.id},'aprobar')">Aprobar</button> `;
    b += `<button class="btn btn-sm btn-danger" onclick="accion(${s.id},'rechazar')">Rechazar</button> `;
    b += `<button class="btn btn-sm btn-outline-secondary" onclick="reasignar(${s.id})">Reasignar</button>`;
  }
  if (s.estado === 'APROBADA') b += `<button class="btn btn-sm btn-primary" onclick="iniciar(${s.id})">Iniciar viaje</button>`;
  if (s.estado === 'EN_USO' || s.estado === 'APROBADA')
    b += ` <button class="btn btn-sm btn-outline-secondary" onclick="cerrar(${s.id})">Cerrar</button>`;
  return b || '<span class="text-muted">-</span>';
}

async function crear() {
  try {
    await api('/solicitudes', { method: 'POST', body: JSON.stringify({
      vehiculoId: parseInt(document.getElementById('s_veh').value),
      proposito: document.getElementById('s_prop').value,
      destino: document.getElementById('s_dest').value,
      fechaSalida: document.getElementById('s_sal').value,
      fechaRegreso: document.getElementById('s_reg').value
    })});
    showMsg('cmsg', 'Solicitud registrada', 'ok'); cargar();
  } catch (e) { showMsg('cmsg', e.message, 'err'); }
}
async function accion(id, acc) {
  try { await api(`/solicitudes/${id}/${acc}`, { method: 'POST', body: '{}' }); cargar(); }
  catch (e) { alert(e.message); }
}
async function reasignar(id) {
  const nv = prompt('ID del vehiculo destino:');
  if (!nv) return;
  try { await api(`/solicitudes/${id}/reasignar`, { method: 'POST', body: JSON.stringify({ vehiculoId: parseInt(nv) }) }); cargar(); }
  catch (e) { alert(e.message); }
}
async function iniciar(id) {
  const od = prompt('Odometro inicial (km):');
  if (od === null) return;
  try { await api(`/solicitudes/${id}/iniciar`, { method: 'POST', body: JSON.stringify({ odometro: parseInt(od) }) }); cargar(); }
  catch (e) { alert(e.message); }
}
async function cerrar(id) {
  const od = prompt('Odometro final (km):');
  if (od === null) return;
  const obs = prompt('Observaciones (opcional):') || '';
  try {
    const bit = await api(`/solicitudes/${id}/cerrar`, { method: 'POST', body: JSON.stringify({ odometro: parseInt(od), observaciones: obs }) });
    alert('Viaje cerrado. Bitacora #' + bit.id + ' generada (' + bit.kmRecorridos + ' km).');
    cargar();
  } catch (e) { alert(e.message); }
}
cargar().catch(e => alert(e.message));

let vehiculos = [];
async function cargar() {
  const flota = await api('/vehiculos');
  vehiculos = flota.map(vw => vw.vehiculo);
  const opts = vehiculos.map(v => `<option value="${v.id}">${esc(v.numeroEconomico)} - ${esc(v.marca)} ${esc(v.modelo)}</option>`).join('');
  document.getElementById('c_veh').innerHTML = opts;
  document.getElementById('r_veh').innerHTML = opts;
  await listar();
  if (vehiculos.length) verRendimiento();
}
async function listar() {
  const data = await api('/combustible');
  const t = document.getElementById('tbl');
  if (!data.length) { t.innerHTML = '<tr><td colspan="8" class="text-muted">Sin cargas</td></tr>'; return; }
  t.innerHTML = data.map(c => `<tr>
    <td>${c.id}</td><td>${esc(c.vehiculoEconomico)}</td><td>${fmtFecha(c.fecha)}</td>
    <td>${Number(c.litros).toFixed(2)}</td><td>$${Number(c.costo).toFixed(2)}</td>
    <td>${esc(c.estacion)}</td><td>${c.odometro.toLocaleString('es-MX')}</td>
    <td>${c.solicitudId ? '#' + c.solicitudId : '<span class="text-muted">-</span>'}</td></tr>`).join('');
}
async function registrar() {
  try {
    await api('/combustible', { method: 'POST', body: JSON.stringify({
      vehiculoId: parseInt(document.getElementById('c_veh').value),
      litros: parseFloat(document.getElementById('c_lit').value),
      costo: parseFloat(document.getElementById('c_cos').value),
      estacion: document.getElementById('c_est').value,
      odometro: parseInt(document.getElementById('c_odo').value),
      fecha: document.getElementById('c_fec').value || null
    })});
    showMsg('cmsg', 'Carga registrada', 'ok');
    await listar(); verRendimiento();
  } catch (e) { showMsg('cmsg', e.message, 'err'); }
}
async function verRendimiento() {
  const id = document.getElementById('r_veh').value;
  const r = await api('/combustible/rendimiento?vehiculoId=' + id);
  document.getElementById('rKmL').textContent = r.kmPorLitro != null ? r.kmPorLitro.toFixed(2) : 'n/d';
  document.getElementById('rCkm').textContent = r.costoPorKm != null ? '$' + Number(r.costoPorKm).toFixed(2) : 'n/d';
  document.getElementById('rLit').textContent = r.litrosTotales != null ? Number(r.litrosTotales).toFixed(1) : '0';
  document.getElementById('rGas').textContent = r.gastoTotal != null ? '$' + Number(r.gastoTotal).toFixed(0) : '$0';
}
cargar().catch(e => alert(e.message));

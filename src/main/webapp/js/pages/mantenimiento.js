let flota = [];

async function cargar() {
  const data = await api('/vehiculos');
  flota = data.map(vw => vw);
  document.getElementById('m_veh').innerHTML = flota
    .map(vw => `<option value="${vw.vehiculo.id}">${esc(vw.vehiculo.numeroEconomico)} - ${esc(vw.vehiculo.marca)} ${esc(vw.vehiculo.modelo)}</option>`).join('');
  document.getElementById('m_fec').value = new Date().toISOString().slice(0, 10);
  if (flota.length) { verVehiculo(); listar(); }
}

function vwActual() {
  const id = parseInt(document.getElementById('m_veh').value);
  return flota.find(vw => vw.vehiculo.id === id);
}

function verVehiculo() {
  const vw = vwActual();
  if (!vw) return;
  const v = vw.vehiculo;
  document.getElementById('m_odo').value = v.odometro;
  const estado = vw.mantenimientoVencido
    ? '<span class="badge text-bg-danger">MANTENIMIENTO VENCIDO</span>'
    : vw.mantenimientoProximo
      ? '<span class="badge text-bg-warning">MANTENIMIENTO PROXIMO</span>'
      : '<span class="badge text-bg-success">AL CORRIENTE</span>';
  const box = document.getElementById('estadoVeh');
  box.classList.remove('d-none');
  box.innerHTML = `Estado actual: ${estado}
    &nbsp; Odometro: <b>${v.odometro.toLocaleString('es-MX')} km</b>
    &nbsp; Ultimo servicio: <b>${v.fechaUltServicio || 'n/d'}</b> a los <b>${(v.odometroUltServicio || 0).toLocaleString('es-MX')} km</b>
    &nbsp; Intervalo: cada <b>${v.intervaloKm.toLocaleString('es-MX')} km</b> o <b>${v.intervaloDias} dias</b>`;
  listar();
}

async function listar() {
  const id = document.getElementById('m_veh').value;
  const data = await api('/mantenimientos?vehiculoId=' + id);
  const t = document.getElementById('tbl');
  if (!data.length) { t.innerHTML = '<tr><td colspan="8" class="text-muted">Sin servicios registrados</td></tr>'; return; }
  t.innerHTML = data.map(m => `<tr>
    <td>${m.id}</td><td>${m.fechaServicio || ''}</td><td>${esc(m.tipo)}</td>
    <td>${m.odometro != null ? m.odometro.toLocaleString('es-MX') : ''}</td>
    <td>$${Number(m.costo || 0).toFixed(2)}</td><td>${esc(m.taller)}</td><td>${esc(m.tecnico)}</td>
    <td>${esc(m.descripcion)}</td></tr>`).join('');
}

async function registrar() {
  const body = {
    vehiculoId: parseInt(document.getElementById('m_veh').value),
    tipo: document.getElementById('m_tipo').value,
    fechaServicio: document.getElementById('m_fec').value,
    odometro: parseInt(document.getElementById('m_odo').value) || null,
    costo: parseFloat(document.getElementById('m_cos').value) || 0,
    taller: document.getElementById('m_taller').value,
    tecnico: document.getElementById('m_tec').value,
    descripcion: document.getElementById('m_desc').value
  };
  if (!body.fechaServicio) { showMsg('cmsg', 'La fecha del servicio es obligatoria', 'err'); return; }
  try {
    await api('/mantenimientos', { method: 'POST', body: JSON.stringify(body) });
    showMsg('cmsg', 'Servicio registrado. El mantenimiento de la unidad quedo renovado.', 'ok');
    document.getElementById('m_cos').value = '';
    document.getElementById('m_desc').value = '';
    await cargar();               // recarga flota (indicadores actualizados)
  } catch (e) { showMsg('cmsg', e.message, 'err'); }
}

cargar().catch(e => alert(e.message));

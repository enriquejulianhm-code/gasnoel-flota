let ADMIN = false;
function modal() { return bootstrap.Modal.getOrCreateInstance(document.getElementById('dlg')); }

async function cargar() {
  ADMIN = window.ES_ADMIN === true;
  const data = await api('/vehiculos');
  const t = document.getElementById('tbl');
  if (!data.length) { t.innerHTML = '<tr><td colspan="9" class="text-muted">Sin vehiculos</td></tr>'; return; }
  t.innerHTML = data.map(vw => {
    const v = vw.vehiculo;
    const mant = vw.mantenimientoVencido ? '<span class="badge text-bg-danger">VENCIDO</span>'
      : vw.mantenimientoProximo ? '<span class="badge text-bg-warning">PROXIMO</span>'
      : '<span class="badge text-bg-success">OK</span>';
    const acc = ADMIN
      ? `<td><button class="btn btn-sm btn-outline-secondary" onclick='editar(${JSON.stringify(v)})'><i class="bi bi-pencil"></i></button></td>` : '';
    return `<tr>
      <td><b>${esc(v.numeroEconomico)}</b></td><td>${esc(v.placas)}</td>
      <td>${esc(v.marca)} ${esc(v.modelo)} ${v.anio}</td><td>${esc(v.plantaBase)}</td>
      <td>${v.odometro.toLocaleString('es-MX')}</td><td>${estadoBadge(v.estado)}</td>
      <td>${semaforoBadge(vw.semaforoDocumental)} <span class="text-muted small">${esc(vw.detalleDocumental)}</span></td>
      <td>${mant}</td>${acc}</tr>`;
  }).join('');
}

function abrirNuevo() {
  document.querySelectorAll('#dlg input').forEach(i => { i.value = ''; });
  f_estado.value = 'DISPONIBLE'; f_odo.value = '0'; f_intkm.value = '10000'; f_intdias.value = '180';
  document.getElementById('dlgTitle').textContent = 'Nuevo vehiculo';
  document.getElementById('dmsg').className = '';
  modal().show();
}
function editar(v) {
  document.getElementById('dlgTitle').textContent = 'Editar vehiculo';
  document.getElementById('dmsg').className = '';
  f_id.value = v.id; f_eco.value = v.numeroEconomico; f_placas.value = v.placas;
  f_marca.value = v.marca; f_modelo.value = v.modelo; f_anio.value = v.anio;
  f_planta.value = v.plantaBase; f_estado.value = v.estado; f_odo.value = v.odometro;
  f_seguro.value = v.venceSeguro || ''; f_tenencia.value = v.venceTenencia || ''; f_verif.value = v.venceVerificacion || '';
  f_intkm.value = v.intervaloKm; f_intdias.value = v.intervaloDias;
  modal().show();
}
async function guardar() {
  const id = f_id.value;
  const body = {
    numeroEconomico: f_eco.value, placas: f_placas.value, marca: f_marca.value, modelo: f_modelo.value,
    anio: parseInt(f_anio.value), plantaBase: f_planta.value, estado: f_estado.value,
    odometro: parseInt(f_odo.value) || 0,
    venceSeguro: f_seguro.value || null, venceTenencia: f_tenencia.value || null, venceVerificacion: f_verif.value || null,
    intervaloKm: parseInt(f_intkm.value) || 10000, intervaloDias: parseInt(f_intdias.value) || 180
  };
  try {
    if (id) await api('/vehiculos/' + id, { method: 'PUT', body: JSON.stringify(body) });
    else await api('/vehiculos', { method: 'POST', body: JSON.stringify(body) });
    modal().hide(); cargar();
  } catch (e) { showMsg('dmsg', e.message, 'err'); }
}
cargar().catch(e => alert(e.message));

let registros = [];
async function cargar() {
  registros = await api('/bitacora');
  const t = document.getElementById('tbl');
  if (!registros.length) { t.innerHTML = '<tr><td colspan="9" class="text-muted">Sin viajes registrados</td></tr>'; return; }
  t.innerHTML = registros.map(b => `<tr>
    <td>${b.id}</td><td>${esc(b.vehiculoEconomico)}</td><td>${esc(b.conductorNombre)}</td>
    <td>${esc(b.proposito)}</td><td>${esc(b.destino)}</td>
    <td>${fmtFecha(b.fechaSalida)}</td><td>${fmtFecha(b.fechaRegreso)}</td>
    <td>${b.kmRecorridos ?? ''}</td><td>${esc(b.notas)}</td></tr>`).join('');
}
function exportarCSV() {
  if (!registros.length) return;
  const cab = ['id', 'vehiculo', 'conductor', 'proposito', 'destino', 'salida', 'regreso', 'km', 'notas'];
  const filas = registros.map(b => [b.id, b.vehiculoEconomico, b.conductorNombre, b.proposito,
    b.destino, b.fechaSalida, b.fechaRegreso, b.kmRecorridos, (b.notas || '').replace(/[\n;]/g, ' ')]);
  const csv = [cab.join(';'), ...filas.map(f => f.join(';'))].join('\n');
  const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }));
  const a = document.createElement('a'); a.href = url; a.download = 'bitacora_gasnoel.csv'; a.click();
  URL.revokeObjectURL(url);
}
cargar().catch(e => alert(e.message));

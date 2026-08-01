function pinta(idTabla, filas, cols) {
  const tb = document.querySelector('#' + idTabla + ' tbody');
  if (!filas.length) { tb.innerHTML = `<tr><td colspan="${cols.length}" class="text-muted">Sin datos</td></tr>`; return; }
  tb.innerHTML = filas.map(f => '<tr>' + cols.map(c => `<td>${esc(f[c] ?? '')}</td>`).join('') + '</tr>').join('');
}
async function cargarUso() {
  const d = document.getElementById('rDesde').value || '2000-01-01';
  const h = document.getElementById('rHasta').value || '2999-12-31';
  pinta('tUso', await api(`/reportes/uso?desde=${d}&hasta=${h}`), ['proposito', 'viajes', 'km_totales']);
}
async function cargarDocs() {
  const dias = document.getElementById('rDias').value;
  pinta('tDocs', await api('/reportes/documentos?dias=' + dias),
    ['numero_economico', 'vence_seguro', 'vence_tenencia', 'vence_verificacion']);
}
function exportar(idTabla, nombre) {
  const t = document.getElementById(idTabla);
  const rows = [...t.querySelectorAll('tr')].map(tr => [...tr.children].map(td => td.textContent.replace(/[\n;]/g, ' ')).join(';'));
  const url = URL.createObjectURL(new Blob([rows.join('\n')], { type: 'text/csv;charset=utf-8' }));
  const a = document.createElement('a'); a.href = url; a.download = nombre + '.csv'; a.click(); URL.revokeObjectURL(url);
}
(async () => {
  await cargarUso();
  pinta('tMant', await api('/reportes/mantenimiento'), ['numero_economico', 'servicios', 'costo_total']);
  pinta('tComb', await api('/reportes/combustible'), ['numero_economico', 'cargas', 'litros', 'gasto']);
  await cargarDocs();
})().catch(e => alert(e.message));

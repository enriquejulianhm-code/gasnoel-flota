async function cargar() {
  const flota = await api('/vehiculos');
  let disp = 0, uso = 0, taller = 0, docs = 0, mant = 0;
  flota.forEach(vw => {
    const e = vw.vehiculo.estado;
    if (e === 'DISPONIBLE') disp++;
    if (e === 'EN_USO') uso++;
    if (e === 'EN_TALLER') taller++;
    if (vw.semaforoDocumental !== 'VERDE') docs++;
    if (vw.mantenimientoProximo || vw.mantenimientoVencido) mant++;
  });
  kDisp.textContent = disp; kUso.textContent = uso; kTaller.textContent = taller;
  kDocs.textContent = docs; kMant.textContent = mant;

  const sol = await api('/solicitudes');
  const t = document.getElementById('tblSol');
  if (!sol.length) { t.innerHTML = '<tr><td colspan="6" class="text-muted">Sin solicitudes</td></tr>'; return; }
  t.innerHTML = sol.slice(0, 8).map(s => `<tr>
    <td>${s.id}</td><td>${esc(s.vehiculoEconomico)}</td><td>${esc(s.solicitanteNombre)}</td>
    <td>${esc(s.proposito)}</td><td>${fmtFecha(s.fechaSalida)}</td><td>${estadoBadge(s.estado)}</td>
  </tr>`).join('');
}
cargar().catch(e => alert(e.message));

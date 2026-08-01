const MESES = ['Enero','Febrero','Marzo','Abril','Mayo','Junio','Julio','Agosto','Septiembre','Octubre','Noviembre','Diciembre'];
const COL = { PENDIENTE:'#e0a400', APROBADA:'#12629f', EN_USO:'#1e9e5a', CERRADA:'#8a97a5', RECHAZADA:'#d1493c' };
let cur = new Date();
let solicitudes = [];

async function cargar() {
  solicitudes = await api('/solicitudes');
  const flota = await api('/vehiculos');
  const sel = document.getElementById('filtroVeh');
  flota.forEach(vw => {
    const v = vw.vehiculo;
    sel.innerHTML += `<option value="${v.numeroEconomico}">${esc(v.numeroEconomico)}</option>`;
  });
  render();
}
function mover(d) { cur = new Date(cur.getFullYear(), cur.getMonth() + d, 1); render(); }

function render() {
  const y = cur.getFullYear(), m = cur.getMonth();
  document.getElementById('titMes').textContent = MESES[m] + ' ' + y;
  const filtro = document.getElementById('filtroVeh').value;
  const inicio = new Date(y, m, 1).getDay(), dias = new Date(y, m + 1, 0).getDate();
  let html = '<div class="cal-grid">';
  ['Dom','Lun','Mar','Mie','Jue','Vie','Sab'].forEach(d => html += `<div class="cal-h">${d}</div>`);
  for (let i = 0; i < inicio; i++) html += '<div class="cal-c off"></div>';
  for (let d = 1; d <= dias; d++) {
    const fecha = new Date(y, m, d);
    html += `<div class="cal-c"><div class="cal-d">${d}</div>`;
    solicitudes.filter(s => {
      if (filtro && s.vehiculoEconomico !== filtro) return false;
      const ini = new Date(s.fechaSalida), fin = new Date(s.fechaRegreso);
      return fecha >= stripT(ini) && fecha <= stripT(fin);
    }).forEach(s => {
      html += `<div class="cal-ev" style="background:${COL[s.estado] || '#8a97a5'}" title="${esc(s.vehiculoEconomico)} - ${esc(s.proposito)} (${s.estado})">${esc(s.vehiculoEconomico)}</div>`;
    });
    html += '</div>';
  }
  html += '</div>';
  document.getElementById('cal').innerHTML = html;
}
function stripT(d) { return new Date(d.getFullYear(), d.getMonth(), d.getDate()); }
cargar().catch(e => alert(e.message));

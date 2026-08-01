async function cargar() {
  const data = await api('/usuarios');
  const t = document.getElementById('tbl');
  t.innerHTML = data.map(u => `<tr>
    <td>${u.id}</td><td>${esc(u.nombre)}</td><td>${esc(u.correo)}</td>
    <td>${esc(u.rol)}</td><td>${u.activo ? '<span class="badge text-bg-success">SI</span>' : '<span class="badge text-bg-secondary">NO</span>'}</td>
  </tr>`).join('');
}
async function crear() {
  try {
    await api('/usuarios', { method: 'POST', body: JSON.stringify({
      nombre: u_nom.value, correo: u_cor.value, rol: u_rol.value, password: u_pass.value, activo: true
    })});
    showMsg('cmsg', 'Usuario creado', 'ok');
    u_nom.value = u_cor.value = u_pass.value = '';
    cargar();
  } catch (e) { showMsg('cmsg', e.message, 'err'); }
}
cargar().catch(e => alert(e.message));

<%@ include file="_top.jspf" %>
  <h1 class="page-title"><i class="bi bi-people me-2"></i>Gestion de usuarios</h1>
  <div class="card shadow-sm mb-4">
    <div class="card-header"><i class="bi bi-person-plus me-1"></i> Nuevo usuario</div>
    <div class="card-body">
      <div id="cmsg"></div>
      <div class="row g-3 align-items-end">
        <div class="col-md"><label class="form-label">Nombre</label><input id="u_nom" class="form-control"></div>
        <div class="col-md"><label class="form-label">Correo</label><input id="u_cor" type="email" class="form-control"></div>
        <div class="col-md"><label class="form-label">Rol</label>
          <select id="u_rol" class="form-select">
            <option value="ADMINISTRADOR">Administrador</option>
            <option value="MANDO_MEDIO">Mando medio</option>
            <option value="MANDO_ALTO">Mando alto</option>
            <option value="SOLO_CONSULTA">Solo consulta</option>
          </select></div>
        <div class="col-md"><label class="form-label">Contrasena</label><input id="u_pass" type="password" class="form-control"></div>
        <div class="col-md-auto"><button class="btn btn-primary w-100" onclick="crear()"><i class="bi bi-check-lg"></i> Crear</button></div>
      </div>
    </div>
  </div>
  <div class="card shadow-sm">
    <div class="card-header"><i class="bi bi-person-lines-fill me-1"></i> Usuarios registrados</div>
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead><tr><th>ID</th><th>Nombre</th><th>Correo</th><th>Rol</th><th>Activo</th></tr></thead>
        <tbody id="tbl"><tr><td colspan="5" class="text-muted">Cargando...</td></tr></tbody>
      </table>
    </div>
  </div>
  <script defer src="${pageContext.request.contextPath}/js/pages/usuarios.js?v=3"></script>
<%@ include file="_bottom.jspf" %>

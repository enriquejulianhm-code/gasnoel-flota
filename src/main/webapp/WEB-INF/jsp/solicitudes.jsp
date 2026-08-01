<%@ include file="_top.jspf" %>
  <h1 class="page-title"><i class="bi bi-clipboard-check me-2"></i>Solicitud y asignacion de vehiculos</h1>

  <div class="card shadow-sm mb-4">
    <div class="card-header"><i class="bi bi-plus-circle me-1"></i> Nueva solicitud</div>
    <div class="card-body">
      <div id="cmsg"></div>
      <div class="row g-3">
        <div class="col-md-4"><label class="form-label">Vehiculo</label><select id="s_veh" class="form-select"></select></div>
        <div class="col-md-4"><label class="form-label">Proposito</label>
          <select id="s_prop" class="form-select">
            <option value="VISITA_PLANTA">Visita a planta</option>
            <option value="TRAMITE_CRE">Tramite CRE</option>
            <option value="TRAMITE_SAT">Tramite SAT</option>
            <option value="TRAMITE_IMSS">Tramite IMSS</option>
            <option value="TRAMITE_INFONAVIT">Tramite INFONAVIT</option>
            <option value="GESTION_BANCARIA">Gestion bancaria</option>
            <option value="OTRO">Otro</option>
          </select></div>
        <div class="col-md-4"><label class="form-label">Destino</label><input id="s_dest" class="form-control" placeholder="Planta / dependencia"></div>
        <div class="col-md-4"><label class="form-label">Salida</label><input id="s_sal" type="datetime-local" class="form-control"></div>
        <div class="col-md-4"><label class="form-label">Regreso estimado</label><input id="s_reg" type="datetime-local" class="form-control"></div>
        <div class="col-md-4 d-flex align-items-end"><button class="btn btn-primary w-100" onclick="crear()"><i class="bi bi-send"></i> Solicitar</button></div>
      </div>
    </div>
  </div>

  <div class="card shadow-sm">
    <div class="card-header"><i class="bi bi-list-check me-1"></i> Solicitudes</div>
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead><tr><th>#</th><th>Vehiculo</th><th>Solicitante</th><th>Proposito</th><th>Destino</th>
          <th>Salida</th><th>Regreso</th><th>Km</th><th>Estado</th><th>Acciones</th></tr></thead>
        <tbody id="tbl"><tr><td colspan="10" class="text-muted">Cargando...</td></tr></tbody>
      </table>
    </div>
  </div>
  <script defer src="${pageContext.request.contextPath}/js/pages/solicitudes.js?v=3"></script>
<%@ include file="_bottom.jspf" %>

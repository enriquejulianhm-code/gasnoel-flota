<%@ include file="_top.jspf" %>
  <h1 class="page-title"><i class="bi bi-tools me-2"></i>Mantenimiento preventivo</h1>

  <div class="card shadow-sm mb-4">
    <div class="card-header"><i class="bi bi-wrench-adjustable me-1"></i> Registrar / renovar servicio</div>
    <div class="card-body">
      <div id="cmsg"></div>
      <div class="row g-3">
        <div class="col-md-4"><label class="form-label">Vehiculo</label><select id="m_veh" class="form-select" onchange="verVehiculo()"></select></div>
        <div class="col-md-4"><label class="form-label">Tipo de servicio</label>
          <select id="m_tipo" class="form-select">
            <option value="CAMBIO_ACEITE">Cambio de aceite</option>
            <option value="FRENOS">Frenos</option>
            <option value="LLANTAS">Llantas</option>
            <option value="REVISION_GENERAL">Revision general</option>
            <option value="AFINACION">Afinacion</option>
            <option value="OTRO">Otro</option>
          </select></div>
        <div class="col-md-4"><label class="form-label">Fecha del servicio</label><input id="m_fec" type="date" class="form-control"></div>
        <div class="col-md-3"><label class="form-label">Odometro (km)</label><input id="m_odo" type="number" class="form-control"></div>
        <div class="col-md-3"><label class="form-label">Costo (MXN)</label><input id="m_cos" type="number" step="0.01" class="form-control"></div>
        <div class="col-md-3"><label class="form-label">Taller</label><input id="m_taller" class="form-control"></div>
        <div class="col-md-3"><label class="form-label">Tecnico</label><input id="m_tec" class="form-control"></div>
        <div class="col-12"><label class="form-label">Descripcion</label><input id="m_desc" class="form-control" placeholder="Detalle del servicio realizado"></div>
        <div class="col-12"><button class="btn btn-primary" onclick="registrar()"><i class="bi bi-check-lg"></i> Registrar servicio</button></div>
      </div>
      <div id="estadoVeh" class="alert alert-light border mt-3 mb-0 d-none"></div>
    </div>
  </div>

  <div class="card shadow-sm">
    <div class="card-header"><i class="bi bi-clock-history me-1"></i> Historial de servicios</div>
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead><tr><th>#</th><th>Fecha</th><th>Tipo</th><th>Odom.</th><th>Costo</th><th>Taller</th><th>Tecnico</th><th>Descripcion</th></tr></thead>
        <tbody id="tbl"><tr><td colspan="8" class="text-muted">Selecciona un vehiculo...</td></tr></tbody>
      </table>
    </div>
  </div>
  <script defer src="${pageContext.request.contextPath}/js/pages/mantenimiento.js?v=3"></script>
<%@ include file="_bottom.jspf" %>

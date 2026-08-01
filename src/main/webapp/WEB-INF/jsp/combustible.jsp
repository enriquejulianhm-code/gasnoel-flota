<%@ include file="_top.jspf" %>
  <h1 class="page-title"><i class="bi bi-fuel-pump me-2"></i>Control de combustible</h1>

  <div class="card shadow-sm mb-4">
    <div class="card-header"><i class="bi bi-plus-circle me-1"></i> Registrar carga</div>
    <div class="card-body">
      <div id="cmsg"></div>
      <div class="row g-3">
        <div class="col-md-4"><label class="form-label">Vehiculo</label><select id="c_veh" class="form-select"></select></div>
        <div class="col-md-4"><label class="form-label">Litros</label><input id="c_lit" type="number" step="0.01" class="form-control"></div>
        <div class="col-md-4"><label class="form-label">Costo (MXN)</label><input id="c_cos" type="number" step="0.01" class="form-control"></div>
        <div class="col-md-3"><label class="form-label">Estacion</label><input id="c_est" class="form-control" placeholder="Pemex ..."></div>
        <div class="col-md-3"><label class="form-label">Odometro (km)</label><input id="c_odo" type="number" class="form-control"></div>
        <div class="col-md-4"><label class="form-label">Fecha</label><input id="c_fec" type="datetime-local" class="form-control"></div>
        <div class="col-md-2 d-flex align-items-end"><button class="btn btn-primary w-100" onclick="registrar()"><i class="bi bi-check-lg"></i> Registrar</button></div>
      </div>
      <p class="text-muted small mt-2 mb-0"><i class="bi bi-info-circle"></i> Si el vehiculo tiene un viaje en curso, la carga se vincula automaticamente a esa solicitud.</p>
    </div>
  </div>

  <div class="card shadow-sm mb-4">
    <div class="card-header d-flex justify-content-between align-items-center">
      <span><i class="bi bi-graph-up me-1"></i> Rendimiento por vehiculo</span>
      <select id="r_veh" class="form-select form-select-sm" style="max-width:300px" onchange="verRendimiento()"></select>
    </div>
    <div class="card-body">
      <div class="row g-3">
        <div class="col-6 col-md-3"><div class="card kpi shadow-sm h-100"><div class="card-body py-3"><div class="kpi-n" id="rKmL">-</div><div class="kpi-l">km / litro</div></div></div></div>
        <div class="col-6 col-md-3"><div class="card kpi shadow-sm h-100"><div class="card-body py-3"><div class="kpi-n" id="rCkm">-</div><div class="kpi-l">Costo / km</div></div></div></div>
        <div class="col-6 col-md-3"><div class="card kpi shadow-sm h-100"><div class="card-body py-3"><div class="kpi-n" id="rLit">-</div><div class="kpi-l">Litros totales</div></div></div></div>
        <div class="col-6 col-md-3"><div class="card kpi shadow-sm h-100"><div class="card-body py-3"><div class="kpi-n" id="rGas">-</div><div class="kpi-l">Gasto total</div></div></div></div>
      </div>
    </div>
  </div>

  <div class="card shadow-sm">
    <div class="card-header"><i class="bi bi-clock-history me-1"></i> Historial de cargas</div>
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead><tr><th>#</th><th>Vehiculo</th><th>Fecha</th><th>Litros</th><th>Costo</th>
          <th>Estacion</th><th>Odom.</th><th>Viaje</th></tr></thead>
        <tbody id="tbl"><tr><td colspan="8" class="text-muted">Cargando...</td></tr></tbody>
      </table>
    </div>
  </div>
  <script defer src="${pageContext.request.contextPath}/js/pages/combustible.js?v=3"></script>
<%@ include file="_bottom.jspf" %>

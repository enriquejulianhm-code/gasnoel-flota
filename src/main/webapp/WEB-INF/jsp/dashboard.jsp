<%@ include file="_top.jspf" %>
  <h1 class="page-title"><i class="bi bi-speedometer2 me-2"></i>Dashboard de flota</h1>
  <div class="row g-3 mb-4">
    <div class="col-6 col-md"><div class="card kpi shadow-sm h-100"><div class="card-body py-3"><div class="kpi-n" id="kDisp">-</div><div class="kpi-l">Disponibles</div></div></div></div>
    <div class="col-6 col-md"><div class="card kpi shadow-sm h-100"><div class="card-body py-3"><div class="kpi-n" id="kUso">-</div><div class="kpi-l">En uso</div></div></div></div>
    <div class="col-6 col-md"><div class="card kpi shadow-sm h-100"><div class="card-body py-3"><div class="kpi-n" id="kTaller">-</div><div class="kpi-l">En taller</div></div></div></div>
    <div class="col-6 col-md"><div class="card kpi shadow-sm h-100"><div class="card-body py-3"><div class="kpi-n" id="kDocs">-</div><div class="kpi-l">Docs por vencer</div></div></div></div>
    <div class="col-6 col-md"><div class="card kpi shadow-sm h-100"><div class="card-body py-3"><div class="kpi-n" id="kMant">-</div><div class="kpi-l">Mant. proximo</div></div></div></div>
  </div>
  <div class="card shadow-sm">
    <div class="card-header"><i class="bi bi-clock-history me-1"></i> Solicitudes recientes</div>
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead><tr><th>#</th><th>Vehiculo</th><th>Solicitante</th><th>Proposito</th><th>Salida</th><th>Estado</th></tr></thead>
        <tbody id="tblSol"><tr><td colspan="6" class="text-muted">Cargando...</td></tr></tbody>
      </table>
    </div>
  </div>
  <script defer src="${pageContext.request.contextPath}/js/pages/dashboard.js?v=3"></script>
<%@ include file="_bottom.jspf" %>

<%@ include file="_top.jspf" %>
  <h1 class="page-title"><i class="bi bi-journal-text me-2"></i>Bitacora de viajes</h1>
  <div class="card shadow-sm">
    <div class="card-header d-flex justify-content-between align-items-center">
      <span><i class="bi bi-list-columns-reverse me-1"></i> Registro consolidado</span>
      <button class="btn btn-outline-secondary btn-sm" onclick="exportarCSV()"><i class="bi bi-filetype-csv"></i> Exportar CSV</button>
    </div>
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead><tr><th>#</th><th>Vehiculo</th><th>Conductor</th><th>Proposito</th><th>Destino</th>
          <th>Salida</th><th>Regreso</th><th>Km</th><th>Notas</th></tr></thead>
        <tbody id="tbl"><tr><td colspan="9" class="text-muted">Cargando...</td></tr></tbody>
      </table>
    </div>
  </div>
  <script defer src="${pageContext.request.contextPath}/js/pages/bitacora.js?v=3"></script>
<%@ include file="_bottom.jspf" %>

<%@ include file="_top.jspf" %>
  <h1 class="page-title"><i class="bi bi-bar-chart-line me-2"></i>Reportes y analisis</h1>

  <div class="card shadow-sm mb-4">
    <div class="card-header d-flex flex-wrap gap-2 justify-content-between align-items-center">
      <span><i class="bi bi-signpost-split me-1"></i> Uso de flota por proposito</span>
      <div class="d-flex gap-2 align-items-center">
        <input type="date" id="rDesde" class="form-control form-control-sm" style="width:auto">
        <input type="date" id="rHasta" class="form-control form-control-sm" style="width:auto">
        <button class="btn btn-primary btn-sm" onclick="cargarUso()"><i class="bi bi-funnel"></i> Filtrar</button>
        <button class="btn btn-outline-secondary btn-sm" onclick="exportar('tUso','uso_flota')"><i class="bi bi-filetype-csv"></i></button>
      </div>
    </div>
    <div class="table-responsive"><table id="tUso" class="table table-hover align-middle mb-0">
      <thead><tr><th>Proposito</th><th>Viajes</th><th>Km totales</th></tr></thead><tbody></tbody></table></div>
  </div>

  <div class="row g-4">
    <div class="col-lg-6">
      <div class="card shadow-sm h-100">
        <div class="card-header d-flex justify-content-between align-items-center">
          <span><i class="bi bi-tools me-1"></i> Costo de mantenimiento por unidad</span>
          <button class="btn btn-outline-secondary btn-sm" onclick="exportar('tMant','mantenimiento')"><i class="bi bi-filetype-csv"></i></button>
        </div>
        <div class="table-responsive"><table id="tMant" class="table table-hover align-middle mb-0">
          <thead><tr><th>Vehiculo</th><th>Servicios</th><th>Costo total</th></tr></thead><tbody></tbody></table></div>
      </div>
    </div>
    <div class="col-lg-6">
      <div class="card shadow-sm h-100">
        <div class="card-header d-flex justify-content-between align-items-center">
          <span><i class="bi bi-fuel-pump me-1"></i> Consumo y gasto de combustible</span>
          <button class="btn btn-outline-secondary btn-sm" onclick="exportar('tComb','combustible')"><i class="bi bi-filetype-csv"></i></button>
        </div>
        <div class="table-responsive"><table id="tComb" class="table table-hover align-middle mb-0">
          <thead><tr><th>Vehiculo</th><th>Cargas</th><th>Litros</th><th>Gasto</th></tr></thead><tbody></tbody></table></div>
      </div>
    </div>
  </div>

  <div class="card shadow-sm mt-4">
    <div class="card-header d-flex justify-content-between align-items-center">
      <span><i class="bi bi-exclamation-triangle me-1"></i> Documentos por vencer</span>
      <select id="rDias" class="form-select form-select-sm" style="max-width:180px" onchange="cargarDocs()">
        <option value="30">Proximos 30 dias</option>
        <option value="60">Proximos 60 dias</option>
        <option value="90">Proximos 90 dias</option>
      </select>
    </div>
    <div class="table-responsive"><table id="tDocs" class="table table-hover align-middle mb-0">
      <thead><tr><th>Vehiculo</th><th>Seguro</th><th>Tenencia</th><th>Verificacion</th></tr></thead><tbody></tbody></table></div>
  </div>
  <script defer src="${pageContext.request.contextPath}/js/pages/reportes.js?v=3"></script>
<%@ include file="_bottom.jspf" %>

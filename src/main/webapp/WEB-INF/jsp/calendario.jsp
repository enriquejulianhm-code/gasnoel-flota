<%@ include file="_top.jspf" %>
  <h1 class="page-title"><i class="bi bi-calendar3 me-2"></i>Calendario de disponibilidad</h1>
  <div class="card shadow-sm">
    <div class="card-header d-flex flex-wrap gap-2 justify-content-between align-items-center">
      <div class="btn-group">
        <button class="btn btn-outline-secondary btn-sm" onclick="mover(-1)"><i class="bi bi-chevron-left"></i></button>
        <span class="btn btn-light btn-sm fw-semibold" id="titMes" style="min-width:150px"></span>
        <button class="btn btn-outline-secondary btn-sm" onclick="mover(1)"><i class="bi bi-chevron-right"></i></button>
      </div>
      <select id="filtroVeh" class="form-select form-select-sm" style="max-width:260px" onchange="render()">
        <option value="">Todos los vehiculos</option>
      </select>
    </div>
    <div class="card-body">
      <div id="cal"></div>
    </div>
  </div>
  <script defer src="${pageContext.request.contextPath}/js/pages/calendario.js?v=3"></script>
<%@ include file="_bottom.jspf" %>

<%@ include file="_top.jspf" %>
  <h1 class="page-title"><i class="bi bi-truck me-2"></i>Registro de flota utilitaria</h1>
  <div class="card shadow-sm">
    <div class="card-header d-flex flex-wrap gap-2 justify-content-between align-items-center">
      <span class="small text-muted">
        Semaforo documental:
        <span class="dot bg-success"></span>vigente
        <span class="dot bg-warning ms-2"></span>por vencer
        <span class="dot bg-danger ms-2"></span>vencido
      </span>
      <c:if test="${esAdmin}"><button class="btn btn-primary btn-sm" onclick="abrirNuevo()"><i class="bi bi-plus-lg"></i> Nuevo vehiculo</button></c:if>
    </div>
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead><tr><th># Eco.</th><th>Placas</th><th>Unidad</th><th>Planta</th><th>Odom.</th>
          <th>Estado</th><th>Documentos</th><th>Mant.</th><c:if test="${esAdmin}"><th></th></c:if></tr></thead>
        <tbody id="tbl"><tr><td colspan="9" class="text-muted">Cargando...</td></tr></tbody>
      </table>
    </div>
  </div>

  <div class="modal fade" id="dlg" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-lg modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header bg-brand text-white">
          <h5 class="modal-title" id="dlgTitle">Nuevo vehiculo</h5>
          <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
        </div>
        <div class="modal-body">
          <div id="dmsg"></div>
          <input type="hidden" id="f_id">
          <div class="row g-3">
            <div class="col-md-6"><label class="form-label">Numero economico</label><input id="f_eco" class="form-control"></div>
            <div class="col-md-6"><label class="form-label">Placas</label><input id="f_placas" class="form-control"></div>
            <div class="col-md-4"><label class="form-label">Marca</label><input id="f_marca" class="form-control"></div>
            <div class="col-md-4"><label class="form-label">Modelo</label><input id="f_modelo" class="form-control"></div>
            <div class="col-md-4"><label class="form-label">Anio</label><input id="f_anio" type="number" class="form-control"></div>
            <div class="col-md-4"><label class="form-label">Planta base</label><input id="f_planta" class="form-control"></div>
            <div class="col-md-4"><label class="form-label">Estado</label>
              <select id="f_estado" class="form-select">
                <option>DISPONIBLE</option><option>RESERVADO</option><option>EN_USO</option>
                <option>EN_TALLER</option><option>INACTIVO</option>
              </select></div>
            <div class="col-md-4"><label class="form-label">Odometro</label><input id="f_odo" type="number" class="form-control" value="0"></div>
            <div class="col-md-4"><label class="form-label">Vence seguro</label><input id="f_seguro" type="date" class="form-control"></div>
            <div class="col-md-4"><label class="form-label">Vence tenencia</label><input id="f_tenencia" type="date" class="form-control"></div>
            <div class="col-md-4"><label class="form-label">Vence verificacion</label><input id="f_verif" type="date" class="form-control"></div>
            <div class="col-md-6"><label class="form-label">Intervalo mant. (km)</label><input id="f_intkm" type="number" class="form-control" value="10000"></div>
            <div class="col-md-6"><label class="form-label">Intervalo mant. (dias)</label><input id="f_intdias" type="number" class="form-control" value="180"></div>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancelar</button>
          <button type="button" class="btn btn-primary" onclick="guardar()"><i class="bi bi-check-lg"></i> Guardar</button>
        </div>
      </div>
    </div>
  </div>
  <script defer src="${pageContext.request.contextPath}/js/pages/vehiculos.js?v=3"></script>
<%@ include file="_bottom.jspf" %>

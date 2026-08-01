<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Gas Noel · Acceso</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css?v=3">
</head>
<body data-ctx="${pageContext.request.contextPath}">
  <div class="login-wrap">
    <div class="card shadow-lg border-0" style="width:380px;">
      <div class="card-body p-4">
        <div class="text-center mb-3">
          <div class="d-inline-flex align-items-center justify-content-center rounded-circle mb-2"
               style="width:60px;height:60px;background:var(--brand);color:#fff;font-size:1.7rem;">
            <i class="bi bi-truck-front-fill"></i>
          </div>
          <h1 class="h4 mb-0" style="color:var(--brand);">Gas Noel</h1>
          <p class="text-muted small mb-0">Sistema de Gestion de Flota Utilitaria</p>
        </div>
        <form id="frmLogin">
          <div id="msg"></div>
          <div class="mb-3">
            <label class="form-label" for="correo">Correo corporativo</label>
            <div class="input-group">
              <span class="input-group-text"><i class="bi bi-envelope"></i></span>
              <input type="email" class="form-control" id="correo" required autocomplete="username" placeholder="usuario@gasnoel.com">
            </div>
          </div>
          <div class="mb-3">
            <label class="form-label" for="password">Contrasena</label>
            <div class="input-group">
              <span class="input-group-text"><i class="bi bi-lock"></i></span>
              <input type="password" class="form-control" id="password" required autocomplete="current-password">
            </div>
          </div>
          <button type="submit" class="btn btn-primary w-100"><i class="bi bi-box-arrow-in-right"></i> Iniciar sesion</button>
          <p class="text-muted small text-center mt-3 mb-0">Demo: admin@gasnoel.com / Admin#2026</p>
        </form>
      </div>
    </div>
  </div>

  <script src="${pageContext.request.contextPath}/js/app.js?v=3"></script>
  <script>
    document.getElementById('frmLogin').addEventListener('submit', async (e) => {
      e.preventDefault();
      try {
        await api('/auth/login', {
          method: 'POST',
          body: JSON.stringify({
            correo: document.getElementById('correo').value.trim(),
            password: document.getElementById('password').value
          })
        });
        window.location = CTX + '/panel/dashboard';
      } catch (err) {
        showMsg('msg', err.message || 'No fue posible iniciar sesion', 'err');
      }
    });
  </script>
</body>
</html>

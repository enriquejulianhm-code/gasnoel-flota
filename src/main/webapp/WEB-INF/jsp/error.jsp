<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8">
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<title>Error</title></head>
<body class="bg-light">
  <div class="container py-5 text-center">
    <h1 class="display-6 text-primary">Pagina no encontrada</h1>
    <p class="text-muted">El recurso solicitado no existe.</p>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/panel/dashboard">Volver al panel</a>
  </div>
</body></html>

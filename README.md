# Gas Noel · Sistema de Gestión de Flota Utilitaria

Programación (código fuente) derivada de las dos primeras actividades del *Taller de
Productividad Basada en Herramientas Tecnológicas*:

- **Actividad 2** define el proyecto: una *web app* para gestionar la flota de vehículos
  utilitarios de **Gas Noel** (módulos, requerimientos y tabla de prioridades).
- **Actividad 1** fija el stack demostrado en el certificado: **Java + Jakarta EE 10 +
  JSP + MVC + REST + MySQL + Maven**, con seguridad por **JWT + bcrypt**.

Esta entrega implementa el **sistema completo** (los 7 módulos: prioridades ALTA,
MEDIA y BAJA de la tabla de dependencias de la Actividad 2), sobre **MySQL**.

---

## Arquitectura (en capas)

```
Navegador (JSP + JS)  ─┐
                       │  cookie JWT (HttpOnly)
Controlador MVC  ──────┤   AppController (/panel/*)  → vistas JSP en WEB-INF
                       │
API REST (JAX-RS) ─────┤   /api/...   (JwtAuthFilter valida el token)
                       │
Servicios (negocio) ───┤   reglas: traslape, bloqueo, semáforo, bitácora
                       │
DAO (JDBC) ────────────┤   PreparedStatement
                       │
MySQL ─────────────────┘   gasnoel_flota
```

## Requisitos previos

- JDK 17+
- Apache Maven 3.9+
- MySQL 8+
- GlassFish 7 (servidor de aplicaciones Jakarta EE 10) o Payara 6

## Puesta en marcha

1. **Base de datos**
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/seed.sql
   ```
2. **Configurar conexión** en `src/main/resources/db.properties`
   (usuario, contraseña y, en producción, `jwt.secret`).
3. **Compilar**
   ```bash
   mvn clean package
   ```
   Genera `target/gasnoel-flota.war`.
4. **Desplegar** el WAR en GlassFish y abrir:
   `http://localhost:8080/gasnoel-flota/`

## Usuarios de prueba (seed)

| Correo | Contraseña | Rol |
|---|---|---|
| admin@gasnoel.com | Admin#2026 | Administrador |
| medio@gasnoel.com | Mando#2026 | Mando medio |
| alto@gasnoel.com | Alto#2026 | Mando alto |
| consulta@gasnoel.com | Consulta#2026 | Solo consulta |

## Cobertura de requerimientos (Actividad 2 · prioridad ALTA)

| ID | Requerimiento | Dónde se implementa |
|---|---|---|
| AUTH-01 | Login + sesiones + JWT | `AuthService`, `JwtUtil`, `JwtAuthFilter`, `AuthResource` |
| AUTH-02 | Gestión de usuarios (solo Admin) | `UsuarioService`, `UsuarioResource`, `usuarios.jsp` |
| FLOTA-01 | Registro de vehículos | `VehiculoService`, `VehiculoResource`, `vehiculos.jsp` |
| FLOTA-02 | Semáforo documental | `VehiculoService.evaluarSemaforo` (verde/amarillo/rojo) |
| ASIG-01 | Solicitud + validación de traslape | `SolicitudService.crear`, `SolicitudDAO.existeTraslape` |
| ASIG-03 | Registro de devolución (odómetro/km) | `SolicitudService.cerrar` |
| MANT-01 | Plan preventivo + servicios | `MantenimientoService`, `evaluarMantenimiento` |
| BIT-01 | Bitácora automática al cerrar | `SolicitudService.cerrar` → `BitacoraDAO`, `bitacora.jsp` |
| SEG-01 | Comunicación cifrada (API REST) | JWT sobre HTTPS/TLS (se activa en GlassFish) |
| SEG-02 | Audit log | `AuditLogDAO`, tabla `audit_log` |
| SEG-03 | Bloqueo por 5 intentos fallidos | `AuthService` (bloqueo 15 min) |
| ASIG-02 | Calendario de flota (vista mensual) | `calendario.jsp` |
| MANT-02 | Alertas de mantenimiento + bloqueo de aprobación | `SolicitudService.aprobar`, `NotificacionService` |
| COMB-01 | Registro de cargas de combustible | `CombustibleService`, `CombustibleResource`, `combustible.jsp` |
| COMB-02 | Métricas de rendimiento (km/l, costo/km) | `CombustibleService.rendimientoPorVehiculo` |
| DASH-01 | Dashboard con KPIs de flota | `dashboard.jsp` |
| DASH-02 | Reportes exportables (CSV) | `ReporteDAO`, `ReporteResource`, `reportes.jsp` |

Todos los módulos de la Actividad 2 están implementados. La exportación de reportes se
entrega en **CSV** (abrible en Excel); PDF queda como mejora opcional.

## Endpoints REST principales

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Autenticación (devuelve JWT + cookie) |
| GET | `/api/vehiculos` | Flota con semáforo e indicadores |
| POST | `/api/vehiculos` | Alta de vehículo (Admin) |
| POST | `/api/solicitudes` | Crear solicitud (valida traslape) |
| POST | `/api/solicitudes/{id}/aprobar` | Aprobar (Admin) |
| POST | `/api/solicitudes/{id}/cerrar` | Devolución + genera bitácora |
| GET | `/api/bitacora` | Bitácora consolidada |
| GET/POST | `/api/combustible` | Cargas de combustible |
| GET | `/api/combustible/rendimiento` | km/l y costo/km por vehículo |
| GET | `/api/reportes/{uso\|mantenimiento\|combustible\|documentos}` | Reportes agregados |
| GET/POST | `/api/usuarios` | Gestión de usuarios (Admin) |

## Nota de verificación

El código sigue sintaxis compatible con Java 11+ y fue validado estructuralmente
(balance de delimitadores y coherencia DAO↔servicio). La compilación final debe
ejecutarse con `mvn clean package` en un entorno con JDK 17 y acceso a Maven Central
para descargar las dependencias declaradas en `pom.xml`.

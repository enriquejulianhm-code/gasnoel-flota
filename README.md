# Gas Noel — Sistema de Gestión de Flota Utilitaria

![CI](https://github.com/enriquejulianhm-code/gasnoel-flota/actions/workflows/ci.yml/badge.svg)

Aplicación web para la administración de la flota de vehículos utilitarios de **Gas Noel**: registro de unidades, solicitudes de uso, mantenimiento, combustible, bitácora y reportes, con control de acceso por roles.

---

## Resumen ejecutivo

**Descripción.** Sistema web que centraliza el control de la flota utilitaria de la empresa (vehículos, choferes, asignaciones, mantenimiento, combustible y documentación), con autenticación por roles y trazabilidad de cada viaje.

**Problema identificado.** La operación de la flota se llevaba en hojas de cálculo dispersas, lo que provocaba vencimientos de documentos no detectados (seguro, tenencia, verificación), uso de unidades reservadas o con mantenimiento vencido, y falta de visibilidad del consumo y los costos por vehículo.

**Solución.** Una plataforma Jakarta EE que unifica todo en un solo lugar: valida traslapes de reservas, muestra un semáforo documental por vehículo, bloquea la asignación de unidades con mantenimiento vencido, genera la bitácora automáticamente al cerrar un viaje y calcula el rendimiento (km/l y costo/km).

**Arquitectura.** Aplicación web en capas sobre GlassFish: un controlador MVC (`AppController`) sirve las vistas JSP en `/panel/*` y una API REST (JAX-RS) atiende los datos en `/api/*`; ambos protegidos por autenticación JWT. Por debajo, la capa de servicios aplica las reglas de negocio, la capa DAO accede por JDBC y los datos persisten en MySQL. El detalle completo (diagramas de arquitectura y entidad-relación) está en la [documentación técnica](#8-documentación-adicional).

```
Navegador (JSP + JS)
   ├── /panel/*  → AppController (MVC)      → Vistas JSP
   └── /api/*    → JwtAuthFilter → JAX-RS   → Servicios → DAO (JDBC) → MySQL
```

---

## Tabla de contenidos

- [1. Requerimientos](#1-requerimientos)
- [2. Instalación](#2-instalación)
- [3. Configuración](#3-configuración)
- [4. Uso](#4-uso)
- [5. Contribución](#5-contribución)
- [6. Roadmap](#6-roadmap)
- [7. Demo y producto](#7-demo-y-producto)
- [8. Documentación adicional](#8-documentación-adicional)

---

## 1. Requerimientos

### 1.1 Servidores

| Componente | Software | Versión |
|---|---|---|
| Servidor de aplicaciones (incluye servidor web) | GlassFish (o Payara) | 7.x (Jakarta EE 10) |
| Servidor de base de datos | MySQL | 8.x |

### 1.2 Herramientas y versiones

- **Java (JDK):** 17
- **Apache Maven:** 3.9 o superior
- **IDE (recomendado):** Apache NetBeans

### 1.3 Paquetes / dependencias (Maven)

| Dependencia | Versión | Uso |
|---|---|---|
| `jakarta.jakartaee-web-api` | 10.0.0 | Plataforma Jakarta EE 10 (Servlets, JSP, JAX-RS) — *provided* |
| `jakarta.servlet.jsp.jstl` | 3.0.1 | JSTL para las vistas JSP |
| `mysql-connector-j` | 8.4.0 | Driver JDBC de MySQL |
| `jbcrypt` | 0.4 | Hash de contraseñas (bcrypt) |
| `jjwt` (api/impl/jackson) | 0.11.5 | Autenticación con JSON Web Tokens |
| `junit-jupiter` | 5.10.2 | Pruebas unitarias (JUnit 5) |

---

## 2. Instalación

### 2.1 Instalar el ambiente de desarrollo

1. Instala **JDK 17**, **MySQL 8**, **Apache Maven** y **GlassFish 7**.
2. Clona el repositorio:
   ```bash
   git clone https://github.com/enriquejulianhm-code/gasnoel-flota.git
   cd gasnoel-flota
   ```
3. Crea la base de datos y los datos de prueba:
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/seed.sql
   ```
4. Ajusta la conexión en `src/main/resources/db.properties` (ver [Configuración](#3-configuración)).
5. Abre el proyecto en NetBeans (o compílalo con Maven) y verifica que descargue las dependencias.

### 2.2 Ejecutar las pruebas manualmente

Con Maven, desde la raíz del proyecto:
```bash
mvn test
```
En NetBeans: clic derecho en el proyecto → **Test**, o clic derecho en `PasswordUtilTest.java` → **Test File**. El resultado esperado es `Tests run: 4, Failures: 0`. Las pruebas se ejecutan también automáticamente en la integración continua en cada *push*.

### 2.3 Implementar en producción

La solución se implementa de forma **local**, desplegando el archivo `.war` en GlassFish:

1. Genera el paquete WAR:
   ```bash
   mvn clean package
   ```
   Se crea `target/gasnoel-flota.war`.
2. Inicia MySQL y GlassFish 7.
3. Despliega el WAR en GlassFish (consola de administración `http://localhost:4848` → *Applications* → *Deploy*, o `asadmin deploy target/gasnoel-flota.war`).
4. Abre la aplicación:
   ```
   http://localhost:8080/gasnoel-flota/
   ```

---

## 3. Configuración

### 3.1 Archivo de configuración del producto

Toda la configuración vive en `src/main/resources/db.properties`:

```properties
# Conexión a MySQL
db.url=jdbc:mysql://localhost:3306/gasnoel_flota?useSSL=false&serverTimezone=America/Mexico_City&allowPublicKeyRetrieval=true
db.user=root
db.password=root
db.driver=com.mysql.cj.jdbc.Driver

# Clave para firmar los JWT
jwt.secret=cambia-esta-clave-por-una-de-al-menos-32-bytes-gasnoel-2026!!
jwt.expiration.hours=8
```

### 3.2 Configuración de los requerimientos

- **Base de datos:** ejecuta `database/schema.sql` (crea la base `gasnoel_flota` y sus 7 tablas) y `database/seed.sql` (usuarios y datos de prueba).
- **Usuario y contraseña de MySQL:** ajusta `db.user` y `db.password` según tu instalación.
- **Seguridad (producción):** cambia `jwt.secret` por una clave de al menos 32 bytes y provéela como variable de entorno o secreto, no en texto plano. Opera la aplicación sobre HTTPS/TLS.

---

## 4. Uso

Ingresa en `http://localhost:8080/gasnoel-flota/` con uno de los usuarios de prueba creados por `seed.sql`:

| Correo | Contraseña | Rol |
|---|---|---|
--   admin@gasnoel.com     -> Admin#2026     (ADMINISTRADOR)
--   medio@gasnoel.com     -> Mando#2026     (MANDO_MEDIO)
--   alto@gasnoel.com      -> Alto#2026      (MANDO_ALTO)
--   consulta@gasnoel.com  -> Consulta#2026  (SOLO_CONSULTA)

### 4.1 Manual del usuario final (Mando medio / Mando alto / Consulta)

- **Iniciar sesión:** ingresa correo y contraseña; el sistema abre el panel principal (dashboard).
- **Consultar la flota:** en *Vehículos* ves cada unidad con su estado y su semáforo documental (verde = documentos vigentes, amarillo = por vencer en 30 días, rojo = vencido).
- **Solicitar un vehículo:** en *Solicitudes* → *Nueva*, elige el vehículo, el propósito, el destino y las fechas; el sistema valida que no haya traslape con otra reserva.
- **Registrar carga de combustible:** en *Combustible* captura litros, costo y odómetro; si tienes un viaje activo, la carga se vincula automáticamente.
- **Consultar bitácora y reportes:** revisa el historial de viajes y los indicadores; el rol *Solo consulta* tiene acceso de solo lectura.

### 4.2 Manual del usuario administrador

Además de todo lo anterior, el **Administrador** puede:
- **Gestionar usuarios:** alta y edición de cuentas y asignación de roles.
- **Gestionar vehículos:** alta, edición y baja lógica de unidades y sus documentos (seguro, tenencia, verificación).
- **Aprobar el flujo de solicitudes:** aprobar, rechazar o reasignar solicitudes pendientes (una unidad con mantenimiento vencido no puede aprobarse).
- **Registrar mantenimientos:** capturar servicios y configurar los intervalos (por km y por días) que disparan las alertas de mantenimiento preventivo.
- **Revisar la auditoría:** las acciones sensibles quedan registradas (usuario, acción, detalle, IP).

---

## 5. Contribución

¿Quieres contribuir al proyecto? Sigue este flujo:

1. **Clona** el repositorio:
   ```bash
   git clone https://github.com/enriquejulianhm-code/gasnoel-flota.git
   cd gasnoel-flota
   ```
2. Parte de `develop` actualizado y **crea una rama** para tu cambio:
   ```bash
   git checkout develop
   git pull origin develop
   git checkout -b feature/mi-cambio
   ```
3. Programa, y **confirma** tus cambios con mensajes claros (referencia el issue):
   ```bash
   git commit -m "feat: descripción del cambio (#NN)"
   ```
4. **Sube** tu rama y **abre un Pull Request** hacia `develop`:
   ```bash
   git push -u origin feature/mi-cambio
   ```
   En GitHub, crea el Pull Request con base `develop`; incluye `Closes #NN` para cerrar el issue al fusionar.
5. **Espera la revisión y el merge:** la integración continua debe pasar en verde; tras la aprobación se hace *merge* a `develop`. Las versiones estables se liberan integrando `develop` en `master` y etiquetando la versión (`v1.0.0`).

---

## 6. Roadmap

Funcionalidades previstas para versiones futuras (fuera del alcance de la v1.0):

- Rastreo/geolocalización GPS de las unidades en tiempo real.
- Aplicación móvil nativa (Android/iOS).
- Notificaciones automáticas por correo/SMS de vencimientos y mantenimientos.
- Optimización y trazado de rutas sobre mapa.
- Exportación de reportes a PDF y tableros de BI.
- Facturación electrónica / CFDI.
- Operación multiempresa (multi-tenant).

---

## 7. Demo y producto

- **Video de demostración:** [enlace al video]  *(sustituir por la URL del demo, p. ej. YouTube/Drive).*
- **Producto:** se entrega el artefacto desplegable **`target/gasnoel-flota.war`**, generado con `mvn clean package`, para desplegar en GlassFish 7 sobre MySQL 8 (ejecución local).

---

## 8. Documentación adicional

- **Documentación técnica** (arquitectura, modelo de datos, seguridad y reglas de negocio): ver el documento técnico del proyecto o la [Wiki](../../wiki) del repositorio.
- **Milestones:** *Beta* (desarrollo) y *GA* (versión final) en la pestaña de *Milestones*.
- **Integración continua:** configuración en `.github/workflows/ci.yml`; resultados en la pestaña *Actions*.

---

_Proyecto integrador — Licenciatura en Tecnologías de Información, TecMilenio. Autor: Enrique Julián Horta Muñoz._

https://youtu.be/BQl96UrL6rs

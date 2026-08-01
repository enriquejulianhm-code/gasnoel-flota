-- =====================================================================
-- Datos semilla para pruebas de aceptacion (Gas Noel)
-- Ejecutar despues de schema.sql
-- Contrasenas (bcrypt costo 12):
--   admin@gasnoel.com     -> Admin#2026     (ADMINISTRADOR)
--   medio@gasnoel.com     -> Mando#2026     (MANDO_MEDIO)
--   alto@gasnoel.com      -> Alto#2026      (MANDO_ALTO)
--   consulta@gasnoel.com  -> Consulta#2026  (SOLO_CONSULTA)
-- =====================================================================
USE gasnoel_flota;

INSERT INTO usuario (nombre, correo, password_hash, rol) VALUES
('Enrique Julian Horta',  'admin@gasnoel.com',    '$2a$12$/iV2c2fdMc6Mi05ql9k2I.bpY4SZn9B9DvXaiwffeSKzp8suMjXrW', 'ADMINISTRADOR'),
('Coordinador de Planta',  'medio@gasnoel.com',    '$2a$12$1ZflDE3cW83DwCghENrJnONw6/bmd1RHzJljLrsutfhL2uJ/iAZVO', 'MANDO_MEDIO'),
('Gerente General',        'alto@gasnoel.com',     '$2a$12$QFsIUTPmhPokt50atheIO.y3677IzNsjRacj2rFkGEbCCF1JigKFy', 'MANDO_ALTO'),
('Auditoria Interna',      'consulta@gasnoel.com', '$2a$12$qCF4953uzyoLfzGlXQjtSO3FG9pRge48PEu.aX7ll4V2YCaflEooG', 'SOLO_CONSULTA');

INSERT INTO vehiculo
(numero_economico, placas, marca, modelo, anio, color, vin, planta_base, estado,
 odometro, fecha_verificacion, vence_verificacion, vence_seguro, vence_tenencia,
 intervalo_km, intervalo_dias, odometro_ult_servicio, fecha_ult_servicio) VALUES
('U-001','GNL-1201','Nissan','NP300',      2022,'Blanco','3N1AB7',  'Planta Ojuelos', 'DISPONIBLE', 48200, '2026-01-15','2026-07-31','2026-09-30','2026-12-31',10000,180,45000,'2026-02-10'),
('U-002','GNL-1202','Toyota','Hilux',       2021,'Gris',  'MR0FB3',  'Planta Centro',  'DISPONIBLE', 91500, '2025-08-20','2026-02-28','2026-08-15','2026-11-30',10000,180,85000,'2025-12-01'),
('U-003','GNL-1203','Chevrolet','Aveo',     2023,'Rojo',  '3G1TA5',  'Planta Ojuelos', 'EN_TALLER',  60300, '2026-03-01','2026-09-30','2027-01-10','2027-02-28',10000,180,60000,'2026-06-05'),
('U-004','GNL-1204','Volkswagen','Saveiro', 2020,'Plata', '9BWKB4',  'Planta Norte',   'DISPONIBLE',120000, '2025-06-10','2025-12-31','2026-08-05','2026-10-15',10000,180,110000,'2025-11-20');

-- Servicios de mantenimiento de ejemplo (MANT-01)
INSERT INTO mantenimiento (vehiculo_id, tipo, descripcion, costo, taller, tecnico, odometro, fecha_servicio) VALUES
(1,'CAMBIO_ACEITE','Aceite y filtro',      1200.00,'Taller Central','J. Perez',45000,'2026-02-10'),
(2,'FRENOS','Balatas delanteras',          2400.00,'Frenos Express','M. Lopez',85000,'2025-12-01'),
(3,'REVISION_GENERAL','Diagnostico general',1800.00,'Taller Central','J. Perez',60000,'2026-06-05');

-- Cargas de combustible de ejemplo (COMB-01)
INSERT INTO combustible (vehiculo_id, conductor_id, fecha, litros, costo, estacion, odometro) VALUES
(1,2,'2026-07-05 08:30:00',40.50, 980.00,'Pemex Ojuelos',47800),
(1,2,'2026-07-20 09:15:00',38.00, 920.00,'Pemex Centro', 48200),
(2,3,'2026-07-18 17:40:00',45.00,1090.00,'Pemex Centro', 91500);

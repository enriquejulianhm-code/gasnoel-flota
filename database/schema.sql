-- =====================================================================
-- Gas Noel - Sistema de Gestion de Flota Utilitaria
-- Esquema de base de datos (MySQL 8+)
-- Cubre los requerimientos de PRIORIDAD ALTA de la Actividad 2:
--   AUTH-01/02, FLOTA-01/02, ASIG-01/03, MANT-01, BIT-01,
--   SEG-02 (audit log), SEG-03 (bloqueo por intentos)
-- =====================================================================

DROP DATABASE IF EXISTS gasnoel_flota;
CREATE DATABASE gasnoel_flota CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gasnoel_flota;

-- ---------------------------------------------------------------------
-- AUTH-01 / AUTH-02 : usuarios y roles
-- Roles: ADMINISTRADOR, MANDO_MEDIO, MANDO_ALTO, SOLO_CONSULTA
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre            VARCHAR(120)  NOT NULL,
    correo            VARCHAR(160)  NOT NULL UNIQUE,
    password_hash     VARCHAR(72)   NOT NULL,          -- bcrypt
    rol               ENUM('ADMINISTRADOR','MANDO_MEDIO','MANDO_ALTO','SOLO_CONSULTA') NOT NULL,
    activo            BOOLEAN       NOT NULL DEFAULT TRUE,
    intentos_fallidos INT           NOT NULL DEFAULT 0, -- SEG-03
    bloqueado_hasta   DATETIME      NULL,               -- SEG-03
    creado_en         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- FLOTA-01 : registro de la flota utilitaria
-- FLOTA-02 : el semaforo documental se calcula sobre estas fechas
-- ---------------------------------------------------------------------
CREATE TABLE vehiculo (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_economico      VARCHAR(30)  NOT NULL UNIQUE,
    placas                VARCHAR(20)  NOT NULL UNIQUE,
    marca                 VARCHAR(60)  NOT NULL,
    modelo                VARCHAR(60)  NOT NULL,
    anio                  INT          NOT NULL,
    color                 VARCHAR(40),
    vin                   VARCHAR(40),
    planta_base           VARCHAR(80)  NOT NULL,
    estado                ENUM('DISPONIBLE','RESERVADO','EN_USO','EN_TALLER','INACTIVO') NOT NULL DEFAULT 'DISPONIBLE',
    odometro              INT          NOT NULL DEFAULT 0,
    fecha_verificacion    DATE         NULL,   -- ultima verificacion
    vence_verificacion    DATE         NULL,
    vence_seguro          DATE         NULL,
    vence_tenencia        DATE         NULL,
    -- MANT-01: intervalos de mantenimiento preventivo
    intervalo_km          INT          NOT NULL DEFAULT 10000,
    intervalo_dias        INT          NOT NULL DEFAULT 180,
    odometro_ult_servicio INT          NOT NULL DEFAULT 0,
    fecha_ult_servicio    DATE         NULL,
    creado_en             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ASIG-01 / ASIG-03 : solicitud, asignacion y devolucion de vehiculos
-- ---------------------------------------------------------------------
CREATE TABLE solicitud (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehiculo_id        BIGINT       NOT NULL,
    solicitante_id     BIGINT       NOT NULL,
    proposito          ENUM('VISITA_PLANTA','TRAMITE_CRE','TRAMITE_SAT','TRAMITE_IMSS',
                            'TRAMITE_INFONAVIT','GESTION_BANCARIA','OTRO') NOT NULL,
    proposito_detalle  VARCHAR(200)  NULL,
    destino            VARCHAR(160)  NOT NULL,
    fecha_salida       DATETIME      NOT NULL,
    fecha_regreso      DATETIME      NOT NULL,   -- estimada
    estado             ENUM('PENDIENTE','APROBADA','RECHAZADA','EN_USO','CERRADA') NOT NULL DEFAULT 'PENDIENTE',
    aprobada_por       BIGINT        NULL,
    odometro_inicial   INT           NULL,
    odometro_final     INT           NULL,       -- ASIG-03
    km_recorridos      INT           NULL,
    observaciones      VARCHAR(400)  NULL,
    creado_en          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cerrada_en         DATETIME      NULL,
    CONSTRAINT fk_sol_veh  FOREIGN KEY (vehiculo_id)    REFERENCES vehiculo(id),
    CONSTRAINT fk_sol_usr  FOREIGN KEY (solicitante_id) REFERENCES usuario(id),
    CONSTRAINT fk_sol_apr  FOREIGN KEY (aprobada_por)   REFERENCES usuario(id),
    INDEX idx_sol_veh_fechas (vehiculo_id, fecha_salida, fecha_regreso)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- MANT-01 : historial de servicios de mantenimiento
-- ---------------------------------------------------------------------
CREATE TABLE mantenimiento (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehiculo_id   BIGINT       NOT NULL,
    tipo          ENUM('CAMBIO_ACEITE','FRENOS','LLANTAS','REVISION_GENERAL','AFINACION','OTRO') NOT NULL,
    descripcion   VARCHAR(300)  NULL,
    costo         DECIMAL(10,2) NOT NULL DEFAULT 0,
    taller        VARCHAR(120)  NULL,
    tecnico       VARCHAR(120)  NULL,
    odometro      INT           NULL,
    fecha_servicio DATE         NOT NULL,
    creado_en     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mant_veh FOREIGN KEY (vehiculo_id) REFERENCES vehiculo(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- BIT-01 : bitacora de viajes (se genera al cerrar una solicitud)
-- ---------------------------------------------------------------------
CREATE TABLE bitacora (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    solicitud_id    BIGINT       NOT NULL,
    vehiculo_id     BIGINT       NOT NULL,
    conductor_id    BIGINT       NOT NULL,
    proposito       VARCHAR(60)   NOT NULL,
    destino         VARCHAR(160)  NOT NULL,
    fecha_salida    DATETIME      NOT NULL,
    fecha_regreso   DATETIME      NOT NULL,
    odometro_inicial INT          NULL,
    odometro_final   INT          NULL,
    km_recorridos    INT          NULL,
    notas            VARCHAR(400)  NULL,
    creado_en        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bit_sol FOREIGN KEY (solicitud_id) REFERENCES solicitud(id),
    CONSTRAINT fk_bit_veh FOREIGN KEY (vehiculo_id)  REFERENCES vehiculo(id),
    CONSTRAINT fk_bit_usr FOREIGN KEY (conductor_id) REFERENCES usuario(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- COMB-01 / COMB-02 : control de combustible
-- Se vincula al vehiculo y, cuando existe, a la solicitud activa.
-- ---------------------------------------------------------------------
CREATE TABLE combustible (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehiculo_id    BIGINT        NOT NULL,
    solicitud_id   BIGINT        NULL,       -- vinculo automatico al viaje en curso
    conductor_id   BIGINT        NULL,
    fecha          DATETIME      NOT NULL,
    litros         DECIMAL(8,2)  NOT NULL,
    costo          DECIMAL(10,2) NOT NULL,
    estacion       VARCHAR(120)  NULL,
    odometro       INT           NOT NULL,   -- odometro al momento de cargar
    ticket_url     VARCHAR(300)  NULL,       -- comprobante (foto del ticket)
    creado_en      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comb_veh FOREIGN KEY (vehiculo_id)  REFERENCES vehiculo(id),
    CONSTRAINT fk_comb_sol FOREIGN KEY (solicitud_id) REFERENCES solicitud(id),
    CONSTRAINT fk_comb_usr FOREIGN KEY (conductor_id) REFERENCES usuario(id),
    INDEX idx_comb_veh (vehiculo_id, fecha)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- SEG-02 : registro de auditoria de acciones sensibles
-- ---------------------------------------------------------------------
CREATE TABLE audit_log (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT       NULL,
    correo     VARCHAR(160)  NULL,
    accion     VARCHAR(80)   NOT NULL,
    detalle    VARCHAR(400)  NULL,
    ip         VARCHAR(45)   NULL,
    creado_en  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

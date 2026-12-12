-- =====================================================================
-- SCRIPT 2: REGLAS DE NEGOCIO
-- Proyecto Coworking Nodo
-- Igual estructura que el script 1, pero la base de datos también
-- valida las mismas reglas que las clases Java (CHECK), así nadie puede
-- guardar datos inválidos aunque no pasen por la app.
-- Trae 6 clientes y 10 contratos en los 4 estados, incluido TERMINADO,
-- para probar la regla R1 (un TERMINADO no se edita ni se elimina).
-- Requiere MySQL 8.0.16 o superior (para que los CHECK se apliquen).
-- ADVERTENCIA: borra la base coworking_nodo si ya existe.
-- =====================================================================

DROP DATABASE IF EXISTS coworking_nodo;
CREATE DATABASE coworking_nodo CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE coworking_nodo;

CREATE TABLE cliente (
    id_cliente   INT          NOT NULL AUTO_INCREMENT,
    rut_cliente  VARCHAR(10)  NOT NULL,
    nombre       VARCHAR(40)  NOT NULL,
    correo       VARCHAR(100) NOT NULL,
    PRIMARY KEY (id_cliente),
    -- 8 dígitos, guion y dígito verificador (número o K)
    CONSTRAINT chk_cliente_rut    CHECK (rut_cliente REGEXP '^[0-9]{8}-[0-9K]$'),
    CONSTRAINT chk_cliente_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) BETWEEN 3 AND 40),
    CONSTRAINT chk_cliente_correo CHECK (CHAR_LENGTH(correo) BETWEEN 6 AND 100
                                         AND correo LIKE '_%@_%._%'
                                         AND correo NOT LIKE '% %')
);

CREATE TABLE contrato_espacio (
    id_contrato      CHAR(8)     NOT NULL,
    fecha_inicio     INT         NOT NULL,
    piso             TINYINT     NOT NULL,
    factura_empresa  BOOLEAN     NOT NULL DEFAULT FALSE,
    estado_contrato  VARCHAR(20) NOT NULL DEFAULT 'SOLICITADO',
    id_cliente       INT         NOT NULL,
    tipo             CHAR(1)     NOT NULL,
    dia_al_mes       INT         NULL,
    casillero        BOOLEAN     NULL,
    por_persona      INT         NULL,
    incluidas_al_mes INT         NULL,
    horas_reunion    INT         NULL,
    servicio_cafe    BOOLEAN     NULL,
    PRIMARY KEY (id_contrato),
    CONSTRAINT fk_contrato_cliente
        FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
    -- ND + piso(1-4) + guion + tipo(F/O/S) + 3 números. Ej: ND2-F014
    CONSTRAINT chk_contrato_id     CHECK (id_contrato REGEXP '^ND[1-4]-[FOS][0-9]{3}$'),
    CONSTRAINT chk_contrato_fecha  CHECK (fecha_inicio BETWEEN 19000101 AND 21001231),
    CONSTRAINT chk_contrato_piso   CHECK (piso BETWEEN 1 AND 4),
    CONSTRAINT chk_contrato_estado CHECK (estado_contrato IN
                                   ('SOLICITADO', 'VIGENTE', 'EN_RENOVACION', 'TERMINADO')),
    CONSTRAINT chk_contrato_tipo   CHECK (tipo IN ('F', 'O', 'S')),
    -- Rangos de cada subclase
    CONSTRAINT chk_dia_al_mes      CHECK (dia_al_mes IS NULL OR dia_al_mes BETWEEN 1 AND 22),
    CONSTRAINT chk_por_persona     CHECK (por_persona IS NULL OR por_persona BETWEEN 1 AND 10),
    CONSTRAINT chk_incluidas       CHECK (incluidas_al_mes IS NULL OR incluidas_al_mes BETWEEN 0 AND 20),
    CONSTRAINT chk_horas_reunion   CHECK (horas_reunion IS NULL OR horas_reunion BETWEEN 1 AND 10),
    -- Cada tipo debe traer sus propios datos
    CONSTRAINT chk_datos_tipo CHECK (
        (tipo = 'F' AND dia_al_mes IS NOT NULL AND casillero IS NOT NULL) OR
        (tipo = 'O' AND por_persona IS NOT NULL AND incluidas_al_mes IS NOT NULL) OR
        (tipo = 'S' AND horas_reunion IS NOT NULL AND servicio_cafe IS NOT NULL)
    )
);

INSERT INTO cliente (rut_cliente, nombre, correo) VALUES
('12345678-5', 'Camila Rojas',          'camila.rojas@gmail.com'),
('15678432-K', 'Tecnologias Sur SpA',   'contacto@tecsur.cl'),
('18765432-7', 'Diego Fuentes',         'diego.fuentes@duocuc.cl'),
('20123456-5', 'Valentina Soto',        'vale.soto@outlook.com'),
('21987654-8', 'Consultora Andes Ltda', 'admin@andesconsultora.cl'),
('19456123-7', 'Matias Herrera',        'matias.herrera@gmail.com');

INSERT INTO contrato_espacio
(id_contrato, fecha_inicio, piso, factura_empresa, estado_contrato, id_cliente, tipo,
 dia_al_mes, casillero, por_persona, incluidas_al_mes, horas_reunion, servicio_cafe)
VALUES
-- SOLICITADO
('ND1-F001', 20261201, 1, FALSE, 'SOLICITADO',    1, 'F', 12,   TRUE,  NULL, NULL, NULL, NULL),
('ND3-S001', 20261215, 3, TRUE,  'SOLICITADO',    5, 'S', NULL, NULL,  NULL, NULL, 4,    TRUE),
-- VIGENTE
('ND2-O001', 20261101, 2, TRUE,  'VIGENTE',       2, 'O', NULL, NULL,  6,    8,    NULL, NULL),
('ND1-F002', 20261105, 1, FALSE, 'VIGENTE',       4, 'F', 20,   FALSE, NULL, NULL, NULL, NULL),
('ND4-S001', 20261120, 4, FALSE, 'VIGENTE',       6, 'S', NULL, NULL,  NULL, NULL, 2,    FALSE),
-- EN_RENOVACION
('ND2-O002', 20260601, 2, TRUE,  'EN_RENOVACION', 5, 'O', NULL, NULL,  3,    10,   NULL, NULL),
('ND3-F001', 20260715, 3, FALSE, 'EN_RENOVACION', 3, 'F', 8,    TRUE,  NULL, NULL, NULL, NULL),
-- TERMINADO (sirven para probar la regla R1: no se pueden editar ni eliminar)
('ND4-O001', 20260110, 4, TRUE,  'TERMINADO',     2, 'O', NULL, NULL,  2,    4,    NULL, NULL),
('ND1-S001', 20260305, 1, FALSE, 'TERMINADO',     1, 'S', NULL, NULL,  NULL, NULL, 6,    TRUE),
('ND2-F001', 20260420, 2, FALSE, 'TERMINADO',     4, 'F', 15,   FALSE, NULL, NULL, NULL, NULL);

-- Verificación: cuántos contratos hay por estado
SELECT estado_contrato, COUNT(*) AS cantidad
FROM contrato_espacio
GROUP BY estado_contrato;

-- ---------------------------------------------------------------------
-- PRUEBAS QUE DEBEN FALLAR (están comentadas para que el script corra
-- completo). Quita el "-- " de una a la vez y ejecútala: MySQL debe
-- rechazarla con un error de CHECK.
-- ---------------------------------------------------------------------
-- INSERT INTO cliente (rut_cliente, nombre, correo) VALUES ('1234-5', 'Pedro Perez', 'pedro@mail.cl');          -- RUT inválido
-- INSERT INTO cliente (rut_cliente, nombre, correo) VALUES ('11223344-K', 'Al', 'al@mail.cl');                 -- nombre muy corto
-- INSERT INTO contrato_espacio (id_contrato, fecha_inicio, piso, factura_empresa, estado_contrato, id_cliente, tipo, dia_al_mes, casillero)
--   VALUES ('ND5-F001', 20261201, 5, FALSE, 'SOLICITADO', 1, 'F', 10, TRUE);                                   -- piso 5 no existe
-- INSERT INTO contrato_espacio (id_contrato, fecha_inicio, piso, factura_empresa, estado_contrato, id_cliente, tipo, dia_al_mes, casillero)
--   VALUES ('ND1-F099', 20261201, 1, FALSE, 'SOLICITADO', 1, 'F', 30, TRUE);                                   -- 30 días (máximo 22)
-- INSERT INTO contrato_espacio (id_contrato, fecha_inicio, piso, factura_empresa, estado_contrato, id_cliente, tipo, horas_reunion)
--   VALUES ('ND1-S099', 20261201, 1, FALSE, 'SOLICITADO', 1, 'S', 3);                                          -- sala sin servicio_cafe

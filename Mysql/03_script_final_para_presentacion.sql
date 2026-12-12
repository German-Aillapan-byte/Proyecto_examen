-- La que se usarsa para presentar

-- =====================================================================
-- SCRIPT 3: CASOS LÍMITE Y CONSULTAS
-- Proyecto Coworking Nodo
-- Misma estructura con validaciones del script 2, pero con más datos
-- (12 clientes, 20 contratos) y valores en los bordes permitidos por
-- las clases Java: mínimos, máximos, 29 de febrero, un cliente con
-- varios contratos, etc. Si la app carga todo sin errores, las
-- validaciones de los setters están bien alineadas con la base.
-- Al final trae consultas útiles (cobro mensual, día de facturación).
-- Requiere MySQL 8.0.16 o superior.
-- ADVERTENCIA: borra la base coworking_nodo si ya existe.
-- =====================================================================

DROP DATABASE IF EXISTS coworking_nodo;
CREATE DATABASE coworking_nodo CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE coworking_nodo;

CREATE TABLE cliente (
                         id_cliente   INT          NOT NULL AUTO_INCREMENT,
                         rut_cliente  VARCHAR(10)  NOT NULL,
                         nombre       VARCHAR(120) NOT NULL,
                         correo       VARCHAR(100) NOT NULL,
                         PRIMARY KEY (id_cliente),
                         CONSTRAINT chk_cliente_rut    CHECK (rut_cliente REGEXP '^[0-9]{8}-[0-9K]$'),
    CONSTRAINT chk_cliente_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) BETWEEN 3 AND 120),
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
                                  CONSTRAINT chk_contrato_id     CHECK (id_contrato REGEXP '^ND[1-4]-[FOS][0-9]{3}$'),
    CONSTRAINT chk_contrato_fecha  CHECK (fecha_inicio BETWEEN 19000101 AND 21001231),
    CONSTRAINT chk_contrato_piso   CHECK (piso BETWEEN 1 AND 4),
    CONSTRAINT chk_contrato_estado CHECK (estado_contrato IN
                                   ('SOLICITADO', 'VIGENTE', 'EN_RENOVACION', 'TERMINADO')),
    CONSTRAINT chk_contrato_tipo   CHECK (tipo IN ('F', 'O', 'S')),
    CONSTRAINT chk_dia_al_mes      CHECK (dia_al_mes IS NULL OR dia_al_mes BETWEEN 1 AND 22),
    CONSTRAINT chk_por_persona     CHECK (por_persona IS NULL OR por_persona BETWEEN 1 AND 10),
    CONSTRAINT chk_incluidas       CHECK (incluidas_al_mes IS NULL OR incluidas_al_mes BETWEEN 0 AND 20),
    CONSTRAINT chk_horas_reunion   CHECK (horas_reunion IS NULL OR horas_reunion BETWEEN 1 AND 10),
    CONSTRAINT chk_datos_tipo CHECK (
        (tipo = 'F' AND dia_al_mes IS NOT NULL AND casillero IS NOT NULL) OR
        (tipo = 'O' AND por_persona IS NOT NULL AND incluidas_al_mes IS NOT NULL) OR
        (tipo = 'S' AND horas_reunion IS NOT NULL AND servicio_cafe IS NOT NULL)
    )
);

INSERT INTO cliente (rut_cliente, nombre, correo) VALUES
                                                      ('12345678-5', 'Camila Rojas',                             'camila.rojas@gmail.com'),
                                                      ('15678432-K', 'Tecnologias Sur SpA',                      'contacto@tecsur.cl'),
                                                      ('18765432-7', 'Diego Fuentes',                            'diego.fuentes@duocuc.cl'),
                                                      ('20123456-5', 'Valentina Soto',                           'vale.soto@outlook.com'),
                                                      ('21987654-8', 'Consultora Andes Ltda',                    'admin@andesconsultora.cl'),
                                                      ('19456123-7', 'Matias Herrera',                           'matias.herrera@gmail.com'),
                                                      ('17234567-0', 'Ana Paz',                                  'a@b.cl'),
                                                      ('16543210-K', 'Inversiones y Asesorias del Sur Limitada', 'finanzas@asesoriasur.cl'),
                                                      ('22345678-2', 'Josefa Muñoz',                             'josefa.munoz@gmail.com'),
                                                      ('13579246-2', 'Startup Nodo Labs',                        'hola@nodolabs.io'),
                                                      ('24681357-4', 'Benjamin Araya',                           'benja.araya@duocuc.cl'),
                                                      ('11223344-K', 'Cafe y Codigo Ltda',                       'pagos@cafeycodigo.cl');

INSERT INTO contrato_espacio
(id_contrato, fecha_inicio, piso, factura_empresa, estado_contrato, id_cliente, tipo,
 dia_al_mes, casillero, por_persona, incluidas_al_mes, horas_reunion, servicio_cafe)
VALUES
-- Puestos flexibles (dia_al_mes 1 a 22) -> 6 activos, 1 terminado
('ND1-F001', 20261201, 1, FALSE, 'SOLICITADO',    1,  'F', 1,    FALSE, NULL, NULL, NULL, NULL),
('ND1-F002', 20261202, 1, FALSE, 'VIGENTE',       4,  'F', 22,   TRUE,  NULL, NULL, NULL, NULL),
('ND2-F003', 20240229, 2, FALSE, 'TERMINADO',     9,  'F', 10,   TRUE,  NULL, NULL, NULL, NULL),
('ND3-F004', 20261231, 3, TRUE,  'EN_RENOVACION', 11, 'F', 15,   FALSE, NULL, NULL, NULL, NULL),
('ND4-F005', 20270101, 4, FALSE, 'SOLICITADO',    7,  'F', 5,    TRUE,  NULL, NULL, NULL, NULL),
('ND1-F006', 20261110, 1, FALSE, 'VIGENTE',       1,  'F', 8,    TRUE,  NULL, NULL, NULL, NULL),
('ND2-F007', 20260930, 2, FALSE, 'VIGENTE',       6,  'F', 12,   FALSE, NULL, NULL, NULL, NULL),
-- Oficinas privadas (por_persona 1 a 10, incluidas_al_mes 0 a 20) -> 7 activas (de 8) + 1 terminada
('ND2-O001', 20261101, 2, TRUE,  'VIGENTE',       2,  'O', NULL, NULL,  1,    0,    NULL, NULL),
('ND4-O002', 20261015, 4, TRUE,  'VIGENTE',       8,  'O', NULL, NULL,  10,   20,   NULL, NULL),
('ND3-O003', 20260601, 3, TRUE,  'EN_RENOVACION', 5,  'O', NULL, NULL,  5,    10,   NULL, NULL),
('ND2-O004', 20250115, 2, TRUE,  'TERMINADO',     2,  'O', NULL, NULL,  3,    6,    NULL, NULL),
('ND1-O005', 20261208, 1, TRUE,  'SOLICITADO',    10, 'O', NULL, NULL,  4,    2,    NULL, NULL),
('ND3-O006', 20260801, 3, TRUE,  'VIGENTE',       12, 'O', NULL, NULL,  7,    12,   NULL, NULL),
('ND1-O007', 20261205, 1, TRUE,  'VIGENTE',       3,  'O', NULL, NULL,  2,    4,    NULL, NULL),
('ND4-O008', 20261209, 4, TRUE,  'SOLICITADO',    6,  'O', NULL, NULL,  8,    15,   NULL, NULL),
-- Salas de reunión (horas_reunion 1 a 10) -> 6 activas, 1 terminada
('ND1-S001', 20261211, 1, FALSE, 'SOLICITADO',    3,  'S', NULL, NULL,  NULL, NULL, 1,    FALSE),
('ND4-S002', 20261212, 4, TRUE,  'SOLICITADO',    5,  'S', NULL, NULL,  NULL, NULL, 10,   TRUE),
('ND3-S003', 20261120, 3, FALSE, 'VIGENTE',       9,  'S', NULL, NULL,  NULL, NULL, 4,    TRUE),
('ND2-S004', 20260505, 2, TRUE,  'EN_RENOVACION', 12, 'S', NULL, NULL,  NULL, NULL, 6,    FALSE),
('ND1-S005', 20260301, 1, FALSE, 'TERMINADO',     11, 'S', NULL, NULL,  NULL, NULL, 2,    TRUE),
('ND4-S006', 20261130, 4, TRUE,  'VIGENTE',       10, 'S', NULL, NULL,  NULL, NULL, 8,    TRUE),
('ND2-S007', 20261201, 2, FALSE, 'SOLICITADO',    4,  'S', NULL, NULL,  NULL, NULL, 3,    FALSE);

-- =====================================================================
-- CONSULTAS DE PRUEBA
-- =====================================================================

-- 1) La misma consulta que usa ContratoEspacioDAOImpl.obtenerTodos()
SELECT c.id_contrato, c.fecha_inicio, c.piso, c.factura_empresa, c.estado_contrato, c.tipo,
       c.dia_al_mes, c.casillero, c.por_persona, c.incluidas_al_mes, c.horas_reunion,
       c.servicio_cafe, cl.id_cliente, cl.rut_cliente, cl.nombre, cl.correo
FROM contrato_espacio c
         JOIN cliente cl ON cl.id_cliente = c.id_cliente
ORDER BY c.id_contrato;

-- 2) Cupos activos por tipo (para verificar Regla R3: 50 F, 8 O, 20 S)
SELECT CASE tipo WHEN 'F' THEN 'Puesto flexible (max 50)'
                 WHEN 'O' THEN 'Oficina privada (max 8)'
                 WHEN 'S' THEN 'Sala de reunion (max 20)' END AS tipo_espacio,
       COUNT(*) AS contratos_activos
FROM contrato_espacio
WHERE estado_contrato <> 'TERMINADO'
GROUP BY tipo
ORDER BY tipo;

-- 3) Cobro de cada contrato y día de facturación
SELECT c.id_contrato,
       cl.nombre,
       c.tipo,
       CASE c.tipo
           WHEN 'F' THEN c.dia_al_mes * 7000 + IF(c.casillero, c.dia_al_mes * 8000, 0)
           WHEN 'O' THEN c.por_persona * 120000 + c.incluidas_al_mes * 6000
           WHEN 'S' THEN c.horas_reunion * 15000 + IF(c.servicio_cafe, c.horas_reunion * 2500, 0)
           END AS valor_calculado,
       CASE WHEN c.tipo IN ('F', 'O') THEN c.fecha_inicio % 100 END AS dia_facturacion
FROM contrato_espacio c
         JOIN cliente cl ON cl.id_cliente = c.id_cliente
ORDER BY valor_calculado DESC;

-- 4) Clientes con más de un contrato
SELECT cl.nombre, COUNT(*) AS contratos
FROM cliente cl
         JOIN contrato_espacio c ON c.id_cliente = cl.id_cliente
GROUP BY cl.id_cliente, cl.nombre
HAVING COUNT(*) > 1
ORDER BY contratos DESC;

-- 5) Contratos que la app NO debe dejar editar ni eliminar (Regla R1)
SELECT id_contrato, estado_contrato
FROM contrato_espacio
WHERE estado_contrato = 'TERMINADO';

-- =====================================================================
-- SCRIPT 1: BÁSICO
-- Proyecto Coworking Nodo
-- Crea la base coworking_nodo desde cero con pocos datos de prueba:
-- 3 clientes y 3 contratos (uno de cada tipo: F, O y S).
-- Úsalo para comprobar que la app se conecta y muestra la tabla.
-- ADVERTENCIA: borra la base coworking_nodo si ya existe.
-- =====================================================================

DROP DATABASE IF EXISTS coworking_nodo;
CREATE DATABASE coworking_nodo CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE coworking_nodo;

-- ---------------------------------------------------------------------
-- Tabla cliente (clase Cliente.java)
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    id_cliente   INT          NOT NULL AUTO_INCREMENT,
    rut_cliente  VARCHAR(10)  NOT NULL,           -- formato 12345678-K
    nombre       VARCHAR(40)  NOT NULL,           -- 3 a 40 caracteres
    correo       VARCHAR(100) NOT NULL,           -- 6 a 100 caracteres
    PRIMARY KEY (id_cliente)
);

-- ---------------------------------------------------------------------
-- Tabla contrato_espacio (ContratoEspacio + PuestoFlexible,
-- OficinaPrivada y SalaReunion en una sola tabla, según "tipo")
--   tipo F = Puesto flexible  -> usa dia_al_mes y casillero
--   tipo O = Oficina privada  -> usa por_persona e incluidas_al_mes
--   tipo S = Sala de reunión  -> usa horas_reunion y servicio_cafe
-- ---------------------------------------------------------------------
CREATE TABLE contrato_espacio (
    id_contrato      CHAR(8)     NOT NULL,        -- ej: ND2-F014
    fecha_inicio     INT         NOT NULL,        -- formato AAAAMMDD
    piso             TINYINT     NOT NULL,        -- 1 a 4
    factura_empresa  BOOLEAN     NOT NULL DEFAULT FALSE,
    estado_contrato  VARCHAR(20) NOT NULL DEFAULT 'SOLICITADO',
    id_cliente       INT         NOT NULL,
    tipo             CHAR(1)     NOT NULL,        -- F, O o S
    dia_al_mes       INT         NULL,
    casillero        BOOLEAN     NULL,
    por_persona      INT         NULL,
    incluidas_al_mes INT         NULL,
    horas_reunion    INT         NULL,
    servicio_cafe    BOOLEAN     NULL,
    PRIMARY KEY (id_contrato),
    CONSTRAINT fk_contrato_cliente
        FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente)
);

-- ---------------------------------------------------------------------
-- Datos de prueba
-- ---------------------------------------------------------------------
INSERT INTO cliente (rut_cliente, nombre, correo) VALUES
('12345678-5', 'Camila Rojas',        'camila.rojas@gmail.com'),
('15678432-K', 'Tecnologias Sur SpA', 'contacto@tecsur.cl'),
('18765432-7', 'Diego Fuentes',       'diego.fuentes@duocuc.cl');

INSERT INTO contrato_espacio
(id_contrato, fecha_inicio, piso, factura_empresa, estado_contrato, id_cliente, tipo,
 dia_al_mes, casillero, por_persona, incluidas_al_mes, horas_reunion, servicio_cafe)
VALUES
-- Puesto flexible
('ND1-F001', 20261201, 1, FALSE, 'SOLICITADO', 1, 'F', 10,   TRUE, NULL, NULL, NULL, NULL),
-- Oficina privada
('ND2-O001', 20261115, 2, TRUE,  'VIGENTE',    2, 'O', NULL, NULL, 4,    5,    NULL, NULL),
-- Sala de reunión
('ND3-S001', 20261210, 3, FALSE, 'SOLICITADO', 3, 'S', NULL, NULL, NULL, NULL, 3,    TRUE);

-- Verificación rápida
SELECT * FROM cliente;
SELECT * FROM contrato_espacio;

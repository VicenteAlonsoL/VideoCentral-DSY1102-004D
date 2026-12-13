DROP DATABASE IF EXISTS videocentral;
CREATE DATABASE videocentral CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE videocentral;

-- Clientes
CREATE TABLE cliente (
    rut              VARCHAR(12)  NOT NULL,
    nombre_completo  VARCHAR(120) NOT NULL,
    correo           VARCHAR(254) NOT NULL,
    telefono         CHAR(9)      NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

-- Datos comunes de las consolas
CREATE TABLE consola (
    codigo            CHAR(7)     NOT NULL,
    marca             VARCHAR(80) NOT NULL,
    modelo            VARCHAR(80) NOT NULL,
    anio_adquisicion  SMALLINT    NOT NULL,
    tiene_garantia    BOOLEAN     NOT NULL,
    estado            VARCHAR(12) NOT NULL DEFAULT 'Registrada',
    rut_cliente       VARCHAR(12) NULL,
    CONSTRAINT pk_consola PRIMARY KEY (codigo),
    CONSTRAINT fk_consola_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_consola_anio CHECK (anio_adquisicion BETWEEN 2015 AND 2026),
    CONSTRAINT ck_consola_estado CHECK (estado IN ('Registrada', 'Arrendada', 'Devuelta', 'Finalizada'))
);

-- Detalles de cada tipo de consola
CREATE TABLE retro (
    codigo         CHAR(7)     NOT NULL,
    formato_juego  VARCHAR(8) NOT NULL,
    es_original    BOOLEAN    NOT NULL,
    CONSTRAINT pk_retro PRIMARY KEY (codigo),
    CONSTRAINT fk_retro_consola FOREIGN KEY (codigo) REFERENCES consola (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_retro_formato CHECK (formato_juego IN ('Cartucho', 'Disco'))
);

CREATE TABLE nueva_generacion (
    codigo                    CHAR(7)  NOT NULL,
    capacidad_almacenamiento  SMALLINT NOT NULL,
    con_accesorios            BOOLEAN  NOT NULL,
    CONSTRAINT pk_nueva_generacion PRIMARY KEY (codigo),
    CONSTRAINT fk_nueva_generacion_consola FOREIGN KEY (codigo) REFERENCES consola (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_nueva_generacion_capacidad CHECK (capacidad_almacenamiento BETWEEN 512 AND 2000)
);

-- Datos iniciales
INSERT INTO cliente (rut, nombre_completo, correo, telefono) VALUES
    ('222659019', 'Magdalena', 'magdalena@gmail.com', '945187950'),
    ('222659011', 'Tomas', 'tomas@gmail.com', '945187951');

INSERT INTO consola (codigo, marca, modelo, anio_adquisicion, tiene_garantia, estado, rut_cliente) VALUES
    ('RET-001', 'Nintendo',  'NES',           2018, FALSE, 'Arrendada',  '222659019'),
    ('RET-002', 'Nintendo',  'SNES',          2019, FALSE, 'Registrada', NULL),
    ('RET-003', 'Sony',      'PlayStation',   2020, FALSE, 'Devuelta',    NULL),
    ('RET-004', 'Sega',      'Genesis',       2021, FALSE, 'Finalizada',  NULL),
    ('GEN-001', 'Sony',      'PS5',           2024, TRUE,  'Arrendada',  '222659011'),
    ('GEN-002', 'Microsoft', 'Xbox Series X', 2024, TRUE,  'Registrada', NULL),
    ('GEN-003', 'Microsoft', 'Xbox Series S', 2025, TRUE,  'Registrada', NULL);

INSERT INTO retro (codigo, formato_juego, es_original) VALUES
    ('RET-001', 'Cartucho', TRUE),
    ('RET-002', 'Cartucho', FALSE),
    ('RET-003', 'Disco',    TRUE),
    ('RET-004', 'Cartucho', TRUE);

INSERT INTO nueva_generacion (codigo, capacidad_almacenamiento, con_accesorios) VALUES
    ('GEN-001', 825,  TRUE),
    ('GEN-002', 1000, FALSE),
    ('GEN-003', 512,  TRUE);

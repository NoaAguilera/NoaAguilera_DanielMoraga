
DROP DATABASE IF EXISTS rentagames;
CREATE DATABASE rentagames CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE rentagames;

CREATE TABLE tipo_juego (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_juego PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_juego_descripcion UNIQUE (descripcion)
);


CREATE TABLE juego (
    id                         INT          NOT NULL AUTO_INCREMENT,
    id_tipo                    INT          NOT NULL,
    codigo                     VARCHAR(10)  NOT NULL,
    titulo                     VARCHAR(60)  NOT NULL,
    plataforma                 VARCHAR(20)  NOT NULL,
    anio_lanzamiento           INT          NOT NULL,
    genero                     VARCHAR(20)  NOT NULL,
    clasificacion              VARCHAR(5)   NOT NULL,
    estado                     VARCHAR(15)  NOT NULL DEFAULT 'Disponible',
    semanas_desde_lanzamiento  INT          NULL,
    es_deluxe                  BOOLEAN      NULL,
    incluye_manual             BOOLEAN      NULL,
    max_jugadores              INT          NULL,
    anios_antiguedad           INT          NULL,
    region                     VARCHAR(10)  NULL,
    CONSTRAINT pk_juego PRIMARY KEY (id),
    CONSTRAINT uq_juego_codigo UNIQUE (codigo),
    CONSTRAINT fk_juego_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_juego (id_tipo)
);


CREATE TABLE socio (
    id               INT            NOT NULL AUTO_INCREMENT,
    rut              VARCHAR(12)    NOT NULL,
    nombre_completo  VARCHAR(60)    NOT NULL,
    telefono         BIGINT  NOT NULL,
    CONSTRAINT pk_socio PRIMARY KEY (id),
    CONSTRAINT uq_socio_rut UNIQUE (rut)
);


CREATE TABLE arriendo (
    id                     INT   NOT NULL AUTO_INCREMENT,
    id_socio               INT   NOT NULL,
    id_juego               INT   NOT NULL,
    dias                   INT   NOT NULL,
    fecha_inicio           DATE  NOT NULL,
    fecha_devolucion_real  DATE  NULL,
    CONSTRAINT pk_arriendo PRIMARY KEY (id),
    CONSTRAINT fk_arriendo_socio FOREIGN KEY (id_socio) REFERENCES socio (id),
    CONSTRAINT fk_arriendo_juego FOREIGN KEY (id_juego) REFERENCES juego (id)
);

-- Datos iniciales de tipo de juegos.
INSERT INTO tipo_juego (id_tipo, descripcion) VALUES (1, 'Estreno');
INSERT INTO tipo_juego (id_tipo, descripcion) VALUES (2, 'Catálogo');
INSERT INTO tipo_juego (id_tipo, descripcion) VALUES (3, 'Clásico');

-- Datos iniciales de Juegos y Socios

INSERT INTO socio (rut, nombre_completo, telefono) VALUES
                                                       ('12.345.678-5', 'Camila Rojas Soto',     56912345678),
                                                       ('11.111.111-1', 'Diego Fuentes Mena',    56987654321),
                                                       ('22.222.222-2', 'Valentina Paz Lagos',   56923456789);

INSERT INTO juego (id_tipo, codigo, titulo, plataforma, anio_lanzamiento, genero, clasificacion,
                   semanas_desde_lanzamiento, es_deluxe, incluye_manual, max_jugadores, anios_antiguedad, region)
VALUES
    (1, 'ES1001', 'Sackboy Karting',      'PlayStation', 2026, 'Carreras',    '+12',  3,    TRUE,  NULL,  NULL, NULL, NULL),
    (1, 'ES1002', 'Cazadores del Alba',  'Xbox',        2026, 'Shooter',     '+12',  8,    FALSE, NULL,  NULL, NULL, NULL),
    (2, 'CAT101', 'Granja Skibidi',    'Xbox',        2022, 'Simulación',  '+12',  NULL, NULL,  TRUE,  4,    NULL, NULL),
    (2, 'CAT102', 'Sombras de Acero',    'PlayStation', 2021, 'Acción',      '+18',  NULL, NULL,  FALSE, 1,    NULL, NULL),
    (3, 'CL101',  'Pelea Sigma',  'PlayStation', 1998, 'Lucha',       '+12',  NULL, NULL,  NULL,  NULL, 28,   'NTSC'),
    (3, 'CL102',  'Escapa de la Isla', 'Wii',         2008, 'Aventura',    '+12',  NULL, NULL,  NULL,  NULL, 18,   'PAL');

CREATE DATABASE IF NOT EXISTS mantentesano CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE mantentesano;

CREATE TABLE IF NOT EXISTS cliente (
    rut VARCHAR(12) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    apellido VARCHAR(80) NOT NULL,
    edad INT NOT NULL,
    PRIMARY KEY (rut),
    CHECK (edad BETWEEN 18 AND 120),
    CHECK (rut REGEXP '^[0-9]{2}[.][0-9]{3}[.][0-9]{3}-[0-9K]$'),
    CHECK (CHAR_LENGTH(TRIM(nombre)) > 0 AND CHAR_LENGTH(TRIM(apellido)) > 0)
);

CREATE TABLE IF NOT EXISTS tipo_evaluacion (
    id_tipo INT NOT NULL,
    descripcion VARCHAR(30) NOT NULL,
    PRIMARY KEY (id_tipo),
    UNIQUE (descripcion)
);

INSERT INTO tipo_evaluacion (id_tipo, descripcion)
VALUES (1, 'Inicial'), (2, 'Seguimiento')
ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion);

CREATE TABLE IF NOT EXISTS evaluacion_corporal (
    codigo CHAR(7) NOT NULL,
    id_tipo INT NOT NULL,
    rut_cliente VARCHAR(12) NOT NULL,
    peso_actual DOUBLE NOT NULL,
    estatura DOUBLE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    duracion_consulta INT NULL,
    incluye_informe BOOLEAN NULL,
    peso_anterior DOUBLE NULL,
    cantidad_controles INT NULL,
    PRIMARY KEY (codigo),
    FOREIGN KEY (id_tipo) REFERENCES tipo_evaluacion(id_tipo),
    FOREIGN KEY (rut_cliente) REFERENCES cliente(rut),
    CHECK (codigo REGEXP '^MC-[0-9]{4}$'),
    CHECK (peso_actual BETWEEN 30 AND 300),
    CHECK (estatura BETWEEN 100 AND 230),
    CHECK (estado IN ('Pendiente', 'En evaluación', 'Finalizada')),
    CHECK (
        (id_tipo = 1 AND duracion_consulta IS NOT NULL AND duracion_consulta BETWEEN 15 AND 60
         AND incluye_informe IS NOT NULL AND incluye_informe IN (0, 1)
         AND peso_anterior IS NULL AND cantidad_controles IS NULL)
        OR
        (id_tipo = 2 AND duracion_consulta IS NULL AND incluye_informe IS NULL
         AND peso_anterior IS NOT NULL AND peso_anterior BETWEEN 30 AND 300
         AND cantidad_controles IS NOT NULL AND cantidad_controles BETWEEN 1 AND 6)
    )
);

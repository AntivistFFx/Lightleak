-- =====================================================================
-- Light Leak (tienda de discos) - Base de datos (MySQL 8)
-- Crea la base de datos lightleak, sus tablas y los datos iniciales.
-- Ejecuta el script completo.
--
-- Modelo normalizado (3FN):
--   tipo_producto  catálogo de tipos (Vinilo, CD, Casette)
--   artista        un artista puede tener muchos productos
--   genero         un género puede tener muchos productos
--   producto       datos comunes; el SKU es autoincremental desde 1000
--   vinilo         datos propios del vinilo (formato y color), 1 a 1 con producto
-- El precio no se guarda: se calcula según el tipo, el estado y el artista.
-- =====================================================================

DROP DATABASE IF EXISTS lightleak;
CREATE DATABASE lightleak CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE lightleak;

-- Catálogo de tipos
CREATE TABLE tipo_producto (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_producto PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_producto_descripcion UNIQUE (descripcion)
);

CREATE TABLE artista (
    id_artista   INT          NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_artista PRIMARY KEY (id_artista),
    CONSTRAINT uq_artista_nombre UNIQUE (nombre)
);

CREATE TABLE genero (
    id_genero    INT          NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(50)  NOT NULL,
    CONSTRAINT pk_genero PRIMARY KEY (id_genero),
    CONSTRAINT uq_genero_nombre UNIQUE (nombre)
);

-- Productos. El SKU parte en 1 y aumenta de 1 en 1.
CREATE TABLE producto (
    sku          INT          NOT NULL AUTO_INCREMENT,
    id_tipo      INT          NOT NULL,
    nombre_album VARCHAR(150) NOT NULL,
    id_artista   INT          NOT NULL,
    id_genero    INT          NOT NULL,
    anio         INT          NOT NULL,
    estado       VARCHAR(5)   NOT NULL,
    CONSTRAINT pk_producto PRIMARY KEY (sku),
    CONSTRAINT fk_producto_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_producto (id_tipo),
    CONSTRAINT fk_producto_artista FOREIGN KEY (id_artista) REFERENCES artista (id_artista),
    CONSTRAINT fk_producto_genero FOREIGN KEY (id_genero) REFERENCES genero (id_genero),
    CONSTRAINT ck_producto_anio CHECK (anio BETWEEN 1900 AND 2100),
    CONSTRAINT ck_producto_estado CHECK (estado IN ('NUEVO', 'USADO'))
) AUTO_INCREMENT = 1000;

-- Datos propios del vinilo (solo existe fila para los productos de tipo Vinilo)
CREATE TABLE vinilo (
    sku          INT          NOT NULL,
    formato      VARCHAR(2)   NOT NULL,
    color        VARCHAR(40)  NOT NULL,
    CONSTRAINT pk_vinilo PRIMARY KEY (sku),
    CONSTRAINT fk_vinilo_producto FOREIGN KEY (sku) REFERENCES producto (sku) ON DELETE CASCADE,
    CONSTRAINT ck_vinilo_formato CHECK (formato IN ('LP', 'EP'))
);

-- Datos iniciales
INSERT INTO tipo_producto (id_tipo, descripcion) VALUES (1, 'Vinilo');
INSERT INTO tipo_producto (id_tipo, descripcion) VALUES (2, 'CD');
INSERT INTO tipo_producto (id_tipo, descripcion) VALUES (3, 'Casette');

CREATE TABLE rol (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(20) NOT NULL,
    descripcion VARCHAR(200),
    CONSTRAINT pk_rol PRIMARY KEY (id),
    CONSTRAINT uk_rol_nombre UNIQUE (nombre)
);

CREATE TABLE categoria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    creada_en DATETIME(6) NOT NULL,
    CONSTRAINT pk_categoria PRIMARY KEY (id),
    CONSTRAINT uk_categoria_nombre UNIQUE (nombre)
);

CREATE TABLE usuario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    rol_id BIGINT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(254) NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en DATETIME(6) NOT NULL,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uk_usuario_correo UNIQUE (correo),
    CONSTRAINT ck_usuario_correo_minuscula CHECK (correo = LOWER(correo)),
    INDEX idx_usuario_rol (rol_id),
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES rol (id)
);

CREATE TABLE objeto (
    id BIGINT NOT NULL AUTO_INCREMENT,
    vendedor_id BIGINT NOT NULL,
    categoria_id BIGINT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(2000) NOT NULL,
    epoca_origen VARCHAR(200) NOT NULL,
    estado_conservacion VARCHAR(20) NOT NULL,
    precio_base_cop BIGINT NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE_REVISION',
    creado_en DATETIME(6) NOT NULL,
    actualizado_en DATETIME(6) NOT NULL,
    CONSTRAINT pk_objeto PRIMARY KEY (id),
    CONSTRAINT ck_objeto_precio_base CHECK (precio_base_cop > 0),
    CONSTRAINT ck_objeto_estado CHECK (
        estado IN ('PENDIENTE_REVISION', 'CAMBIOS_SOLICITADOS', 'APROBADO', 'RECHAZADO')
    ),
    CONSTRAINT ck_objeto_conservacion CHECK (
        estado_conservacion IN ('EXCELENTE', 'BUENO', 'REGULAR', 'DETERIORADO')
    ),
    INDEX idx_objeto_vendedor (vendedor_id),
    INDEX idx_objeto_categoria (categoria_id),
    INDEX idx_objeto_estado (estado),
    CONSTRAINT fk_objeto_vendedor FOREIGN KEY (vendedor_id) REFERENCES usuario (id),
    CONSTRAINT fk_objeto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
);

CREATE TABLE imagen_objeto (
    id BIGINT NOT NULL AUTO_INCREMENT,
    objeto_id BIGINT NOT NULL,
    ruta_relativa VARCHAR(500) NOT NULL,
    nombre_original VARCHAR(255) NOT NULL,
    tipo_mime VARCHAR(30) NOT NULL,
    tamano_bytes BIGINT NOT NULL,
    orden SMALLINT NOT NULL,
    creada_en DATETIME(6) NOT NULL,
    CONSTRAINT pk_imagen_objeto PRIMARY KEY (id),
    CONSTRAINT uk_imagen_objeto_orden UNIQUE (objeto_id, orden),
    CONSTRAINT ck_imagen_objeto_tipo CHECK (tipo_mime IN ('image/jpeg', 'image/png')),
    CONSTRAINT ck_imagen_objeto_tamano CHECK (tamano_bytes > 0 AND tamano_bytes <= 5242880),
    CONSTRAINT ck_imagen_objeto_orden CHECK (orden BETWEEN 1 AND 5),
    INDEX idx_imagen_objeto (objeto_id),
    CONSTRAINT fk_imagen_objeto_objeto FOREIGN KEY (objeto_id) REFERENCES objeto (id)
);

INSERT INTO rol (nombre, descripcion) VALUES
    ('VENDEDOR', 'Publica y gestiona sus objetos'),
    ('COMPRADOR', 'Participa en subastas'),
    ('TASADOR', 'Verifica autenticidad y valora objetos'),
    ('MODERADOR', 'Revisa publicaciones y disputas'),
    ('ADMINISTRADOR', 'Administra usuarios, categorías y subastas');

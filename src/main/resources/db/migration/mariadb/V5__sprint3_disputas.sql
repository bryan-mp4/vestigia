CREATE TABLE disputa (
    id BIGINT NOT NULL AUTO_INCREMENT,
    subasta_id BIGINT NOT NULL,
    iniciada_por_id BIGINT NOT NULL,
    moderador_id BIGINT,
    motivo VARCHAR(30) NOT NULL,
    descripcion TEXT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    resolucion VARCHAR(30),
    justificacion_resolucion TEXT,
    creada_en DATETIME(6) NOT NULL,
    asignada_en DATETIME(6),
    resuelta_en DATETIME(6),
    CONSTRAINT pk_disputa PRIMARY KEY (id),
    CONSTRAINT uk_disputa_subasta UNIQUE (subasta_id),
    CONSTRAINT ck_disputa_estado CHECK (estado IN ('ABIERTA', 'EN_REVISION', 'RESUELTA')),
    CONSTRAINT ck_disputa_resolucion CHECK (resolucion IS NULL OR resolucion IN ('A_FAVOR_COMPRADOR', 'A_FAVOR_VENDEDOR', 'ACUERDO')),
    CONSTRAINT ck_disputa_motivo CHECK (motivo IN ('NO_COINCIDE', 'PAGO', 'ENTREGA', 'OTRO')),
    CONSTRAINT ck_disputa_descripcion CHECK (CHAR_LENGTH(descripcion) >= 30),
    INDEX idx_disputa_estado (estado),
    INDEX idx_disputa_moderador (moderador_id),
    CONSTRAINT fk_disputa_subasta FOREIGN KEY (subasta_id) REFERENCES subasta (id),
    CONSTRAINT fk_disputa_iniciada_por FOREIGN KEY (iniciada_por_id) REFERENCES usuario (id),
    CONSTRAINT fk_disputa_moderador FOREIGN KEY (moderador_id) REFERENCES usuario (id)
);

CREATE TABLE mensaje_disputa (
    id BIGINT NOT NULL AUTO_INCREMENT,
    disputa_id BIGINT NOT NULL,
    autor_id BIGINT NOT NULL,
    contenido TEXT NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    CONSTRAINT pk_mensaje_disputa PRIMARY KEY (id),
    INDEX idx_mensaje_disputa_disputa (disputa_id),
    INDEX idx_mensaje_disputa_fecha (disputa_id, creado_en),
    CONSTRAINT fk_mensaje_disputa_disputa FOREIGN KEY (disputa_id) REFERENCES disputa (id),
    CONSTRAINT fk_mensaje_disputa_autor FOREIGN KEY (autor_id) REFERENCES usuario (id)
);

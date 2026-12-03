CREATE TABLE favorito (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    objeto_id BIGINT NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    CONSTRAINT pk_favorito PRIMARY KEY (id),
    CONSTRAINT uk_favorito_usuario_objeto UNIQUE (usuario_id, objeto_id),
    INDEX idx_favorito_usuario (usuario_id),
    INDEX idx_favorito_objeto (objeto_id),
    CONSTRAINT fk_favorito_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_favorito_objeto FOREIGN KEY (objeto_id) REFERENCES objeto (id)
);

CREATE TABLE seguimiento (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    subasta_id BIGINT NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    CONSTRAINT pk_seguimiento PRIMARY KEY (id),
    CONSTRAINT uk_seguimiento_usuario_subasta UNIQUE (usuario_id, subasta_id),
    INDEX idx_seguimiento_usuario (usuario_id),
    INDEX idx_seguimiento_subasta (subasta_id),
    CONSTRAINT fk_seguimiento_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_seguimiento_subasta FOREIGN KEY (subasta_id) REFERENCES subasta (id)
);

CREATE TABLE notificacion (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    subasta_id BIGINT,
    tipo VARCHAR(30) NOT NULL,
    clave_evento VARCHAR(120) NOT NULL,
    mensaje TEXT NOT NULL,
    creada_en DATETIME(6) NOT NULL,
    leida_en DATETIME(6),
    CONSTRAINT pk_notificacion PRIMARY KEY (id),
    CONSTRAINT uk_notificacion_usuario_clave UNIQUE (usuario_id, clave_evento),
    INDEX idx_notificacion_usuario (usuario_id),
    INDEX idx_notificacion_leida (usuario_id, leida_en),
    CONSTRAINT fk_notificacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_notificacion_subasta FOREIGN KEY (subasta_id) REFERENCES subasta (id)
);

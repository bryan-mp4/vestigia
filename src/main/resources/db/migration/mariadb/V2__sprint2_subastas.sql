CREATE TABLE revision_publicacion (
    id BIGINT NOT NULL AUTO_INCREMENT,
    objeto_id BIGINT NOT NULL,
    moderador_id BIGINT NOT NULL,
    decision VARCHAR(30) NOT NULL,
    comentario TEXT,
    decidida_en DATETIME(6) NOT NULL,
    CONSTRAINT pk_revision_publicacion PRIMARY KEY (id),
    CONSTRAINT ck_revision_decision CHECK (decision IN ('APROBADO', 'RECHAZADO', 'CAMBIOS_SOLICITADOS')),
    INDEX idx_revision_objeto (objeto_id),
    INDEX idx_revision_moderador (moderador_id),
    INDEX idx_revision_fecha (decidida_en),
    CONSTRAINT fk_revision_objeto FOREIGN KEY (objeto_id) REFERENCES objeto (id),
    CONSTRAINT fk_revision_moderador FOREIGN KEY (moderador_id) REFERENCES usuario (id)
);

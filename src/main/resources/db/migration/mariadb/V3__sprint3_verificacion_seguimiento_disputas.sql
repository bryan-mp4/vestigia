ALTER TABLE subasta
    ADD COLUMN sin_verificacion BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE dictamen (
    id BIGINT NOT NULL AUTO_INCREMENT,
    objeto_id BIGINT NOT NULL,
    tasador_id BIGINT NOT NULL,
    resultado VARCHAR(20) NOT NULL,
    justificacion TEXT NOT NULL,
    valoracion_estimada_cop BIGINT,
    emitido_en DATETIME(6) NOT NULL,
    CONSTRAINT pk_dictamen PRIMARY KEY (id),
    CONSTRAINT ck_dictamen_resultado CHECK (resultado IN ('AUTENTICO', 'NO_AUTENTICO', 'NO_CONCLUYENTE')),
    CONSTRAINT ck_dictamen_justificacion CHECK (CHAR_LENGTH(justificacion) >= 30),
    CONSTRAINT ck_dictamen_valoracion CHECK (valoracion_estimada_cop IS NULL OR valoracion_estimada_cop > 0),
    INDEX idx_dictamen_objeto_fecha (objeto_id, emitido_en),
    INDEX idx_dictamen_tasador (tasador_id),
    CONSTRAINT fk_dictamen_objeto FOREIGN KEY (objeto_id) REFERENCES objeto (id),
    CONSTRAINT fk_dictamen_tasador FOREIGN KEY (tasador_id) REFERENCES usuario (id)
);

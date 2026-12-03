CREATE TABLE subasta (
    id BIGINT NOT NULL AUTO_INCREMENT,
    objeto_id BIGINT NOT NULL,
    precio_base_cop BIGINT NOT NULL,
    incremento_minimo_cop BIGINT NOT NULL,
    precio_final_cop BIGINT,
    fecha_inicio DATETIME(6) NOT NULL,
    fecha_fin DATETIME(6) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    resultado VARCHAR(20),
    ganador_id BIGINT,
    version BIGINT NOT NULL DEFAULT 0,
    creado_en DATETIME(6) NOT NULL,
    CONSTRAINT pk_subasta PRIMARY KEY (id),
    CONSTRAINT ck_subasta_estado CHECK (estado IN ('PROGRAMADA', 'ACTIVA', 'FINALIZADA')),
    CONSTRAINT ck_subasta_resultado CHECK (resultado IS NULL OR resultado IN ('CON_GANADOR', 'DESIERTA')),
    CONSTRAINT ck_subasta_precio_base CHECK (precio_base_cop > 0),
    CONSTRAINT ck_subasta_incremento CHECK (incremento_minimo_cop > 0),
    CONSTRAINT ck_subasta_fechas CHECK (fecha_fin > fecha_inicio),
    INDEX idx_subasta_objeto (objeto_id),
    INDEX idx_subasta_estado (estado),
    INDEX idx_subasta_fechas (fecha_inicio, fecha_fin),
    CONSTRAINT fk_subasta_objeto FOREIGN KEY (objeto_id) REFERENCES objeto (id),
    CONSTRAINT fk_subasta_ganador FOREIGN KEY (ganador_id) REFERENCES usuario (id)
);

CREATE TABLE puja (
    id BIGINT NOT NULL AUTO_INCREMENT,
    subasta_id BIGINT NOT NULL,
    comprador_id BIGINT NOT NULL,
    monto_cop BIGINT NOT NULL,
    fecha_hora DATETIME(6) NOT NULL,
    CONSTRAINT pk_puja PRIMARY KEY (id),
    CONSTRAINT ck_puja_monto CHECK (monto_cop > 0),
    INDEX idx_puja_subasta_monto (subasta_id, monto_cop),
    INDEX idx_puja_subasta_fecha (subasta_id, fecha_hora),
    CONSTRAINT fk_puja_subasta FOREIGN KEY (subasta_id) REFERENCES subasta (id),
    CONSTRAINT fk_puja_comprador FOREIGN KEY (comprador_id) REFERENCES usuario (id)
);

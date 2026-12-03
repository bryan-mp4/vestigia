-- Índices de apoyo para búsquedas, listados y validaciones de disponibilidad.
-- Complementan los índices creados en V1 a V5 sin modificar datos existentes.

CREATE INDEX idx_objeto_estado_categoria_fecha
    ON objeto (estado, categoria_id, creado_en);

CREATE INDEX idx_objeto_estado_fecha
    ON objeto (estado, creado_en);

CREATE INDEX idx_objeto_vendedor_fecha
    ON objeto (vendedor_id, creado_en);

CREATE INDEX idx_objeto_nombre
    ON objeto (nombre);

CREATE INDEX idx_revision_objeto_fecha
    ON revision_publicacion (objeto_id, decidida_en);

CREATE INDEX idx_subasta_estado_inicio
    ON subasta (estado, fecha_inicio);

CREATE INDEX idx_subasta_objeto_estado
    ON subasta (objeto_id, estado);

CREATE INDEX idx_disputa_iniciada_fecha
    ON disputa (iniciada_por_id, creada_en);

CREATE INDEX idx_disputa_creada
    ON disputa (creada_en);

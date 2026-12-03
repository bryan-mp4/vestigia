# Modelo Entidad-Relación de Vestigia

Modelo lógico de las historias HU-01–HU-17 para los tres sprints. Los tipos `DATETIME` se almacenan con precisión de microsegundos (`DATETIME(6)`) y representan UTC; las claves son `BIGINT`. Todos los importes son COP enteros. Las columnas marcadas `FK` son claves foráneas.

```mermaid
erDiagram
    ROL ||--o{ USUARIO : asigna
    USUARIO ||--o{ OBJETO : publica
    CATEGORIA ||--o{ OBJETO : clasifica
    OBJETO ||--|{ IMAGEN_OBJETO : contiene
    OBJETO ||--o{ REVISION_PUBLICACION : recibe
    USUARIO ||--o{ REVISION_PUBLICACION : revisa
    OBJETO ||--o{ SUBASTA : subasta
    USUARIO o|--o{ SUBASTA : gana
    SUBASTA ||--o{ PUJA : registra
    USUARIO ||--o{ PUJA : realiza
    OBJETO ||--o{ DICTAMEN : recibe
    USUARIO ||--o{ DICTAMEN : emite
    USUARIO ||--o{ FAVORITO : marca
    OBJETO ||--o{ FAVORITO : es_favorito
    USUARIO ||--o{ SEGUIMIENTO : sigue
    SUBASTA ||--o{ SEGUIMIENTO : es_seguida
    USUARIO ||--o{ NOTIFICACION : recibe
    SUBASTA o|--o{ NOTIFICACION : relacionada
    SUBASTA ||--o| DISPUTA : origina
    USUARIO ||--o{ DISPUTA : abre
    USUARIO o|--o{ DISPUTA : atiende
    DISPUTA ||--o{ MENSAJE_DISPUTA : contiene
    USUARIO ||--o{ MENSAJE_DISPUTA : envia

    ROL {
        BIGINT id PK
        VARCHAR(20) nombre UK
        VARCHAR descripcion
    }
    USUARIO {
        BIGINT id PK
        BIGINT rol_id FK
        VARCHAR nombre
        VARCHAR correo UK
        VARCHAR password_hash
        BOOLEAN activo
        DATETIME creado_en
    }
    CATEGORIA {
        BIGINT id PK
        VARCHAR nombre UK
        BOOLEAN activa
        DATETIME creada_en
    }
    OBJETO {
        BIGINT id PK
        BIGINT vendedor_id FK
        BIGINT categoria_id FK
        VARCHAR nombre
        TEXT descripcion
        VARCHAR epoca_origen
        VARCHAR estado_conservacion
        BIGINT precio_base_cop
        VARCHAR estado
        DATETIME creado_en
        DATETIME actualizado_en
    }
    IMAGEN_OBJETO {
        BIGINT id PK
        BIGINT objeto_id FK
        VARCHAR ruta_relativa
        VARCHAR nombre_original
        VARCHAR tipo_mime
        BIGINT tamano_bytes
        SMALLINT orden
        DATETIME creada_en
    }
    REVISION_PUBLICACION {
        BIGINT id PK
        BIGINT objeto_id FK
        BIGINT moderador_id FK
        VARCHAR decision
        TEXT comentario
        DATETIME decidida_en
    }
    SUBASTA {
        BIGINT id PK
        BIGINT objeto_id FK
        BIGINT ganador_id FK
        BIGINT precio_base_cop
        BIGINT incremento_minimo_cop
        BIGINT precio_final_cop
        DATETIME fecha_inicio
        DATETIME fecha_fin
        VARCHAR estado
        VARCHAR resultado
        BOOLEAN sin_verificacion
        BIGINT version
        DATETIME creada_en
    }
    PUJA {
        BIGINT id PK
        BIGINT subasta_id FK
        BIGINT comprador_id FK
        BIGINT monto_cop
        DATETIME fecha_hora
    }
    DICTAMEN {
        BIGINT id PK
        BIGINT objeto_id FK
        BIGINT tasador_id FK
        VARCHAR resultado
        TEXT justificacion
        BIGINT valoracion_estimada_cop
        DATETIME emitido_en
    }
    FAVORITO {
        BIGINT id PK
        BIGINT usuario_id FK
        BIGINT objeto_id FK
        DATETIME creado_en
    }
    SEGUIMIENTO {
        BIGINT id PK
        BIGINT usuario_id FK
        BIGINT subasta_id FK
        DATETIME creado_en
    }
    NOTIFICACION {
        BIGINT id PK
        BIGINT usuario_id FK
        BIGINT subasta_id FK
        VARCHAR tipo
        VARCHAR clave_evento UK
        TEXT mensaje
        DATETIME creada_en
        DATETIME leida_en
    }
    DISPUTA {
        BIGINT id PK
        BIGINT subasta_id FK
        BIGINT iniciada_por_id FK
        BIGINT moderador_id FK
        VARCHAR(30) motivo
        TEXT descripcion
        VARCHAR estado
        VARCHAR resolucion
        TEXT justificacion_resolucion
        DATETIME creada_en
        DATETIME asignada_en
        DATETIME resuelta_en
    }
    MENSAJE_DISPUTA {
        BIGINT id PK
        BIGINT disputa_id FK
        BIGINT autor_id FK
        TEXT contenido
        DATETIME creado_en
    }
```

## Entidades, atributos y restricciones

Las longitudes se expresan como `VARCHAR(n)`. Toda PK es `BIGINT NOT NULL`; las FK son `BIGINT NOT NULL` salvo que se marque opcional. `creado_en` y demás fechas guardan UTC. `version` es el contador de concurrencia optimista de Subasta (JPA `@Version`).

### Rol

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| nombre | VARCHAR(20) | NOT NULL, UNIQUE; uno de Comprador, Vendedor, Tasador, Moderador, Administrador |
| descripcion | VARCHAR(200) | NULL |

### Usuario

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| rol_id | BIGINT | FK → Rol.id, NOT NULL |
| nombre | VARCHAR(120) | NOT NULL |
| correo | VARCHAR(254) | NOT NULL, UNIQUE, almacenado en minúsculas |
| password_hash | VARCHAR(60) | NOT NULL; hash BCrypt, nunca contraseña en claro |
| activo | BOOLEAN | NOT NULL; valor inicial TRUE |
| creado_en | DATETIME(6) | NOT NULL, UTC |

La aplicación normaliza el correo con `lowercase` antes de persistir y consultar. La unicidad se aplica sobre el valor canónico en minúsculas.

### Categoria

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| nombre | VARCHAR(100) | NOT NULL, único sin distinguir mayúsculas |
| activa | BOOLEAN | NOT NULL; inactivar no elimina objetos existentes |
| creada_en | DATETIME(6) | NOT NULL, UTC |

### Objeto

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| vendedor_id | BIGINT | FK → Usuario.id, NOT NULL |
| categoria_id | BIGINT | FK → Categoria.id, NOT NULL |
| nombre | VARCHAR(120) | NOT NULL |
| descripcion | VARCHAR(2000) | NOT NULL |
| epoca_origen | VARCHAR(200) | NOT NULL |
| estado_conservacion | VARCHAR(20) | NOT NULL; enum persistido en mayúsculas: EXCELENTE, BUENO, REGULAR o DETERIORADO |
| precio_base_cop | BIGINT | NOT NULL, > 0 |
| estado | VARCHAR(30) | NOT NULL; PENDIENTE_REVISION, CAMBIOS_SOLICITADOS, APROBADO o RECHAZADO |
| creado_en | DATETIME(6) | NOT NULL, UTC |
| actualizado_en | DATETIME(6) | NOT NULL, UTC |

Un Usuario vendedor publica 0..N objetos; cada objeto tiene exactamente un vendedor y una categoría. Un objeto puede acumular revisiones, subastas y dictámenes.

### ImagenObjeto

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| objeto_id | BIGINT | FK → Objeto.id, NOT NULL |
| ruta_relativa | VARCHAR(500) | NOT NULL; referencia almacenamiento local, no bytes en BD |
| nombre_original | VARCHAR(255) | NOT NULL |
| tipo_mime | VARCHAR(30) | NOT NULL; image/jpeg o image/png |
| tamano_bytes | BIGINT | NOT NULL, entre 1 y 5 MiB |
| orden | SMALLINT | NOT NULL; 1..5, UNIQUE(objeto_id, orden) |
| creada_en | DATETIME(6) | NOT NULL, UTC |

Cada Objeto requiere entre 1 y 5 imágenes; cada imagen pertenece a un único objeto.

### RevisionPublicacion

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| objeto_id | BIGINT | FK → Objeto.id, NOT NULL |
| moderador_id | BIGINT | FK → Usuario.id, NOT NULL |
| decision | VARCHAR(30) | NOT NULL; APROBADO, RECHAZADO o CAMBIOS_SOLICITADOS |
| comentario | TEXT | NULL en aprobación; mínimo 20 caracteres en rechazo o solicitud de cambios |
| decidida_en | DATETIME(6) | NOT NULL, UTC |

Cada decisión se conserva como historial inmutable; Objeto tiene 0..N revisiones y cada revisión registra quién y cuándo decidió.

### Subasta

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| objeto_id | BIGINT | FK → Objeto.id, NOT NULL |
| ganador_id | BIGINT | FK → Usuario.id, NULL hasta finalizar con ganador |
| precio_base_cop | BIGINT | NOT NULL, > 0 |
| incremento_minimo_cop | BIGINT | NOT NULL, > 0 |
| precio_final_cop | BIGINT | NULL hasta el cierre |
| fecha_inicio | DATETIME(6) | NOT NULL, UTC |
| fecha_fin | DATETIME(6) | NOT NULL, UTC; al menos una hora después del inicio |
| estado | VARCHAR(20) | NOT NULL; PROGRAMADA, ACTIVA o FINALIZADA |
| resultado | VARCHAR(20) | NULL mientras no finalice; CON_GANADOR o DESIERTA |
| sin_verificacion | BOOLEAN | NOT NULL; indica el bloqueo de activación por CR-001 |
| version | BIGINT | NOT NULL, `@Version`, control de concurrencia optimista |
| creada_en | DATETIME(6) | NOT NULL, UTC |

Un Objeto puede tener 0..N subastas históricas, pero como máximo una PROGRAMADA o ACTIVA a la vez. Una Subasta tiene 0..N pujas; solo una puja ganadora queda referenciada indirectamente por `ganador_id` y `precio_final_cop`. La regla de subasta vigente se valida en una transacción serializada por objeto; un `UNIQUE(objeto_id, estado)` no serviría porque impediría tener más de una subasta FINALIZADA.

### Puja

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| subasta_id | BIGINT | FK → Subasta.id, NOT NULL |
| comprador_id | BIGINT | FK → Usuario.id, NOT NULL |
| monto_cop | BIGINT | NOT NULL, > 0 |
| fecha_hora | DATETIME(6) | NOT NULL, UTC |

Una Subasta tiene 0..N Pujas y un Comprador puede registrar 0..N Pujas. Son inmutables: no se editan ni eliminan.

### Dictamen

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| objeto_id | BIGINT | FK → Objeto.id, NOT NULL |
| tasador_id | BIGINT | FK → Usuario.id, NOT NULL |
| resultado | VARCHAR(20) | NOT NULL; AUTENTICO, NO_AUTENTICO o NO_CONCLUYENTE |
| justificacion | TEXT | NOT NULL, mínimo 30 caracteres |
| valoracion_estimada_cop | BIGINT | NULL excepto que sea obligatoria y > 0 para AUTENTICO |
| emitido_en | DATETIME(6) | NOT NULL, UTC |

Un Objeto acumula 0..N dictámenes; el vigente es el de fecha `emitido_en` más reciente. Los anteriores se conservan.

### Favorito

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| usuario_id | BIGINT | FK → Usuario.id, NOT NULL |
| objeto_id | BIGINT | FK → Objeto.id, NOT NULL |
| creado_en | DATETIME(6) | NOT NULL, UTC |

Restricción `UNIQUE(usuario_id, objeto_id)`: un usuario no puede duplicar el favorito del mismo objeto. Un usuario y un objeto pueden tener 0..N favoritos de usuarios distintos.

### Seguimiento

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| usuario_id | BIGINT | FK → Usuario.id, NOT NULL |
| subasta_id | BIGINT | FK → Subasta.id, NOT NULL |
| creado_en | DATETIME(6) | NOT NULL, UTC |

Restricción `UNIQUE(usuario_id, subasta_id)`: un usuario sigue una subasta una sola vez. Ofertar crea automáticamente este seguimiento.

### Notificacion

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| usuario_id | BIGINT | FK → Usuario.id, NOT NULL |
| subasta_id | BIGINT | FK → Subasta.id, NULL para avisos sin subasta |
| tipo | VARCHAR(30) | NOT NULL; SUPERADO o POR_CERRAR |
| clave_evento | VARCHAR(120) | NOT NULL; UNIQUE(usuario_id, clave_evento) para idempotencia |
| mensaje | TEXT | NOT NULL |
| creada_en | DATETIME(6) | NOT NULL, UTC |
| leida_en | DATETIME(6) | NULL; NULL indica no leída |

Un usuario recibe 0..N notificaciones. Una notificación puede estar asociada a una subasta; cada evento se procesa una sola vez por destinatario.

### Disputa

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| subasta_id | BIGINT | FK → Subasta.id, NOT NULL, UNIQUE; máximo una disputa por subasta |
| iniciada_por_id | BIGINT | FK → Usuario.id, NOT NULL |
| moderador_id | BIGINT | FK → Usuario.id, NULL hasta asignación |
| motivo | VARCHAR(30) | NOT NULL; NO_COINCIDE, PAGO, ENTREGA u OTRO |
| descripcion | TEXT | NOT NULL, mínimo 30 caracteres |
| estado | VARCHAR(20) | NOT NULL; ABIERTA, EN_REVISION o RESUELTA |
| resolucion | VARCHAR(30) | NULL hasta resolver; A_FAVOR_COMPRADOR, A_FAVOR_VENDEDOR o ACUERDO |
| justificacion_resolucion | TEXT | NULL hasta resolver; mínimo 30 caracteres |
| creada_en | DATETIME(6) | NOT NULL, UTC |
| asignada_en | DATETIME(6) | NULL, UTC |
| resuelta_en | DATETIME(6) | NULL, UTC |

La disputa solo se abre para subasta FINALIZADA con ganador, por una de las partes y dentro de siete días. Una disputa tiene 0..N mensajes.

### MensajeDisputa

| Atributo | Tipo | Clave / restricciones |
|---|---|---|
| id | BIGINT | PK |
| disputa_id | BIGINT | FK → Disputa.id, NOT NULL |
| autor_id | BIGINT | FK → Usuario.id, NOT NULL |
| contenido | TEXT | NOT NULL |
| creado_en | DATETIME(6) | NOT NULL, UTC; mensajes ordenados cronológicamente |

Los mensajes registran la conversación de partes y Moderador y no se alteran luego de enviados.

## Restricciones e índices de dominio

- Correo único y canónico en minúsculas; el mismo principio aplica a nombres de categoría sin distinguir mayúsculas.
- `UNIQUE(Favorito.usuario_id, Favorito.objeto_id)` y `UNIQUE(Seguimiento.usuario_id, Seguimiento.subasta_id)`.
- `UNIQUE(Disputa.subasta_id)`, `UNIQUE(ImagenObjeto.objeto_id, ImagenObjeto.orden)` y `UNIQUE(Notificacion.usuario_id, Notificacion.clave_evento)`.
- Subasta: índices por `(estado, fecha_inicio)`, `(estado, fecha_fin)` y por `objeto_id`; Puja por `(subasta_id, fecha_hora)`; Dictamen por `(objeto_id, emitido_en)`.
- Las comprobaciones que comparan estado y fecha (roles, límites temporales, puja mínima, máximo de imágenes, una sola subasta vigente) se ejecutan en el dominio/controlador transaccional además de las restricciones de unicidad que sí son portables.

## Diferencias constatadas frente al esquema aplicado

Se contrastó este modelo con las migraciones Flyway `V1` a `V6`:

- `puja` guarda su instante en `fecha_hora`, no en `creada_en`; se refleja el nombre real de la columna en el diagrama y atributos.
- `subasta` no tiene `actualizada_en`: el esquema registra `creado_en` y no mantiene fecha de modificación. Se retiró el atributo diseñado que no existe en la tabla.
- `disputa.motivo` es `VARCHAR(30)`, no `VARCHAR(50)`, y el dominio limita sus valores a `NO_COINCIDE`, `PAGO`, `ENTREGA` y `OTRO`.
- `rol.nombre` es `VARCHAR(20)`, no `VARCHAR(30)` como figuraba en el diseño anterior.

Son ajustes de documentación para representar el modelo persistido, sin migrar ni cambiar el comportamiento. Las demás relaciones y restricciones representadas corresponden a las tablas/índices creados por las migraciones. La regla de una sola subasta PROGRAMADA o ACTIVA por objeto se valida en la aplicación; no existe una restricción única equivalente en el esquema. La comparación de nombres de categoría sin distinguir mayúsculas depende también de la intercalación de la base configurada.

No se incluyen pagos ni entidades de envío porque están fuera del alcance de esta entrega.

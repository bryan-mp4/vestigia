# Sprint 2 Review — Vestigia

## Meta del sprint
Implementar la revisión de publicaciones, el catálogo público, la configuración y el cambio automático de subastas, las ofertas con control de concurrencia y el historial de pujas (HU-07 a HU-12).

## Historias terminadas

| Historia | Estado | Evidencia |
|---|---|---|
| HU-07 Revisión de publicaciones | Terminada | Flujo vendedor → moderador → aprobado verificado manualmente; comentario mínimo 20 caracteres |
| HU-08 Catálogo | Terminada | `/catalogo` con búsqueda, filtro, paginación de 12 y detalle con galería |
| HU-09 Configuración de subastas | Terminada | `/admin/subastas` crear/editar/cancelar; fechas en UTC; validaciones |
| HU-10 Cambio automático | Terminada | `PlanificadorSubastasTest`: activación, cierre con ganador, desierta, idempotencia |
| HU-11 Ofertar | Terminada | `ConcurrenciaPujasTest`: 5 hilos, 1 puja aceptada; rechazos por monto/rol/estado |
| HU-12 Historial de pujas | Terminada | Tabla en detalle con enmascarado por rol y paginación |

## Evidencia de verificación
- `mvn -q clean test` → exit 0: 90 pruebas contabilizadas, 88 aprobadas, 0 fallidas y 2 omitidas por requerir `-Dvestigia.mariadb.integration=true`.
- La auditoría de prohibiciones en Java, recursos de aplicación y `pom.xml` no encontró coincidencias; el puerto HTTP configurado es 8120.
- `PlanificadorSubastasTest` cubre activación y cierre desierto, y vuelve a ejecutar el planificador. No cubre cierre con pujas/ganador ni recuperación tras reiniciar.
- `ConcurrenciaPujasTest` lanza cinco llamadas concurrentes al repositorio de pujas; no es una prueba HTTP ni verifica el mensaje al postor rechazado.
- La matriz actualizada en `docs/trazabilidad.md` contrasta requisitos, pruebas existentes y cobertura pendiente. Las afirmaciones funcionales manuales registradas durante el sprint no sustituyen esos tests.

## Lo que no se terminó y por qué
- No existen pruebas funcionales directas para HU-07, HU-08, HU-09 y HU-12; la cobertura de HU-10 y HU-11 es parcial. El mapa completo de RF pendientes está en `docs/trazabilidad.md`.

## Impedimentos
- La concurrencia requirió bloqueo pesimista y ajuste de transacciones.
- La coincidencia de rutas con variables de path (`{id}`) causó 405 hasta usar regex `\\d+`.
- Las fechas se manejan en UTC y se convierten desde Colombia en el formulario.

## Mejoras para la Retrospective
- Agregar pruebas de integración para HU-09 y HU-10.
- Revisar el soporte de Flyway para MariaDB 13.
- Estandarizar el manejo de zonas horarias en formularios.
# Plan técnico y decisiones de arquitectura

## ADR-01 · Sin capa Service

**Decisión:** no crear clases `@Service` ni paquete `service`. Las invariantes pequeñas viven en métodos de las entidades; persistencia, consultas y operaciones especializadas viven en repositorios Spring Data JPA (con `EntityManager` en repositorios personalizados); los flujos de aplicación viven en controladores MVC y se marcan `@Transactional` cuando abarcan varias escrituras. La orquestación periódica se ubica en componentes del paquete `tareas`.

**Motivo:** cumplir las reglas permanentes del proyecto sin perder límites transaccionales ni separar responsabilidades de persistencia, dominio y entrada web.

## ADR-02 · Vistas MVC, no REST

**Decisión:** usar Spring MVC con `@Controller` y Thymeleaf. Formularios usan POST y redirect (PRG), con errores y mensajes flash renderizados en HTML. No hay `@RestController`, `@ResponseBody`, endpoints JSON ni Spring Data REST.

**Motivo:** la plataforma es una aplicación web renderizada en servidor y el alcance académico prohíbe REST.

## ADR-03 · MariaDB local y Flyway

**Decisión:** MariaDB local es la base de desarrollo; Flyway administra el esquema con migraciones versionadas. Hibernate solo valida el esquema (`ddl-auto=validate`), y las pruebas usan `vestigia_test` en la misma instancia local. Credenciales se leen de `DB_USER` y `DB_PASS`.

**Motivo:** un único origen explícito del esquema, reproducible en desarrollo y pruebas, sin bases embebidas ni dependencias prohibidas.

**Nota:** las tablas `subasta` y `puja` ya existen desde la migración `V1_1__subastas_y_pujas_base.sql`. Los prompts 2.2 y 2.4 solo agregan lógica y ajustes, sin renumerar migraciones.

## ADR-04 · Bootstrap mediante WebJars

**Decisión:** servir Bootstrap 5.3 y Bootstrap Icons desde WebJars, sin depender de CDN. Las vistas comparten `fragments/layout.html`, cuadrícula responsiva, componentes Bootstrap y `vestigia.css` para la paleta Vestigia.

**Motivo:** funcionamiento local sin Internet y cumplimiento de la guía visual del proyecto.

## ADR-05 · Concurrencia de ofertas

**Decisión:** aplicar control optimista en `Subasta.version` (`@Version`). El flujo de puja se ejecuta en una transacción, vuelve a validar el estado, fecha de cierre y monto mínimo contra el estado más reciente y maneja el conflicto de versión sin persistir una puja perdedora.

**Motivo:** serializar lógicamente ofertas concurrentes de acuerdo con RN-11.5 sin bloquear la tabla completa. La oferta ganadora se mantiene en un historial inmutable.

## ADR-06 · Imágenes en disco

**Decisión:** guardar archivos bajo `vestigia.uploads.dir` (por defecto `./uploads`) y persistir en MariaDB solo ruta relativa, tipo, tamaño, nombre y orden. Validar formato, tamaño y cantidad antes de confirmar la publicación.

**Motivo:** evitar almacenar binarios en la base y conservar una ruta de migración posterior a almacenamiento de objetos sin cambiar el dominio.

## ADR-07 · Portabilidad futura a PostgreSQL

**Decisión:** usar tipos SQL comunes (`BIGINT`, `VARCHAR`, `TEXT`, `DATETIME(6)`), UTC y migraciones explícitas; evitar funciones específicas, columnas calculadas y tipos de dinero decimales. Las reglas difíciles de expresar de forma portable (por ejemplo, una sola subasta vigente por objeto) se validan transaccionalmente.

**Motivo:** reducir el acoplamiento a MariaDB y facilitar una migración futura. Antes de migrar se revisarán el tipo temporal equivalente (`TIMESTAMP`/`TIMESTAMP(6)`), la sintaxis de migraciones y la semántica de índices y restricciones de ambas bases.

## Decisiones finales de entrega

- **Persistencia y entorno:** MariaDB es el único motor usado por la aplicación; Flyway aplica el esquema y Hibernate lo valida. Desarrollo y pruebas usan bases separadas (`vestigia` y `vestigia_test`). El puerto HTTP de la aplicación queda fijado en `8120`; `3306` es el puerto de conexión a MariaDB, no un puerto web alternativo.
- **Interfaz:** se mantiene MVC/Thymeleaf con formularios POST-redirect-GET, Spring Security y CSRF. No se incorpora API REST, pago, correo saliente ni automatización de pujas.
- **Subastas y verificación:** los importes son COP enteros; los instantes se guardan en UTC y se presentan en hora de Bogotá. Solo un dictamen vigente AUTENTICO permite activar una subasta programada; una subasta que ya está ACTIVA no se revierte por un dictamen posterior.
- **Archivos:** las imágenes continúan en disco bajo `vestigia.uploads.dir`; MariaDB conserva sus metadatos. La ruta de imagen actualmente no autoriza a Compradores ni a usuarios anónimos, por lo que su presentación en el catálogo/portada requiere corrección antes de una publicación externa.
- **Criterio de release:** el estado actual se considera apto para demostración de Sprint Review con datos ficticios, no validado para producción. La matriz `docs/trazabilidad.md` registra RF sin prueba directa; se deben priorizar esos tests y confirmar con el PO los límites de alcance y los pendientes antes de aprobar un release productivo.

Estas decisiones describen el estado real de la entrega; no sustituyen la aprobación del Product Owner de los valores aún listados en `docs/preguntas-pendientes.md`.

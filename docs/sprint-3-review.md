# Sprint 3 Review — Vestigia

**Objetivo:** cerrar el alcance de demostración de las 17 historias de usuario y dejar explícitos los límites de evidencia para la entrega.

## Qué se entrega

- Aplicación web MVC con Thymeleaf, MariaDB/Flyway, autorización para cinco roles y puerto HTTP `8120`.
- Flujos implementados para usuarios y roles, publicación y moderación de objetos, catálogo, configuración/ciclo de subastas, pujas e historial, favoritos/seguimiento/avisos, dictámenes de autenticidad y disputas.
- Datos ficticios de demostración por defecto, credenciales de los cinco roles y guía de operación por rol en `docs/manual-de-usuario.md`.
- Decisiones técnicas y diferencias del modelo persistido documentadas en `docs/plan-tecnico.md` y `docs/modelo-er.md`.

La presencia de controladores, vistas y rutas no equivale por sí sola a aceptación de cada criterio. `docs/trazabilidad.md` separa la cobertura demostrada de los RF que aún no tienen prueba funcional automatizada.

## Evidencia ejecutada

- `mvn test`: 100 pruebas contabilizadas; 98 pasaron, 0 fallaron y 2 se omitieron porque requieren `-Dvestigia.mariadb.integration=true`.
- Hay cobertura automatizada de registro/autenticación, menú y permisos por rol, creación y validación de subastas (HU-09), visibilidad de imágenes de objetos aprobados, CSRF/cabeceras, transiciones básicas del planificador, concurrencia de pujas, landing y detalle de subasta.
- No hay tests funcionales directos para las historias HU-05 a HU-08, HU-12 a HU-17 ni varias partes de HU-03, HU-10 y HU-11. La matriz enumera RF por RF.
- La búsqueda de anotaciones/paquetes/dependencias prohibidas, limitada a código Java, recursos de aplicación y `pom.xml` y excluyendo documentación/encabezados HTML y CSS, no encontró coincidencias. La única propiedad `server.port` es `8120`.

## Backlog explícito

Quedan fuera de esta entrega y no deben presentarse como funcionalidades disponibles:

- Pujas automáticas/proxy-bidding.
- Ampliación automática del cierre cuando llega una oferta al final.
- Calificación o reseñas de vendedores.
- Pago simulado y flujo de pago.
- Envío de correo electrónico; los avisos actuales son internos.
- Completar pruebas de aceptación funcional de los RF pendientes y activar/ejecutar las dos pruebas de integración que hoy quedan omitidas.

## Riesgos y asuntos conocidos

1. **Cobertura insuficiente:** 51 RF no tienen prueba funcional automatizada directa; RF-11.5 solo tiene una prueba parcial que no comprueba el mensaje al perdedor. No afirmar que las 17 historias han superado DoD completa.
2. **Imágenes:** `ImagenObjetoControlador` deniega acceso a Compradores y anónimos. La experiencia de catálogo y portada puede carecer de imágenes, aunque existan en `uploads/`.
3. **Compatibilidad de base:** las pruebas corrieron contra MariaDB 13.1; Flyway reportó que su versión declara soporte probado hasta MariaDB 11.2. Validar versión objetivo antes de desplegar.
4. **Pruebas omitidas:** `IdempotenciaDatosDemoTest` y `MigracionSprint1IntegracionTest` requieren `-Dvestigia.mariadb.integration=true`; el resultado informado no las incluye como aprobadas.
5. **Datos de demo:** usuarios/contraseña son públicos y ficticios; no deben quedar habilitados en un despliegue expuesto.

## Recomendación al Product Owner

Dar **GO para la demostración de Sprint Review** usando un entorno local con datos ficticios, aceptar los cinco elementos de backlog como no entregados y no aprobar todavía un release productivo. Para la aceptación final, priorizar pruebas de los flujos críticos y corregir el acceso a imágenes; confirmar además los valores todavía pendientes en `docs/preguntas-pendientes.md`.

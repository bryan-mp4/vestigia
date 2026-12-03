# Sprint 1 Review — Vestigia

## Meta del sprint
Dejar el proyecto creado y arrancando en el puerto 8120, con la base de datos migrada por Flyway, datos iniciales de desarrollo y las historias HU-01 a HU-06 implementadas y verificadas.

## Historias terminadas

| Historia | Estado | Evidencia |
|---|---|---|
| HU-01 Registro | Terminada | `AutenticacionSeguridadMvcTest#registroValidoGuardaCorreoCanonicoYHashBCrypt`, `registroRechazaCorreoDuplicadoSinDistinguirMayusculas`, `registroRechazaContrasenaDebil`, `registroRechazaElRolAdministradorEnviadoManualmente` |
| HU-02 Inicio/cierre de sesión | Terminada | `loginValidoRedirigeAlInicioDelRol`, `loginIncorrectoUsaMensajeGenerico`, `cuentaDesactivadaNoAutenticaYConservaRespuestaGenerica`, `usuarioAnonimoEsRedirigidoAlLoginEnRutaPrivada`, `logoutRequierePostConCsrfYRedirigeAlLogin` |
| HU-03 Gestión de usuarios | Terminada | `/admin/usuarios` HTTP 200 para Administrador y 403 para otros roles; creación de tasador verificada manualmente; desactivación conserva registros |
| HU-04 Menú por rol | Terminada | `menuMuestraSoloOpcionesDeCadaRol`, `compradorRecibe403AlAbrirAdmin`, `pagina403RenderizaConElLayoutVestigia`; verificación manual con los 5 roles |
| HU-05 Categorías | Terminada | `/admin/categorias` HTTP 200; creación, edición y desactivación verificadas; nombre duplicado rechazado |
| HU-06 Publicación de objetos | Terminada | Publicación con 2 imágenes verificada manualmente; tablas `objeto` e `imagen_objeto` pobladas; edición vuelve a `PENDIENTE_REVISION` |

## Evidencia de verificación
- `mvn -q clean test` → exit 0.
- Auditoría de prohibiciones (`@Service`, `@RestController`, `@ResponseBody`, `@WebServlet`, `HttpServlet`, `h2`, `mongodb`, `tailwind`, `spring-boot-starter-data-rest`, puertos distintos de 8120) → 0 resultados.
- Recorrido manual por rol: no autorizados reciben 403; autorizados reciben 200.
- Flyway aplica `V1__sprint1_base.sql` sobre `vestigia` y `vestigia_test`; Hibernate `ddl-auto=validate` sin errores.

## Lo que no se terminó y por qué
- Las pruebas de integración automatizadas de HU-03, HU-05 y HU-06 (creación de usuarios, categorías y publicación) quedaron como verificación manual. Se priorizó el flujo completo y la estabilidad del build; se documentan como deuda técnica para el Sprint 2.
- La revisión de publicaciones (HU-07) y el catálogo (HU-08) quedan para el Sprint 2 por alcance.

## Impedimentos
- MariaDB 13.0 es más reciente que la versión soportada por Flyway (11.2); se registró la advertencia pero no bloqueó la migración.
- `spring.jpa.open-in-view=false` obligó a usar `@EntityGraph` en repositorios para evitar `LazyInitializationException` en vistas.
- La tabla `vestigia` conservaba una migración previa; se recreó la base para aplicar V1 limpio.

## Mejoras para la Retrospective
- Agregar pruebas de integración para HU-03, HU-05 y HU-06 en el Sprint 2.
- Definir un perfil de datos de prueba estable para no depender de datos manuales.
- Revisar el soporte de Flyway para MariaDB 13 o fijar una versión soportada en el entorno.
- Estandarizar la carga ansiosa de asociaciones en repositorios para evitar errores de sesión en vistas.

# Matriz de trazabilidad

La fuente de requisitos es `docs/Vestigia Historias de Usuario SDD.md`. Cada RF aparece por separado. La columna de pruebas solo cita métodos que existen en `src/test/java`; “Sin prueba directa” significa que la implementación no tiene un test automatizado que demuestre ese requisito. Los test de seguridad por ruta cubren autorización, no la lógica funcional del formulario protegido. Las rutas cortas `seguridad/...`, `catalogo/...`, etc. son relativas a `src/main/java/co/edu/uts/vestigia/`; `templates/...` y `ValidationMessages.properties` son relativas a `src/main/resources/`.

## HU-01 — Registro

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-01.1 | CA-01.1 | `AutenticacionSeguridadMvcTest.registroValidoGuardaCorreoCanonicoYHashBCrypt` | `seguridad/controlador/AutenticacionControlador.java`, `seguridad/controlador/RegistroFormulario.java`, `usuarios/modelo/Usuario.java` |
| RF-01.2 | CA-01.2 | `AutenticacionSeguridadMvcTest.registroRechazaCorreoDuplicadoSinDistinguirMayusculas` | `seguridad/controlador/AutenticacionControlador.java`, `usuarios/repositorio/UsuarioRepositorio.java` |
| RF-01.3 | Sin CA específico para contraseña débil; CA-01.3 trata el rol no permitido | `AutenticacionSeguridadMvcTest.registroRechazaContrasenaDebil` | `seguridad/controlador/RegistroFormulario.java`, `src/main/resources/ValidationMessages.properties` |

Test: `src/test/java/co/edu/uts/vestigia/AutenticacionSeguridadMvcTest.java`.

## HU-02 — Inicio y cierre de sesión

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-02.1 | CA-02.1 | `AutenticacionSeguridadMvcTest.loginValidoRedirigeAlInicioDelRol` (cubre los cinco roles) | `seguridad/ConfiguracionSeguridad.java`, `seguridad/UsuarioDetailsService.java`, `seguridad/controlador/AutenticacionControlador.java` |
| RF-02.2 | CA-02.2, parcial: el test usa correo inexistente y cuenta desactivada, pero no compara correo existente con contraseña errónea | `AutenticacionSeguridadMvcTest.loginIncorrectoUsaMensajeGenerico`, `AutenticacionSeguridadMvcTest.cuentaDesactivadaNoAutenticaYConservaRespuestaGenerica` | `seguridad/UsuarioDetailsService.java`, `seguridad/ConfiguracionSeguridad.java`, `templates/seguridad/login.html` |
| RF-02.3 | CA-02.3, parcial: se prueba POST+CSRF+redirect, no la invalidación posterior de la sesión ni botón Atrás | `AutenticacionSeguridadMvcTest.logoutRequierePostConCsrfYRedirigeAlLogin` | `seguridad/ConfiguracionSeguridad.java` |
| RF-02.4 | CA-02.3 | `AutenticacionSeguridadMvcTest.usuarioAnonimoEsRedirigidoAlLoginEnRutaPrivada`, `SeguridadRutasMvcTest.rutaProtegidaRedirigeAlLoginSinSesion` | `seguridad/ConfiguracionSeguridad.java` |

Tests: `src/test/java/co/edu/uts/vestigia/AutenticacionSeguridadMvcTest.java`, `src/test/java/co/edu/uts/vestigia/SeguridadRutasMvcTest.java`.

## HU-03 — Administración de usuarios

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-03.1 | CA-03.1 | Sin prueba funcional directa | `usuarios/controlador/UsuariosAdminControlador.java`, `usuarios/controlador/UsuarioAdminFormulario.java`, `templates/usuarios/admin-usuario-nuevo.html` |
| RF-03.2 | CA-03.2 | Sin prueba funcional directa | `usuarios/controlador/UsuariosAdminControlador.java`, `usuarios/modelo/Usuario.java` |
| RF-03.3 | Sin CA específico | Sin prueba funcional directa | `usuarios/controlador/UsuariosAdminControlador.java` |
| RF-03.4 | CA-03.3 | `SeguridadRutasMvcTest.rutaProtegidaSoloAdmiteLosRolesIndicados` para `/admin/usuarios` | `seguridad/ConfiguracionSeguridad.java`, `usuarios/controlador/UsuariosAdminControlador.java` |

Test de autorización: `src/test/java/co/edu/uts/vestigia/SeguridadRutasMvcTest.java`.

## HU-04 — Menú según rol

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-04.1 | CA-04.1, CA-04.2; parcial: el test comprueba el primer acceso de cada rol y enlaces de otros roles, no cada enlace permitido | `AutenticacionSeguridadMvcTest.menuMuestraSoloOpcionesDeCadaRol`, `AutenticacionSeguridadMvcTest.accesosRapidosDelPanelApuntanARutasReales`, `AutenticacionSeguridadMvcTest.cadaRolTieneInicioProtegidoConAccesosRapidos` | `seguridad/ConfiguracionSeguridad.java`, `seguridad/controlador/InicioRolControlador.java`, `templates/fragments/layout.html` |
| RF-04.2 | CA-04.2, CA-04.3; la protección de categorías sí se verifica para todos los roles | `AutenticacionSeguridadMvcTest.menuMuestraSoloOpcionesDeCadaRol`, `SeguridadRutasMvcTest.rutaProtegidaSoloAdmiteLosRolesIndicados` para `/admin/categorias` | `seguridad/ConfiguracionSeguridad.java`, `templates/fragments/layout.html` |

Tests: `src/test/java/co/edu/uts/vestigia/AutenticacionSeguridadMvcTest.java`, `src/test/java/co/edu/uts/vestigia/SeguridadRutasMvcTest.java`.

## HU-05 — Categorías

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-05.1 | CA-05.1 no verifica la creación válida | Sin prueba directa | `catalogo/controlador/CategoriasAdminControlador.java`, `catalogo/modelo/Categoria.java` |
| RF-05.2 | Sin CA específico | Sin prueba directa | `catalogo/controlador/CategoriasAdminControlador.java`, `catalogo/controlador/CategoriaFormulario.java` |
| RF-05.3 | CA-05.2 | Sin prueba directa | `catalogo/controlador/CategoriasAdminControlador.java`, `catalogo/controlador/VendedorObjetoControlador.java`, `catalogo/repositorio/CategoriaRepositorio.java` |
| RF-05.4 | CA-05.1 | Sin prueba directa | `catalogo/controlador/CategoriasAdminControlador.java`, `catalogo/repositorio/CategoriaRepositorio.java` |

## HU-06 — Publicación de objetos

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-06.1 | CA-06.1 | Sin prueba directa | `catalogo/controlador/VendedorObjetoControlador.java`, `catalogo/controlador/ObjetoFormulario.java`, `catalogo/modelo/Objeto.java` |
| RF-06.2 | CA-06.2 | Sin prueba directa | `catalogo/controlador/VendedorObjetoControlador.java`, `catalogo/controlador/ImagenObjetoControlador.java`, `catalogo/controlador/ObjetoFormulario.java` |
| RF-06.3 | CA-06.3 solo cubre el bloqueo de un objeto APROBADO; no verifica la corrección solicitada | Sin prueba directa | `catalogo/controlador/VendedorObjetoControlador.java`, `catalogo/modelo/Objeto.java` |
| RF-06.4 | CA-06.4 | Sin prueba de propiedad de objeto; la matriz de rutas solo verifica rol Vendedor | `catalogo/controlador/VendedorObjetoControlador.java` |

## HU-07 — Revisión de publicaciones

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-07.1 | CA-07.1 | Sin prueba directa | `catalogo/controlador/ModeradorPublicacionesControlador.java`, `catalogo/modelo/Objeto.java`, `catalogo/modelo/RevisionPublicacion.java` |
| RF-07.2 | CA-07.3 solo comprueba que una corrección vuelve a la cola; no prueba decisión/comentario | Sin prueba directa | `catalogo/controlador/ModeradorPublicacionesControlador.java`, `templates/moderador/publicacion-detalle.html` |
| RF-07.3 | CA-07.2 | Sin prueba directa | `catalogo/controlador/ModeradorPublicacionesControlador.java` |
| RF-07.4 | Sin CA específico | Sin prueba directa | `catalogo/controlador/ModeradorPublicacionesControlador.java`, `catalogo/modelo/RevisionPublicacion.java` |

## HU-08 — Catálogo

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-08.1 | CA-08.1 | Sin prueba directa del catálogo; `LandingSubastasTest` solo prueba la portada | `catalogo/controlador/CatalogoControlador.java`, `catalogo/repositorio/ObjetoRepositorio.java` |
| RF-08.2 | CA-08.2 | Sin prueba directa | `catalogo/controlador/CatalogoControlador.java`, `catalogo/repositorio/ObjetoRepositorio.java` |
| RF-08.3 | No hay CA para el estado sin coincidencias; CA-08.3 verifica paginación | Sin prueba directa | `catalogo/controlador/CatalogoControlador.java`, `templates/catalogo/lista.html` |

## HU-09 — Configuración de subastas

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-09.1 | CA-09.1 | `CreacionSubastasMvcTest.adminPuedeCrearSubastaConUnSoloValorDeObjeto`, `CreacionSubastasMvcTest.listadoDeSubastasMuestraBotonCrearSubasta` | `subastas/controlador/AdminSubastasControlador.java`, `subastas/controlador/SubastaFormulario.java`, `subastas/modelo/Subasta.java`, `templates/admin/subastas.html`, `templates/admin/subasta-formulario.html` |
| RF-09.2 | CA-09.2 | `CreacionSubastasMvcTest.rechazaSubastaConFinAnteriorAlInicio` | `subastas/controlador/SubastaFormulario.java`, `subastas/controlador/AdminSubastasControlador.java` |
| RF-09.3 | CA-09.3 | `CreacionSubastasMvcTest.rechazaSubastaDeObjetoNoAprobado`, `CreacionSubastasMvcTest.rechazaSubastaDeObjetoConSubastaVigente`, `CreacionSubastasMvcTest.compradorNoPuedeCrearSubasta` | `subastas/controlador/AdminSubastasControlador.java`, `subastas/repositorio/SubastaRepositorio.java` |
| RF-09.4 | CA-09.4 | `CreacionSubastasMvcTest.noPermiteEditarSubastaActiva` | `subastas/controlador/AdminSubastasControlador.java` |

Test: `src/test/java/co/edu/uts/vestigia/CreacionSubastasMvcTest.java`.

## HU-10 — Ciclo automático de subastas

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-10.1 | CA-10.1 | `PlanificadorSubastasTest.transicionesYDesierta` | `tareas/PlanificadorSubastas.java`, `subastas/modelo/Subasta.java` |
| RF-10.2 | CA-10.2 | Sin prueba de cierre con pujas/ganador | `tareas/PlanificadorSubastas.java`, `subastas/repositorio/PujaRepositorio.java` |
| RF-10.3 | CA-10.3 | `PlanificadorSubastasTest.transicionesYDesierta` | `tareas/PlanificadorSubastas.java`, `subastas/modelo/Subasta.java` |
| RF-10.4 | CA-10.4 comprueba una segunda ejecución, no recuperación después de reiniciar | Sin prueba de recuperación al reiniciar | `tareas/PlanificadorSubastas.java` |

Test: `src/test/java/co/edu/uts/vestigia/PlanificadorSubastasTest.java`.

## HU-11 — Ofertas

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-11.1 | CA-11.1 | Sin prueba directa del flujo HTTP; `ConcurrenciaPujasTest` registra por repositorio | `subastas/controlador/OfertaSubastaControlador.java`, `subastas/repositorio/PujaRepositorioPersonalizadoImpl.java` |
| RF-11.2 | CA-11.2 | Sin prueba directa | `subastas/controlador/OfertaSubastaControlador.java`, `subastas/repositorio/PujaRepositorioPersonalizadoImpl.java` |
| RF-11.3 | CA-11.3 | Sin prueba directa | `subastas/controlador/OfertaSubastaControlador.java`, `subastas/modelo/Subasta.java` |
| RF-11.4 | No hay CA específico para impedir que el postor líder vuelva a ofertar | Sin prueba directa | `subastas/repositorio/PujaRepositorioPersonalizadoImpl.java` |
| RF-11.5 | CA-11.4, parcial: el test confirma una sola puja máxima, pero no el mensaje de rechazo/monto actualizado | `ConcurrenciaPujasTest.concurrenciaNoDuplicaGanador` | `subastas/repositorio/PujaRepositorioPersonalizadoImpl.java`, `subastas/controlador/OfertaSubastaControlador.java` |

`ConcurrenciaPujasTest` está en `src/test/java/co/edu/uts/vestigia/ConcurrenciaPujasTest.java`. `CoherenciaPujasTest.pujasCoherentes` comprueba registros de prueba ya insertados, no el envío de una oferta.

## HU-12 — Historial de pujas

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-12.1 | CA-12.1 | Sin prueba directa | `subastas/controlador/SubastaDetalleControlador.java`, `subastas/repositorio/PujaRepositorio.java`, `templates/subastas/detalle.html` |
| RF-12.2 | CA-12.2 | Sin prueba directa | `subastas/controlador/SubastaDetalleControlador.java`, `config/FormatoVista.java` |
| RF-12.3 | CA-12.3 | Sin prueba directa | `subastas/controlador/OfertaSubastaControlador.java`, `subastas/repositorio/PujaRepositorio.java` |

## HU-13 — Favoritos, seguimiento y avisos

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-13.1 | CA-13.1 | Sin prueba directa | `subastas/controlador/CompradorAccionesControlador.java`, `catalogo/repositorio/FavoritoRepositorio.java`, `templates/comprador/favoritos.html` |
| RF-13.2 | CA-13.3 (solo seguimiento previo al aviso; no prueba seguir/deshacer) | Sin prueba directa | `subastas/controlador/CompradorAccionesControlador.java`, `subastas/repositorio/SeguimientoRepositorio.java` |
| RF-13.3 | CA-13.2 | Sin prueba directa | `subastas/repositorio/PujaRepositorioPersonalizadoImpl.java`, `subastas/modelo/Notificacion.java` |
| RF-13.4 | CA-13.3 | Sin prueba directa | `tareas/PlanificadorSubastas.java`, `subastas/modelo/Notificacion.java` |
| RF-13.5 | CA-13.4 no verifica marcar como leído; no hay CA específico | Sin prueba directa | `subastas/controlador/CompradorAccionesControlador.java`, `templates/comprador/avisos.html` |

## HU-14 — Dictámenes de autenticidad

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-14.1 | CA-14.1, CA-14.3 | Sin prueba directa | `verificacion/controlador/TasadorObjetosControlador.java`, `verificacion/modelo/Dictamen.java`, `verificacion/repositorio/DictamenRepositorio.java` |
| RF-14.2 | CA-14.2 | Sin prueba directa | `verificacion/controlador/TasadorObjetosControlador.java` |
| RF-14.3 | CA-14.1, CA-14.3 | Sin prueba directa | `catalogo/controlador/CatalogoControlador.java`, `templates/catalogo/detalle.html` |
| RF-14.4 | No hay CA específico | Sin prueba directa | `verificacion/controlador/TasadorObjetosControlador.java` |

## HU-15 — Autenticidad requerida para activar (CR-001)

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-15.1 | CA-15.1 | Sin prueba directa | `subastas/controlador/AdminSubastasControlador.java`, `verificacion/repositorio/DictamenRepositorio.java` |
| RF-15.2 | CA-15.2 | Sin prueba directa | `tareas/PlanificadorSubastas.java`, `subastas/modelo/Subasta.java` |
| RF-15.3 | CA-15.3 | Sin prueba directa | `tareas/PlanificadorSubastas.java`, `verificacion/repositorio/DictamenRepositorio.java` |

## HU-16 — Abrir disputas

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-16.1 | CA-16.1 | Sin prueba directa | `disputas/controlador/DisputaControlador.java`, `disputas/modelo/Disputa.java` |
| RF-16.2 | CA-16.2, CA-16.3 | Sin prueba directa | `disputas/controlador/DisputaControlador.java`, `disputas/repositorio/DisputaRepositorio.java` |
| RF-16.3 | CA-16.4 | Sin prueba de pertenencia a la subasta; la matriz solo comprueba acceso general a `/disputas` por rol | `disputas/controlador/DisputaControlador.java` |
| RF-16.4 | CA-16.5 | Sin prueba directa | `disputas/controlador/DisputaControlador.java`, `disputas/modelo/MensajeDisputa.java` |

## HU-17 — Atender y resolver disputas

| Requisito | Criterio CA | Prueba automatizada (archivo y método) | Implementación |
|---|---|---|---|
| RF-17.1 | CA-17.1, CA-17.2 | Sin prueba directa | `disputas/controlador/ModeradorDisputasControlador.java`, `disputas/modelo/Disputa.java` |
| RF-17.2 | CA-17.3 menciona visibilidad de resolución, no el flujo de mensajes | Sin prueba directa | `disputas/controlador/ModeradorDisputasControlador.java`, `disputas/modelo/MensajeDisputa.java` |
| RF-17.3 | CA-17.3 | Sin prueba directa | `disputas/controlador/ModeradorDisputasControlador.java`, `disputas/modelo/Disputa.java` |
| RF-17.4 | CA-17.4 | Sin prueba directa | `disputas/controlador/ModeradorDisputasControlador.java`, `disputas/modelo/Disputa.java` |

## RF sin prueba automatizada directa

Se identifican **47 RF sin prueba funcional automatizada directa**:

- HU-03: RF-03.1, RF-03.2, RF-03.3.
- HU-05: RF-05.1–RF-05.4.
- HU-06: RF-06.1–RF-06.4.
- HU-07: RF-07.1–RF-07.4.
- HU-08: RF-08.1–RF-08.3.
- HU-10: RF-10.2, RF-10.4.
- HU-11: RF-11.1–RF-11.4.
- HU-12: RF-12.1–RF-12.3.
- HU-13: RF-13.1–RF-13.5.
- HU-14: RF-14.1–RF-14.4.
- HU-15: RF-15.1–RF-15.3.
- HU-16: RF-16.1, RF-16.2, RF-16.3, RF-16.4.
- HU-17: RF-17.1–RF-17.4.

RF-11.5 tiene una prueba de concurrencia parcial; no comprueba el mensaje ni el mínimo actualizado que recibe la oferta perdedora. Las pruebas de menú y autorización sí cubren los RF de control de acceso indicados, pero no demuestran la lógica funcional de las historias asociadas.

## Verificación transversal ejecutada

`mvn test`: 100 pruebas contabilizadas, 98 pasaron, 0 fallaron y 2 quedaron omitidas por requerir `-Dvestigia.mariadb.integration=true`. La conexión local utilizada por las pruebas activas fue MariaDB 13.1; Flyway avisó que su soporte probado llega hasta MariaDB 11.2.

Además de la matriz anterior, `ImagenObjetoControladorTest` verifica que las imágenes de objetos aprobados se sirven sin sesión y a un Comprador, mientras que las de objetos no aprobados siguen devolviendo 403.

La comprobación de prohibiciones se hizo sobre código Java, recursos de aplicación y `pom.xml`, excluyendo documentación, HTML y CSS (donde `h2` puede ser un encabezado/selector, no el motor de base de datos). No se encontraron anotaciones, paquetes ni dependencias prohibidas en esa superficie. El único `server.port` es 8120; los puertos 3306 (MariaDB) y el ejemplo 5432 de compatibilidad futura con PostgreSQL no son puertos HTTP de la aplicación.

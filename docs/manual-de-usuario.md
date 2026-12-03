# Manual de usuario — Vestigia

## Acceso y datos de prueba

Inicia MariaDB y la aplicación según el [README](../README.md), y abre `http://localhost:8120`. La portada `/` puede visitarse sin sesión; las funciones de catálogo, subastas y administración requieren iniciar sesión en `/login`. Los usuarios siguientes se crean en el perfil local `dev`; todos usan la contraseña ficticia `Vestigia2026`.

| Rol | Usuario de prueba |
|---|---|
| Administrador | `admin@vestigia.test` |
| Vendedor | `vendedor@vestigia.test` |
| Comprador | `comprador@vestigia.test` |
| Tasador | `tasador@vestigia.test` |
| Moderador | `moderador@vestigia.test` |

El usuario `comprador2@vestigia.test` sirve para demostrar ofertas y separación de datos entre dos Compradores. No reutilices estas credenciales en instalaciones expuestas a Internet. Para cambiar de rol, usa **Cerrar sesión** y vuelve a entrar con el otro usuario.

Los valores `{id}` en las rutas de este manual son identificadores numéricos reales que se obtienen al abrir el elemento desde la lista; no se escriben literalmente. En formularios, usa los botones de la interfaz para enviar operaciones POST, que requieren token CSRF.

## Comprador

1. Inicia sesión con `comprador@vestigia.test`. La portada incluye accesos a su espacio en `/comprador/inicio`.
2. Abre `/catalogo`, busca o filtra una pieza y entra a su ficha en `/catalogo/{id}`. Una ficha de subasta se abre en `/subastas/{id}`.
3. En una subasta activa, usa el formulario **Ofertar**. La operación se envía por POST a `/comprador/subastas/{id}/ofertar`; el sistema valida el monto mínimo y el cierre.
4. Marca o quita un favorito desde la ficha (POST `/comprador/favoritos/{objetoId}`) y consulta la lista en `/comprador/favoritos`.
5. Sigue o deja de seguir una subasta desde su ficha (POST `/comprador/seguimientos/{subastaId}`); consulta las seguidas en `/comprador/siguiendo` y los avisos en `/comprador/avisos`.
6. Para una subasta finalizada con ganador, consulta `/disputas`, abre **Nueva disputa** en `/disputas/nueva?subasta={id}` y completa motivo y descripción. La conversación queda en `/disputas/{id}`.

**Captura sugerida (descripción textual):** “Catálogo con búsqueda y tarjetas de objetos aprobados; abrir una ficha muestra el estado de verificación, datos de subasta, formulario de oferta y listado de pujas con postores enmascarados. En el menú del Comprador aparecen Favoritos, Avisos y Disputas”.

## Vendedor

1. Inicia sesión con `vendedor@vestigia.test` y abre `/vendedor/inicio`.
2. Consulta sus publicaciones en `/vendedor/objetos`. Para crear una, abre `/vendedor/objetos/nuevo`, completa los datos requeridos, adjunta de 1 a 5 imágenes JPEG/PNG de hasta 5 MB cada una y envía el formulario (POST `/vendedor/objetos`).
3. Una nueva publicación queda pendiente de revisión. Desde `/vendedor/objetos/{id}/editar` solo se editan los objetos propios que estén pendientes o con cambios solicitados; al guardar se usa POST `/vendedor/objetos/{id}`. Un objeto aprobado no se edita.
4. Consulta decisiones y comentarios en la lista de publicaciones. Para conversaciones de una subasta/disputa, abre `/disputas` y luego `/disputas/{id}`.

**Captura sugerida (descripción textual):** “Lista Mis publicaciones con nombre, estado de revisión y acceso a edición solo cuando está permitido; el formulario de publicación muestra validaciones en español, categoría activa y carga de imágenes”.

## Tasador

1. Inicia sesión con `tasador@vestigia.test`; el acceso rápido está en `/tasador/inicio`.
2. Abre `/tasador/objetos` para consultar la cola de piezas aprobadas pendientes de dictamen.
3. Entra a `/tasador/objetos/{id}`, selecciona AUTENTICO, NO_AUTENTICO o NO_CONCLUYENTE y registra justificación mediante POST `/tasador/objetos/{id}/dictamen`. AUTENTICO requiere una valoración positiva.
4. El dictamen se registra como una nueva decisión, no reemplaza el historial anterior. La ficha pública muestra el sello **Verificado** cuando el dictamen vigente es AUTENTICO.

**Captura sugerida (descripción textual):** “Cola Objetos por verificar y detalle con estado aprobado, historial de dictámenes y formulario para resultado, justificación y valoración estimada”.

## Moderador

1. Inicia sesión con `moderador@vestigia.test`; abre `/moderador/inicio`.
2. Revisa `/moderador/publicaciones` y entra a `/moderador/publicaciones/{id}`. Registra aprobación, rechazo o solicitud de cambios mediante POST `/moderador/publicaciones/{id}/decision`; rechazo y solicitud de cambios necesitan comentario.
3. Para atender reclamos abre `/moderador/disputas`, selecciona `/moderador/disputas/{id}` y usa POST `/moderador/disputas/{id}/tomar`, `/moderador/disputas/{id}/mensajes` o `/moderador/disputas/{id}/resolver`.
4. Las partes ven los mensajes y la resolución desde `/disputas/{id}` y responden por POST `/disputas/{id}/mensajes`. Una disputa resuelta no se vuelve a resolver.

**Captura sugerida (descripción textual):** “Bandeja de publicaciones pendientes y detalle de revisión con botones de decisión y campo de comentario; segunda vista con cola de disputas, moderador asignado, mensajes cronológicos y formulario de resolución”.

## Administrador

1. Inicia sesión con `admin@vestigia.test`; el inicio es `/admin/inicio`.
2. Gestiona cuentas en `/admin/usuarios`; el formulario para crear una cuenta está en `/admin/usuarios/nuevo` (POST `/admin/usuarios/nuevo`). La desactivación conserva los datos y se envía por POST `/admin/usuarios/{id}/estado`; no se permite desactivar la cuenta propia.
3. Gestiona categorías en `/admin/categorias`: crea por POST `/admin/categorias`, cambia el nombre por POST `/admin/categorias/{id}/nombre` o desactívala por POST `/admin/categorias/{id}/estado`, sin borrar los objetos vinculados.
4. Configura subastas en `/admin/subastas`; crea desde `/admin/subastas/nueva` (POST `/admin/subastas`) y abre `/admin/subastas/{id}/editar` para las programadas (POST `/admin/subastas/{id}` para guardar). Solo se puede crear para un objeto aprobado y verificado; cancelar usa POST `/admin/subastas/{id}/cancelar`.
5. Las subastas pasan de programadas a activas y finalizadas mediante una tarea periódica. Las rutas POST de cambios se envían desde sus formularios, no escribiéndolas en la barra del navegador.

**Captura sugerida (descripción textual):** “Inicio Administración con accesos a Usuarios, Categorías y Subastas; la lista de subastas muestra estado/fechas y el formulario de programación identifica objeto, precio base, incremento y fechas”.

## Navegación común y límites

- El catálogo está en `/catalogo`; el detalle de objeto en `/catalogo/{id}`. La portada es `/`.
- La autenticación y el menú aplican los cinco roles y protegen las rutas en el servidor; ocultar un enlace no sustituye el control de acceso.
- Las imágenes se sirven desde `/imagenes/{id}`. En la versión actual el acceso se concede a Administrador, Moderador, Tasador y al Vendedor dueño del objeto; Compradores y usuarios anónimos no están autorizados, por lo que las imágenes del catálogo/portada pueden no mostrarse. Es una limitación conocida pendiente de corregir.
- Pagos, correos electrónicos, pujas automáticas y extensión automática del cierre no forman parte del alcance actual.

Las descripciones anteriores indican qué mostraría una captura de pantalla; este manual no adjunta imágenes.

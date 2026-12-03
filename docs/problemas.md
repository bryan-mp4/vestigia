# Problemas reportados y estado

## Administrador

**Reporte:** como administrador no aparece la opción de crear subastas en el panel, y al acceder por ruta la creación de subastas no funciona.

**Estado:** resuelto.

- Se añadió el acceso rápido «Crear subasta» (`/admin/subastas/nueva`) al panel de administración (`seguridad/controlador/InicioRolControlador.java`).
- Se añadió el botón «Nueva subasta» al listado de subastas (`templates/admin/subastas.html`).
- Se corrigió el formulario (`templates/admin/subasta-formulario.html`): había un `input` oculto con `th:field="*{objetoId}"` duplicado junto al `<select>` del mismo campo, por lo que el navegador enviaba dos valores y Spring recibía el vacío. Ahora el campo oculto solo se renderiza en edición.
- Se corrigió el encabezado de fechas del listado para reflejar que se muestran en hora de Colombia (RT-02).

## Comprador / Vendedor

**Reporte:** en el panel no se puede acceder a «Mis publicaciones», solo desde la navbar.

**Estado:** resuelto.

- El acceso rápido del panel apuntaba a la ruta inexistente `/vendedor/publicaciones`; ahora apunta a `/vendedor/objetos` (`seguridad/controlador/InicioRolControlador.java`).
- Se corrigieron también los accesos de Disputas de los paneles de Vendedor y Comprador, que apuntaban a `/vendedor/disputas` y `/comprador/disputas`; la ruta real es `/disputas`.
- Según RN-04.1, «Mis publicaciones» es una opción del rol Vendedor; el Comprador no publica objetos y conserva Favoritos, Avisos y Disputas.

## Verificación

- Se añadió `src/test/java/co/edu/uts/vestigia/CreacionSubastasMvcTest.java` con casos de: botón de creación visible, alta válida, fechas inválidas, objeto no aprobado, objeto con subasta vigente, edición de subasta activa y acceso denegado a Comprador.
- Se amplió `AutenticacionSeguridadMvcTest` para comprobar que los accesos rápidos de los paneles apuntan a rutas reales.
- Se añadió `ImagenObjetoControladorTest` para comprobar que las imágenes de objetos aprobados se ven sin sesión y como Comprador, y que las de objetos no aprobados siguen restringidas.
- `mvn test`: 100 pruebas contabilizadas; 98 pasaron, 0 fallaron y 2 quedaron omitidas por requerir `-Dvestigia.mariadb.integration=true`.
- Prueba manual en `http://localhost:8120` (perfil `dev`): el panel ADMIN muestra «Crear subasta»; el alta con un único `objetoId` redirige al listado y la subasta aparece; el panel VENDEDOR abre «Mis publicaciones» y «Disputas»; las imágenes aprobadas responden `200 image/png` sin sesión y las no aprobadas `403`.

## Review tras el cambio de modelo IA

Se revisaron los enlaces de plantillas contra los controladores y las rutas de los paneles. Los enlaces muertos encontrados quedaron corregidos:

- `/vendedor/publicaciones` → `/vendedor/objetos`.
- `/vendedor/disputas` y `/comprador/disputas` → `/disputas`.

También se detectó y corrigió que las imágenes de objetos aprobados devolvían `403` a Compradores y visitantes, rompiendo el catálogo y la portada. Ahora `/imagenes/**` es público y el controlador solo sirve imágenes de objetos `APROBADO`; el resto sigue exigiendo rol autorizado o ser el vendedor dueño.

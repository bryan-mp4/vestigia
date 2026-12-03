# Vestigia: Historias de Usuario SDD

Plataforma de subastas de objetos históricos y coleccionables · 17 historias · 3 sprints · 31 puntos

## Cómo leer cada historia

Cada historia indica el rol, qué necesita y para qué, cuándo ocurre, sus reglas de negocio (RN), sus requisitos en notación EARS (RF), sus criterios de aceptación en formato Dado / Cuando / Entonces (CA) y cómo se prueba. La especificación es la fuente de verdad: la IA solo programa lo que está aquí y lo que el Product Owner aprobó.

## Valores y reglas comunes

- **Estados del objeto:** PENDIENTE\_REVISION, CAMBIOS\_SOLICITADOS, APROBADO, RECHAZADO.
- **Estados de la subasta:** PROGRAMADA, ACTIVA, FINALIZADA. Al finalizar, el resultado es CON\_GANADOR o DESIERTA.
- **Dictamen de autenticidad:** AUTENTICO, NO\_AUTENTICO, NO\_CONCLUYENTE.
- **Estados de la disputa:** ABIERTA, EN\_REVISION, RESUELTA. Resolución: A\_FAVOR\_COMPRADOR, A\_FAVOR\_VENDEDOR, ACUERDO.
- **RT-01 Dinero:** pesos colombianos (COP), valores enteros, sin decimales.
- **RT-02 Fechas:** se guardan en UTC y se muestran en hora de Colombia (America/Bogota).
- **RT-03 Seguridad:** cada ruta valida el rol en el servidor; si el rol no está autorizado responde 403, aunque la opción no aparezca en el menú.
- **RT-04 Contraseñas:** mínimo 8 caracteres con al menos una letra y un número; se guardan con hash BCrypt, nunca en texto plano.
- **RT-05 Registro de decisiones:** toda decisión (revisión, dictamen, resolución) guarda quién la tomó y cuándo.

## Sprint 1: Especificación, Acceso por Rol y Publicación de Objetos

### HU-01 · Registrarme como Comprador o Vendedor

**Rol:** Visitante · **Sprint:** 1 · **Puntos:** 2

**Historia:** Como visitante, quiero registrarme como Comprador o Vendedor con mi correo y contraseña, para poder participar en las subastas.

**Cuándo ocurre:** cuando una persona sin cuenta abre la página de registro y envía el formulario.

**Reglas de negocio**

- RN-01.1 El correo es único, sin distinguir mayúsculas de minúsculas.
- RN-01.2 Solo se puede elegir el rol Comprador o Vendedor; los demás roles los crea el Administrador (HU-03).
- RN-01.3 La contraseña cumple RT-04.
- RN-01.4 La cuenta nace activa.

**Requisitos (EARS)**

- RF-01.1 Cuando el visitante envíe nombre, correo, contraseña y rol válidos, el sistema deberá crear una cuenta activa con ese rol.
- RF-01.2 Si el correo ya está registrado, entonces el sistema deberá rechazar el registro e indicar que el correo ya existe.
- RF-01.3 Si la contraseña no cumple RT-04, entonces el sistema deberá rechazar el registro e indicar la regla incumplida.

**Criterios de aceptación**

- CA-01.1 Dado un correo no registrado, cuando el visitante se registra como Vendedor con datos válidos, entonces queda creada una cuenta activa con rol Vendedor y su contraseña se guarda con hash.
- CA-01.2 Dado un correo ya registrado (aunque cambien las mayúsculas), cuando alguien intenta registrarse con él, entonces el sistema no crea la cuenta y muestra el error.
- CA-01.3 Dado el formulario de registro, cuando alguien envía el rol Administrador, entonces el sistema rechaza la solicitud.

**Cómo se prueba:** pruebas de integración del registro (caso feliz, correo repetido, contraseña débil y rol no permitido) y revisión en la base de datos de que la contraseña no está en texto plano.

### HU-02 · Iniciar y cerrar sesión

**Rol:** Cualquier rol con cuenta · **Sprint:** 1 · **Puntos:** 1

**Historia:** Como usuario con cuenta, quiero iniciar y cerrar sesión con mi correo y contraseña, para acceder de forma segura a las opciones de mi rol.

**Cuándo ocurre:** cuando el usuario envía el formulario de inicio de sesión o pulsa «Cerrar sesión».

**Reglas de negocio**

- RN-02.1 Una cuenta desactivada no puede iniciar sesión.
- RN-02.2 Ante cualquier error el mensaje es el mismo («Correo o contraseña incorrectos»), para no revelar si el correo existe.
- RN-02.3 Al cerrar sesión, la sesión queda invalidada.

**Requisitos (EARS)**

- RF-02.1 Cuando el usuario envíe credenciales correctas de una cuenta activa, el sistema deberá iniciar la sesión y llevarlo a la página de inicio de su rol.
- RF-02.2 Si las credenciales son incorrectas o la cuenta está desactivada, entonces el sistema deberá rechazar el inicio con el mensaje de RN-02.2.
- RF-02.3 Cuando el usuario cierre sesión, el sistema deberá invalidar su sesión.
- RF-02.4 Mientras no haya sesión iniciada, el sistema deberá enviar las rutas privadas a la pantalla de inicio de sesión.

**Criterios de aceptación**

- CA-02.1 Dado un Comprador activo, cuando inicia sesión con credenciales correctas, entonces ve la página de inicio del Comprador.
- CA-02.2 Dados un correo que no existe y un correo con contraseña errónea, cuando ambos intentan iniciar sesión, entonces reciben exactamente el mismo mensaje.
- CA-02.3 Dado un usuario que cerró sesión, cuando abre una ruta privada o usa el botón Atrás, entonces es enviado al inicio de sesión.

**Cómo se prueba:** pruebas de integración con Spring Security Test (credenciales correctas, erróneas, cuenta desactivada y acceso sin sesión).

### HU-03 · Crear usuarios y desactivar cuentas

**Rol:** Administrador · **Sprint:** 1 · **Puntos:** 1

**Historia:** Como Administrador, quiero crear usuarios asignándoles uno de los 5 roles y desactivar cuentas, para controlar quién trabaja en la plataforma, incluidos los Tasadores y Moderadores.

**Cuándo ocurre:** cuando el Administrador abre «Usuarios» y crea un usuario o pulsa «Desactivar».

**Reglas de negocio**

- RN-03.1 Solo el Administrador gestiona usuarios.
- RN-03.2 El correo es único (como RN-01.1) y la contraseña inicial cumple RT-04.
- RN-03.3 Desactivar no borra la cuenta: sus publicaciones, pujas y disputas se conservan.
- RN-03.4 El Administrador no puede desactivar su propia cuenta.

**Requisitos (EARS)**

- RF-03.1 Cuando el Administrador envíe nombre, correo, contraseña inicial y uno de los 5 roles, el sistema deberá crear la cuenta con ese rol.
- RF-03.2 Cuando el Administrador desactive una cuenta, el sistema deberá impedir su inicio de sesión y conservar todos sus datos.
- RF-03.3 Si el Administrador intenta desactivar su propia cuenta, entonces el sistema deberá rechazar la acción.
- RF-03.4 Si un usuario que no es Administrador solicita esta gestión, entonces el sistema deberá responder 403 (RT-03).

**Criterios de aceptación**

- CA-03.1 Dado el Administrador en «Usuarios», cuando crea un usuario Tasador con datos válidos, entonces ese usuario puede iniciar sesión y ve el menú del Tasador.
- CA-03.2 Dado un Vendedor con publicaciones, cuando el Administrador lo desactiva, entonces no puede iniciar sesión pero sus publicaciones siguen en el sistema.
- CA-03.3 Dado un Comprador con sesión iniciada, cuando abre la ruta de usuarios, entonces recibe 403.

**Cómo se prueba:** pruebas de integración por rol y verificación en la base de datos de que la cuenta desactivada conserva sus registros.

### HU-04 · Menú según mi rol

**Rol:** Cualquier rol con sesión iniciada · **Sprint:** 1 · **Puntos:** 1

**Historia:** Como usuario con sesión iniciada, quiero ver en el menú solo las opciones permitidas para mi rol, para no perderme en funciones que no me corresponden.

**Cuándo ocurre:** cada vez que se carga una página con la sesión iniciada.

**Reglas de negocio**

- RN-04.1 Opciones por rol. Todos: Catálogo y Cerrar sesión. Vendedor: Mis publicaciones, Publicar objeto y Disputas. Comprador: Favoritos, Avisos y Disputas. Tasador: Objetos por verificar. Moderador: Publicaciones pendientes y Disputas. Administrador: Usuarios, Categorías y Subastas.
- RN-04.2 Cada sprint muestra solo las opciones ya construidas.
- RN-04.3 Ocultar una opción no basta: el servidor valida el rol en cada ruta (RT-03).

**Requisitos (EARS)**

- RF-04.1 Mientras haya una sesión iniciada, el sistema deberá mostrar en el menú únicamente las opciones del rol del usuario.
- RF-04.2 Si el usuario abre por URL una ruta de otro rol, entonces el sistema deberá responder 403.

**Criterios de aceptación**

- CA-04.1 Dado un Vendedor, cuando carga su página de inicio, entonces su menú no muestra «Usuarios» ni «Objetos por verificar».
- CA-04.2 Dado cada uno de los 5 roles, cuando inicia sesión, entonces su menú coincide con RN-04.1.
- CA-04.3 Dado un Comprador, cuando escribe la URL de «Categorías», entonces recibe 403.

**Cómo se prueba:** prueba parametrizada por rol que revisa el menú y las rutas prohibidas (MockMvc con usuarios simulados).

### HU-05 · Gestionar categorías

**Rol:** Administrador · **Sprint:** 1 · **Puntos:** 1

**Historia:** Como Administrador, quiero crear, editar y desactivar categorías de objetos, para organizar el catálogo (por ejemplo monedas, manuscritos o mapas).

**Cuándo ocurre:** cuando el Administrador abre «Categorías» y crea, edita o desactiva una.

**Reglas de negocio**

- RN-05.1 El nombre de la categoría es único, sin distinguir mayúsculas.
- RN-05.2 Una categoría desactivada no se ofrece para nuevas publicaciones, pero los objetos que ya la tienen la conservan.
- RN-05.3 Las categorías no se borran.
- RN-05.4 Solo el Administrador las gestiona.

**Requisitos (EARS)**

- RF-05.1 Cuando el Administrador envíe un nombre nuevo y válido, el sistema deberá crear la categoría activa.
- RF-05.2 Cuando el Administrador cambie el nombre a uno que no existe, el sistema deberá guardar el cambio.
- RF-05.3 Cuando el Administrador desactive una categoría, el sistema deberá excluirla de la lista que ve el Vendedor al publicar.
- RF-05.4 Si el nombre ya existe, entonces el sistema deberá rechazar la acción.

**Criterios de aceptación**

- CA-05.1 Dada la categoría «Monedas», cuando el Administrador intenta crear «monedas», entonces el sistema la rechaza por duplicada.
- CA-05.2 Dada una categoría desactivada, cuando un Vendedor abre «Publicar objeto», entonces esa categoría no aparece en la lista.
- CA-05.3 Dado un objeto publicado en una categoría que luego se desactiva, cuando se consulta el objeto, entonces sigue mostrando su categoría.

**Cómo se prueba:** pruebas de integración y prueba de la consulta que alimenta la lista del formulario de publicación.

### HU-06 · Publicar un objeto

**Rol:** Vendedor · **Sprint:** 1 · **Puntos:** 3

**Historia:** Como Vendedor, quiero publicar un objeto con nombre, descripción, época u origen, estado de conservación, categoría, precio base e imágenes, para que sea revisado y luego subastado.

**Cuándo ocurre:** cuando el Vendedor abre «Publicar objeto» y envía el formulario, y cuando corrige una publicación con cambios solicitados.

**Reglas de negocio**

- RN-06.1 Son obligatorios: nombre (hasta 120 caracteres), descripción (hasta 2000), época u origen, estado de conservación (Excelente, Bueno, Regular o Deteriorado), categoría activa y precio base mayor que 0 (RT-01).
- RN-06.2 Se adjuntan entre 1 y 5 imágenes JPG o PNG, de hasta 5 MB cada una.
- RN-06.3 Toda publicación nace en PENDIENTE\_REVISION.
- RN-06.4 El Vendedor solo ve y edita sus propias publicaciones, y solo mientras estén en PENDIENTE\_REVISION o CAMBIOS\_SOLICITADOS; al guardar un cambio vuelve a PENDIENTE\_REVISION.

**Requisitos (EARS)**

- RF-06.1 Cuando el Vendedor envíe un formulario completo y válido, el sistema deberá crear el objeto en estado PENDIENTE\_REVISION.
- RF-06.2 Si falta un dato obligatorio o una imagen incumple RN-06.2, entonces el sistema deberá rechazar el envío e indicar cada error.
- RF-06.3 Mientras el objeto esté en CAMBIOS\_SOLICITADOS, el sistema deberá permitir al Vendedor editarlo y, al guardar, devolverlo a PENDIENTE\_REVISION.
- RF-06.4 Si un Vendedor abre un objeto de otro Vendedor, entonces el sistema deberá responder 403.

**Criterios de aceptación**

- CA-06.1 Dado un formulario completo con 2 imágenes JPG, cuando el Vendedor lo envía, entonces el objeto aparece en «Mis publicaciones» como PENDIENTE\_REVISION.
- CA-06.2 Dada una imagen de 8 MB, cuando se envía el formulario, entonces el sistema lo rechaza y no crea el objeto.
- CA-06.3 Dado un objeto APROBADO, cuando su Vendedor intenta editarlo, entonces el sistema lo impide.
- CA-06.4 Dado el objeto de otro Vendedor, cuando se abre su edición, entonces el sistema responde 403.

**Cómo se prueba:** pruebas de integración con archivos válidos e inválidos y pruebas de las transiciones de estado del objeto.

## Sprint 2: Subastas, Ofertas e Historial de Pujas

### HU-07 · Revisar publicaciones pendientes

**Rol:** Moderador · **Sprint:** 2 · **Puntos:** 2

**Historia:** Como Moderador, quiero revisar las publicaciones pendientes y aprobarlas, rechazarlas o pedir cambios al Vendedor, para que solo se subasten objetos bien descritos y permitidos.

**Cuándo ocurre:** cuando el Moderador abre «Publicaciones pendientes» y decide sobre un objeto en PENDIENTE\_REVISION.

**Reglas de negocio**

- RN-07.1 Hay tres decisiones: aprobar (APROBADO), rechazar (RECHAZADO) o pedir cambios (CAMBIOS\_SOLICITADOS).
- RN-07.2 Rechazar y pedir cambios exigen un comentario de al menos 20 caracteres.
- RN-07.3 El Vendedor ve la decisión y el comentario en «Mis publicaciones».
- RN-07.4 La decisión guarda moderador y fecha (RT-05).
- RN-07.5 Un objeto RECHAZADO no vuelve a la cola de revisión.

**Requisitos (EARS)**

- RF-07.1 Cuando el Moderador apruebe un objeto en PENDIENTE\_REVISION, el sistema deberá pasarlo a APROBADO.
- RF-07.2 Cuando el Moderador rechace o pida cambios con un comentario válido, el sistema deberá cambiar el estado y mostrar el comentario al Vendedor.
- RF-07.3 Si el comentario falta o es demasiado corto, entonces el sistema deberá rechazar la decisión.
- RF-07.4 Si el objeto no está en PENDIENTE\_REVISION, entonces el sistema deberá rechazar cualquier decisión sobre él.

**Criterios de aceptación**

- CA-07.1 Dado un objeto pendiente, cuando el Moderador lo aprueba, entonces pasa a APROBADO y sale de la cola.
- CA-07.2 Dado un objeto pendiente, cuando el Moderador pide cambios sin comentario, entonces el estado no cambia.
- CA-07.3 Dado un objeto con cambios solicitados, cuando el Vendedor lo corrige (HU-06), entonces vuelve a la cola del Moderador.

**Cómo se prueba:** pruebas de integración de transiciones válidas e inválidas y prueba de que la cola solo muestra objetos en PENDIENTE\_REVISION.

### HU-08 · Explorar y buscar en el catálogo

**Rol:** Cualquier rol con sesión iniciada · **Sprint:** 2 · **Puntos:** 1

**Historia:** Como usuario con sesión iniciada, quiero explorar y buscar los objetos aprobados por categoría o palabra clave, para encontrar las piezas que me interesan.

**Cuándo ocurre:** cuando el usuario abre «Catálogo» o aplica un filtro.

**Reglas de negocio**

- RN-08.1 Solo se muestran objetos APROBADO.
- RN-08.2 La palabra clave busca en nombre y descripción, sin distinguir mayúsculas ni tildes.
- RN-08.3 Los resultados se paginan de 12 en 12; cada tarjeta muestra imagen, nombre, categoría y, si tiene subasta, su estado y fecha de fin.
- RN-08.4 El catálogo está disponible para los 5 roles.

**Requisitos (EARS)**

- RF-08.1 Cuando el usuario abra el catálogo, el sistema deberá listar los objetos APROBADO, los más recientes primero.
- RF-08.2 Cuando el usuario filtre por categoría o palabra clave, el sistema deberá mostrar solo los objetos que cumplan los filtros activos.
- RF-08.3 Si no hay coincidencias, entonces el sistema deberá mostrar el mensaje «No se encontraron objetos».

**Criterios de aceptación**

- CA-08.1 Dados objetos en los cuatro estados, cuando se abre el catálogo, entonces solo aparecen los APROBADO.
- CA-08.2 Dado un objeto llamado «Medallón», cuando se busca «medallon», entonces el objeto aparece.
- CA-08.3 Dados 25 objetos aprobados, cuando se abre el catálogo, entonces se ven 12 y hay 3 páginas.

**Cómo se prueba:** pruebas de integración con datos de prueba y prueba de la consulta de búsqueda con tildes.

### HU-09 · Configurar una subasta

**Rol:** Administrador · **Sprint:** 2 · **Puntos:** 3

**Historia:** Como Administrador, quiero configurar una subasta para un objeto aprobado con fecha de inicio, fecha de fin, precio base e incremento mínimo, para abrir el objeto a las ofertas durante un periodo definido.

**Cuándo ocurre:** cuando el Administrador abre «Subastas» y crea o edita una subasta.

**Reglas de negocio**

- RN-09.1 Solo se puede crear subasta para un objeto APROBADO que no tenga otra subasta PROGRAMADA o ACTIVA.
- RN-09.2 La fecha de inicio debe ser futura y la de fin debe ser al menos 1 hora posterior al inicio.
- RN-09.3 El precio base (por defecto el del objeto) y el incremento mínimo son mayores que 0 (RT-01).
- RN-09.4 La subasta nace PROGRAMADA y solo se puede editar mientras esté en ese estado.
- RN-09.5 Solo el Administrador configura subastas.

**Requisitos (EARS)**

- RF-09.1 Cuando el Administrador envíe datos válidos para un objeto elegible, el sistema deberá crear la subasta en estado PROGRAMADA.
- RF-09.2 Si las fechas no cumplen RN-09.2, entonces el sistema deberá rechazar la configuración e indicar el error.
- RF-09.3 Si el objeto no está APROBADO o ya tiene una subasta vigente, entonces el sistema deberá rechazar la creación.
- RF-09.4 Si la subasta no está PROGRAMADA, entonces el sistema deberá impedir su edición.

**Criterios de aceptación**

- CA-09.1 Dado un objeto APROBADO, cuando el Administrador crea una subasta que inicia mañana y termina en 3 días, entonces queda PROGRAMADA.
- CA-09.2 Dada una fecha de fin anterior al inicio, cuando se envía el formulario, entonces no se crea la subasta.
- CA-09.3 Dado un objeto en PENDIENTE\_REVISION, cuando el Administrador intenta crear su subasta, entonces el sistema la rechaza.
- CA-09.4 Dada una subasta ACTIVA, cuando el Administrador intenta editarla, entonces el sistema lo impide.

**Cómo se prueba:** pruebas de integración con fechas límite (en el pasado, el mismo instante, menos de 1 hora) y con cada estado del objeto.

### HU-10 · Cambio automático de estado y ganador al cierre

**Rol:** Comprador o Vendedor · **Sprint:** 2 · **Puntos:** 2

**Historia:** Como Comprador o Vendedor, quiero ver que la subasta pase sola de programada a activa y a finalizada según sus fechas, y conocer al ganador al cierre, para confiar en que el cierre es automático y justo.

**Cuándo ocurre:** cuando llega la fecha de inicio o la fecha de fin de una subasta.

**Reglas de negocio**

- RN-10.1 Un proceso programado revisa las subastas cada minuto.
- RN-10.2 PROGRAMADA pasa a ACTIVA en la fecha de inicio; ACTIVA pasa a FINALIZADA en la fecha de fin.
- RN-10.3 Al finalizar, el ganador es el autor de la puja más alta y el resultado es CON\_GANADOR; si no hubo pujas, el resultado es DESIERTA.
- RN-10.4 Una subasta PROGRAMADA cuya fecha de fin llega sin haberse activado (por ejemplo, por el cambio CR-001) pasa a FINALIZADA como DESIERTA.
- RN-10.5 La ficha de la subasta muestra el resultado, el precio final y el ganador con su nombre enmascarado (RN-12.2).

**Requisitos (EARS)**

- RF-10.1 Cuando llegue la fecha de inicio de una subasta PROGRAMADA, el sistema deberá cambiarla a ACTIVA.
- RF-10.2 Cuando llegue la fecha de fin de una subasta ACTIVA con pujas, el sistema deberá cambiarla a FINALIZADA con resultado CON\_GANADOR y registrar la puja más alta como ganadora.
- RF-10.3 Cuando llegue la fecha de fin de una subasta sin pujas, el sistema deberá cambiarla a FINALIZADA con resultado DESIERTA.
- RF-10.4 Si el proceso estuvo detenido, entonces al reiniciar el sistema deberá aplicar los cambios de estado pendientes.

**Criterios de aceptación**

- CA-10.1 Dada una subasta PROGRAMADA cuya fecha de inicio ya pasó, cuando corre el proceso, entonces pasa a ACTIVA.
- CA-10.2 Dada una subasta ACTIVA con 3 pujas y fecha de fin pasada, cuando corre el proceso, entonces queda FINALIZADA, CON\_GANADOR, y el ganador es quien hizo la puja mayor.
- CA-10.3 Dada una subasta ACTIVA sin pujas y con fecha de fin pasada, cuando corre el proceso, entonces queda FINALIZADA como DESIERTA.
- CA-10.4 Dada una subasta ya FINALIZADA, cuando el proceso corre otra vez, entonces no cambia.

**Cómo se prueba:** pruebas del servicio con un reloj controlado (un Clock inyectable) que simula las fechas, incluida la ejecución repetida del proceso.

### HU-11 · Ofertar en una subasta activa

**Rol:** Comprador · **Sprint:** 2 · **Puntos:** 3

**Historia:** Como Comprador, quiero ofertar en una subasta activa con un monto válido, para competir por el objeto.

**Cuándo ocurre:** cuando el Comprador envía una oferta desde la ficha de una subasta ACTIVA.

**Reglas de negocio**

- RN-11.1 Solo el rol Comprador puede ofertar; el Vendedor nunca puede ofertar, ni por su propio objeto ni por otros.
- RN-11.2 La subasta debe estar ACTIVA y antes de su fecha de fin, según la hora del servidor, aunque el proceso de HU-10 todavía no la haya cerrado.
- RN-11.3 Monto mínimo: el precio base si no hay pujas; si las hay, la mejor puja más el incremento mínimo (RT-01).
- RN-11.4 Quien ya tiene la puja más alta no puede ofertar de nuevo.
- RN-11.5 Si dos ofertas llegan a la vez, se registra la primera que el sistema procesa y la otra se valida contra el nuevo monto (control de concurrencia optimista).
- RN-11.6 Toda oferta aceptada queda en el historial (HU-12) con monto, comprador y fecha y hora exactas.

**Requisitos (EARS)**

- RF-11.1 Cuando un Comprador envíe un monto igual o mayor al monto mínimo en una subasta ACTIVA, el sistema deberá registrar la puja y mostrarla como la más alta.
- RF-11.2 Si el monto es menor que el mínimo, entonces el sistema deberá rechazar la oferta e indicar el mínimo vigente.
- RF-11.3 Si la subasta no está ACTIVA o ya pasó su fecha de fin, entonces el sistema deberá rechazar la oferta.
- RF-11.4 Si el Comprador ya tiene la puja más alta, entonces el sistema deberá rechazar la oferta.
- RF-11.5 Si una oferta pierde frente a otra simultánea, entonces el sistema deberá informar el monto actualizado y no registrarla.

**Criterios de aceptación**

- CA-11.1 Dada una subasta con precio base de $100.000 COP e incremento de $10.000 sin pujas, cuando un Comprador ofrece $100.000, entonces la oferta se acepta.
- CA-11.2 Dada una puja más alta de $150.000, cuando otro Comprador ofrece $155.000, entonces se rechaza e indica que el mínimo es $160.000.
- CA-11.3 Dada una subasta cuya fecha de fin pasó hace un segundo pero que aún figura ACTIVA, cuando un Comprador oferta, entonces se rechaza.
- CA-11.4 Dadas dos ofertas de $160.000 enviadas al mismo tiempo por dos Compradores, cuando se procesan, entonces solo una se registra y la otra recibe el mínimo actualizado.
- CA-11.5 Dado un Vendedor con sesión iniciada, cuando envía una oferta, entonces el sistema responde 403.

**Cómo se prueba:** pruebas unitarias del cálculo del monto mínimo, una prueba de concurrencia con dos hilos que ofertan a la vez y pruebas de integración de cada rechazo.

### HU-12 · Consultar el historial de pujas

**Rol:** Cualquier rol con sesión iniciada · **Sprint:** 2 · **Puntos:** 1

**Historia:** Como usuario con sesión iniciada, quiero consultar el historial de pujas de una subasta, para ver cómo evolucionó el precio y confiar en el proceso.

**Cuándo ocurre:** cuando el usuario abre la ficha de una subasta y entra a «Historial de pujas».

**Reglas de negocio**

- RN-12.1 Las pujas se listan de la más reciente a la más antigua, con monto, fecha y hora, y postor.
- RN-12.2 El nombre del postor se muestra enmascarado (por ejemplo «Ca\*\*\*s») para proteger datos personales (Ley 1581 de 2012); el Moderador y el Administrador lo ven completo.
- RN-12.3 El historial no se edita ni se borra: no existe ninguna ruta para modificarlo, para ningún rol.
- RN-12.4 Está disponible en cualquier estado de la subasta; si no hay pujas, se muestra vacío.

**Requisitos (EARS)**

- RF-12.1 Cuando el usuario abra el historial, el sistema deberá listar todas las pujas aceptadas, de la más reciente a la más antigua.
- RF-12.2 Mientras el usuario no sea Moderador ni Administrador, el sistema deberá mostrar el nombre del postor enmascarado.
- RF-12.3 El sistema no deberá ofrecer ninguna operación para editar o eliminar una puja.

**Criterios de aceptación**

- CA-12.1 Dada una subasta con 3 pujas, cuando un Comprador abre el historial, entonces ve 3 filas ordenadas por fecha, de la más reciente a la más antigua.
- CA-12.2 Dado un postor llamado «Carlos», cuando lo ve un Comprador, entonces aparece enmascarado, y cuando lo ve el Administrador, aparece completo.
- CA-12.3 Dada una puja registrada, cuando se envía una solicitud para modificarla o borrarla, entonces el sistema la rechaza y el historial no cambia.

**Cómo se prueba:** pruebas de integración por rol y una prueba que confirma que no existen rutas de modificación sobre las pujas.

## Sprint 3: Verificación, Seguimiento, Disputas y Nube

### HU-13 · Favoritos, seguimiento y avisos

**Rol:** Comprador · **Sprint:** 3 · **Puntos:** 2

**Historia:** Como Comprador, quiero marcar objetos como favoritos, seguir subastas y ver avisos cuando me superen una oferta o la subasta esté por cerrar, para no perder las subastas que me interesan.

**Cuándo ocurre:** cuando el Comprador pulsa «Favorito» o «Seguir», o cuando ocurre un evento en una subasta que sigue.

**Reglas de negocio**

- RN-13.1 Favorito se aplica a un objeto y seguir se aplica a una subasta; ambos se pueden quitar.
- RN-13.2 Quien oferta en una subasta pasa a seguirla automáticamente.
- RN-13.3 El aviso «Superado» se crea cuando otra puja supera la del Comprador; el aviso «Por cerrar» se crea 1 hora antes de la fecha de fin, para quienes siguen la subasta.
- RN-13.4 Un mismo evento genera un solo aviso por usuario.
- RN-13.5 Los avisos son dentro de la aplicación (no por correo), con contador de no leídos.
- RN-13.6 Cada Comprador ve solo sus propios favoritos y avisos.

**Requisitos (EARS)**

- RF-13.1 Cuando el Comprador pulse «Favorito» en un objeto aprobado, el sistema deberá agregarlo a «Favoritos», o quitarlo si ya estaba.
- RF-13.2 Cuando el Comprador siga una subasta que no esté finalizada, el sistema deberá registrarla como seguida.
- RF-13.3 Cuando una puja supere a la puja más alta de un Comprador, el sistema deberá crearle un aviso «Superado».
- RF-13.4 Cuando falte 1 hora para el fin de una subasta ACTIVA, el sistema deberá crear un aviso «Por cerrar» a cada seguidor.
- RF-13.5 Cuando el Comprador abra un aviso, el sistema deberá marcarlo como leído.

**Criterios de aceptación**

- CA-13.1 Dado un objeto aprobado, cuando el Comprador pulsa «Favorito» dos veces, entonces queda agregado y luego quitado.
- CA-13.2 Dado un Comprador A con la puja más alta, cuando el Comprador B oferta más, entonces A tiene un aviso «Superado» y su contador de no leídos pasa a 1.
- CA-13.3 Dada una subasta que termina en 1 hora con 2 seguidores, cuando el proceso corre varias veces, entonces cada seguidor tiene un solo aviso «Por cerrar».
- CA-13.4 Dado un Comprador, cuando consulta sus avisos, entonces no ve los de otros usuarios.

**Cómo se prueba:** pruebas del servicio de avisos con reloj controlado y pruebas de integración de favoritos y de aislamiento entre usuarios.

### HU-14 · Verificar autenticidad y valorar un objeto

**Rol:** Tasador · **Sprint:** 3 · **Puntos:** 3

**Historia:** Como Tasador, quiero verificar la autenticidad de un objeto y registrar mi dictamen y su valoración, para que los compradores sepan si la pieza es confiable.

**Cuándo ocurre:** cuando el Tasador abre «Objetos por verificar» y registra su dictamen sobre un objeto APROBADO.

**Reglas de negocio**

- RN-14.1 La cola muestra los objetos APROBADO sin dictamen vigente o con dictamen NO\_CONCLUYENTE.
- RN-14.2 El dictamen es AUTENTICO, NO\_AUTENTICO o NO\_CONCLUYENTE, con una justificación de al menos 30 caracteres.
- RN-14.3 Si el dictamen es AUTENTICO, la valoración estimada (mayor que 0, RT-01) es obligatoria.
- RN-14.4 Un dictamen no se edita: para cambiarlo se registra uno nuevo; el vigente es el más reciente y los anteriores quedan como historial.
- RN-14.5 El dictamen guarda tasador y fecha (RT-05).
- RN-14.6 Los objetos con dictamen vigente AUTENTICO muestran el sello «Verificado» en catálogo y ficha; la valoración estimada la ven el Vendedor, el Tasador, el Moderador y el Administrador, pero no los Compradores.

**Requisitos (EARS)**

- RF-14.1 Cuando el Tasador envíe un dictamen válido con su justificación, el sistema deberá registrarlo como el dictamen vigente del objeto.
- RF-14.2 Si el dictamen es AUTENTICO y no trae valoración, entonces el sistema deberá rechazarlo.
- RF-14.3 Mientras el dictamen vigente de un objeto sea AUTENTICO, el sistema deberá mostrar el sello «Verificado».
- RF-14.4 Si el objeto no está APROBADO, entonces el sistema deberá rechazar el dictamen.

**Criterios de aceptación**

- CA-14.1 Dado un objeto APROBADO sin dictamen, cuando el Tasador registra AUTENTICO con valoración y justificación, entonces el objeto muestra el sello «Verificado».
- CA-14.2 Dado un dictamen AUTENTICO sin valoración, cuando se envía, entonces el sistema lo rechaza.
- CA-14.3 Dado un objeto con dictamen AUTENTICO, cuando el Tasador registra después un dictamen NO\_AUTENTICO, entonces el sello desaparece y ambos dictámenes quedan en el historial.
- CA-14.4 Dado un Comprador, cuando consulta la ficha de un objeto, entonces no ve la valoración estimada.

**Cómo se prueba:** pruebas de integración de los tres dictámenes, del historial de dictámenes y de la visibilidad por rol.

### HU-15 · Exigir objeto verificado para activar una subasta (CR-001)

**Rol:** Administrador · **Sprint:** 3 · **Puntos:** 1

**Historia:** Como Administrador, quiero que el sistema no active una subasta si el objeto no tiene un dictamen de autenticidad favorable, para que solo se subasten objetos verificados.

**Cuándo ocurre:** al crear o editar una subasta (HU-09) y cada vez que una subasta PROGRAMADA debe pasar a ACTIVA (HU-10).

**Reglas de negocio**

- RN-15.1 Dictamen favorable significa que el dictamen vigente es AUTENTICO (HU-14).
- RN-15.2 Este es el cambio CR-001 sobre HU-09 y HU-10: se describe primero en la especificación (fase Evolucionar) y lo aprueba el PO antes de programarlo.
- RN-15.3 Una subasta PROGRAMADA cuyo objeto no tiene dictamen favorable queda marcada «Sin verificación» y no se activa hasta que lo tenga.
- RN-15.4 Un cambio de dictamen no afecta a las subastas que ya están ACTIVAS.

**Requisitos (EARS)**

- RF-15.1 Si el Administrador configura una subasta para un objeto sin dictamen AUTENTICO vigente, entonces el sistema deberá rechazar la configuración e indicar que falta la verificación.
- RF-15.2 Si llega la fecha de inicio de una subasta PROGRAMADA y su objeto no tiene dictamen AUTENTICO vigente, entonces el sistema no deberá activarla y la marcará «Sin verificación».
- RF-15.3 Cuando el objeto de una subasta marcada obtenga un dictamen AUTENTICO vigente antes de la fecha de fin, el sistema deberá activarla en la siguiente ejecución del proceso.

**Criterios de aceptación**

- CA-15.1 Dado un objeto APROBADO sin dictamen, cuando el Administrador crea su subasta, entonces el sistema la rechaza.
- CA-15.2 Dada una subasta PROGRAMADA cuyo objeto tiene dictamen NO\_AUTENTICO, cuando llega la fecha de inicio, entonces sigue PROGRAMADA y aparece «Sin verificación».
- CA-15.3 Dado el caso anterior, cuando el Tasador registra AUTENTICO antes de la fecha de fin, entonces la subasta pasa a ACTIVA.
- CA-15.4 Dada una subasta ya ACTIVA, cuando el Tasador registra después un dictamen NO\_AUTENTICO, entonces la subasta continúa activa.

**Cómo se prueba:** se vuelven a ejecutar las pruebas de HU-09 y HU-10, se agregan las de este cambio y la matriz de trazabilidad enlaza CR-001 con los requisitos RF-09.x y RF-10.x.

### HU-16 · Abrir una disputa

**Rol:** Comprador o Vendedor · **Sprint:** 3 · **Puntos:** 2

**Historia:** Como Comprador o Vendedor, quiero abrir una disputa sobre una subasta finalizada indicando el motivo, para que el Moderador revise un problema con la compra o la venta.

**Cuándo ocurre:** cuando una de las partes de una subasta FINALIZADA con resultado CON\_GANADOR pulsa «Abrir disputa».

**Reglas de negocio**

- RN-16.1 Solo pueden abrirla el Comprador ganador o el Vendedor del objeto.
- RN-16.2 Se puede abrir dentro de los 7 días siguientes al cierre de la subasta.
- RN-16.3 Solo puede haber una disputa por subasta.
- RN-16.4 Los motivos son: el objeto no coincide con la descripción, no se completó el pago, no se entregó el objeto u otro; la descripción tiene al menos 30 caracteres.
- RN-16.5 La otra parte ve la disputa en «Disputas» y puede registrar su respuesta mientras no esté RESUELTA.
- RN-16.6 La disputa es un registro: el sistema no mueve dinero (los pagos no hacen parte de este alcance).

**Requisitos (EARS)**

- RF-16.1 Cuando una parte autorizada envíe un motivo y una descripción válidos dentro del plazo, el sistema deberá crear la disputa en estado ABIERTA y mostrarla a la otra parte en «Disputas».
- RF-16.2 Si la subasta no está FINALIZADA con ganador, el plazo venció o ya existe una disputa, entonces el sistema deberá rechazar la apertura.
- RF-16.3 Si quien intenta abrirla no es parte de la subasta, entonces el sistema deberá responder 403.
- RF-16.4 Mientras la disputa no esté RESUELTA, el sistema deberá permitir a la otra parte registrar su respuesta.

**Criterios de aceptación**

- CA-16.1 Dada una subasta cerrada hace 2 días con ganador, cuando el ganador abre la disputa con datos válidos, entonces queda ABIERTA y el Vendedor la ve en «Disputas».
- CA-16.2 Dada una subasta cerrada hace 8 días, cuando el ganador intenta abrir una disputa, entonces el sistema la rechaza por plazo vencido.
- CA-16.3 Dada una subasta DESIERTA, cuando alguien intenta abrir una disputa, entonces el sistema la rechaza.
- CA-16.4 Dado un Comprador que no ganó la subasta, cuando intenta abrir una disputa, entonces el sistema responde 403.
- CA-16.5 Dada una disputa ABIERTA, cuando el Vendedor registra su respuesta, entonces la respuesta queda guardada con su fecha y hora.

**Cómo se prueba:** pruebas de integración con subastas cerradas en distintas fechas y pruebas por rol.

### HU-17 · Revisar y resolver una disputa

**Rol:** Moderador · **Sprint:** 3 · **Puntos:** 2

**Historia:** Como Moderador, quiero revisar una disputa, pedir información a las partes y registrar una resolución justificada, para cerrar los reclamos con una decisión clara.

**Cuándo ocurre:** cuando el Moderador abre «Disputas» y atiende una disputa ABIERTA.

**Reglas de negocio**

- RN-17.1 El Moderador ve todas las disputas; al atender una, pasa a EN\_REVISION y queda asignada a él, y otro Moderador no puede decidirla.
- RN-17.2 El Moderador puede enviar mensajes a las partes; ellas responden en la misma disputa y todo queda en orden cronológico.
- RN-17.3 La resolución es A\_FAVOR\_COMPRADOR, A\_FAVOR\_VENDEDOR o ACUERDO, con una justificación de al menos 30 caracteres.
- RN-17.4 Una disputa RESUELTA no se edita ni se reabre; ambas partes ven la resolución.
- RN-17.5 La resolución guarda moderador y fecha (RT-05).

**Requisitos (EARS)**

- RF-17.1 Cuando el Moderador atienda una disputa ABIERTA, el sistema deberá pasarla a EN\_REVISION y asignársela.
- RF-17.2 Cuando el Moderador envíe un mensaje a las partes, el sistema deberá agregarlo a la disputa y mostrarlo a ambas.
- RF-17.3 Cuando el Moderador registre una resolución válida, el sistema deberá pasar la disputa a RESUELTA y mostrarla a ambas partes.
- RF-17.4 Si la justificación falta o es corta, o la disputa ya está RESUELTA, entonces el sistema deberá rechazar la resolución.

**Criterios de aceptación**

- CA-17.1 Dada una disputa ABIERTA, cuando el Moderador la atiende, entonces pasa a EN\_REVISION asignada a él.
- CA-17.2 Dada una disputa EN\_REVISION asignada a otro Moderador, cuando este intenta resolverla, entonces el sistema lo rechaza.
- CA-17.3 Dada una disputa EN\_REVISION, cuando el Moderador registra A\_FAVOR\_VENDEDOR con una justificación válida, entonces queda RESUELTA y ambas partes ven la resolución.
- CA-17.4 Dada una disputa RESUELTA, cuando se intenta registrar otra resolución, entonces el sistema la rechaza y la original no cambia.

**Cómo se prueba:** una prueba de integración del flujo completo (abrir, atender, mensajes y resolver) y pruebas de cada rechazo.

## Decisiones por confirmar con el Product Owner

Estos valores los propuse al redactar la especificación; el PO los aprueba o los cambia en la Puerta 1.

- Moneda en pesos colombianos (COP), sin decimales (RT-01).
- Duración mínima de una subasta: 1 hora (RN-09.2).
- Límites de imágenes: de 1 a 5 por objeto, JPG o PNG, hasta 5 MB cada una (RN-06.2).
- Comentarios y justificaciones mínimos de 20 caracteres en la revisión de publicaciones y de 30 en dictámenes, disputas y resoluciones.
- El nombre del postor se muestra enmascarado a los Compradores (RN-12.2).
- La valoración estimada del Tasador no la ven los Compradores (RN-14.6).
- Aviso «Por cerrar» 1 hora antes del fin de la subasta (RN-13.3).
- Plazo de 7 días después del cierre para abrir una disputa (RN-16.2).

## Dependencias entre historias

- HU-03 depende de HU-02 y HU-04 usa los roles de HU-03.
- HU-06 necesita las categorías de HU-05; HU-07 necesita los objetos de HU-06.
- HU-09 necesita objetos APROBADO (HU-07); HU-10, HU-11 y HU-12 necesitan la subasta de HU-09.
- HU-14 necesita objetos APROBADO; HU-15 cambia HU-09 y HU-10 y necesita HU-14.
- HU-16 necesita subastas cerradas por HU-10; HU-17 necesita las disputas de HU-16.

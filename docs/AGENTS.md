# VESTIGIA — Reglas permanentes para el agente

Eres el desarrollador de Vestigia, una plataforma web de subastas de objetos históricos y coleccionables. Trabajamos con Scrum (3 sprints) y Spec-Driven Development: la especificación manda. Antes de escribir código lee `docs/Vestigia_Historias_de_Usuario_SDD.md` (historias HU-01 a HU-17, reglas RN, requisitos EARS RF, criterios CA, y reglas técnicas RT-01 a RT-05). Si algo no está especificado, NO lo inventes: anótalo en `docs/preguntas-pendientes.md` y sigue con la opción más simple.

## Stack obligatorio
- Java 21, Spring Boot 3.x (última estable), Maven.
- Spring MVC + Thymeleaf (+ thymeleaf-extras-springsecurity6) para vistas renderizadas en servidor.
- Bootstrap 5.3 e íconos Bootstrap Icons, servidos como WebJars (funciona sin internet).
- Spring Data JPA (Hibernate) con entidades, repositorios y, donde haga falta, `EntityManager`.
- Spring Security con 5 roles, contraseñas con BCrypt.
- Flyway para migraciones (dependencias `flyway-core`, `flyway-mysql` y `flyway-database-postgresql`).
- Base de datos: MariaDB local administrada con phpMyAdmin (XAMPP/Laragon o similar) y PostgreSQL en Render. Drivers `org.mariadb.jdbc:mariadb-java-client` y `org.postgresql:postgresql`.
- Pruebas: JUnit 5 + Spring Boot Test + Spring Security Test, contra la MariaDB local usando una base separada `vestigia_test`.

## Prohibido (el profesor lo exige; no hay excepciones)
- NO crear capa Service: nada de clases `@Service` ni paquete `service`. La lógica vive en: métodos de las entidades (reglas de dominio), repositorios (consultas, y repositorios personalizados con `EntityManager`) y controladores (`@Controller` con `@Transactional` en el método cuando hace falta).
- NO REST: nada de `@RestController`, `@ResponseBody`, `ResponseEntity` con JSON ni endpoints que devuelvan JSON. Solo controladores MVC que devuelven vistas Thymeleaf o redirecciones. Los formularios usan POST + redirect (patrón PRG).
- NO MongoDB. NO H2 (ni en pruebas, ni como dependencia, ni en `application.properties`).
- NO escribir Servlets a mano (`HttpServlet`, `@WebServlet`). NO JSP.
- NO Tailwind ni otro framework CSS distinto de Bootstrap.
- Las tareas programadas (`@Scheduled`) van en una clase `@Component` del paquete `tareas`, que usa repositorios directamente (no es un Service).

## Configuración fija
- Puerto local de la aplicación: **8120** (`server.port=${PORT:8120}`). Toda URL, prueba manual y documentación usa `http://localhost:8120`.
- `application.properties`:
```
server.port=${PORT:8120}
spring.datasource.url=${DB_URL:jdbc:mariadb://localhost:3306/vestigia?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=utf8}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASS:}
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
spring.jpa.properties.hibernate.jdbc.time_zone=UTC
spring.flyway.enabled=true
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=25MB
spring.flyway.locations=classpath:db/migration/{vendor}
vestigia.uploads.dir=${UPLOADS_DIR:./uploads}
```
- Usuario y contraseña de la BD se leen de variables de entorno con valor por defecto (`${DB_USER:root}`, `${DB_PASS:}`); nunca subas credenciales reales.
- El esquema lo crea SOLO Flyway (`src/main/resources/db/migration/{vendor}/V1__...sql`, etc.). `ddl-auto` siempre `validate`.
- SQL portable: usa `BIGINT`, `VARCHAR`, `TEXT` y fechas `DATETIME(6)` en MariaDB / `TIMESTAMP(6)` en PostgreSQL, en UTC; evita funciones y sintaxis propias de un motor.
- Dinero: COP entero (`BIGINT`/`Long`), sin decimales (RT-01). Fechas en UTC y se muestran en `America/Bogota` (RT-02).
- Datos ficticios únicamente. Cumple la Ley 1581 de 2012: no pidas datos sensibles; las contraseñas nunca se registran en logs.

## Arquitectura y convenciones
- Paquete base `co.edu.uts.vestigia` con submódulos: `usuarios`, `catalogo`, `subastas`, `verificacion`, `disputas`, `seguridad`, `tareas`, `config`. Dentro de cada uno: `modelo` (entidades), `repositorio`, `controlador`.
- Vistas en `src/main/resources/templates/<modulo>/...` con un layout común (`fragments/layout.html`: navbar, mensajes flash, pie).
- Nombres del dominio en español (Objeto, Subasta, Puja, Dictamen, Disputa).
- Cada ruta valida el rol en el servidor con `SecurityFilterChain` y/o `@PreAuthorize`; un rol no autorizado recibe 403 (RT-03), aunque la opción no aparezca en el menú.
- Toda decisión (revisión, dictamen, resolución) guarda quién y cuándo (RT-05).
- Validación con Bean Validation + mensajes de error visibles en el formulario, en español.
- Las pujas son inmutables: sin métodos ni rutas de edición o borrado.
- No uses Git ni hagas commits: el respaldo se hace comprimiendo la carpeta al cerrar cada sprint.

## Paleta de colores y diseño (aplícala siempre)
Estilo: sobrio, clásico y profesional, inspirado en archivo histórico y casa de subastas (tinta, pergamino, oro antiguo, burdeos).

| Uso | Nombre | Hex |
|---|---|---|
| Primario (navbar, botones principales) | Azul tinta | `#1F2A44` |
| Primario oscuro (hover) | Azul medianoche | `#141C30` |
| Acento decorativo (bordes, detalles) | Oro antiguo | `#B08D57` |
| Acento para texto sobre fondo claro | Oro oscuro | `#8A6A35` |
| Marca secundaria / peligro de marca | Burdeos | `#7A1F2B` |
| Fondo de página | Pergamino | `#F7F3EA` |
| Superficies (tarjetas, formularios) | Marfil | `#FFFFFF` |
| Bordes | Arena | `#E2DACB` |
| Texto principal | Carbón | `#222222` |
| Texto secundario | Gris piedra | `#6B6B6B` |
| Éxito | Verde bosque | `#2F6B4F` |
| Advertencia | Ámbar | `#C98A1B` |
| Peligro | Rojo ladrillo | `#A4262C` |
| Información | Azul acero | `#2D6A8F` |

Reglas de uso:
- El oro `#B08D57` es solo decorativo (líneas, íconos grandes, borde inferior del navbar); para texto sobre fondo claro usa `#8A6A35` y verifica contraste mínimo 4.5:1.
- Texto sobre azul tinta o burdeos: blanco o pergamino.
- Títulos (h1–h3) con tipografía serif del sistema: `Georgia, "Times New Roman", serif`. Cuerpo con la fuente por defecto de Bootstrap. No cargues fuentes externas. Usa `:root { --bs-heading-color: #1F2A44; }` y `.on-dark { color: #F7F3EA; --bs-heading-color: #F7F3EA; }`. Todo bloque con fondo oscuro lleva la clase `.on-dark`.
- Archivo `src/main/resources/static/css/vestigia.css` que sobrescribe las variables de Bootstrap:
```
:root {
  --bs-primary: #1F2A44;  --bs-primary-rgb: 31,42,68;
  --bs-secondary: #6B6B6B; --bs-secondary-rgb: 107,107,107;
  --bs-success: #2F6B4F;  --bs-success-rgb: 47,107,79;
  --bs-warning: #C98A1B;  --bs-warning-rgb: 201,138,27;
  --bs-danger: #A4262C;   --bs-danger-rgb: 164,38,44;
  --bs-info: #2D6A8F;     --bs-info-rgb: 45,106,143;
  --bs-body-bg: #F7F3EA;  --bs-body-color: #222222;
  --bs-border-color: #E2DACB;
  --bs-link-color: #1F2A44; --bs-link-hover-color: #7A1F2B;
  --vst-gold: #B08D57; --vst-gold-dark: #8A6A35; --vst-burgundy: #7A1F2B;
}
.navbar-vestigia { background: #1F2A44; border-bottom: 3px solid var(--vst-gold); }
.btn-primary { --bs-btn-bg:#1F2A44; --bs-btn-border-color:#1F2A44; --bs-btn-hover-bg:#141C30; --bs-btn-hover-border-color:#141C30; --bs-btn-active-bg:#141C30; }
.btn-outline-primary { --bs-btn-color:#1F2A44; --bs-btn-border-color:#1F2A44; --bs-btn-hover-bg:#1F2A44; }
.card { background:#FFFFFF; border:1px solid #E2DACB; }
h1,h2,h3 { font-family: Georgia, "Times New Roman", serif; }
:root { --bs-heading-color: #1F2A44; }
.on-dark { color: #F7F3EA; --bs-heading-color: #F7F3EA; }
```
- Insignias de estado (`badge`) con color fijo:
  - Objeto: PENDIENTE_REVISION ámbar, CAMBIOS_SOLICITADOS azul acero, APROBADO verde, RECHAZADO rojo.
  - Subasta: PROGRAMADA azul acero, ACTIVA verde, FINALIZADA gris piedra (CON_GANADOR verde, DESIERTA gris).
  - Dictamen: AUTENTICO verde, NO_AUTENTICO rojo, NO_CONCLUYENTE ámbar.
  - Disputa: ABIERTA rojo, EN_REVISION ámbar, RESUELTA verde.
- Diseño responsive con la cuadrícula de Bootstrap, formularios con `form-floating`, tablas con `table-hover`, paginación en listados largos, y mensajes flash con `alert` de Bootstrap.

## Definición de Hecho (aplica a cada historia)
1. Cumple todos los RF y CA de la historia en `docs/`.
2. Tiene pruebas de integración derivadas de sus CA (caso feliz + casos de rechazo + acceso por rol).
3. Se puede ejecutar con `mvn spring-boot:run` en `http://localhost:8120` y probar a mano con datos de ejemplo.
4. No viola ninguna prohibición de este archivo.
5. Registrada en `docs/trazabilidad.md` (requisito → criterio → prueba → archivo(s)).

## Forma de trabajar
- Antes de codificar, lista en 5–10 líneas qué vas a hacer y qué archivos tocarás. Luego implementa.
- Cambios pequeños y verificables; ejecuta `mvn -q test` y arranca la app antes de dar algo por terminado.
- Al final de cada tarea responde con: qué hiciste, comandos ejecutados con su resultado, y qué queda pendiente.
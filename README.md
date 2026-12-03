# Vestigia

Plataforma web de subastas de objetos históricos y coleccionables, construida con Java 21, Spring Boot, Thymeleaf y MariaDB.

## Requisitos

- JDK 21
- Maven 3.9 o posterior
- MariaDB local (XAMPP, Laragon u otra distribución); phpMyAdmin es opcional

## Inicio rápido (unos 10 minutos)

El tiempo supone que JDK, Maven y MariaDB ya están instalados y que el servidor MariaDB está iniciado. Desde la raíz del proyecto:

1. Comprueba las herramientas:

   ```bash
   java -version
   mvn -version
   ```

   Java debe ser 21 y Maven 3.9 o posterior.

2. Crea las bases vacías en phpMyAdmin, o ejecútalo en la consola de MariaDB:

   ```sql
   CREATE DATABASE vestigia CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE DATABASE vestigia_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

   La primera es para la aplicación y la segunda para los tests. El usuario predeterminado es `root` sin contraseña; si tu MariaDB usa otras credenciales, expórtalas antes de continuar:

   ```bash
   export DB_USER=tu_usuario
   export DB_PASS='tu_contrasena'
   ```

3. Ejecuta las pruebas y arranca la aplicación:

   ```bash
   mvn -q clean test
   mvn spring-boot:run
   ```

4. Abre `http://localhost:8120` e inicia sesión con cualquiera de los usuarios ficticios indicados abajo. Flyway crea/actualiza el esquema al arrancar; el perfil `dev` carga los datos de demostración en una base vacía.

Si las herramientas o MariaDB aún no están instaladas, su instalación es adicional a estos 10 minutos. El usuario de MariaDB debe poder crear las bases y tablas necesarias.

## Preparar la base de datos

Inicia MariaDB y crea la base `vestigia` desde phpMyAdmin o ejecuta:

```sql
CREATE DATABASE vestigia CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Para ejecutar pruebas con el perfil `test`, crea también la base separada:

```sql
CREATE DATABASE vestigia_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

La aplicación usa el usuario `root` sin contraseña por defecto. Si tu instalación tiene credenciales distintas, configura `DB_USER` y `DB_PASS` en el entorno. Flyway aplica las migraciones; Hibernate valida las tablas y no las crea.

## Ejecutar

Desde la raíz del proyecto:

```bash
mvn spring-boot:run
```

Abre [http://localhost:8120](http://localhost:8120).

## Usuarios de prueba

La contraseña inicial de desarrollo para todos es `Vestigia2026`:

| Rol | Correo |
|---|---|
| Administrador | `admin@vestigia.test` |
| Vendedor | `vendedor@vestigia.test` |
| Comprador | `comprador@vestigia.test` |
| Tasador | `tasador@vestigia.test` |
| Moderador | `moderador@vestigia.test` |
| Comprador secundario | `comprador2@vestigia.test` |

Los usuarios y datos adicionales de demostración se generan una sola vez cuando las tablas de aplicación están vacías. Si necesitas reiniciar todo, hazlo solo sobre una base local descartable y después de exportar cualquier dato que quieras conservar; no ejecutes un borrado de base sobre información real.

Las pruebas se ejecutan con `mvn -q test`.

## Datos de demostración

Al arrancar con el perfil `dev` (el perfil por defecto), la aplicación crea datos ficticios para probar los flujos completos:

- Usuarios de los cinco roles, categorías y objetos aprobados con dictamen de autenticidad.
- Una subasta activa con varias pujas.
- Una subasta finalizada con ganador.
- Una disputa abierta con su mensaje inicial, visible para el comprador y el vendedor involucrados y para el moderador.
- Objetos adicionales en distintos estados y subastas programadas, activas y cerradas.

Las imágenes de demostración se generan en `uploads/objetos/`. No se guardan dentro de la base de datos.

## Copias de seguridad con phpMyAdmin

### Exportar la base de datos

1. Abre phpMyAdmin e inicia sesión con el usuario de MariaDB.
2. Selecciona la base `vestigia` en la columna izquierda.
3. Entra en la pestaña **Exportar**.
4. Elige el método **Rápido**, el formato **SQL** y deja las opciones por defecto.
5. Pulsa **Exportar** y guarda el archivo, por ejemplo `vestigia-2026-12-01.sql`.

El archivo `.sql` incluye la estructura, los datos, los índices, las claves foráneas y el historial de Flyway. Las contraseñas se exportan como hashes BCrypt, nunca como texto plano.

### Restaurar la base de datos

1. Crea una base vacía llamada `vestigia`:

   ```sql
   CREATE DATABASE vestigia CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. En phpMyAdmin, selecciona `vestigia` y entra en la pestaña **Importar**.
3. Selecciona el archivo `.sql` exportado, mantén el formato **SQL** y pulsa **Continuar**.
4. Espera a que termine la importación. Si vas a restaurar sobre una base existente, elimina antes sus tablas o vuelve a crear la base para evitar conflictos de claves y datos duplicados.
5. Arranca la aplicación con `mvn spring-boot:run`. Flyway validará el historial y Hibernate comprobará que el esquema coincide.

También puedes restaurar desde una terminal:

```bash
mariadb -u root vestigia < vestigia-2026-12-01.sql
```

### Imágenes y archivos externos

La base de datos solo guarda la ruta relativa de cada imagen. Para conservar el catálogo completo, copia también la carpeta `uploads/` del proyecto junto con el archivo `.sql`. Al restaurar en otro equipo, deja esa carpeta en la misma ruta relativa configurada en `vestigia.uploads.dir` (por defecto `./uploads`).

No uses el archivo de una base de producción para reemplazar `vestigia_test` mientras se ejecutan las pruebas.

## Compatibilidad con PostgreSQL

La aplicación sigue usando MariaDB. Si en el futuro se despliega en la nube con PostgreSQL, el análisis de migraciones y configuración está en [`docs/compatibilidad-postgresql.md`](docs/compatibilidad-postgresql.md). El despliegue puede seguir usando JDBC; no requiere convertir la aplicación a una API REST.

## Verificación de seguridad y calidad

`mvn -q test` ejecuta, entre otras, las pruebas de autorización por ruta y rol, CSRF en formularios, cabeceras de seguridad, hash BCrypt de contraseñas y renderizado de las páginas 403, 404 y 500 sin trazas de error.

Guías de entrega: [manual de usuario](docs/manual-de-usuario.md), [trazabilidad de requisitos](docs/trazabilidad.md), [Sprint 3 Review](docs/sprint-3-review.md) y [decisión de release](docs/decision-release.md).

# vestigia

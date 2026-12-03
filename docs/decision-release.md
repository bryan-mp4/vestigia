# Decisión de release — Vestigia

**Fecha:** 2026-12-01  
**Decisión recomendada al Product Owner:** **GO para Sprint Review; NO-GO para producción.**

## Entrega candidata

Se entrega una aplicación web de subastas con usuarios de cinco roles, publicación y revisión de objetos, catálogo, subastas programadas, pujas e historial, favoritos/seguimiento/avisos, dictámenes y disputas. El acceso local es `http://localhost:8120`; los datos de demostración son ficticios. El alcance implementado y las rutas de operación se describen en `docs/manual-de-usuario.md`.

La decisión de GO para la revisión es únicamente para demostrar el producto con datos de desarrollo. No certifica que cada RF esté cubierto por pruebas ni autoriza el uso con usuarios/datos reales.

## Resultado de verificación

`mvn -q clean test`: **90 pruebas contabilizadas: 88 aprobadas, 0 fallidas, 2 omitidas**. Las omitidas necesitan `-Dvestigia.mariadb.integration=true`. MariaDB 13.1 emitió aviso de versión por encima de la última versión de MariaDB soportada/probada por Flyway (11.2).

La auditoría enfocada al código y dependencias no halló `@Service`, `@RestController`, `@ResponseBody`, `HttpServlet`, `@WebServlet`, referencias al motor H2/MongoDB, Tailwind ni Spring Data REST. Se excluyeron documentación, HTML y CSS para no confundir menciones de política o selectores de encabezados con dependencias. `server.port` está configurado una sola vez: `8120`. El cliente de MariaDB usa el puerto 3306 y el documento de compatibilidad menciona 5432 solo como ejemplo futuro de PostgreSQL; ninguno sustituye el puerto HTTP.

## Backlog no entregado

- Pujas automáticas.
- Ampliación del cierre de subasta por ofertas tardías.
- Calificación de vendedores.
- Pago simulado.
- Envío de correo electrónico.

Estos elementos no se incluyen en la decisión actual y requieren priorización/aceptación explícita del PO antes de incorporarlos.

## Riesgos conocidos

- **Cobertura funcional:** 51 RF no tienen prueba automatizada directa, según `docs/trazabilidad.md`; particularmente las historias HU-13 a HU-17 carecen de test funcional directo. La matriz de rutas comprueba autorización, no toda la lógica de negocio.
- **Imágenes:** Compradores y usuarios anónimos no están autorizados por la ruta `/imagenes/{id}`; pueden faltar imágenes en vistas públicas/de catálogo.
- **Entorno:** probaron contra MariaDB 13.1 con la advertencia de compatibilidad de Flyway. La versión objetivo del despliegue debe validarse.
- **Datos de muestra:** las credenciales de demo son conocidas y solo apropiadas para desarrollo/revisión local.
- **Alcance de pago y avisos:** no hay procesamiento ni movimiento de dinero; no se envían correos. La disputa solo registra mensajes y decisiones.

## Condiciones recomendadas antes de producción

1. Implementar pruebas de aceptación para los RF pendientes y activar los dos tests omitidos en una instancia controlada.
2. Corregir y probar la autorización/entrega de imágenes aprobadas para Compradores y visitantes según la decisión del PO.
3. Confirmar la versión soportada de MariaDB/Flyway y revisar las decisiones abiertas en `docs/preguntas-pendientes.md`.
4. Deshabilitar/reemplazar las cuentas y contraseñas de demostración fuera del perfil local.

**Recomendación final:** aceptar la demostración del sprint con las limitaciones señaladas, dejar el backlog explícito y posponer la aprobación de producción hasta cumplir las condiciones anteriores.

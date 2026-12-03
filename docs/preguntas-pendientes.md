# Decisiones pendientes con el Product Owner

Las siguientes decisiones se propusieron al redactar la especificación y deben ser aprobadas o ajustadas por el Product Owner (Puerta 1).

1. Moneda en pesos colombianos (COP), sin decimales (RT-01).
2. Duración mínima de una subasta: 1 hora (RN-09.2).
3. Límites de imágenes: de 1 a 5 por objeto, JPG o PNG, hasta 5 MB cada una (RN-06.2).
4. Comentarios y justificaciones mínimos de 20 caracteres en la revisión de publicaciones y de 30 en dictámenes, disputas y resoluciones.
5. El nombre del postor se muestra enmascarado a los Compradores (RN-12.2).
6. La valoración estimada del Tasador no la ven los Compradores (RN-14.6).
7. Aviso «Por cerrar» 1 hora antes del fin de la subasta (RN-13.3).
8. Plazo de 7 días después del cierre para abrir una disputa (RN-16.2).

## Supuestos del modelo por confirmar
La especificación no detalla algunos campos técnicos (identificadores, auditoría de creación, almacenamiento relativo de imagen, clave idempotente de notificación ni asignación y marcas de tiempo de moderación). Se proponen en `docs/modelo-er.md` como mínimo operativo.

## Diagnóstico de imágenes en la landing (prompt visual)

Causa: el controlador `ImagenObjetoControlador` exigía sesión y rol autorizado; para un Comprador devolvía 403 y para anónimo 302 (redirect a login). La landing es pública, por eso las imágenes no cargaban.

**Estado: corregido.** En `ImagenObjetoControlador.servirImagen` las imágenes de objetos `APROBADO` se sirven a cualquier visitante o rol; las de objetos no aprobados siguen exigiendo rol autorizado (Administrador, Moderador, Tasador) o ser el Vendedor dueño. Además, `/imagenes/**` quedó como ruta pública en `ConfiguracionSeguridad`; la autorización fina la aplica el controlador.

Archivo: `src/main/java/co/edu/uts/vestigia/catalogo/controlador/ImagenObjetoControlador.java`.
Prueba: `ImagenObjetoControladorTest` (aprobado sin sesión y como Comprador; no aprobado devuelve 403).

## Acceso rápido «Crear subasta» en el panel del Administrador

RN-04.1 enumera Usuarios, Categorías y Subastas para el Administrador. A pedido del usuario se añadió un cuarto acceso rápido, «Crear subasta», que lleva directo a `/admin/subastas/nueva`. El menú de la navbar sigue coincidiendo con RN-04.1; el acceso adicional vive solo en el panel de inicio.
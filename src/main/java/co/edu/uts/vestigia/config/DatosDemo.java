package co.edu.uts.vestigia.config;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.modelo.EstadoConservacion;
import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.ImagenObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.CategoriaRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ImagenObjetoRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.verificacion.modelo.Dictamen;
import co.edu.uts.vestigia.verificacion.modelo.ResultadoDictamen;
import co.edu.uts.vestigia.verificacion.repositorio.DictamenRepositorio;
import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Puja;
import co.edu.uts.vestigia.subastas.modelo.ResultadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.subastas.repositorio.PujaRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio;
import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.usuarios.modelo.Rol;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.RolRepositorio;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Profile("dev")
@Order(2)
public class DatosDemo implements CommandLineRunner {

    private static final String CONTRASENA = "Vestigia2026";

    private final Clock clock;
    private final PasswordEncoder passwordEncoder;
    private final RolRepositorio rolRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final ObjetoRepositorio objetoRepositorio;
    private final ImagenObjetoRepositorio imagenObjetoRepositorio;
    private final DictamenRepositorio dictamenRepositorio;
    private final SubastaRepositorio subastaRepositorio;
    private final PujaRepositorio pujaRepositorio;

    @org.springframework.beans.factory.annotation.Value("${vestigia.uploads.dir:./uploads}")
    private String uploadsDir;

    public DatosDemo(Clock clock, PasswordEncoder passwordEncoder,
                     RolRepositorio rolRepositorio, UsuarioRepositorio usuarioRepositorio,
                     CategoriaRepositorio categoriaRepositorio, ObjetoRepositorio objetoRepositorio,
                     ImagenObjetoRepositorio imagenObjetoRepositorio, DictamenRepositorio dictamenRepositorio,
                     SubastaRepositorio subastaRepositorio, PujaRepositorio pujaRepositorio) {
        this.clock = clock;
        this.passwordEncoder = passwordEncoder;
        this.rolRepositorio = rolRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.objetoRepositorio = objetoRepositorio;
        this.imagenObjetoRepositorio = imagenObjetoRepositorio;
        this.dictamenRepositorio = dictamenRepositorio;
        this.subastaRepositorio = subastaRepositorio;
        this.pujaRepositorio = pujaRepositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepositorio.findByCorreoIgnoreCase("camila.rojas@vestigia.test").isPresent()) {
            return;
        }
        System.setProperty("java.awt.headless", "true");

        Instant ahora = Instant.now(clock);

        Rol rolVendedor = rolRepositorio.findByNombre(NombreRol.VENDEDOR).orElseThrow();
        Rol rolComprador = rolRepositorio.findByNombre(NombreRol.COMPRADOR).orElseThrow();
        Rol rolTasador = rolRepositorio.findByNombre(NombreRol.TASADOR).orElseThrow();

        // Usuarios adicionales
        String[] nombresVendedores = {"Camila Rojas", "Andrés Mejía", "Lucía Herrera", "Felipe Castaño"};
        String[] nombresCompradores = {"María Gómez", "Juan Pérez", "Sofía Torres", "Diego Ramírez",
                "Valentina Díaz", "Sebastián López", "Daniela Vargas", "Carlos Mendoza"};
        String[] nombresTasadores = {"Ricardo Salazar"};

        List<Usuario> vendedoresNuevos = new ArrayList<>();
        int idx = 0;
        for (String nombre : nombresVendedores) {
            vendedoresNuevos.add(crearUsuario(rolVendedor, nombre, correoDe(nombre),
                    ahora.minus(Duration.ofDays(10 + idx * 7))));
            idx++;
        }
        List<Usuario> compradores = new ArrayList<>();
        idx = 0;
        for (String nombre : nombresCompradores) {
            compradores.add(crearUsuario(rolComprador, nombre, correoDe(nombre),
                    ahora.minus(Duration.ofDays(5 + idx * 4))));
            idx++;
        }
        Usuario tasadorDemo = null;
        for (String nombre : nombresTasadores) {
            tasadorDemo = crearUsuario(rolTasador, nombre, correoDe(nombre),
                    ahora.minus(Duration.ofDays(30)));
        }

        usuarioRepositorio.flush();

        // Categorías adicionales
        for (String nombre : new String[]{"Joyería antigua", "Fotografía histórica"}) {
            if (categoriaRepositorio.findByNombreIgnoreCase(nombre).isEmpty()) {
                categoriaRepositorio.save(new Categoria(nombre));
            }
        }
        categoriaRepositorio.flush();

        List<Categoria> categorias = categoriaRepositorio.findAll();
        Map<String, Categoria> catPorNombre = new HashMap<>();
        for (Categoria c : categorias) {
            catPorNombre.put(c.getNombre(), c);
        }

        // Generar imagen placeholder por categoría
        Map<String, String> imagenPorCategoria = new HashMap<>();
        for (Categoria c : categorias) {
            String ruta = generarImagenPlaceholder(c);
            imagenPorCategoria.put(c.getNombre(), ruta);
        }

        // 20 objetos
        Object[][] datos = new Object[][]{
                {"Moneda de 8 reales de plata, Potosí, 1767", "Pieza de colección ficticia inspirada en la numismática colonial. Acuñación simulada con desgaste uniforme y pátina natural. No corresponde a un objeto real ni tiene valor monetario fuera del ejercicio.", "Potosí, 1767", EstadoConservacion.BUENO, 320000L, "Monedas", 0, EstadoObjeto.APROBADO, true},
                {"Carta náutica del Caribe, litografía del siglo XIX", "Reproducción ficticia de una carta náutica con rutas comerciales imaginarias. Papel envejecido artificialmente y tintas estables. Documento de colección sin valor histórico real.", "Siglo XIX", EstadoConservacion.REGULAR, 450000L, "Mapas", 1, EstadoObjeto.APROBADO, true},
                {"Vasija de cerámica de estilo muisca (réplica de colección)", "Réplica decorativa inspirada en la cerámica muisca, realizada en barro cocido con acabado mate. No es una pieza arqueológica auténtica.", "Estilo muisca", EstadoConservacion.EXCELENTE, 180000L, "Cerámica", 2, EstadoObjeto.APROBADO, true},
                {"Carta manuscrita de 1902 con sello postal", "Carta de utilería con texto ficticio y sello postal simulado de 1902. Papel y tinta envejecidos. Solo para colección y demostración.", "1902", EstadoConservacion.BUENO, 95000L, "Documentos", 3, EstadoObjeto.APROBADO, true},
                {"Medallón de plata con retrato, c. 1890", "Medallón de plata de colección con retrato grabado, estilo decimonónico. Pieza ficticia creada para el catálogo de demostración.", "c. 1890", EstadoConservacion.EXCELENTE, 280000L, "Joyería antigua", 0, EstadoObjeto.APROBADO, true},
                {"Fotografía de albúmina de Bucaramanga, c. 1905", "Fotografía de albúmina de muestra con escena urbana ficticia de Bucaramanga. Soporte de cartón y tonos sepia. No es una fotografía histórica real.", "c. 1905", EstadoConservacion.REGULAR, 120000L, "Fotografía histórica", 1, EstadoObjeto.APROBADO, true},
                {"Sable de oficial (réplica decorativa)", "Réplica decorativa de sable del siglo XIX con hoja de acero inoxidable y empuñadura de latón. No es un arma funcional ni histórica.", "Siglo XIX", EstadoConservacion.BUENO, 650000L, "Armas antiguas decorativas", 2, EstadoObjeto.APROBADO, true},
                {"Mapa de Bogotá, litografía de 1898", "Litografía ficticia de Bogotá de finales del siglo XIX con topónimos imaginarios. Papel grueso y tintas estables.", "1898", EstadoConservacion.BUENO, 380000L, "Mapas", 3, EstadoObjeto.APROBADO, true},
                {"Anillo de oro con piedra (réplica)", "Anillo de colección con montura de latón dorado y piedra de vidrio. Réplica de joyería antigua, sin valor gemológico.", "c. 1920", EstadoConservacion.EXCELENTE, 210000L, "Joyería antigua", 0, EstadoObjeto.APROBADO, true},
                {"Retrato fotográfico en gabinete, c. 1885", "Fotografía de gabinete de muestra con personaje ficticio. Tarjeta de cartón con bordes dorados y tonos sepia.", "c. 1885", EstadoConservacion.REGULAR, 90000L, "Fotografía histórica", 1, EstadoObjeto.APROBADO, true},
                {"Moneda conmemorativa de 5 francos", "Moneda de colección ficticia conmemorativa, acuñación simulada y canto estriado. No tiene curso legal.", "c. 1870", EstadoConservacion.BUENO, 150000L, "Monedas", 2, EstadoObjeto.APROBADO, true},
                {"Cantimplora de cobre (réplica)", "Réplica decorativa de cantimplora militar del siglo XIX en cobre envejecido. No apta para uso alimentario.", "Siglo XIX", EstadoConservacion.BUENO, 240000L, "Armas antiguas decorativas", 3, EstadoObjeto.APROBADO, false},
                {"Plato de cerámica con esmalte azul", "Plato decorativo de cerámica con esmalte azul cobalto, estilo colonial. Pieza ficticia para exhibición.", "Estilo colonial", EstadoConservacion.EXCELENTE, 175000L, "Cerámica", 0, EstadoObjeto.APROBADO, false},
                {"Manuscrito de viaje de 1895", "Manuscrito de utilería con relato de viaje ficticio por el Magdalena. Papel y tinta envejecidos artificialmente.", "1895", EstadoConservacion.REGULAR, 310000L, "Documentos", 1, EstadoObjeto.APROBADO, false},
                {"Medalla escolar de bronce", "Medalla de bronce ficticia con grabado escolar, cinta de seda. Réplica de premio decimonónico.", "c. 1900", EstadoConservacion.BUENO, 70000L, "Monedas", 2, EstadoObjeto.PENDIENTE_REVISION, false},
                {"Mapa del río Magdalena, grabado", "Grabado ficticio del río Magdalena con detalles imaginarios. Papel de algodón y tintas estables.", "c. 1880", EstadoConservacion.REGULAR, 420000L, "Mapas", 3, EstadoObjeto.PENDIENTE_REVISION, false},
                {"Pendiente de filigrana (réplica)", "Pendiente de filigrana en latón dorado, réplica de joyería tradicional. No es una joya antigua auténtica.", "c. 1910", EstadoConservacion.EXCELENTE, 130000L, "Joyería antigua", 0, EstadoObjeto.PENDIENTE_REVISION, false},
                {"Fotografía de mercado de 1910", "Fotografía de albúmina de muestra con escena de mercado ficticio. Soporte de cartón y tonos sepia.", "c. 1910", EstadoConservacion.BUENO, 85000L, "Fotografía histórica", 1, EstadoObjeto.CAMBIOS_SOLICITADOS, false},
                {"Escultura de barro (réplica)", "Escultura de barro cocido inspirada en motivos precolombinos. Réplica decorativa sin valor arqueológico.", "Estilo precolombino", EstadoConservacion.BUENO, 260000L, "Cerámica", 2, EstadoObjeto.CAMBIOS_SOLICITADOS, false},
                {"Daga ceremonial (réplica)", "Réplica decorativa de daga ceremonial con hoja de acero inoxidable y vaina de cuero. No es un arma funcional.", "Siglo XIX", EstadoConservacion.REGULAR, 520000L, "Armas antiguas decorativas", 3, EstadoObjeto.RECHAZADO, false},
        };

        List<Objeto> objetos = new ArrayList<>();
        int i = 0;
        for (Object[] d : datos) {
            String titulo = (String) d[0];
            String descripcion = (String) d[1];
            String epoca = (String) d[2];
            EstadoConservacion conservacion = (EstadoConservacion) d[3];
            Long precio = (Long) d[4];
            String catNombre = (String) d[5];
            int vendedorIdx = (Integer) d[6];
            EstadoObjeto estado = (EstadoObjeto) d[7];
            boolean conSubasta = (Boolean) d[8];

            Categoria categoria = catPorNombre.get(catNombre);
            Usuario vendedor = vendedoresNuevos.get(vendedorIdx);
            Objeto objeto = new Objeto(vendedor, categoria, titulo, descripcion, epoca, conservacion, precio);
            actualizarEstado(objeto, estado);
            objetoRepositorio.save(objeto);
            objetos.add(objeto);

            // imágenes
            String rutaImagen = imagenPorCategoria.get(catNombre);
            int numImagenes = 1 + (i % 3);
            for (int o = 1; o <= numImagenes; o++) {
                ImagenObjeto img = new ImagenObjeto(rutaImagen, "placeholder-" + categoria.getNombre().toLowerCase() + ".png",
                        "image/png", 1024L * 100, (short) o);
                try {
                    java.lang.reflect.Field campo = ImagenObjeto.class.getDeclaredField("objeto");
                    campo.setAccessible(true);
                    campo.set(img, objeto);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                imagenObjetoRepositorio.save(img);
            }
            i++;
        }
        objetoRepositorio.flush();

        // Subastas para los 11 primeros objetos aprobados
        List<Objeto> aprobados = new ArrayList<>();
        for (Objeto o : objetos) {
            if (o.getEstado() == EstadoObjeto.APROBADO) {
                aprobados.add(o);
            }
        }
        // los primeros 11 de la lista son los que tienen conSubasta=true
        List<Objeto> conSubasta = new ArrayList<>();
        for (int j = 0; j < datos.length && conSubasta.size() < 11; j++) {
            if ((Boolean) datos[j][8]) {
                conSubasta.add(objetos.get(j));
            }
        }

        // definir fechas
        Instant[] inicios = new Instant[11];
        Instant[] fines = new Instant[11];
        EstadoSubasta[] estados = new EstadoSubasta[11];
        ResultadoSubasta[] resultados = new ResultadoSubasta[11];

        // 5 activas
        int[] diasInicioActiva = {1, 2, 3, 4, 5};
        Duration[] duracionesFinActiva = {Duration.ofHours(2), Duration.ofHours(7), Duration.ofHours(26),
                Duration.ofDays(2), Duration.ofDays(4)};
        for (int k = 0; k < 5; k++) {
            inicios[k] = ahora.minus(Duration.ofDays(diasInicioActiva[k]));
            fines[k] = ahora.plus(duracionesFinActiva[k]);
            estados[k] = EstadoSubasta.ACTIVA;
            resultados[k] = null;
        }
        // 3 programadas
        for (int k = 5; k < 8; k++) {
            int d = k - 4;
            inicios[k] = ahora.plus(Duration.ofDays(d));
            fines[k] = inicios[k].plus(Duration.ofDays(3 + (k - 5)));
            estados[k] = EstadoSubasta.PROGRAMADA;
            resultados[k] = null;
        }
        // 3 finalizadas
        inicios[8] = ahora.minus(Duration.ofDays(4));
        fines[8] = ahora.minus(Duration.ofDays(1));
        estados[8] = EstadoSubasta.FINALIZADA;
        resultados[8] = ResultadoSubasta.CON_GANADOR;

        inicios[9] = ahora.minus(Duration.ofDays(6));
        fines[9] = ahora.minus(Duration.ofDays(3));
        estados[9] = EstadoSubasta.FINALIZADA;
        resultados[9] = ResultadoSubasta.CON_GANADOR;

        inicios[10] = ahora.minus(Duration.ofDays(8));
        fines[10] = ahora.minus(Duration.ofDays(6));
        estados[10] = EstadoSubasta.FINALIZADA;
        resultados[10] = ResultadoSubasta.DESIERTA;

        List<Usuario> compradoresDisponibles = compradores;

        for (int k = 0; k < 11; k++) {
            Objeto obj = conSubasta.get(k);
            long precioBase = obj.getPrecioBaseCop();
            long incremento = Math.max(5000L, Math.round(precioBase * 0.05 / 5000.0) * 5000L);
            Subasta subasta = new Subasta(obj, precioBase, incremento, inicios[k], fines[k], estados[k]);
            subasta.setResultado(resultados[k]);
            subasta = subastaRepositorio.saveAndFlush(subasta);

            // pujas
            if (estados[k] == EstadoSubasta.ACTIVA) {
                int numPujas = 3 + (k % 7); // 3..9
                generarPujas(subasta, compradoresDisponibles, obj.getVendedor(), numPujas,
                        inicios[k], ahora, incremento);
                // no ganador aún
            } else if (estados[k] == EstadoSubasta.FINALIZADA && resultados[k] == ResultadoSubasta.CON_GANADOR) {
                int numPujas = 4 + (k % 4); // 4..7
                generarPujas(subasta, compradoresDisponibles, obj.getVendedor(), numPujas,
                        inicios[k], fines[k], incremento);
                List<Puja> pujas = pujaRepositorio.findBySubasta_IdOrderByMontoCopDesc(subasta.getId());
                if (!pujas.isEmpty()) {
                    Puja ultima = pujas.get(0);
                    subasta.setGanador(ultima.getComprador());
                    subasta.setPrecioFinalCop(ultima.getMontoCop());
                }
                subastaRepositorio.save(subasta);
            }
            // programada y desierta: sin pujas
        }
        subastaRepositorio.flush();

        for (Objeto obj : conSubasta) {
            Dictamen dictamen = new Dictamen(obj, tasadorDemo, ResultadoDictamen.AUTENTICO,
                    "Dictamen de autenticidad favorable para la pieza de demostración, emitido por el tasador de desarrollo.",
                    obj.getPrecioBaseCop());
            dictamenRepositorio.save(dictamen);
        }
        dictamenRepositorio.flush();
    }

    private Usuario crearUsuario(Rol rol, String nombre, String correo, Instant creadoEn) {
        Usuario u = new Usuario(rol, nombre, correo, passwordEncoder.encode(CONTRASENA));
        try {
            java.lang.reflect.Field campo = Usuario.class.getDeclaredField("creadoEn");
            campo.setAccessible(true);
            campo.set(u, creadoEn);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        usuarioRepositorio.save(u);
        return u;
    }

    private String correoDe(String nombre) {
        String[] partes = nombre.toLowerCase().split(" ");
        return partes[0] + "." + partes[partes.length - 1] + "@vestigia.test";
    }

    private void generarPujas(Subasta subasta, List<Usuario> compradores, Usuario vendedor,
                              int numPujas, Instant inicio, Instant limite, long incremento) {

        long monto = subasta.getPrecioBaseCop();
        int idxComprador = 0;
        Instant cursor = inicio.plus(Duration.ofHours(1));
        Duration total = Duration.between(inicio, limite);
        if (total.isNegative() || total.isZero()) {
            total = Duration.ofHours(1);
        }
        long pasoSegundos = Math.max(60, total.getSeconds() / (numPujas + 1));
        for (int p = 0; p < numPujas; p++) {
            // elegir comprador distinto del vendedor y alternar
            Usuario comprador = compradores.get(idxComprador % compradores.size());
            idxComprador++;
            if (p > 0) {
                monto = monto + incremento * (1 + (p % 2));
            }
            Instant fecha = inicio.plusSeconds(pasoSegundos * (p + 1));
            if (fecha.isAfter(limite)) {
                fecha = limite.minusSeconds(60 * (numPujas - p));
            }
            if (fecha.isBefore(inicio)) {
                fecha = inicio.plusSeconds(60);
            }
            Puja puja = new Puja(subasta, comprador, monto, fecha);
            pujaRepositorio.save(puja);
        }
    }

    private String generarImagenPlaceholder(Categoria categoria) {
        try {
            Path dir = Paths.get(uploadsDir, "objetos");
            Files.createDirectories(dir);
            String nombreArchivo = UUID.randomUUID() + ".png";
            Path destino = dir.resolve(nombreArchivo);
            BufferedImage imagen = crearImagen(categoria.getNombre());
            ImageIO.write(imagen, "png", destino.toFile());
            return "objetos/" + nombreArchivo;
        } catch (IOException e) {
            throw new RuntimeException("No se pudo generar la imagen placeholder.", e);
        }
    }

    private BufferedImage crearImagen(String categoria) {
        int ancho = 1200;
        int alto = 900;
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color inicio = new Color(0x1F, 0x2A, 0x44);
        Color fin = new Color(0x14, 0x1C, 0x30);
        GradientPaint gradiente = new GradientPaint(0, 0, inicio, ancho, alto, fin);
        g.setPaint(gradiente);
        g.fillRect(0, 0, ancho, alto);

        Color oro = new Color(0xB0, 0x8D, 0x57);
        g.setColor(oro);
        g.setStroke(new BasicStroke(8f));
        g.drawRect(24, 24, ancho - 48, alto - 48);
        g.setStroke(new BasicStroke(2f));
        g.drawRect(48, 48, ancho - 96, alto - 96);

        String inicial = categoria.substring(0, 1).toUpperCase();
        g.setFont(new Font("Serif", Font.BOLD, 320));
        FontMetrics fm = g.getFontMetrics();
        int x = (ancho - fm.stringWidth(inicial)) / 2;
        int y = (alto + fm.getAscent()) / 2 - 60;
        g.setColor(new Color(0xB0, 0x8D, 0x57, 90));
        g.drawString(inicial, x, y);

        g.setFont(new Font("Serif", Font.BOLD, 48));
        g.setColor(new Color(0xF7, 0xF3, 0xEA));
        String texto = "VESTIGIA \u00b7 " + categoria.toUpperCase();
        FontMetrics fm2 = g.getFontMetrics();
        int x2 = (ancho - fm2.stringWidth(texto)) / 2;
        g.drawString(texto, x2, alto - 120);

        g.dispose();
        return imagen;
    }

    // helper to update estado (domain method not in Objeto; reflection not used)
    private void actualizarEstado(Objeto objeto, EstadoObjeto estado) {
        // Objeto has no setter; use repository? We'll rely on constructor state default and reflection-free workaround:
        // Re-create not possible; instead use a package-private method via subclass? Simpler: use reflection.
        try {
            java.lang.reflect.Field campo = Objeto.class.getDeclaredField("estado");
            campo.setAccessible(true);
            campo.set(objeto, estado);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

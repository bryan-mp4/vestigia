package co.edu.uts.vestigia.config;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.modelo.EstadoConservacion;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.CategoriaRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.disputas.modelo.Disputa;
import co.edu.uts.vestigia.disputas.modelo.MensajeDisputa;
import co.edu.uts.vestigia.disputas.modelo.MotivoDisputa;
import co.edu.uts.vestigia.disputas.repositorio.DisputaRepositorio;
import co.edu.uts.vestigia.disputas.repositorio.MensajeDisputaRepositorio;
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
import co.edu.uts.vestigia.verificacion.modelo.Dictamen;
import co.edu.uts.vestigia.verificacion.modelo.ResultadoDictamen;
import co.edu.uts.vestigia.verificacion.repositorio.DictamenRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
@Profile("dev")
@Order(1)
public class DatosIniciales implements CommandLineRunner {

    private static final String CONTRASENA_DESARROLLO = "Vestigia2026";

    private final Clock clock;
    private final RolRepositorio rolRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final ObjetoRepositorio objetoRepositorio;
    private final DictamenRepositorio dictamenRepositorio;
    private final SubastaRepositorio subastaRepositorio;
    private final PujaRepositorio pujaRepositorio;
    private final DisputaRepositorio disputaRepositorio;
    private final MensajeDisputaRepositorio mensajeDisputaRepositorio;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(Clock clock,
                          RolRepositorio rolRepositorio,
                          UsuarioRepositorio usuarioRepositorio,
                          CategoriaRepositorio categoriaRepositorio,
                          ObjetoRepositorio objetoRepositorio,
                          DictamenRepositorio dictamenRepositorio,
                          SubastaRepositorio subastaRepositorio,
                          PujaRepositorio pujaRepositorio,
                          DisputaRepositorio disputaRepositorio,
                          MensajeDisputaRepositorio mensajeDisputaRepositorio,
                          PasswordEncoder passwordEncoder) {
        this.clock = clock;
        this.rolRepositorio = rolRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.objetoRepositorio = objetoRepositorio;
        this.dictamenRepositorio = dictamenRepositorio;
        this.subastaRepositorio = subastaRepositorio;
        this.pujaRepositorio = pujaRepositorio;
        this.disputaRepositorio = disputaRepositorio;
        this.mensajeDisputaRepositorio = mensajeDisputaRepositorio;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepositorio.count() > 0
                || categoriaRepositorio.count() > 0
                || objetoRepositorio.count() > 0) {
            return;
        }

        Map<NombreRol, Rol> roles = new EnumMap<>(NombreRol.class);
        for (NombreRol nombre : NombreRol.values()) {
            roles.put(nombre, rolRepositorio.findByNombre(nombre)
                    .orElseThrow(() -> new IllegalStateException("Falta el rol requerido: " + nombre)));
        }

        List<Categoria> categorias = categoriaRepositorio.saveAll(List.of(
                new Categoria("Monedas"),
                new Categoria("Documentos"),
                new Categoria("Mapas"),
                new Categoria("Cerámica"),
                new Categoria("Armas antiguas decorativas")
        ));

        List<Usuario> usuarios = usuarioRepositorio.saveAll(List.of(
                crearUsuario(roles.get(NombreRol.ADMINISTRADOR), "Administración de prueba",
                        "admin@vestigia.test"),
                crearUsuario(roles.get(NombreRol.VENDEDOR), "Vendedor de prueba",
                        "vendedor@vestigia.test"),
                crearUsuario(roles.get(NombreRol.COMPRADOR), "Comprador de prueba",
                        "comprador@vestigia.test"),
                crearUsuario(roles.get(NombreRol.COMPRADOR), "Comprador secundario de prueba",
                        "comprador2@vestigia.test"),
                crearUsuario(roles.get(NombreRol.TASADOR), "Tasador de prueba",
                        "tasador@vestigia.test"),
                crearUsuario(roles.get(NombreRol.MODERADOR), "Moderador de prueba",
                        "moderador@vestigia.test")
        ));

        Usuario vendedor = usuarios.stream()
                .filter(usuario -> usuario.getRol().getNombre() == NombreRol.VENDEDOR)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No se creó el vendedor de prueba."));
        Usuario comprador = usuarios.stream()
                .filter(usuario -> "comprador@vestigia.test".equals(usuario.getCorreo()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No se creó el comprador de prueba."));
        Usuario compradorSecundario = usuarios.stream()
                .filter(usuario -> "comprador2@vestigia.test".equals(usuario.getCorreo()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No se creó el comprador secundario."));
        Usuario tasador = usuarios.stream()
                .filter(usuario -> usuario.getRol().getNombre() == NombreRol.TASADOR)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No se creó el tasador de prueba."));

        Objeto objetoActivo = new Objeto(vendedor, categorias.get(0),
                "Moneda conmemorativa ficticia para subasta activa",
                "Pieza de muestra creada únicamente para probar una subasta con pujas; no corresponde a un objeto real.",
                "Recreación contemporánea de inspiración republicana",
                EstadoConservacion.BUENO, 100000L);
        Objeto objetoCerrado = new Objeto(vendedor, categorias.get(1),
                "Carta de archivo ficticia para subasta cerrada",
                "Documento de utilería creado como dato de desarrollo para probar el cierre de una subasta con ganador.",
                "Reproducción moderna de un archivo del siglo XX",
                EstadoConservacion.EXCELENTE, 150000L);
        Objeto objetoCatalogo = new Objeto(vendedor, categorias.get(2),
                "Mapa ilustrativo ficticio para catálogo",
                "Mapa de demostración sin valor histórico ni datos geográficos sensibles; sirve para el catálogo público.",
                "Diseño de muestra contemporáneo",
                EstadoConservacion.REGULAR, 95000L);
        for (Objeto objeto : List.of(objetoActivo, objetoCerrado, objetoCatalogo)) {
            objeto.aprobar();
        }
        objetoRepositorio.saveAll(List.of(objetoActivo, objetoCerrado, objetoCatalogo));

        dictamenRepositorio.saveAll(List.of(
                new Dictamen(objetoActivo, tasador, ResultadoDictamen.AUTENTICO,
                        "Dictamen favorable de demostración para la moneda ficticia usada en la subasta activa.",
                        objetoActivo.getPrecioBaseCop()),
                new Dictamen(objetoCerrado, tasador, ResultadoDictamen.AUTENTICO,
                        "Dictamen favorable de demostración para la carta ficticia usada en la subasta cerrada.",
                        objetoCerrado.getPrecioBaseCop()),
                new Dictamen(objetoCatalogo, tasador, ResultadoDictamen.AUTENTICO,
                        "Dictamen favorable de demostración para el mapa ficticio publicado en el catálogo.",
                        objetoCatalogo.getPrecioBaseCop())
        ));

        Instant ahora = Instant.now(clock);

        Subasta activa = new Subasta(objetoActivo, 100000L, 5000L,
                ahora.minus(Duration.ofDays(1)), ahora.plus(Duration.ofDays(2)), EstadoSubasta.ACTIVA);
        activa = subastaRepositorio.saveAndFlush(activa);
        pujaRepositorio.saveAll(List.of(
                new Puja(activa, comprador, 105000L, ahora.minus(Duration.ofHours(20))),
                new Puja(activa, compradorSecundario, 110000L, ahora.minus(Duration.ofHours(12))),
                new Puja(activa, comprador, 115000L, ahora.minus(Duration.ofHours(4)))
        ));

        Instant finCerrada = ahora.minus(Duration.ofDays(2));
        Subasta cerrada = new Subasta(objetoCerrado, 150000L, 10000L,
                ahora.minus(Duration.ofDays(5)), finCerrada, EstadoSubasta.FINALIZADA);
        cerrada.setResultado(ResultadoSubasta.CON_GANADOR);
        cerrada.setGanador(comprador);
        cerrada.setPrecioFinalCop(170000L);
        cerrada = subastaRepositorio.saveAndFlush(cerrada);
        pujaRepositorio.saveAll(List.of(
                new Puja(cerrada, compradorSecundario, 160000L, finCerrada.minus(Duration.ofHours(12))),
                new Puja(cerrada, comprador, 170000L, finCerrada.minus(Duration.ofHours(2)))
        ));

        Disputa disputa = new Disputa(cerrada, comprador, MotivoDisputa.NO_COINCIDE,
                "El objeto recibido no coincide con la descripción y el estado de conservación publicados en la subasta.");
        disputaRepositorio.saveAndFlush(disputa);
        mensajeDisputaRepositorio.save(new MensajeDisputa(disputa, comprador,
                "Adjunto una descripción del estado en que llegó la pieza para que pueda ser revisada."));
    }

    private Usuario crearUsuario(Rol rol, String nombre, String correo) {
        return new Usuario(rol, nombre, correo, passwordEncoder.encode(CONTRASENA_DESARROLLO));
    }
}

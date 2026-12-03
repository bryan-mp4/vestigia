package co.edu.uts.vestigia;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.CategoriaRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.ResultadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.subastas.repositorio.NotificacionRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.PujaRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SeguimientoRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio;
import co.edu.uts.vestigia.tareas.PlanificadorSubastas;
import co.edu.uts.vestigia.verificacion.modelo.Dictamen;
import co.edu.uts.vestigia.verificacion.modelo.ResultadoDictamen;
import co.edu.uts.vestigia.verificacion.repositorio.DictamenRepositorio;
import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.usuarios.modelo.Rol;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.RolRepositorio;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.main.allow-bean-definition-overriding=true")
class PlanificadorSubastasTest {

    private static final Instant AHORA = Instant.parse("2026-11-19T12:00:00Z");

    @TestConfiguration
    static class RelojFijo {
        @Bean
        @Primary
        Clock clock() {
            return Clock.fixed(AHORA, ZoneOffset.UTC);
        }
    }

    @Autowired
    private PlanificadorSubastas planificador;

    @Autowired
    private SubastaRepositorio subastaRepositorio;
    @Autowired
    private PujaRepositorio pujaRepositorio;
    @Autowired
    private SeguimientoRepositorio seguimientoRepositorio;
    @Autowired
    private NotificacionRepositorio notificacionRepositorio;

    @Autowired
    private RolRepositorio rolRepositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;
    @Autowired
    private CategoriaRepositorio categoriaRepositorio;
    @Autowired
    private ObjetoRepositorio objetoRepositorio;
    @Autowired
    private DictamenRepositorio dictamenRepositorio;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private Subasta subastaProgramada;
    private Subasta subastaActiva;

    @BeforeEach
    void preparar() {
        notificacionRepositorio.deleteAllInBatch();
        seguimientoRepositorio.deleteAllInBatch();
        pujaRepositorio.deleteAllInBatch();
        subastaRepositorio.deleteAllInBatch();
        objetoRepositorio.deleteAll();
        categoriaRepositorio.deleteAll();
        usuarioRepositorio.deleteAll();

        var rolVendedor = rolRepositorio.findByNombre(NombreRol.VENDEDOR).orElseThrow();
        var vendedor = new Usuario(rolVendedor, "Vendedor", "v@test.test", passwordEncoder.encode("Vestigia2026"));
        usuarioRepositorio.save(vendedor);
        var rolTasador = rolRepositorio.findByNombre(NombreRol.TASADOR).orElseThrow();
        var tasador = new Usuario(rolTasador, "Tasador", "t@test.test", passwordEncoder.encode("Vestigia2026"));
        usuarioRepositorio.save(tasador);
        var categoria = new Categoria("Monedas Plan");
        categoriaRepositorio.save(categoria);
        var objeto = new Objeto(vendedor, categoria, "Objeto", "Descripcion suficiente para la prueba.",
                "Siglo XX", co.edu.uts.vestigia.catalogo.modelo.EstadoConservacion.BUENO, 100000L);
        setEstado(objeto, EstadoObjeto.APROBADO);
        objetoRepositorio.save(objeto);
        dictamenRepositorio.save(new Dictamen(objeto, tasador, ResultadoDictamen.AUTENTICO,
                "Dictamen de autenticidad favorable para la prueba automatizada.", 100000L));

        // programada que ya debe activarse
        subastaProgramada = new Subasta(objeto, 100000L, 5000L,
                AHORA.minusSeconds(3600), AHORA.plusSeconds(3600), EstadoSubasta.PROGRAMADA);
        subastaProgramada = subastaRepositorio.save(subastaProgramada);

        // activa que ya debe finalizar (desierta)
        subastaActiva = new Subasta(objeto, 100000L, 5000L,
                AHORA.minusSeconds(7200), AHORA.minusSeconds(60), EstadoSubasta.ACTIVA);
        subastaActiva = subastaRepositorio.save(subastaActiva);
    }

    private void setEstado(Objeto objeto, EstadoObjeto estado) {
        try {
            java.lang.reflect.Field campo = Objeto.class.getDeclaredField("estado");
            campo.setAccessible(true);
            campo.set(objeto, estado);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @Transactional
    void transicionesYDesierta() {
        planificador.sincronizarEstados();
        Subasta p = subastaRepositorio.findById(subastaProgramada.getId()).orElseThrow();
        Subasta a = subastaRepositorio.findById(subastaActiva.getId()).orElseThrow();
        assertEquals(EstadoSubasta.ACTIVA, p.getEstado());
        assertEquals(EstadoSubasta.FINALIZADA, a.getEstado());
        assertEquals(ResultadoSubasta.DESIERTA, a.getResultado());
    }

    @Test
    @Transactional
    void ejecucionRepetidaNoDuplica() {
        planificador.sincronizarEstados();
        planificador.sincronizarEstados();
        Subasta a = subastaRepositorio.findById(subastaActiva.getId()).orElseThrow();
        assertEquals(EstadoSubasta.FINALIZADA, a.getEstado());
    }
}

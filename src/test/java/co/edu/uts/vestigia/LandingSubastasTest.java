package co.edu.uts.vestigia;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.CategoriaRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.config.ConfiguracionAplicacion;
import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.catalogo.repositorio.FavoritoRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.NotificacionRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.PujaRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SeguimientoRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.usuarios.modelo.Rol;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.RolRepositorio;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@org.springframework.test.context.TestPropertySource(properties = "spring.main.allow-bean-definition-overriding=true")
@Transactional
class LandingSubastasTest {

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
    private MockMvc mockMvc;

    @Autowired
    private RolRepositorio rolRepositorio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private CategoriaRepositorio categoriaRepositorio;

    @Autowired
    private ObjetoRepositorio objetoRepositorio;

    @Autowired
    private FavoritoRepositorio favoritoRepositorio;

    @Autowired
    private PujaRepositorio pujaRepositorio;

    @Autowired
    private NotificacionRepositorio notificacionRepositorio;

    @Autowired
    private SeguimientoRepositorio seguimientoRepositorio;

    @Autowired
    private SubastaRepositorio subastaRepositorio;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void preparar() {
        notificacionRepositorio.deleteAllInBatch();
        seguimientoRepositorio.deleteAllInBatch();
        pujaRepositorio.deleteAllInBatch();
        favoritoRepositorio.deleteAllInBatch();
        subastaRepositorio.deleteAllInBatch();
        objetoRepositorio.deleteAll();
        categoriaRepositorio.deleteAll();
        usuarioRepositorio.deleteAll();

        Rol rolVendedor = rolRepositorio.findByNombre(NombreRol.VENDEDOR).orElseThrow();
        Rol rolComprador = rolRepositorio.findByNombre(NombreRol.COMPRADOR).orElseThrow();

        Usuario vendedor = new Usuario(rolVendedor, "Vendedor Test", "vendedor@test.test",
                passwordEncoder.encode("Vestigia2026"));
        usuarioRepositorio.save(vendedor);
        Usuario comprador = new Usuario(rolComprador, "Comprador Test", "comprador@test.test",
                passwordEncoder.encode("Vestigia2026"));
        usuarioRepositorio.save(comprador);

        Categoria categoria = new Categoria("Monedas Landing");
        categoriaRepositorio.save(categoria);

        Objeto aprobado = new Objeto(vendedor, categoria, "Objeto aprobado", "Descripcion suficiente para la prueba.",
                "Siglo XX", co.edu.uts.vestigia.catalogo.modelo.EstadoConservacion.BUENO, 100000L);
        setEstado(aprobado, EstadoObjeto.APROBADO);
        objetoRepositorio.save(aprobado);

        Objeto pendiente = new Objeto(vendedor, categoria, "Objeto pendiente", "Descripcion suficiente para la prueba.",
                "Siglo XX", co.edu.uts.vestigia.catalogo.modelo.EstadoConservacion.BUENO, 100000L);
        setEstado(pendiente, EstadoObjeto.PENDIENTE_REVISION);
        objetoRepositorio.save(pendiente);

        // subasta en curso
        Subasta enCurso = new Subasta(aprobado, 100000L, 5000L,
                AHORA.minusSeconds(3600), AHORA.plusSeconds(3600), EstadoSubasta.ACTIVA);
        subastaRepositorio.save(enCurso);

        // subasta programada
        Subasta programada = new Subasta(aprobado, 100000L, 5000L,
                AHORA.plusSeconds(86400), AHORA.plusSeconds(172800), EstadoSubasta.PROGRAMADA);
        subastaRepositorio.save(programada);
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
    void landingResponde200SinSesionYContieneDestacadas() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Subastas destacadas")));
    }

    @Test
    void detalleRedirigeSinSesion() throws Exception {
        Long id = subastaRepositorio.findAll().get(0).getId();
        mockMvc.perform(get("/subastas/" + id))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void detalleResponde200ConSesion() throws Exception {
        Long id = subastaRepositorio.findAll().get(0).getId();
        mockMvc.perform(get("/subastas/" + id).with(user(principal())))
                .andExpect(status().isOk());
    }

    private UsuarioPrincipal principal() {
        Usuario u = new Usuario(new Rol(NombreRol.COMPRADOR, "Rol de prueba"),
                "Usuario de prueba", "comprador@vestigia.test", "hash");
        return new UsuarioPrincipal(u);
    }
}

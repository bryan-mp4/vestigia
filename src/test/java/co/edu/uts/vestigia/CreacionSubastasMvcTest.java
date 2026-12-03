package co.edu.uts.vestigia;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.modelo.EstadoConservacion;
import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.seguridad.ConfiguracionSeguridad;
import co.edu.uts.vestigia.seguridad.UsuarioDetailsService;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.subastas.controlador.AdminSubastasControlador;
import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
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
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = AdminSubastasControlador.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({ConfiguracionSeguridad.class, UsuarioDetailsService.class,
        co.edu.uts.vestigia.config.FormatoVista.class, CreacionSubastasMvcTest.RelojFijo.class})
class CreacionSubastasMvcTest {

    @TestConfiguration
    static class RelojFijo {
        @Bean
        @Primary
        Clock clock() {
            return Clock.fixed(Instant.parse("2026-12-03T15:00:00Z"), ZoneOffset.UTC);
        }
    }

    private static final ZoneId ZONA_COLOMBIA = ZoneId.of("America/Bogota");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private SubastaRepositorio subastaRepositorio;

    @MockitoBean
    private ObjetoRepositorio objetoRepositorio;

    @MockitoBean
    private PujaRepositorio pujaRepositorio;

    @MockitoBean
    private DictamenRepositorio dictamenRepositorio;

    @MockitoBean
    private UsuarioRepositorio usuarioRepositorio;

    @MockitoBean
    private RolRepositorio rolRepositorio;

    @MockitoBean
    private co.edu.uts.vestigia.subastas.repositorio.NotificacionRepositorio notificacionRepositorio;

    @Test
    void listadoDeSubastasMuestraBotonCrearSubasta() throws Exception {
        when(subastaRepositorio.findAllByOrderByCreadoEnDesc()).thenReturn(List.of());

        String html = mockMvc.perform(get("/admin/subastas").with(user(principal())))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("href=\"/admin/subastas/nueva\""),
                "El listado debe ofrecer el botón para crear una subasta");
        assertTrue(html.contains("Nueva subasta"));
    }

    @Test
    void adminPuedeCrearSubastaConUnSoloValorDeObjeto() throws Exception {
        Objeto objeto = objetoAprobado();
        when(objetoRepositorio.findById(1L)).thenReturn(Optional.of(objeto));
        when(subastaRepositorio.existsByObjeto_IdAndEstadoIn(1L,
                List.of(EstadoSubasta.PROGRAMADA, EstadoSubasta.ACTIVA))).thenReturn(false);
        when(dictamenRepositorio.findTopByObjeto_IdOrderByEmitidoEnDesc(1L))
                .thenReturn(Optional.of(dictamenFavorable(objeto)));

        LocalDateTime inicio = LocalDateTime.ofInstant(
                Instant.parse("2026-12-04T15:00:00Z"), ZONA_COLOMBIA);
        LocalDateTime fin = LocalDateTime.ofInstant(
                Instant.parse("2026-12-07T15:00:00Z"), ZONA_COLOMBIA);

        mockMvc.perform(post("/admin/subastas")
                        .with(user(principal()))
                        .with(csrf())
                        .param("objetoId", "1")
                        .param("precioBaseCop", "320000")
                        .param("incrementoMinimoCop", "5000")
                        .param("inicio", inicio.toString())
                        .param("fin", fin.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/subastas"));

        ArgumentCaptor<Subasta> captor = ArgumentCaptor.forClass(Subasta.class);
        verify(subastaRepositorio).save(captor.capture());
        Subasta guardada = captor.getValue();
        assertEquals("Moneda de prueba", guardada.getObjeto().getNombre());
        assertEquals(EstadoSubasta.PROGRAMADA, guardada.getEstado());
        assertEquals(320000L, guardada.getPrecioBaseCop());
        assertEquals(5000L, guardada.getIncrementoMinimoCop());
        assertEquals(Instant.parse("2026-12-04T15:00:00Z"), guardada.getFechaInicio());
        assertEquals(Instant.parse("2026-12-07T15:00:00Z"), guardada.getFechaFin());
    }

    @Test
    void rechazaSubastaConFinAnteriorAlInicio() throws Exception {
        Objeto objeto = objetoAprobado();
        when(objetoRepositorio.findById(1L)).thenReturn(Optional.of(objeto));
        when(subastaRepositorio.existsByObjeto_IdAndEstadoIn(1L,
                List.of(EstadoSubasta.PROGRAMADA, EstadoSubasta.ACTIVA))).thenReturn(false);
        when(dictamenRepositorio.findTopByObjeto_IdOrderByEmitidoEnDesc(1L))
                .thenReturn(Optional.of(dictamenFavorable(objeto)));

        LocalDateTime inicio = LocalDateTime.ofInstant(
                Instant.parse("2026-12-07T15:00:00Z"), ZONA_COLOMBIA);
        LocalDateTime fin = LocalDateTime.ofInstant(
                Instant.parse("2026-12-04T15:00:00Z"), ZONA_COLOMBIA);

        mockMvc.perform(post("/admin/subastas")
                        .with(user(principal()))
                        .with(csrf())
                        .param("objetoId", "1")
                        .param("precioBaseCop", "320000")
                        .param("incrementoMinimoCop", "5000")
                        .param("inicio", inicio.toString())
                        .param("fin", fin.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/subasta-formulario"));

        verify(subastaRepositorio, never()).save(any(Subasta.class));
    }

    @Test
    void rechazaSubastaDeObjetoNoAprobado() throws Exception {
        Objeto pendiente = new Objeto(
                new Usuario(new Rol(NombreRol.VENDEDOR, "Vendedor"), "Vendedor",
                        "vendedor@vestigia.test", passwordEncoder.encode("Vestigia2026")),
                new Categoria("Monedas"), "Moneda pendiente",
                "Descripción de la moneda pendiente", "1767", EstadoConservacion.BUENO, 320000L);
        when(objetoRepositorio.findById(2L)).thenReturn(Optional.of(pendiente));

        mockMvc.perform(post("/admin/subastas")
                        .with(user(principal()))
                        .with(csrf())
                        .param("objetoId", "2")
                        .param("precioBaseCop", "320000")
                        .param("incrementoMinimoCop", "5000")
                        .param("inicio", "2026-12-04T10:00")
                        .param("fin", "2026-12-07T10:00"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/subasta-formulario"));

        verify(subastaRepositorio, never()).save(any(Subasta.class));
    }

    @Test
    void rechazaSubastaDeObjetoConSubastaVigente() throws Exception {
        Objeto objeto = objetoAprobado();
        when(objetoRepositorio.findById(1L)).thenReturn(Optional.of(objeto));
        when(subastaRepositorio.existsByObjeto_IdAndEstadoIn(1L,
                List.of(EstadoSubasta.PROGRAMADA, EstadoSubasta.ACTIVA))).thenReturn(true);

        mockMvc.perform(post("/admin/subastas")
                        .with(user(principal()))
                        .with(csrf())
                        .param("objetoId", "1")
                        .param("precioBaseCop", "320000")
                        .param("incrementoMinimoCop", "5000")
                        .param("inicio", "2026-12-04T10:00")
                        .param("fin", "2026-12-07T10:00"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/subasta-formulario"));

        verify(subastaRepositorio, never()).save(any(Subasta.class));
    }

    @Test
    void noPermiteEditarSubastaActiva() throws Exception {
        Subasta activa = new Subasta(objetoAprobado(), 320000L, 5000L,
                Instant.parse("2026-12-01T15:00:00Z"), Instant.parse("2026-12-10T15:00:00Z"),
                EstadoSubasta.ACTIVA);
        when(subastaRepositorio.findById(5L)).thenReturn(Optional.of(activa));

        mockMvc.perform(get("/admin/subastas/5/editar").with(user(principal())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/subastas"));
    }

    @Test
    void compradorNoPuedeCrearSubasta() throws Exception {
        mockMvc.perform(post("/admin/subastas")
                        .with(user(principal(NombreRol.COMPRADOR)))
                        .with(csrf())
                        .param("objetoId", "1"))
                .andExpect(status().isForbidden());

        verify(subastaRepositorio, never()).save(any(Subasta.class));
    }

    private Objeto objetoAprobado() {
        Usuario vendedor = new Usuario(new Rol(NombreRol.VENDEDOR, "Vendedor"), "Vendedor",
                "vendedor@vestigia.test", passwordEncoder.encode("Vestigia2026"));
        Categoria categoria = new Categoria("Monedas");
        Objeto objeto = new Objeto(vendedor, categoria, "Moneda de prueba",
                "Descripción de la moneda de prueba", "1767", EstadoConservacion.BUENO, 320000L);
        objeto.aprobar();
        return objeto;
    }

    private Dictamen dictamenFavorable(Objeto objeto) {
        Usuario tasador = new Usuario(new Rol(NombreRol.TASADOR, "Tasador"), "Tasador",
                "tasador@vestigia.test", passwordEncoder.encode("Vestigia2026"));
        return new Dictamen(objeto, tasador, ResultadoDictamen.AUTENTICO,
                "Dictamen de autenticidad favorable para la pieza de demostración del test.", 320000L);
    }

    private UsuarioPrincipal principal() {
        return principal(NombreRol.ADMINISTRADOR);
    }

    private UsuarioPrincipal principal(NombreRol rol) {
        Usuario usuario = new Usuario(new Rol(rol, "Rol de prueba"), "Usuario de prueba",
                rol.name().toLowerCase() + "@vestigia.test", passwordEncoder.encode("Vestigia2026"));
        return new UsuarioPrincipal(usuario);
    }
}

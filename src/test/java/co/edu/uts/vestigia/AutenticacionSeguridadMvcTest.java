package co.edu.uts.vestigia;

import co.edu.uts.vestigia.config.ConfiguracionAplicacion;
import co.edu.uts.vestigia.config.controlador.InicioControlador;
import co.edu.uts.vestigia.seguridad.ConfiguracionSeguridad;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.seguridad.UsuarioDetailsService;
import co.edu.uts.vestigia.seguridad.controlador.AccesoDenegadoControlador;
import co.edu.uts.vestigia.seguridad.controlador.AutenticacionControlador;
import co.edu.uts.vestigia.seguridad.controlador.InicioRolControlador;
import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.usuarios.modelo.Rol;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.RolRepositorio;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

@WebMvcTest(controllers = {
        InicioControlador.class,
        AutenticacionControlador.class,
        InicioRolControlador.class,
        AccesoDenegadoControlador.class
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({ConfiguracionSeguridad.class, UsuarioDetailsService.class, ConfiguracionAplicacion.class})
class AutenticacionSeguridadMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UsuarioRepositorio usuarioRepositorio;

    @MockitoBean
    private RolRepositorio rolRepositorio;

    @MockitoBean
    private co.edu.uts.vestigia.subastas.repositorio.NotificacionRepositorio notificacionRepositorio;

    @MockitoBean
    private co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio subastaRepositorio;

    @MockitoBean
    private co.edu.uts.vestigia.subastas.repositorio.PujaRepositorio pujaRepositorio;

    @MockitoBean
    private co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio objetoRepositorio;

    @MockitoBean
    private co.edu.uts.vestigia.catalogo.repositorio.CategoriaRepositorio categoriaRepositorio;

    @Test
    void registroValidoGuardaCorreoCanonicoYHashBCrypt() throws Exception {
        when(usuarioRepositorio.findByCorreoIgnoreCase("vendedora@vestigia.test"))
                .thenReturn(Optional.empty());
        when(rolRepositorio.findByNombre(NombreRol.VENDEDOR))
                .thenReturn(Optional.of(rol(NombreRol.VENDEDOR)));

        mockMvc.perform(post("/registro")
                        .with(csrf())
                        .param("nombre", "Vendedora de prueba")
                        .param("correo", "Vendedora@Vestigia.Test")
                        .param("contrasena", "ClaveSegura2026")
                        .param("rol", "VENDEDOR"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        var usuarioCaptor = org.mockito.ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepositorio).saveAndFlush(usuarioCaptor.capture());
        Usuario guardado = usuarioCaptor.getValue();
        assertEquals("vendedora@vestigia.test", guardado.getCorreo());
        assertTrue(guardado.isActivo());
        assertTrue(passwordEncoder.matches("ClaveSegura2026", guardado.getPasswordHash()));
        assertFalse(guardado.getPasswordHash().equals("ClaveSegura2026"));
    }

    @Test
    void registroRechazaCorreoDuplicadoSinDistinguirMayusculas() throws Exception {
        when(usuarioRepositorio.findByCorreoIgnoreCase("comprador@vestigia.test"))
                .thenReturn(Optional.of(usuario(NombreRol.COMPRADOR,
                        "comprador@vestigia.test", "ClaveSegura2026", true)));

        mockMvc.perform(post("/registro")
                        .with(csrf())
                        .param("nombre", "Otra persona")
                        .param("correo", "COMPRADOR@VESTIGIA.TEST")
                        .param("contrasena", "ClaveSegura2026")
                        .param("rol", "COMPRADOR"))
                .andExpect(status().isOk())
                .andExpect(view().name("seguridad/registro"));

        verify(usuarioRepositorio, never()).saveAndFlush(any(Usuario.class));
    }

    @Test
    void registroRechazaContrasenaDebil() throws Exception {
        mockMvc.perform(post("/registro")
                        .with(csrf())
                        .param("nombre", "Comprador")
                        .param("correo", "nuevo@vestigia.test")
                        .param("contrasena", "debil")
                        .param("rol", "COMPRADOR"))
                .andExpect(status().isOk())
                .andExpect(view().name("seguridad/registro"));

        verify(usuarioRepositorio, never()).saveAndFlush(any(Usuario.class));
    }

    @Test
    void registroRechazaElRolAdministradorEnviadoManualmente() throws Exception {
        mockMvc.perform(post("/registro")
                        .with(csrf())
                        .param("nombre", "Intento")
                        .param("correo", "intento@vestigia.test")
                        .param("contrasena", "ClaveSegura2026")
                        .param("rol", "ADMINISTRADOR"))
                .andExpect(status().isOk())
                .andExpect(view().name("seguridad/registro"));

        verify(usuarioRepositorio, never()).saveAndFlush(any(Usuario.class));
    }

    @Test
    void loginValidoRedirigeAlInicioDelRol() throws Exception {
        Map<NombreRol, String> destinos = Map.of(
                NombreRol.ADMINISTRADOR, "/admin/inicio",
                NombreRol.VENDEDOR, "/vendedor/inicio",
                NombreRol.COMPRADOR, "/comprador/inicio",
                NombreRol.TASADOR, "/tasador/inicio",
                NombreRol.MODERADOR, "/moderador/inicio"
        );

        for (Map.Entry<NombreRol, String> destino : destinos.entrySet()) {
            String correo = destino.getKey().name().toLowerCase() + "@vestigia.test";
            when(usuarioRepositorio.findByCorreoIgnoreCase(correo))
                    .thenReturn(Optional.of(usuario(destino.getKey(), correo, "ClaveSegura2026", true)));
            mockMvc.perform(post("/login")
                            .with(csrf())
                            .param("username", correo)
                            .param("password", "ClaveSegura2026"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl(destino.getValue()));
        }
    }

    @Test
    void loginIncorrectoUsaMensajeGenerico() throws Exception {
        when(usuarioRepositorio.findByCorreoIgnoreCase("noexiste@vestigia.test"))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "noexiste@vestigia.test")
                        .param("password", "incorrecta"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));

        MvcResult resultado = mockMvc.perform(get("/login").param("error", ""))
                .andExpect(status().isOk())
                .andReturn();
        assertTrue(resultado.getResponse().getContentAsString()
                .contains("Correo o contraseña incorrectos"));
    }

    @Test
    void cuentaDesactivadaNoAutenticaYConservaRespuestaGenerica() throws Exception {
        when(usuarioRepositorio.findByCorreoIgnoreCase("inactivo@vestigia.test"))
                .thenReturn(Optional.of(usuario(NombreRol.COMPRADOR,
                        "inactivo@vestigia.test", "ClaveSegura2026", false)));

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "inactivo@vestigia.test")
                        .param("password", "ClaveSegura2026"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));

        MvcResult resultado = mockMvc.perform(get("/login").param("error", ""))
                .andExpect(status().isOk())
                .andReturn();
        String html = resultado.getResponse().getContentAsString();
        assertTrue(html.contains("Correo o contraseña incorrectos"));
        assertTrue(html.contains("Las cuentas desactivadas no pueden iniciar sesión"));
    }

    @Test
    void compradorRecibe403AlAbrirAdmin() throws Exception {
        // El contenido de la página se verifica en pagina403RenderizaConElLayoutVestigia
        // y en SeguridadRutasMvcTest.pagina403TieneDisenoVestigia (error dispatch).
        mockMvc.perform(get("/admin/usuarios").with(user(principal(NombreRol.COMPRADOR))))
                .andExpect(status().isForbidden());
    }

    @Test
    void usuarioAnonimoEsRedirigidoAlLoginEnRutaPrivada() throws Exception {
        mockMvc.perform(get("/comprador/inicio"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void pagina403RenderizaConElLayoutVestigia() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/403")
                        .with(user(principal(NombreRol.COMPRADOR))))
                .andExpect(status().isForbidden())
                .andExpect(view().name("seguridad/403"))
                .andReturn();
        assertTrue(resultado.getResponse().getContentAsString().contains("Acceso denegado"));
    }

    @Test
    void menuMuestraSoloOpcionesDeCadaRol() throws Exception {
        Map<String, List<String>> opcionesPorRol = Map.of(
                "ADMINISTRADOR", List.of("/admin/usuarios", "/admin/categorias", "/admin/subastas"),
                "VENDEDOR", List.of("/vendedor/objetos", "/vendedor/objetos/nuevo", "/disputas"),
                "COMPRADOR", List.of("/comprador/favoritos", "/comprador/avisos", "/disputas"),
                "TASADOR", List.of("/tasador/objetos"),
                "MODERADOR", List.of("/moderador/publicaciones", "/moderador/disputas")
        );

        for (Map.Entry<String, List<String>> rol : opcionesPorRol.entrySet()) {
            MvcResult resultado = mockMvc.perform(get("/")
                            .with(user(principal(NombreRol.valueOf(rol.getKey())))))
                    .andExpect(status().isOk())
                    .andReturn();
            String html = resultado.getResponse().getContentAsString();
            assertTrue(html.contains("Usuario de prueba"));
            assertTrue(html.contains(rol.getValue().get(0)),
                    "El menú debe incluir accesos de " + rol.getKey());
            assertTrue(html.contains(">" + rol.getKey().charAt(0)
                    + rol.getKey().substring(1).toLowerCase() + "</span>"),
                    "Debe mostrar la insignia del rol " + rol.getKey());

            for (Map.Entry<String, List<String>> otroRol : opcionesPorRol.entrySet()) {
                if (!rol.getKey().equals(otroRol.getKey())) {
                    for (String ruta : otroRol.getValue()) {
                        if ("/disputas".equals(ruta)) {
                            continue;
                        }
                        assertFalse(html.contains("href=\"" + ruta + "\""),
                                rol.getKey() + " no debe ver " + ruta);
                    }
                }
            }
        }
    }

    @Test
    void cadaRolTieneInicioProtegidoConAccesosRapidos() throws Exception {
        Map<String, List<String>> inicioPorRol = Map.of(
                "ADMINISTRADOR", List.of("/admin/inicio", "Administración", "Crear subasta"),
                "VENDEDOR", List.of("/vendedor/inicio", "Espacio del Vendedor", "Mis publicaciones"),
                "COMPRADOR", List.of("/comprador/inicio", "Espacio del Comprador", "Favoritos"),
                "TASADOR", List.of("/tasador/inicio", "Espacio del Tasador", "Objetos por verificar"),
                "MODERADOR", List.of("/moderador/inicio", "Espacio del Moderador", "Publicaciones pendientes")
        );

        for (Map.Entry<String, List<String>> inicio : inicioPorRol.entrySet()) {
            MvcResult resultado = mockMvc.perform(get(inicio.getValue().get(0))
                            .with(user(principal(NombreRol.valueOf(inicio.getKey())))))
                    .andExpect(status().isOk())
                    .andReturn();
            String html = resultado.getResponse().getContentAsString();
            assertTrue(html.contains(inicio.getValue().get(1)));
            assertTrue(html.contains(inicio.getValue().get(2)));
        }
    }

    @Test
    void accesosRapidosDelPanelApuntanARutasReales() throws Exception {
        MvcResult admin = mockMvc.perform(get("/admin/inicio").with(user(principal(NombreRol.ADMINISTRADOR))))
                .andExpect(status().isOk()).andReturn();
        assertTrue(admin.getResponse().getContentAsString().contains("href=\"/admin/subastas/nueva\""),
                "El panel del administrador debe enlazar la creación de subastas");

        MvcResult vendedor = mockMvc.perform(get("/vendedor/inicio").with(user(principal(NombreRol.VENDEDOR))))
                .andExpect(status().isOk()).andReturn();
        String htmlVendedor = vendedor.getResponse().getContentAsString();
        assertTrue(htmlVendedor.contains("href=\"/vendedor/objetos\""),
                "El panel del vendedor debe enlazar Mis publicaciones con la ruta real");
        assertFalse(htmlVendedor.contains("href=\"/vendedor/publicaciones\""),
                "No debe quedar la ruta inexistente /vendedor/publicaciones");
        assertTrue(htmlVendedor.contains("href=\"/disputas\""),
                "Las disputas del vendedor deben enlazar la ruta real /disputas");
        assertFalse(htmlVendedor.contains("href=\"/vendedor/disputas\""),
                "No debe quedar la ruta inexistente /vendedor/disputas");

        MvcResult comprador = mockMvc.perform(get("/comprador/inicio").with(user(principal(NombreRol.COMPRADOR))))
                .andExpect(status().isOk()).andReturn();
        String htmlComprador = comprador.getResponse().getContentAsString();
        assertTrue(htmlComprador.contains("href=\"/disputas\""),
                "Las disputas del comprador deben enlazar la ruta real /disputas");
        assertFalse(htmlComprador.contains("href=\"/comprador/disputas\""),
                "No debe quedar la ruta inexistente /comprador/disputas");
    }

    @Test
    void logoutRequierePostConCsrfYRedirigeAlLogin() throws Exception {
        mockMvc.perform(post("/logout").with(user(principal(NombreRol.COMPRADOR))))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/logout").with(user(principal(NombreRol.COMPRADOR))).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }

    private Usuario usuario(NombreRol nombreRol, String correo, String contrasena, boolean activo) {
        Usuario usuario = new Usuario(rol(nombreRol), "Usuario de prueba",
                correo, passwordEncoder.encode(contrasena));
        if (!activo) {
            usuario.desactivar();
        }
        return usuario;
    }

    private Rol rol(NombreRol nombreRol) {
        return new Rol(nombreRol, "Rol de prueba");
    }

    private UsuarioPrincipal principal(NombreRol nombreRol) {
        return new UsuarioPrincipal(usuario(nombreRol,
                nombreRol.name().toLowerCase() + "@vestigia.test", "ClaveSegura2026", true));
    }
}

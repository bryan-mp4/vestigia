package co.edu.uts.vestigia;

import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.usuarios.modelo.Rol;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SeguridadRutasMvcTest {

    private static final Set<NombreRol> TODOS = EnumSet.allOf(NombreRol.class);

    @Autowired
    private MockMvc mockMvc;

    static Stream<Ruta> rutasProtegidas() {
        return Stream.of(
                new Ruta("/admin/inicio", EnumSet.of(NombreRol.ADMINISTRADOR)),
                new Ruta("/admin/usuarios", EnumSet.of(NombreRol.ADMINISTRADOR)),
                new Ruta("/admin/usuarios/nuevo", EnumSet.of(NombreRol.ADMINISTRADOR)),
                new Ruta("/admin/categorias", EnumSet.of(NombreRol.ADMINISTRADOR)),
                new Ruta("/admin/subastas", EnumSet.of(NombreRol.ADMINISTRADOR)),
                new Ruta("/admin/subastas/nueva", EnumSet.of(NombreRol.ADMINISTRADOR)),
                new Ruta("/admin/subastas/999999/editar", EnumSet.of(NombreRol.ADMINISTRADOR)),
                new Ruta("/vendedor/inicio", EnumSet.of(NombreRol.VENDEDOR)),
                new Ruta("/vendedor/objetos", EnumSet.of(NombreRol.VENDEDOR)),
                new Ruta("/vendedor/objetos/nuevo", EnumSet.of(NombreRol.VENDEDOR)),
                new Ruta("/vendedor/objetos/999999/editar", EnumSet.of(NombreRol.VENDEDOR)),
                new Ruta("/comprador/inicio", EnumSet.of(NombreRol.COMPRADOR)),
                new Ruta("/comprador/favoritos", EnumSet.of(NombreRol.COMPRADOR)),
                new Ruta("/comprador/siguiendo", EnumSet.of(NombreRol.COMPRADOR)),
                new Ruta("/comprador/avisos", EnumSet.of(NombreRol.COMPRADOR)),
                new Ruta("/tasador/inicio", EnumSet.of(NombreRol.TASADOR)),
                new Ruta("/tasador/objetos", EnumSet.of(NombreRol.TASADOR)),
                new Ruta("/tasador/objetos/999999", EnumSet.of(NombreRol.TASADOR)),
                new Ruta("/moderador/inicio", EnumSet.of(NombreRol.MODERADOR)),
                new Ruta("/moderador/publicaciones", EnumSet.of(NombreRol.MODERADOR)),
                new Ruta("/moderador/publicaciones/999999", EnumSet.of(NombreRol.MODERADOR)),
                new Ruta("/moderador/disputas", EnumSet.of(NombreRol.MODERADOR)),
                new Ruta("/moderador/disputas/999999", EnumSet.of(NombreRol.MODERADOR)),
                new Ruta("/disputas", EnumSet.of(NombreRol.COMPRADOR, NombreRol.VENDEDOR)),
                new Ruta("/disputas/nueva?subasta=999999", EnumSet.of(NombreRol.COMPRADOR, NombreRol.VENDEDOR)),
                new Ruta("/disputas/999999", EnumSet.of(NombreRol.COMPRADOR, NombreRol.VENDEDOR)),
                new Ruta("/catalogo", TODOS),
                new Ruta("/catalogo/999999", TODOS),
                new Ruta("/subastas/999999", TODOS)
        );
    }

    @ParameterizedTest(name = "{0} redirige al login sin sesión")
    @MethodSource("rutasProtegidas")
    void rutaProtegidaRedirigeAlLoginSinSesion(Ruta ruta) throws Exception {
        mockMvc.perform(get(ruta.ruta()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @ParameterizedTest(name = "{0} solo admite {1}")
    @MethodSource("rutasProtegidas")
    void rutaProtegidaSoloAdmiteLosRolesIndicados(Ruta ruta) throws Exception {
        for (NombreRol rol : NombreRol.values()) {
            MvcResult resultado = mockMvc.perform(get(ruta.ruta()).with(user(principal(rol))))
                    .andReturn();
            int estado = resultado.getResponse().getStatus();
            if (ruta.rolesPermitidos().contains(rol)) {
                assertNotEquals(403, estado,
                        rol + " debería poder abrir " + ruta.ruta() + " pero recibió 403");
            } else {
                assertEquals(403, estado,
                        rol + " no debería poder abrir " + ruta.ruta() + " (estado " + estado + ")");
            }
        }
    }

    @Test
    void imagenesNoExigenSesionParaPoderVerseEnCatalogoYPortada() throws Exception {
        mockMvc.perform(get("/imagenes/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cabecerasDeSeguridadEstanActivas() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Referrer-Policy", "no-referrer"))
                .andExpect(header().string("Permissions-Policy",
                        "geolocation=(), microphone=(), camera=()"));
    }

    @Test
    void formulariosDeAccesoIncluyenTokenCsrf() throws Exception {
        assertTrue(mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString().contains("_csrf"));
        assertTrue(mockMvc.perform(get("/registro"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString().contains("_csrf"));
    }

    @Test
    void postSinTokenCsrfEsRechazado() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "comprador@vestigia.test")
                        .param("password", "Vestigia2026"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/registro")
                        .param("nombre", "Sin token")
                        .param("correo", "sintoken@vestigia.test")
                        .param("contrasena", "ClaveSegura2026")
                        .param("rol", "COMPRADOR"))
                .andExpect(status().isForbidden());
    }

    @Test
    void postConTokenCsrfNoEsRechazadoPorCsrf() throws Exception {
        mockMvc.perform(post("/registro")
                        .with(csrf())
                        .param("nombre", "")
                        .param("correo", "correo-invalido")
                        .param("contrasena", "corta")
                        .param("rol", "COMPRADOR"))
                .andExpect(status().isOk());
    }

    @Test
    void pagina404TieneDisenoVestigia() throws Exception {
        mockMvc.perform(get("/error")
                        .accept(MediaType.TEXT_HTML)
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 404)
                        .requestAttr(RequestDispatcher.ERROR_REQUEST_URI, "/ruta-inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Página no encontrada")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Vestigia")));
    }

    @Test
    void pagina403TieneDisenoVestigia() throws Exception {
        mockMvc.perform(get("/error")
                        .accept(MediaType.TEXT_HTML)
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 403)
                        .requestAttr(RequestDispatcher.ERROR_REQUEST_URI, "/admin/usuarios"))
                .andExpect(status().isForbidden())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Acceso denegado")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Vestigia")));
    }

    @Test
    void pagina500TieneDisenoVestigiaYSinStackTrace() throws Exception {
        String html = mockMvc.perform(get("/error")
                        .accept(MediaType.TEXT_HTML)
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 500)
                        .requestAttr(RequestDispatcher.ERROR_REQUEST_URI, "/falla"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Algo salió mal")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Vestigia")))
                .andReturn().getResponse().getContentAsString();
        assertTrue(!html.contains("Exception") && !html.contains("at co.edu.uts.vestigia"),
                "La página 500 no debe exponer trazas ni nombres de excepciones");
    }

    private UsuarioPrincipal principal(NombreRol rol) {
        Rol rolEntidad = new Rol(rol, "Rol de prueba");
        Usuario usuario = new Usuario(rolEntidad, "Usuario de prueba",
                rol.name().toLowerCase() + "@vestigia.test", "hash-de-prueba");
        return new UsuarioPrincipal(usuario);
    }

    record Ruta(String ruta, Set<NombreRol> rolesPermitidos) {
        @Override
        public String toString() {
            return ruta;
        }
    }
}

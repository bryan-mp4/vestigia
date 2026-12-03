package co.edu.uts.vestigia.catalogo.controlador;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.modelo.EstadoConservacion;
import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.ImagenObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.ImagenObjetoRepositorio;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.usuarios.modelo.Rol;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ImagenObjetoControladorTest {

    @TempDir
    Path directorioSubidas;

    private ImagenObjetoRepositorio imagenRepositorio;
    private ImagenObjetoControlador controlador;

    @BeforeEach
    void preparar() {
        imagenRepositorio = mock(ImagenObjetoRepositorio.class);
        controlador = new ImagenObjetoControlador(imagenRepositorio, mock(UsuarioRepositorio.class));
        ReflectionTestUtils.setField(controlador, "uploadsDir", directorioSubidas.toString());
    }

    @Test
    void imagenDeObjetoAprobadoEsVisibleSinSesion() throws IOException {
        ImagenObjeto imagen = imagenDe(EstadoObjeto.APROBADO);
        when(imagenRepositorio.findById(1L)).thenReturn(Optional.of(imagen));

        ResponseEntity<?> respuesta = controlador.servirImagen(1L, null);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
    }

    @Test
    void imagenDeObjetoAprobadoEsVisibleParaComprador() throws IOException {
        ImagenObjeto imagen = imagenDe(EstadoObjeto.APROBADO);
        when(imagenRepositorio.findById(1L)).thenReturn(Optional.of(imagen));

        Usuario comprador = new Usuario(new Rol(NombreRol.COMPRADOR, "Comprador"), "Comprador",
                "comprador@vestigia.test", "hash-de-prueba");
        ResponseEntity<?> respuesta = controlador.servirImagen(1L, new UsuarioPrincipal(comprador));

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
    }

    @Test
    void imagenDeObjetoPendienteNoEsVisibleSinSesion() throws IOException {
        ImagenObjeto imagen = imagenDe(EstadoObjeto.PENDIENTE_REVISION);
        when(imagenRepositorio.findById(1L)).thenReturn(Optional.of(imagen));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controlador.servirImagen(1L, null));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }

    private ImagenObjeto imagenDe(EstadoObjeto estado) throws IOException {
        Path archivo = directorioSubidas.resolve("objetos/foto.png");
        Files.createDirectories(archivo.getParent());
        Files.write(archivo, new byte[]{(byte) 0x89, 'P', 'N', 'G'});

        ImagenObjeto imagen = new ImagenObjeto("objetos/foto.png", "foto.png",
                "image/png", 4L, (short) 1);
        Objeto objeto = new Objeto(vendedor(), new Categoria("Monedas"), "Moneda de prueba",
                "Descripción de la moneda de prueba", "1767", EstadoConservacion.BUENO, 320000L);
        if (estado == EstadoObjeto.APROBADO) {
            objeto.aprobar();
        }
        objeto.agregarImagen(imagen);
        return imagen;
    }

    private Usuario vendedor() {
        return new Usuario(new Rol(NombreRol.VENDEDOR, "Vendedor"), "Vendedor",
                "vendedor@vestigia.test", "hash-de-prueba");
    }
}

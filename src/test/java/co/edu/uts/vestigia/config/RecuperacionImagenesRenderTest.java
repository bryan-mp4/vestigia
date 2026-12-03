package co.edu.uts.vestigia.config;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.modelo.ImagenObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.ImagenObjetoRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RecuperacionImagenesRenderTest {

    @TempDir
    Path directorioTemporal;

    @Test
    void regeneraPlaceholderAusenteEnLaMismaRuta() throws Exception {
        ImagenObjetoRepositorio repositorio = mock(ImagenObjetoRepositorio.class);
        ImagenObjeto imagen = mock(ImagenObjeto.class);
        Objeto objeto = mock(Objeto.class);
        Categoria categoria = mock(Categoria.class);
        when(repositorio.findAll()).thenReturn(List.of(imagen));
        when(imagen.getRutaRelativa()).thenReturn("objetos/imagen-perdida.png");
        when(imagen.getTipoMime()).thenReturn("image/png");
        when(imagen.getObjeto()).thenReturn(objeto);
        when(objeto.getCategoria()).thenReturn(categoria);
        when(categoria.getNombre()).thenReturn("Monedas");

        new RecuperacionImagenesRender(repositorio, directorioTemporal.toString()).run();

        Path recuperada = directorioTemporal.resolve("objetos/imagen-perdida.png");
        BufferedImage placeholder = ImageIO.read(recuperada.toFile());
        assertTrue(Files.exists(recuperada));
        assertNotNull(placeholder);
        assertEquals(1200, placeholder.getWidth());
    }
}

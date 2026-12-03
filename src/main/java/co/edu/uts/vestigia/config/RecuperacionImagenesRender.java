package co.edu.uts.vestigia.config;

import co.edu.uts.vestigia.catalogo.modelo.ImagenObjeto;
import co.edu.uts.vestigia.catalogo.repositorio.ImagenObjetoRepositorio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

@Component
@Profile("render")
@Order(3)
public class RecuperacionImagenesRender implements CommandLineRunner {

    private final ImagenObjetoRepositorio imagenObjetoRepositorio;
    private final String uploadsDir;

    public RecuperacionImagenesRender(ImagenObjetoRepositorio imagenObjetoRepositorio,
                                      @Value("${vestigia.uploads.dir:./uploads}") String uploadsDir) {
        this.imagenObjetoRepositorio = imagenObjetoRepositorio;
        this.uploadsDir = uploadsDir;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Path base = Paths.get(uploadsDir).toAbsolutePath().normalize();
        Set<Path> procesadas = new HashSet<>();
        for (ImagenObjeto imagen : imagenObjetoRepositorio.findAll()) {
            Path destino = base.resolve(imagen.getRutaRelativa()).normalize();
            if (!destino.startsWith(base)) {
                throw new IllegalStateException("La ruta de imagen almacenada sale del directorio de cargas.");
            }
            if (Files.exists(destino) || !procesadas.add(destino)) {
                continue;
            }
            try {
                GeneradorImagenPlaceholder.escribir(destino,
                        imagen.getObjeto().getCategoria().getNombre(), imagen.getTipoMime());
            } catch (IOException exception) {
                throw new IllegalStateException("No se pudo regenerar la imagen " + imagen.getRutaRelativa(), exception);
            }
        }
    }
}

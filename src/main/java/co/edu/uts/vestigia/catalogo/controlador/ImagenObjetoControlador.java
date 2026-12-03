package co.edu.uts.vestigia.catalogo.controlador;

import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.ImagenObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.ImagenObjetoRepositorio;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
public class ImagenObjetoControlador {

    @Value("${vestigia.uploads.dir:./uploads}")
    private String uploadsDir;

    private final ImagenObjetoRepositorio imagenObjetoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public ImagenObjetoControlador(ImagenObjetoRepositorio imagenObjetoRepositorio,
                                   UsuarioRepositorio usuarioRepositorio) {
        this.imagenObjetoRepositorio = imagenObjetoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @GetMapping("/imagenes/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<Resource> servirImagen(@PathVariable Long id,
                                                 @AuthenticationPrincipal UsuarioPrincipal principal) {
        ImagenObjeto imagen = imagenObjetoRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Objeto objeto = imagen.getObjeto();

        boolean permitido = objeto.getEstado() == EstadoObjeto.APROBADO;
        if (!permitido && principal != null) {
            String rol = principal.getNombreRol();
            if ("ADMINISTRADOR".equals(rol) || "MODERADOR".equals(rol) || "TASADOR".equals(rol)) {
                permitido = true;
            } else {
                Usuario vendedor = usuarioRepositorio.findByCorreoIgnoreCase(principal.getUsername()).orElse(null);
                if (vendedor != null && objeto.getVendedor().getId().equals(vendedor.getId())) {
                    permitido = true;
                }
            }
        }
        if (!permitido) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        Path ruta = Paths.get(uploadsDir).resolve(imagen.getRutaRelativa()).normalize();
        Path base = Paths.get(uploadsDir).normalize();
        if (!ruta.startsWith(base) || !Files.exists(ruta)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        try {
            Resource resource = new UrlResource(ruta.toUri());
            MediaType mediaType = MediaType.parseMediaType(imagen.getTipoMime());
            return ResponseEntity.ok().contentType(mediaType).body(resource);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}

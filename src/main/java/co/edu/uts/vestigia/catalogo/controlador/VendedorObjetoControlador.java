package co.edu.uts.vestigia.catalogo.controlador;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.CategoriaRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ImagenObjetoRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.RevisionPublicacionRepositorio;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Controller
@RequestMapping("/vendedor/objetos")
public class VendedorObjetoControlador {

    private static final long TAMANO_MAXIMO_BYTES = 5L * 1024 * 1024;
    private static final Set<String> TIPOS_PERMITIDOS = Set.of("image/jpeg", "image/png");

    @Value("${vestigia.uploads.dir:./uploads}")
    private String uploadsDir;

    private final ObjetoRepositorio objetoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final ImagenObjetoRepositorio imagenObjetoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final RevisionPublicacionRepositorio revisionRepositorio;

    public VendedorObjetoControlador(ObjetoRepositorio objetoRepositorio,
                                     CategoriaRepositorio categoriaRepositorio,
                                     ImagenObjetoRepositorio imagenObjetoRepositorio,
                                     UsuarioRepositorio usuarioRepositorio,
                                     RevisionPublicacionRepositorio revisionRepositorio) {
        this.objetoRepositorio = objetoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.imagenObjetoRepositorio = imagenObjetoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.revisionRepositorio = revisionRepositorio;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String listar(@AuthenticationPrincipal UsuarioPrincipal principal, Model model) {
        Usuario vendedor = cargarVendedor(principal);
        var objetos = objetoRepositorio.findByVendedor_IdOrderByCreadoEnDesc(vendedor.getId());
        java.util.Map<Long, String> comentarios = new java.util.HashMap<>();
        for (var revision : revisionRepositorio
                .findByObjeto_Vendedor_IdOrderByDecididaEnDesc(vendedor.getId())) {
            if (revision.getComentario() != null) {
                comentarios.putIfAbsent(revision.getObjeto().getId(), revision.getComentario());
            }
        }
        model.addAttribute("objetos", objetos);
        model.addAttribute("comentarios", comentarios);
        return "catalogo/vendedor-objetos";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        if (!model.containsAttribute("formulario")) {
            model.addAttribute("formulario", new ObjetoFormulario());
        }
        model.addAttribute("categorias", categoriaRepositorio.findByActivaTrueOrderByNombreAsc());
        model.addAttribute("edicion", false);
        return "catalogo/vendedor-objeto-formulario";
    }

    @PostMapping
    @Transactional
    public String crear(@Valid @ModelAttribute("formulario") ObjetoFormulario formulario,
                        BindingResult errores,
                        @RequestParam(name = "imagenes", required = false) MultipartFile[] imagenes,
                        @AuthenticationPrincipal UsuarioPrincipal principal,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        Usuario vendedor = cargarVendedor(principal);
        Categoria categoria = validarCategoria(formulario.getCategoriaId(), errores);
        List<MultipartFile> archivos = filtrarArchivos(imagenes);
        validarImagenes(archivos, errores);

        if (errores.hasErrors()) {
            model.addAttribute("categorias", categoriaRepositorio.findByActivaTrueOrderByNombreAsc());
            model.addAttribute("edicion", false);
            return "catalogo/vendedor-objeto-formulario";
        }

        Objeto objeto = new Objeto(vendedor, categoria, formulario.getNombre(), formulario.getDescripcion(),
                formulario.getEpocaOrigen(), formulario.getEstadoConservacion(), formulario.getPrecioBaseCop());

        int orden = 1;
        for (MultipartFile archivo : archivos) {
            String tipo = detectarTipo(archivo);
            String extension = "image/jpeg".equals(tipo) ? ".jpg" : ".png";
            String nombreArchivo = UUID.randomUUID() + extension;
            String relativa = "objetos/" + nombreArchivo;
            Path destino = Paths.get(uploadsDir, relativa).normalize();
            try {
                Files.createDirectories(destino.getParent());
                archivo.transferTo(destino);
            } catch (IOException exception) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la imagen.");
            }
            co.edu.uts.vestigia.catalogo.modelo.ImagenObjeto imagen =
                    new co.edu.uts.vestigia.catalogo.modelo.ImagenObjeto(
                            relativa, archivo.getOriginalFilename(), tipo, archivo.getSize(), (short) orden);
            objeto.agregarImagen(imagen);
            orden++;
        }
        objeto.validarParaPublicar();
        objetoRepositorio.saveAndFlush(objeto);

        redirectAttributes.addFlashAttribute("successMessage", "El objeto fue publicado y quedó pendiente de revisión.");
        return "redirect:/vendedor/objetos";
    }

    @GetMapping("/{id:\\d+}/editar")
    @Transactional(readOnly = true)
    public String formularioEditar(@PathVariable Long id,
                                  @AuthenticationPrincipal UsuarioPrincipal principal,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        Objeto objeto = cargarObjetoPropio(id, principal);
        if (!objeto.puedeEditarVendedor()) {
            redirectAttributes.addFlashAttribute("errorMessage", "El objeto no está disponible para edición.");
            return "redirect:/vendedor/objetos";
        }
        ObjetoFormulario formulario = new ObjetoFormulario();
        formulario.setNombre(objeto.getNombre());
        formulario.setDescripcion(objeto.getDescripcion());
        formulario.setEpocaOrigen(objeto.getEpocaOrigen());
        formulario.setEstadoConservacion(objeto.getEstadoConservacion());
        formulario.setCategoriaId(objeto.getCategoria().getId());
        formulario.setPrecioBaseCop(objeto.getPrecioBaseCop());

        model.addAttribute("formulario", formulario);
        model.addAttribute("categorias", categoriaRepositorio.findByActivaTrueOrderByNombreAsc());
        model.addAttribute("edicion", true);
        model.addAttribute("objetoId", id);
        return "catalogo/vendedor-objeto-formulario";
    }

    @PostMapping("/{id:\\d+}")
    @Transactional
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("formulario") ObjetoFormulario formulario,
                             BindingResult errores,
                             @AuthenticationPrincipal UsuarioPrincipal principal,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        Objeto objeto = cargarObjetoPropio(id, principal);
        if (!objeto.puedeEditarVendedor()) {
            redirectAttributes.addFlashAttribute("errorMessage", "El objeto no está disponible para edición.");
            return "redirect:/vendedor/objetos";
        }

        Categoria categoria = validarCategoria(formulario.getCategoriaId(), errores);
        if (errores.hasErrors()) {
            model.addAttribute("categorias", categoriaRepositorio.findByActivaTrueOrderByNombreAsc());
            model.addAttribute("edicion", true);
            model.addAttribute("objetoId", id);
            return "catalogo/vendedor-objeto-formulario";
        }

        objeto.actualizarDatos(formulario.getNombre(), formulario.getDescripcion(), formulario.getEpocaOrigen(),
                formulario.getEstadoConservacion(), categoria, formulario.getPrecioBaseCop());
        objetoRepositorio.saveAndFlush(objeto);

        redirectAttributes.addFlashAttribute("successMessage", "El objeto fue actualizado y volvió a revisión.");
        return "redirect:/vendedor/objetos";
    }

    private Usuario cargarVendedor(UsuarioPrincipal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return usuarioRepositorio.findByCorreoIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Objeto cargarObjetoPropio(Long id, UsuarioPrincipal principal) {
        Objeto objeto = objetoRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Usuario vendedor = cargarVendedor(principal);
        if (!objeto.getVendedor().getId().equals(vendedor.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return objeto;
    }

    private Categoria validarCategoria(Long categoriaId, BindingResult errores) {
        if (categoriaId == null) {
            errores.rejectValue("categoriaId", "objeto.categoria.obligatoria", "Selecciona una categoría.");
            return null;
        }
        Categoria categoria = categoriaRepositorio.findById(categoriaId).orElse(null);
        if (categoria == null || !categoria.isActiva()) {
            errores.rejectValue("categoriaId", "objeto.categoria.inactiva", "La categoría seleccionada no está disponible.");
            return null;
        }
        return categoria;
    }

    private List<MultipartFile> filtrarArchivos(MultipartFile[] imagenes) {
        if (imagenes == null) {
            return List.of();
        }
        List<MultipartFile> archivos = new ArrayList<>();
        for (MultipartFile imagen : imagenes) {
            if (imagen != null && !imagen.isEmpty()) {
                archivos.add(imagen);
            }
        }
        return archivos;
    }

    private void validarImagenes(List<MultipartFile> archivos, BindingResult errores) {
        if (archivos.isEmpty()) {
            errores.reject("imagenes", "Debes adjuntar entre una y cinco imágenes.");
            return;
        }
        if (archivos.size() > 5) {
            errores.reject("imagenes", "No puedes adjuntar más de cinco imágenes.");
            return;
        }
        for (MultipartFile archivo : archivos) {
            if (archivo.getSize() > TAMANO_MAXIMO_BYTES) {
                errores.reject("imagenes", "Cada imagen debe pesar 5 MB o menos.");
                return;
            }
            String tipo = detectarTipo(archivo);
            if (!TIPOS_PERMITIDOS.contains(tipo)) {
                errores.reject("imagenes", "Solo se permiten imágenes JPG o PNG.");
                return;
            }
        }
    }

    private String detectarTipo(MultipartFile archivo) {
        try (InputStream entrada = archivo.getInputStream()) {
            byte[] cabecera = entrada.readNBytes(12);
            if (cabecera.length >= 3
                    && (cabecera[0] & 0xFF) == 0xFF
                    && (cabecera[1] & 0xFF) == 0xD8
                    && (cabecera[2] & 0xFF) == 0xFF) {
                return "image/jpeg";
            }
            if (cabecera.length >= 8
                    && (cabecera[0] & 0xFF) == 0x89
                    && cabecera[1] == 0x50
                    && cabecera[2] == 0x4E
                    && cabecera[3] == 0x47
                    && cabecera[4] == 0x0D
                    && cabecera[5] == 0x0A
                    && cabecera[6] == 0x1A
                    && cabecera[7] == 0x0A) {
                return "image/png";
            }
        } catch (IOException ignored) {
        }
        return archivo.getContentType();
    }
}

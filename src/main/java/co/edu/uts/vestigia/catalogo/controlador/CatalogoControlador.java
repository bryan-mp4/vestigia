package co.edu.uts.vestigia.catalogo.controlador;

import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.ImagenObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.CategoriaRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ImagenObjetoRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.verificacion.repositorio.DictamenRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/catalogo")
public class CatalogoControlador {

    private static final int TAMANO_PAGINA = 12;

    private final ObjetoRepositorio objetoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final ImagenObjetoRepositorio imagenObjetoRepositorio;
    private final DictamenRepositorio dictamenRepositorio;

    public CatalogoControlador(ObjetoRepositorio objetoRepositorio, CategoriaRepositorio categoriaRepositorio,
                               ImagenObjetoRepositorio imagenObjetoRepositorio,
                               DictamenRepositorio dictamenRepositorio) {
        this.objetoRepositorio = objetoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.imagenObjetoRepositorio = imagenObjetoRepositorio;
        this.dictamenRepositorio = dictamenRepositorio;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false) Long categoria,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        String texto = (q == null || q.isBlank()) ? "" : q.trim();
        Pageable pageable = PageRequest.of(Math.max(page, 0), TAMANO_PAGINA,
                Sort.by(Sort.Direction.DESC, "creadoEn"));
        Page<Objeto> pagina = objetoRepositorio.buscarCatalogo(EstadoObjeto.APROBADO, texto, categoria, pageable);

        List<Long> ids = pagina.getContent().stream().map(Objeto::getId).toList();
        Map<Long, ImagenObjeto> imagenesPrincipales = new HashMap<>();
        if (!ids.isEmpty()) {
            for (ImagenObjeto imagen : imagenObjetoRepositorio
                    .findByObjeto_IdInOrderByObjeto_IdAscOrdenAsc(ids)) {
                imagenesPrincipales.putIfAbsent(imagen.getObjeto().getId(), imagen);
            }
        }

        model.addAttribute("pagina", pagina);
        model.addAttribute("imagenesPrincipales", imagenesPrincipales);
        model.addAttribute("categorias", categoriaRepositorio.findByActivaTrueOrderByNombreAsc());
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("categoriaSeleccionada", categoria);
        return "catalogo/lista";
    }

    @GetMapping("/{id:\\d+}")
    @Transactional(readOnly = true)
    public String detalle(@PathVariable Long id, Model model) {
        Objeto objeto = objetoRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (objeto.getEstado() != EstadoObjeto.APROBADO) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("objeto", objeto);
        model.addAttribute("dictamen", dictamenRepositorio.findTopByObjeto_IdOrderByEmitidoEnDesc(id).orElse(null));
        return "catalogo/detalle";
    }
}

package co.edu.uts.vestigia.catalogo.controlador;

import co.edu.uts.vestigia.catalogo.modelo.DecisionRevision;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.modelo.RevisionPublicacion;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.RevisionPublicacionRepositorio;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/moderador/publicaciones")
public class ModeradorPublicacionesControlador {

    private final ObjetoRepositorio objetoRepositorio;
    private final RevisionPublicacionRepositorio revisionRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public ModeradorPublicacionesControlador(ObjetoRepositorio objetoRepositorio,
                                             RevisionPublicacionRepositorio revisionRepositorio,
                                             UsuarioRepositorio usuarioRepositorio) {
        this.objetoRepositorio = objetoRepositorio;
        this.revisionRepositorio = revisionRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @GetMapping
    @Transactional
    public String listar(Model model) {
        List<Objeto> pendientes = objetoRepositorio.findByEstadoOrderByCreadoEnDesc(
                co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto.PENDIENTE_REVISION);
        model.addAttribute("objetos", pendientes);
        return "moderador/publicaciones";
    }

    @GetMapping("/{id:\\d+}")
    @Transactional
    public String detalle(@PathVariable Long id, Model model) {
        Objeto objeto = objetoRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("objeto", objeto);
        model.addAttribute("revisiones", revisionRepositorio.findByObjeto_IdOrderByDecididaEnDesc(id));
        return "moderador/publicacion-detalle";
    }

    @PostMapping("/{id:\\d+}/decision")
    public String decidir(@PathVariable Long id,
                          @RequestParam String decision,
                          @RequestParam(required = false) String comentario,
                          @org.springframework.security.core.annotation.AuthenticationPrincipal UsuarioPrincipal principal,
                          RedirectAttributes redirectAttributes) {
        Objeto objeto = objetoRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!objeto.estaPendienteRevision()) {
            redirectAttributes.addFlashAttribute("errorMessage", "El objeto ya fue revisado.");
            return "redirect:/moderador/publicaciones";
        }

        DecisionRevision decisionRevision;
        try {
            decisionRevision = DecisionRevision.valueOf(decision);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Decisión inválida.");
            return "redirect:/moderador/publicaciones/" + id;
        }

        String texto = comentario == null ? "" : comentario.trim();
        if ((decisionRevision == DecisionRevision.RECHAZADO || decisionRevision == DecisionRevision.CAMBIOS_SOLICITADOS)
                && texto.length() < 20) {
            redirectAttributes.addFlashAttribute("errorMessage", "El comentario debe tener al menos 20 caracteres.");
            return "redirect:/moderador/publicaciones/" + id;
        }

        Usuario moderador = usuarioRepositorio.findByCorreoIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        RevisionPublicacion revision = new RevisionPublicacion(objeto, moderador, decisionRevision,
                texto.isEmpty() ? null : texto);
        revisionRepositorio.save(revision);

        switch (decisionRevision) {
            case APROBADO -> objeto.aprobar();
            case RECHAZADO -> objeto.rechazar();
            case CAMBIOS_SOLICITADOS -> objeto.solicitarCambios();
        }
        objetoRepositorio.save(objeto);

        redirectAttributes.addFlashAttribute("successMessage", "Decisión registrada.");
        return "redirect:/moderador/publicaciones";
    }
}

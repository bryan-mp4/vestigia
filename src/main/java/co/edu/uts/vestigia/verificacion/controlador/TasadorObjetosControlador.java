package co.edu.uts.vestigia.verificacion.controlador;

import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.verificacion.modelo.Dictamen;
import co.edu.uts.vestigia.verificacion.modelo.ResultadoDictamen;
import co.edu.uts.vestigia.verificacion.repositorio.DictamenRepositorio;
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
@RequestMapping("/tasador/objetos")
public class TasadorObjetosControlador {

    private final ObjetoRepositorio objetoRepositorio;
    private final DictamenRepositorio dictamenRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public TasadorObjetosControlador(ObjetoRepositorio objetoRepositorio,
                                     DictamenRepositorio dictamenRepositorio,
                                     UsuarioRepositorio usuarioRepositorio) {
        this.objetoRepositorio = objetoRepositorio;
        this.dictamenRepositorio = dictamenRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @GetMapping
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public String listar(Model model) {
        List<Objeto> cola = objetoRepositorio.buscarColaTasador(
                EstadoObjeto.APROBADO, ResultadoDictamen.NO_CONCLUYENTE);
        model.addAttribute("objetos", cola);
        return "tasador/objetos";
    }

    @GetMapping("/{id:\\d+}")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public String detalle(@PathVariable Long id, Model model) {
        Objeto objeto = objetoRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (objeto.getEstado() != EstadoObjeto.APROBADO) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Dictamen vigente = dictamenRepositorio.findTopByObjeto_IdOrderByEmitidoEnDesc(id).orElse(null);
        model.addAttribute("objeto", objeto);
        model.addAttribute("dictamenVigente", vigente);
        return "tasador/objeto-detalle";
    }

    @PostMapping("/{id:\\d+}/dictamen")
    @Transactional
    public String registrar(@PathVariable Long id,
                            @RequestParam String resultado,
                            @RequestParam String justificacion,
                            @RequestParam(required = false) Long valoracionEstimadaCop,
                            @org.springframework.security.core.annotation.AuthenticationPrincipal UsuarioPrincipal principal,
                            RedirectAttributes redirectAttributes) {
        Objeto objeto = objetoRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (objeto.getEstado() != EstadoObjeto.APROBADO) {
            redirectAttributes.addFlashAttribute("errorMessage", "El objeto no está aprobado.");
            return "redirect:/tasador/objetos";
        }

        ResultadoDictamen res;
        try {
            res = ResultadoDictamen.valueOf(resultado);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Resultado inválido.");
            return "redirect:/tasador/objetos/" + id;
        }

        String texto = justificacion == null ? "" : justificacion.trim();
        if (texto.length() < 30) {
            redirectAttributes.addFlashAttribute("errorMessage", "La justificación debe tener al menos 30 caracteres.");
            return "redirect:/tasador/objetos/" + id;
        }
        if (res == ResultadoDictamen.AUTENTICO) {
            if (valoracionEstimadaCop == null || valoracionEstimadaCop <= 0) {
                redirectAttributes.addFlashAttribute("errorMessage", "La valoración estimada es obligatoria para un dictamen auténtico.");
                return "redirect:/tasador/objetos/" + id;
            }
        } else {
            valoracionEstimadaCop = null;
        }

        Usuario tasador = usuarioRepositorio.findByCorreoIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Dictamen dictamen = new Dictamen(objeto, tasador, res, texto, valoracionEstimadaCop);
        dictamenRepositorio.save(dictamen);

        redirectAttributes.addFlashAttribute("successMessage", "Dictamen registrado.");
        return "redirect:/tasador/objetos";
    }
}

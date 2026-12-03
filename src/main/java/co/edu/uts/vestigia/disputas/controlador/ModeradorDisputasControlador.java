package co.edu.uts.vestigia.disputas.controlador;

import co.edu.uts.vestigia.disputas.modelo.Disputa;
import co.edu.uts.vestigia.disputas.modelo.EstadoDisputa;
import co.edu.uts.vestigia.disputas.modelo.MensajeDisputa;
import co.edu.uts.vestigia.disputas.modelo.ResolucionDisputa;
import co.edu.uts.vestigia.disputas.repositorio.DisputaRepositorio;
import co.edu.uts.vestigia.disputas.repositorio.MensajeDisputaRepositorio;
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
@RequestMapping("/moderador/disputas")
public class ModeradorDisputasControlador {

    private final DisputaRepositorio disputaRepositorio;
    private final MensajeDisputaRepositorio mensajeRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public ModeradorDisputasControlador(DisputaRepositorio disputaRepositorio,
                                        MensajeDisputaRepositorio mensajeRepositorio,
                                        UsuarioRepositorio usuarioRepositorio) {
        this.disputaRepositorio = disputaRepositorio;
        this.mensajeRepositorio = mensajeRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @GetMapping
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public String listar(Model model) {
        model.addAttribute("disputas", disputaRepositorio.findAllByOrderByCreadaEnDesc());
        return "moderador/disputas";
    }

    @GetMapping("/{id:\\d+}")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public String detalle(@PathVariable Long id, Model model) {
        Disputa disputa = disputaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("disputa", disputa);
        model.addAttribute("mensajes", mensajeRepositorio.findByDisputa_IdOrderByCreadoEnAsc(id));
        return "moderador/disputa-detalle";
    }

    @PostMapping("/{id:\\d+}/tomar")
    @Transactional
    public String tomar(@PathVariable Long id,
                        @org.springframework.security.core.annotation.AuthenticationPrincipal UsuarioPrincipal principal,
                        RedirectAttributes redirectAttributes) {
        Disputa disputa = disputaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (disputa.getEstado() != EstadoDisputa.ABIERTA) {
            redirectAttributes.addFlashAttribute("errorMessage", "La disputa ya fue tomada.");
            return "redirect:/moderador/disputas";
        }
        Usuario moderador = usuarioRepositorio.findByCorreoIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        disputa.tomar(moderador);
        disputaRepositorio.save(disputa);
        redirectAttributes.addFlashAttribute("successMessage", "Disputa asignada.");
        return "redirect:/moderador/disputas/" + id;
    }

    @PostMapping("/{id:\\d+}/mensajes")
    @Transactional
    public String mensaje(@PathVariable Long id,
                          @RequestParam String contenido,
                          @org.springframework.security.core.annotation.AuthenticationPrincipal UsuarioPrincipal principal,
                          RedirectAttributes redirectAttributes) {
        Disputa disputa = disputaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (disputa.estaResuelta()) {
            redirectAttributes.addFlashAttribute("errorMessage", "La disputa ya está resuelta.");
            return "redirect:/moderador/disputas/" + id;
        }
        Usuario moderador = usuarioRepositorio.findByCorreoIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (disputa.getModerador() == null || !disputa.getModerador().getId().equals(moderador.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Solo el moderador asignado puede enviar mensajes.");
            return "redirect:/moderador/disputas/" + id;
        }
        String texto = contenido == null ? "" : contenido.trim();
        if (texto.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "El mensaje no puede estar vacío.");
            return "redirect:/moderador/disputas/" + id;
        }
        mensajeRepositorio.save(new MensajeDisputa(disputa, moderador, texto));
        redirectAttributes.addFlashAttribute("successMessage", "Mensaje enviado.");
        return "redirect:/moderador/disputas/" + id;
    }

    @PostMapping("/{id:\\d+}/resolver")
    @Transactional
    public String resolver(@PathVariable Long id,
                           @RequestParam String resolucion,
                           @RequestParam String justificacion,
                           @org.springframework.security.core.annotation.AuthenticationPrincipal UsuarioPrincipal principal,
                           RedirectAttributes redirectAttributes) {
        Disputa disputa = disputaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (disputa.estaResuelta()) {
            redirectAttributes.addFlashAttribute("errorMessage", "La disputa ya está resuelta.");
            return "redirect:/moderador/disputas/" + id;
        }
        Usuario moderador = usuarioRepositorio.findByCorreoIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (disputa.getModerador() == null || !disputa.getModerador().getId().equals(moderador.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Solo el moderador asignado puede resolver.");
            return "redirect:/moderador/disputas/" + id;
        }
        ResolucionDisputa res;
        try {
            res = ResolucionDisputa.valueOf(resolucion);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Resolución inválida.");
            return "redirect:/moderador/disputas/" + id;
        }
        String texto = justificacion == null ? "" : justificacion.trim();
        if (texto.length() < 30) {
            redirectAttributes.addFlashAttribute("errorMessage", "La justificación debe tener al menos 30 caracteres.");
            return "redirect:/moderador/disputas/" + id;
        }
        try {
            disputa.resolver(res, texto);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/moderador/disputas/" + id;
        }
        disputaRepositorio.save(disputa);
        redirectAttributes.addFlashAttribute("successMessage", "Disputa resuelta.");
        return "redirect:/moderador/disputas/" + id;
    }
}

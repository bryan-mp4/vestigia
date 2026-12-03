package co.edu.uts.vestigia.disputas.controlador;

import co.edu.uts.vestigia.disputas.modelo.Disputa;
import co.edu.uts.vestigia.disputas.modelo.MensajeDisputa;
import co.edu.uts.vestigia.disputas.modelo.MotivoDisputa;
import co.edu.uts.vestigia.disputas.repositorio.DisputaRepositorio;
import co.edu.uts.vestigia.disputas.repositorio.MensajeDisputaRepositorio;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.ResultadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio;
import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.Instant;

@Controller
@RequestMapping("/disputas")
public class DisputaControlador {

    private final Clock clock;
    private final SubastaRepositorio subastaRepositorio;
    private final DisputaRepositorio disputaRepositorio;
    private final MensajeDisputaRepositorio mensajeRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public DisputaControlador(Clock clock, SubastaRepositorio subastaRepositorio,
                              DisputaRepositorio disputaRepositorio,
                              MensajeDisputaRepositorio mensajeRepositorio,
                              UsuarioRepositorio usuarioRepositorio) {
        this.clock = clock;
        this.subastaRepositorio = subastaRepositorio;
        this.disputaRepositorio = disputaRepositorio;
        this.mensajeRepositorio = mensajeRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String listar(@AuthenticationPrincipal UsuarioPrincipal principal, Model model) {
        Usuario usuario = cargarUsuario(principal);
        model.addAttribute("disputas", disputaRepositorio.buscarParaParte(usuario.getId()));
        return "disputas/lista";
    }

    @GetMapping("/nueva")
    @Transactional(readOnly = true)
    public String formularioNuevo(@RequestParam Long subasta, Model model,
                                  @AuthenticationPrincipal UsuarioPrincipal principal) {
        Subasta subastaEntidad = subastaRepositorio.findById(subasta)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Usuario usuario = cargarUsuario(principal);
        if (!puedeAbrir(usuario, subastaEntidad)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        validarSubastaDisponible(subastaEntidad, Instant.now(clock));
        model.addAttribute("subasta", subastaEntidad);
        model.addAttribute("motivos", MotivoDisputa.values());
        return "disputas/nueva";
    }

    @PostMapping
    @Transactional
    public String crear(@RequestParam Long subastaId,
                        @RequestParam String motivo,
                        @RequestParam String descripcion,
                        @AuthenticationPrincipal UsuarioPrincipal principal,
                        RedirectAttributes redirectAttributes) {
        Subasta subastaEntidad = subastaRepositorio.findById(subastaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Usuario usuario = cargarUsuario(principal);

        if (!puedeAbrir(usuario, subastaEntidad)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        String descripcionLimpia = descripcion == null ? "" : descripcion.trim();
        if (descripcionLimpia.length() < 30) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "La descripción debe tener al menos 30 caracteres.");
            return "redirect:/disputas/nueva?subasta=" + subastaId;
        }
        MotivoDisputa motivoDisputa;
        try {
            motivoDisputa = MotivoDisputa.valueOf(motivo);
        } catch (IllegalArgumentException | NullPointerException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", "Selecciona un motivo válido.");
            return "redirect:/disputas/nueva?subasta=" + subastaId;
        }
        try {
            validarSubastaDisponible(subastaEntidad, Instant.now(clock));
        } catch (ResponseStatusException exception) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "La subasta no está disponible para abrir una disputa.");
            return "redirect:/subastas/" + subastaId;
        }

        Disputa disputa = new Disputa(subastaEntidad, usuario, motivoDisputa, descripcionLimpia);
        disputaRepositorio.save(disputa);
        redirectAttributes.addFlashAttribute("successMessage", "La disputa fue abierta.");
        return "redirect:/disputas/" + disputa.getId();
    }

    @GetMapping("/{id:\\d+}")
    @Transactional(readOnly = true)
    public String detalle(@PathVariable Long id, Model model,
                          @AuthenticationPrincipal UsuarioPrincipal principal) {
        Disputa disputa = cargarDisputa(id);
        Usuario usuario = cargarUsuario(principal);
        if (!disputa.involucraA(usuario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        model.addAttribute("disputa", disputa);
        model.addAttribute("mensajes", mensajeRepositorio.findByDisputa_IdOrderByCreadoEnAsc(id));
        return "disputas/detalle";
    }

    @PostMapping("/{id:\\d+}/mensajes")
    @Transactional
    public String agregarMensaje(@PathVariable Long id,
                                 @RequestParam String contenido,
                                 @AuthenticationPrincipal UsuarioPrincipal principal,
                                 RedirectAttributes redirectAttributes) {
        Disputa disputa = cargarDisputa(id);
        Usuario autor = cargarUsuario(principal);
        if (!disputa.involucraA(autor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (disputa.estaResuelta()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "La disputa ya está resuelta y no admite nuevos mensajes.");
            return "redirect:/disputas/" + id;
        }
        String texto = contenido == null ? "" : contenido.trim();
        if (texto.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "El mensaje no puede estar vacío.");
            return "redirect:/disputas/" + id;
        }
        mensajeRepositorio.save(new MensajeDisputa(disputa, autor, texto));
        redirectAttributes.addFlashAttribute("successMessage", "Mensaje enviado.");
        return "redirect:/disputas/" + id;
    }

    private void validarSubastaDisponible(Subasta subastaEntidad, Instant ahora) {
        if (subastaEntidad.getEstado() != EstadoSubasta.FINALIZADA
                || subastaEntidad.getResultado() != ResultadoSubasta.CON_GANADOR) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La subasta no está finalizada con ganador.");
        }
        Instant limite = subastaEntidad.getFechaFin().plusSeconds(7 * 24 * 60 * 60);
        if (ahora.isAfter(limite)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El plazo de siete días para abrir la disputa venció.");
        }
        if (disputaRepositorio.existsBySubasta_Id(subastaEntidad.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Ya existe una disputa para esta subasta.");
        }
    }

    private boolean puedeAbrir(Usuario usuario, Subasta subastaEntidad) {
        NombreRol rol = usuario.getRol().getNombre();
        if (rol == NombreRol.COMPRADOR) {
            return subastaEntidad.getGanador() != null
                    && subastaEntidad.getGanador().getId().equals(usuario.getId());
        }
        if (rol == NombreRol.VENDEDOR) {
            return subastaEntidad.getObjeto().getVendedor().getId().equals(usuario.getId());
        }
        return false;
    }

    private Disputa cargarDisputa(Long id) {
        return disputaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Usuario cargarUsuario(UsuarioPrincipal principal) {
        return usuarioRepositorio.findByCorreoIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}

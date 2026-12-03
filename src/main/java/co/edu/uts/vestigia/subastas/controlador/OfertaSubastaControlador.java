package co.edu.uts.vestigia.subastas.controlador;

import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.subastas.modelo.ResultadoPuja;
import co.edu.uts.vestigia.subastas.repositorio.PujaRepositorio;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/comprador/subastas")
public class OfertaSubastaControlador {

    private final PujaRepositorio pujaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public OfertaSubastaControlador(PujaRepositorio pujaRepositorio, UsuarioRepositorio usuarioRepositorio) {
        this.pujaRepositorio = pujaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @PostMapping("/{id:\\d+}/ofertar")
    public String ofertar(@PathVariable Long id,
                          @RequestParam Long monto,
                          @org.springframework.security.core.annotation.AuthenticationPrincipal UsuarioPrincipal principal,
                          RedirectAttributes redirectAttributes) {
        var comprador = usuarioRepositorio.findByCorreoIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        ResultadoPuja resultado = pujaRepositorio.registrarPuja(id, comprador.getId(), monto);
        if (resultado.exito()) {
            redirectAttributes.addFlashAttribute("successMessage", "Tu oferta fue registrada.");
        } else {
            String mensaje = resultado.motivo();
            if (resultado.montoMinimo() != null) {
                mensaje = mensaje + " Mínimo vigente: " + resultado.montoMinimo() + " COP.";
            }
            redirectAttributes.addFlashAttribute("errorMessage", mensaje);
        }
        return "redirect:/subastas/" + id;
    }
}

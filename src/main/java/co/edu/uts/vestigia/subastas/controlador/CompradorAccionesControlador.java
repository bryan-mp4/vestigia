package co.edu.uts.vestigia.subastas.controlador;

import co.edu.uts.vestigia.catalogo.modelo.Favorito;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.FavoritoRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.subastas.modelo.Notificacion;
import co.edu.uts.vestigia.subastas.modelo.Seguimiento;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.subastas.repositorio.NotificacionRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SeguimientoRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio;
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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/comprador")
public class CompradorAccionesControlador {

    private final UsuarioRepositorio usuarioRepositorio;
    private final ObjetoRepositorio objetoRepositorio;
    private final FavoritoRepositorio favoritoRepositorio;
    private final SubastaRepositorio subastaRepositorio;
    private final SeguimientoRepositorio seguimientoRepositorio;
    private final NotificacionRepositorio notificacionRepositorio;

    public CompradorAccionesControlador(UsuarioRepositorio usuarioRepositorio,
                                        ObjetoRepositorio objetoRepositorio,
                                        FavoritoRepositorio favoritoRepositorio,
                                        SubastaRepositorio subastaRepositorio,
                                        SeguimientoRepositorio seguimientoRepositorio,
                                        NotificacionRepositorio notificacionRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.objetoRepositorio = objetoRepositorio;
        this.favoritoRepositorio = favoritoRepositorio;
        this.subastaRepositorio = subastaRepositorio;
        this.seguimientoRepositorio = seguimientoRepositorio;
        this.notificacionRepositorio = notificacionRepositorio;
    }

    @PostMapping("/favoritos/{objetoId:\\d+}")
    public String toggleFavorito(@PathVariable Long objetoId,
                                 @org.springframework.security.core.annotation.AuthenticationPrincipal UsuarioPrincipal principal,
                                 @RequestHeader(value = "Referer", required = false) String referer,
                                 RedirectAttributes redirectAttributes) {
        Usuario usuario = cargarUsuario(principal);
        Objeto objeto = objetoRepositorio.findById(objetoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Favorito existente = favoritoRepositorio.findByUsuario_IdAndObjeto_Id(usuario.getId(), objetoId).orElse(null);
        if (existente != null) {
            favoritoRepositorio.delete(existente);
            redirectAttributes.addFlashAttribute("successMessage", "Quitado de favoritos.");
        } else {
            favoritoRepositorio.save(new Favorito(usuario, objeto));
            redirectAttributes.addFlashAttribute("successMessage", "Agregado a favoritos.");
        }
        return "redirect:" + (referer != null ? referer : "/catalogo");
    }

    @PostMapping("/seguimientos/{subastaId:\\d+}")
    public String toggleSeguimiento(@PathVariable Long subastaId,
                                    @org.springframework.security.core.annotation.AuthenticationPrincipal UsuarioPrincipal principal,
                                    @RequestHeader(value = "Referer", required = false) String referer,
                                    RedirectAttributes redirectAttributes) {
        Usuario usuario = cargarUsuario(principal);
        Subasta subasta = subastaRepositorio.findById(subastaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Seguimiento existente = seguimientoRepositorio.findByUsuario_IdAndSubasta_Id(usuario.getId(), subastaId).orElse(null);
        if (existente != null) {
            seguimientoRepositorio.delete(existente);
            redirectAttributes.addFlashAttribute("successMessage", "Dejaste de seguir la subasta.");
        } else {
            seguimientoRepositorio.save(new Seguimiento(usuario, subasta));
            redirectAttributes.addFlashAttribute("successMessage", "Ahora sigues la subasta.");
        }
        return "redirect:" + (referer != null ? referer : "/subastas/" + subastaId);
    }

    @GetMapping("/favoritos")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public String favoritos(@org.springframework.security.core.annotation.AuthenticationPrincipal UsuarioPrincipal principal, Model model) {
        Usuario usuario = cargarUsuario(principal);
        List<Favorito> favoritos = favoritoRepositorio.findByUsuario_IdOrderByCreadoEnDesc(usuario.getId());
        model.addAttribute("favoritos", favoritos);
        return "comprador/favoritos";
    }

    @GetMapping("/siguiendo")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public String siguiendo(@org.springframework.security.core.annotation.AuthenticationPrincipal UsuarioPrincipal principal, Model model) {
        Usuario usuario = cargarUsuario(principal);
        List<Seguimiento> seguimientos = seguimientoRepositorio.findByUsuario_IdOrderByCreadoEnDesc(usuario.getId());
        model.addAttribute("seguimientos", seguimientos);
        return "comprador/siguiendo";
    }

    @GetMapping("/avisos")
    @Transactional
    public String avisos(@org.springframework.security.core.annotation.AuthenticationPrincipal UsuarioPrincipal principal, Model model) {
        Usuario usuario = cargarUsuario(principal);
        List<Notificacion> notificaciones = notificacionRepositorio.findByUsuario_IdOrderByCreadaEnDesc(usuario.getId());
        for (Notificacion n : notificaciones) {
            n.marcarLeida();
            notificacionRepositorio.save(n);
        }
        model.addAttribute("notificaciones", notificaciones);
        return "comprador/avisos";
    }

    private Usuario cargarUsuario(UsuarioPrincipal principal) {
        return usuarioRepositorio.findByCorreoIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}

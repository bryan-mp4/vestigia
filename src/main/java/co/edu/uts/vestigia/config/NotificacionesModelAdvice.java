package co.edu.uts.vestigia.config;

import co.edu.uts.vestigia.subastas.repositorio.NotificacionRepositorio;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NotificacionesModelAdvice {

    private final UsuarioRepositorio usuarioRepositorio;
    private final NotificacionRepositorio notificacionRepositorio;

    public NotificacionesModelAdvice(UsuarioRepositorio usuarioRepositorio, NotificacionRepositorio notificacionRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.notificacionRepositorio = notificacionRepositorio;
    }

    @ModelAttribute("notificacionesNoLeidas")
    public long notificacionesNoLeidas() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return 0L;
        }
        String correo = auth.getName();
        return usuarioRepositorio.findByCorreoIgnoreCase(correo)
                .map(u -> notificacionRepositorio.countByUsuario_IdAndLeidaEnIsNull(u.getId()))
                .orElse(0L);
    }
}

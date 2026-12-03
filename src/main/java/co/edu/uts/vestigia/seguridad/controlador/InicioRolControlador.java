package co.edu.uts.vestigia.seguridad.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class InicioRolControlador {

    @GetMapping("/admin/inicio")
    public String inicioAdministrador(Model model) {
        return mostrarInicio(model, "Administración",
                List.of(new AccesoRapido("Usuarios", "/admin/usuarios", "bi-people"),
                        new AccesoRapido("Categorías", "/admin/categorias", "bi-tags"),
                        new AccesoRapido("Subastas", "/admin/subastas", "bi-hammer"),
                        new AccesoRapido("Crear subasta", "/admin/subastas/nueva", "bi-plus-circle")));
    }

    @GetMapping("/vendedor/inicio")
    public String inicioVendedor(Model model) {
        return mostrarInicio(model, "Espacio del Vendedor",
                List.of(new AccesoRapido("Mis publicaciones", "/vendedor/objetos", "bi-box-seam"),
                        new AccesoRapido("Publicar objeto", "/vendedor/objetos/nuevo", "bi-plus-circle"),
                        new AccesoRapido("Disputas", "/disputas", "bi-chat-left-text")));
    }

    @GetMapping("/comprador/inicio")
    public String inicioComprador(Model model) {
        return mostrarInicio(model, "Espacio del Comprador",
                List.of(new AccesoRapido("Favoritos", "/comprador/favoritos", "bi-heart"),
                        new AccesoRapido("Avisos", "/comprador/avisos", "bi-bell"),
                        new AccesoRapido("Disputas", "/disputas", "bi-chat-left-text")));
    }

    @GetMapping("/tasador/inicio")
    public String inicioTasador(Model model) {
        return mostrarInicio(model, "Espacio del Tasador",
                List.of(new AccesoRapido("Objetos por verificar", "/tasador/objetos", "bi-patch-check")));
    }

    @GetMapping("/moderador/inicio")
    public String inicioModerador(Model model) {
        return mostrarInicio(model, "Espacio del Moderador",
                List.of(new AccesoRapido("Publicaciones pendientes", "/moderador/publicaciones", "bi-card-checklist"),
                        new AccesoRapido("Disputas", "/moderador/disputas", "bi-chat-left-text")));
    }

    private String mostrarInicio(Model model, String titulo, List<AccesoRapido> accesos) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("accesos", accesos);
        return "seguridad/inicio-rol";
    }

    public record AccesoRapido(String nombre, String ruta, String icono) {
    }
}

package co.edu.uts.vestigia.seguridad.controlador;

import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.usuarios.modelo.Rol;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.RolRepositorio;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Controller
@RequestMapping
public class AutenticacionControlador {

    private static final List<String> ROLES_REGISTRO = List.of("COMPRADOR", "VENDEDOR");
    private static final Set<String> ROLES_PERMITIDOS = Set.copyOf(ROLES_REGISTRO);

    private final UsuarioRepositorio usuarioRepositorio;
    private final RolRepositorio rolRepositorio;
    private final PasswordEncoder passwordEncoder;

    public AutenticacionControlador(UsuarioRepositorio usuarioRepositorio,
                                    RolRepositorio rolRepositorio,
                                    PasswordEncoder passwordEncoder) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.rolRepositorio = rolRepositorio;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "seguridad/login";
    }

    @GetMapping("/registro")
    public String formularioRegistro(Model model) {
        if (!model.containsAttribute("registro")) {
            model.addAttribute("registro", new RegistroFormulario());
        }
        model.addAttribute("rolesDisponibles", ROLES_REGISTRO);
        return "seguridad/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registro") RegistroFormulario formulario,
                            BindingResult errores,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        String rolSolicitado = formulario.getRol() == null
                ? ""
                : formulario.getRol().trim().toUpperCase(Locale.ROOT);
        if (!ROLES_PERMITIDOS.contains(rolSolicitado)) {
            errores.rejectValue("rol", "registro.rol.noPermitido",
                    "Solo puedes registrarte como Comprador o Vendedor.");
        }

        if (formulario.getCorreo() != null && !formulario.getCorreo().isBlank()) {
            formulario.setCorreo(formulario.getCorreo().trim().toLowerCase(Locale.ROOT));
        }
        if (!errores.hasFieldErrors("correo") && formulario.getCorreo() != null
                && usuarioRepositorio.findByCorreoIgnoreCase(formulario.getCorreo()).isPresent()) {
            errores.rejectValue("correo", "registro.correo.duplicado",
                    "Ya existe una cuenta registrada con ese correo.");
        }
        if (errores.hasErrors()) {
            model.addAttribute("rolesDisponibles", ROLES_REGISTRO);
            return "seguridad/registro";
        }

        NombreRol nombreRol = NombreRol.valueOf(rolSolicitado);
        Rol rol = rolRepositorio.findByNombre(nombreRol)
                .orElseThrow(() -> new IllegalStateException("El rol de registro no está configurado."));
        Usuario usuario = new Usuario(rol, formulario.getNombre(), formulario.getCorreo(),
                passwordEncoder.encode(formulario.getContrasena()));
        try {
            usuarioRepositorio.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException exception) {
            errores.rejectValue("correo", "registro.correo.duplicado",
                    "Ya existe una cuenta registrada con ese correo.");
            model.addAttribute("rolesDisponibles", ROLES_REGISTRO);
            return "seguridad/registro";
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Tu cuenta fue creada. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }
}

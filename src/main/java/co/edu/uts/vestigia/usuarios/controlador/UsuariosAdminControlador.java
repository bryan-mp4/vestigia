package co.edu.uts.vestigia.usuarios.controlador;

import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.usuarios.modelo.Rol;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.RolRepositorio;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuariosAdminControlador {

    private static final int TAMANO_PAGINA = 10;

    private final UsuarioRepositorio usuarioRepositorio;
    private final RolRepositorio rolRepositorio;
    private final PasswordEncoder passwordEncoder;

    public UsuariosAdminControlador(UsuarioRepositorio usuarioRepositorio,
                                    RolRepositorio rolRepositorio,
                                    PasswordEncoder passwordEncoder) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.rolRepositorio = rolRepositorio;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String rol,
                         @RequestParam(required = false) String estado,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        int paginaSolicitada = Math.max(page, 0);
        Pageable pageable = PageRequest.of(paginaSolicitada, TAMANO_PAGINA,
                Sort.by(Sort.Direction.ASC, "nombre"));

        NombreRol nombreRol = parsearRol(rol, model);
        Boolean activo = parsearEstado(estado, model);
        Page<Usuario> usuarios;
        if (nombreRol != null && activo != null) {
            usuarios = usuarioRepositorio.findByRol_NombreAndActivo(nombreRol, activo, pageable);
        } else if (nombreRol != null) {
            usuarios = usuarioRepositorio.findByRol_Nombre(nombreRol, pageable);
        } else if (activo != null) {
            usuarios = usuarioRepositorio.findByActivo(activo, pageable);
        } else {
            usuarios = usuarioRepositorio.findAll(pageable);
        }

        model.addAttribute("pagina", usuarios);
        model.addAttribute("roles", NombreRol.values());
        model.addAttribute("rolSeleccionado", rol == null ? "" : rol);
        model.addAttribute("estadoSeleccionado", estado == null ? "" : estado);
        return "usuarios/admin-usuarios";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("usuarioFormulario", new UsuarioAdminFormulario());
        model.addAttribute("roles", NombreRol.values());
        return "usuarios/admin-usuario-nuevo";
    }

    @PostMapping("/nuevo")
    public String crear(@Valid @ModelAttribute("usuarioFormulario") UsuarioAdminFormulario formulario,
                        BindingResult errores,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        String rolSolicitado = formulario.getRol() == null
                ? ""
                : formulario.getRol().trim().toUpperCase(Locale.ROOT);
        Optional<NombreRol> nombreRol = Arrays.stream(NombreRol.values())
                .filter(rol -> rol.name().equals(rolSolicitado))
                .findFirst();
        if (nombreRol.isEmpty()) {
            errores.rejectValue("rol", "usuario.rol.invalido", "Selecciona uno de los cinco roles.");
        }

        if (formulario.getCorreo() != null && !formulario.getCorreo().isBlank()) {
            formulario.setCorreo(formulario.getCorreo().trim().toLowerCase(Locale.ROOT));
        }
        if (!errores.hasFieldErrors("correo") && formulario.getCorreo() != null
                && usuarioRepositorio.findByCorreoIgnoreCase(formulario.getCorreo()).isPresent()) {
            errores.rejectValue("correo", "usuario.correo.duplicado",
                    "Ya existe una cuenta registrada con ese correo.");
        }
        if (errores.hasErrors()) {
            model.addAttribute("roles", NombreRol.values());
            return "usuarios/admin-usuario-nuevo";
        }

        Rol rol = rolRepositorio.findByNombre(nombreRol.orElseThrow())
                .orElseThrow(() -> new IllegalStateException("El rol seleccionado no está configurado."));
        Usuario usuario = new Usuario(rol, formulario.getNombre(), formulario.getCorreo(),
                passwordEncoder.encode(formulario.getContrasena()));
        try {
            usuarioRepositorio.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException exception) {
            errores.rejectValue("correo", "usuario.correo.duplicado",
                    "Ya existe una cuenta registrada con ese correo.");
            model.addAttribute("roles", NombreRol.values());
            return "usuarios/admin-usuario-nuevo";
        }

        redirectAttributes.addFlashAttribute("successMessage", "La cuenta fue creada correctamente.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam boolean activar,
                                UsuarioPrincipal administrador,
                                RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!activar && usuario.getCorreo().equalsIgnoreCase(administrador.getUsername())) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "No puedes desactivar tu propia cuenta.");
            return "redirect:/admin/usuarios";
        }

        if (activar) {
            usuario.activar();
        } else {
            usuario.desactivar();
        }
        usuarioRepositorio.saveAndFlush(usuario);
        redirectAttributes.addFlashAttribute("successMessage",
                activar ? "La cuenta fue activada." : "La cuenta fue desactivada.");
        return "redirect:/admin/usuarios";
    }

    private NombreRol parsearRol(String rol, Model model) {
        if (rol == null || rol.isBlank()) {
            return null;
        }
        try {
            return NombreRol.valueOf(rol.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", "El filtro de rol no es válido.");
            return null;
        }
    }

    private Boolean parsearEstado(String estado, Model model) {
        if (estado == null || estado.isBlank()) {
            return null;
        }
        return switch (estado.trim().toUpperCase(Locale.ROOT)) {
            case "ACTIVO" -> true;
            case "INACTIVO" -> false;
            default -> {
                model.addAttribute("errorMessage", "El filtro de estado no es válido.");
                yield null;
            }
        };
    }
}

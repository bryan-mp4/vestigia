package co.edu.uts.vestigia.catalogo.controlador;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.repositorio.CategoriaRepositorio;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/categorias")
public class CategoriasAdminControlador {

    private final CategoriaRepositorio categoriaRepositorio;

    public CategoriasAdminControlador(CategoriaRepositorio categoriaRepositorio) {
        this.categoriaRepositorio = categoriaRepositorio;
    }

    @GetMapping
    public String listar(Model model) {
        prepararListado(model);
        if (!model.containsAttribute("categoriaFormulario")) {
            model.addAttribute("categoriaFormulario", new CategoriaFormulario());
        }
        return "catalogo/admin-categorias";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("categoriaFormulario") CategoriaFormulario formulario,
                        BindingResult errores,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        if (formulario.getNombre() != null) {
            formulario.setNombre(formulario.getNombre().trim());
        }
        if (!errores.hasFieldErrors("nombre")
                && categoriaRepositorio.findByNombreIgnoreCase(formulario.getNombre()).isPresent()) {
            errores.rejectValue("nombre", "categoria.nombre.duplicado",
                    "Ya existe una categoría con ese nombre.");
        }
        if (errores.hasErrors()) {
            prepararListado(model);
            return "catalogo/admin-categorias";
        }

        try {
            categoriaRepositorio.saveAndFlush(new Categoria(formulario.getNombre()));
        } catch (DataIntegrityViolationException exception) {
            errores.rejectValue("nombre", "categoria.nombre.duplicado",
                    "Ya existe una categoría con ese nombre.");
            prepararListado(model);
            return "catalogo/admin-categorias";
        }
        redirectAttributes.addFlashAttribute("successMessage", "La categoría fue creada.");
        return "redirect:/admin/categorias";
    }

    @PostMapping("/{id}/nombre")
    public String cambiarNombre(@PathVariable Long id,
                                @Valid @ModelAttribute("categoriaFormulario") CategoriaFormulario formulario,
                                BindingResult errores,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (formulario.getNombre() != null) {
            formulario.setNombre(formulario.getNombre().trim());
        }
        Categoria categoria = categoriaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Optional<Categoria> duplicada = formulario.getNombre() == null
                ? Optional.empty()
                : categoriaRepositorio.findByNombreIgnoreCase(formulario.getNombre());
        if (!errores.hasFieldErrors("nombre") && duplicada.isPresent()
                && !duplicada.get().getId().equals(categoria.getId())) {
            errores.rejectValue("nombre", "categoria.nombre.duplicado",
                    "Ya existe una categoría con ese nombre.");
        }
        if (errores.hasErrors()) {
            model.addAttribute("categoriaErrorId", id);
            prepararListado(model);
            return "catalogo/admin-categorias";
        }

        categoria.cambiarNombre(formulario.getNombre());
        try {
            categoriaRepositorio.saveAndFlush(categoria);
        } catch (DataIntegrityViolationException exception) {
            errores.rejectValue("nombre", "categoria.nombre.duplicado",
                    "Ya existe una categoría con ese nombre.");
            model.addAttribute("categoriaErrorId", id);
            prepararListado(model);
            return "catalogo/admin-categorias";
        }
        redirectAttributes.addFlashAttribute("successMessage", "El nombre de la categoría fue actualizado.");
        return "redirect:/admin/categorias";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam boolean activa,
                                RedirectAttributes redirectAttributes) {
        Categoria categoria = categoriaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (activa) {
            categoria.activar();
        } else {
            categoria.desactivar();
        }
        categoriaRepositorio.saveAndFlush(categoria);
        redirectAttributes.addFlashAttribute("successMessage",
                activa ? "La categoría fue activada." : "La categoría fue desactivada.");
        return "redirect:/admin/categorias";
    }

    private void prepararListado(Model model) {
        List<Categoria> categorias = categoriaRepositorio.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
        model.addAttribute("categorias", categorias);
        if (!model.containsAttribute("categoriaFormulario")) {
            model.addAttribute("categoriaFormulario", new CategoriaFormulario());
        }
    }
}

package co.edu.uts.vestigia.subastas.controlador;

import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.subastas.repositorio.PujaRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio;
import co.edu.uts.vestigia.verificacion.modelo.Dictamen;
import co.edu.uts.vestigia.verificacion.modelo.ResultadoDictamen;
import co.edu.uts.vestigia.verificacion.repositorio.DictamenRepositorio;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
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
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Controller
@RequestMapping("/admin/subastas")
public class AdminSubastasControlador {

    private static final ZoneId ZONA_COLOMBIA = ZoneId.of("America/Bogota");

    private final Clock clock;
    private final SubastaRepositorio subastaRepositorio;
    private final ObjetoRepositorio objetoRepositorio;
    private final PujaRepositorio pujaRepositorio;
    private final DictamenRepositorio dictamenRepositorio;

    public AdminSubastasControlador(Clock clock, SubastaRepositorio subastaRepositorio,
                                    ObjetoRepositorio objetoRepositorio, PujaRepositorio pujaRepositorio,
                                    DictamenRepositorio dictamenRepositorio) {
        this.clock = clock;
        this.subastaRepositorio = subastaRepositorio;
        this.objetoRepositorio = objetoRepositorio;
        this.pujaRepositorio = pujaRepositorio;
        this.dictamenRepositorio = dictamenRepositorio;
    }

    @GetMapping
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public String listar(Model model) {
        model.addAttribute("subastas", subastaRepositorio.findAllByOrderByCreadoEnDesc());
        return "admin/subastas";
    }

    @GetMapping("/nueva")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public String formularioNuevo(@RequestParam(required = false) Long objeto, Model model,
                                  RedirectAttributes redirectAttributes) {
        Objeto objetoSeleccionado = null;
        if (objeto != null) {
            objetoSeleccionado = objetoRepositorio.findById(objeto).orElse(null);
            if (objetoSeleccionado == null || objetoSeleccionado.getEstado() != EstadoObjeto.APROBADO
                    || subastaRepositorio.existsByObjeto_IdAndEstadoIn(objeto,
                    List.of(EstadoSubasta.PROGRAMADA, EstadoSubasta.ACTIVA))) {
                redirectAttributes.addFlashAttribute("errorMessage", "El objeto no está disponible para subasta.");
                return "redirect:/admin/subastas";
            }
        }
        if (!model.containsAttribute("formulario")) {
            SubastaFormulario formulario = new SubastaFormulario();
            if (objetoSeleccionado != null) {
                formulario.setObjetoId(objetoSeleccionado.getId());
                formulario.setPrecioBaseCop(objetoSeleccionado.getPrecioBaseCop());
                long incremento = Math.max(5000L, Math.round(objetoSeleccionado.getPrecioBaseCop() * 0.05 / 5000.0) * 5000L);
                formulario.setIncrementoMinimoCop(incremento);
            }
            model.addAttribute("formulario", formulario);
        }
        model.addAttribute("objetosDisponibles", objetosDisponibles());
        model.addAttribute("objetoSeleccionado", objetoSeleccionado);
        return "admin/subasta-formulario";
    }

    @PostMapping
    @Transactional
    public String crear(@Valid @ModelAttribute("formulario") SubastaFormulario formulario,
                        BindingResult errores,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        Objeto objeto = validarYObtenerObjeto(formulario.getObjetoId(), errores);
        validarFechas(formulario, errores);

        if (errores.hasErrors()) {
            model.addAttribute("objetosDisponibles", objetosDisponibles());
            return "admin/subasta-formulario";
        }

        Instant inicioUtc = formulario.getInicio().atZone(ZONA_COLOMBIA).toInstant();
        Instant finUtc = formulario.getFin().atZone(ZONA_COLOMBIA).toInstant();

        Subasta subasta = new Subasta(objeto, formulario.getPrecioBaseCop(), formulario.getIncrementoMinimoCop(),
                inicioUtc, finUtc, EstadoSubasta.PROGRAMADA);
        subastaRepositorio.save(subasta);

        redirectAttributes.addFlashAttribute("successMessage", "La subasta fue creada en estado PROGRAMADA.");
        return "redirect:/admin/subastas";
    }

    @GetMapping("/{id:\\d+}/editar")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public String formularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Subasta subasta = subastaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (subasta.getEstado() != EstadoSubasta.PROGRAMADA) {
            redirectAttributes.addFlashAttribute("errorMessage", "Solo se pueden editar subastas programadas.");
            return "redirect:/admin/subastas";
        }
        if (!model.containsAttribute("formulario")) {
            SubastaFormulario formulario = new SubastaFormulario();
            formulario.setObjetoId(subasta.getObjeto().getId());
            formulario.setPrecioBaseCop(subasta.getPrecioBaseCop());
            formulario.setIncrementoMinimoCop(subasta.getIncrementoMinimoCop());
            formulario.setInicio(LocalDateTime.ofInstant(subasta.getFechaInicio(), ZONA_COLOMBIA));
            formulario.setFin(LocalDateTime.ofInstant(subasta.getFechaFin(), ZONA_COLOMBIA));
            model.addAttribute("formulario", formulario);
        }
        model.addAttribute("subastaId", id);
        model.addAttribute("edicion", true);
        model.addAttribute("objetoSeleccionado", subasta.getObjeto());
        return "admin/subasta-formulario";
    }

    @PostMapping("/{id:\\d+}")
    @Transactional
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("formulario") SubastaFormulario formulario,
                             BindingResult errores,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        Subasta subasta = subastaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (subasta.getEstado() != EstadoSubasta.PROGRAMADA) {
            redirectAttributes.addFlashAttribute("errorMessage", "Solo se pueden editar subastas programadas.");
            return "redirect:/admin/subastas";
        }

        validarFechas(formulario, errores);
        if (formulario.getPrecioBaseCop() == null || formulario.getPrecioBaseCop() <= 0) {
            errores.rejectValue("precioBaseCop", "subasta.precio.invalido", "El precio base debe ser mayor que cero.");
        }
        if (formulario.getIncrementoMinimoCop() == null || formulario.getIncrementoMinimoCop() <= 0) {
            errores.rejectValue("incrementoMinimoCop", "subasta.incremento.invalido", "El incremento mínimo debe ser mayor que cero.");
        }
        if (errores.hasErrors()) {
            model.addAttribute("subastaId", id);
            model.addAttribute("edicion", true);
            model.addAttribute("objetoSeleccionado", subasta.getObjeto());
            return "admin/subasta-formulario";
        }

        Instant inicioUtc = formulario.getInicio().atZone(ZONA_COLOMBIA).toInstant();
        Instant finUtc = formulario.getFin().atZone(ZONA_COLOMBIA).toInstant();
        if (!finUtc.isAfter(inicioUtc.plus(Duration.ofHours(1)))) {
            errores.rejectValue("fin", "subasta.duracion.minima", "La duración mínima es de 1 hora.");
        }
        if (inicioUtc.isBefore(Instant.now(clock))) {
            errores.rejectValue("inicio", "subasta.inicio.pasado", "La fecha de inicio no puede ser en el pasado.");
        }
        if (errores.hasErrors()) {
            model.addAttribute("subastaId", id);
            model.addAttribute("edicion", true);
            model.addAttribute("objetoSeleccionado", subasta.getObjeto());
            return "admin/subasta-formulario";
        }

        subasta.setPrecioBaseCop(formulario.getPrecioBaseCop());
        subasta.setIncrementoMinimoCop(formulario.getIncrementoMinimoCop());
        subasta.setFechaInicio(inicioUtc);
        subasta.setFechaFin(finUtc);
        subastaRepositorio.save(subasta);

        redirectAttributes.addFlashAttribute("successMessage", "La subasta fue actualizada.");
        return "redirect:/admin/subastas";
    }

    @PostMapping("/{id:\\d+}/cancelar")
    @Transactional
    public String cancelar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Subasta subasta = subastaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (subasta.getEstado() != EstadoSubasta.PROGRAMADA) {
            redirectAttributes.addFlashAttribute("errorMessage", "Solo se pueden cancelar subastas programadas.");
            return "redirect:/admin/subastas";
        }
        if (pujaRepositorio.countBySubasta_Id(id) > 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "No se puede cancelar una subasta con pujas.");
            return "redirect:/admin/subastas";
        }
        subastaRepositorio.delete(subasta);
        redirectAttributes.addFlashAttribute("successMessage", "La subasta fue cancelada.");
        return "redirect:/admin/subastas";
    }

    private List<Objeto> objetosDisponibles() {
        return objetoRepositorio.buscarDisponiblesParaSubasta(
                EstadoObjeto.APROBADO,
                List.of(EstadoSubasta.PROGRAMADA, EstadoSubasta.ACTIVA),
                ResultadoDictamen.AUTENTICO);
    }

    private Objeto validarYObtenerObjeto(Long objetoId, BindingResult errores) {
        if (objetoId == null) {
            errores.rejectValue("objetoId", "subasta.objeto.obligatorio", "Selecciona un objeto.");
            return null;
        }
        Objeto objeto = objetoRepositorio.findById(objetoId).orElse(null);
        if (objeto == null || objeto.getEstado() != EstadoObjeto.APROBADO) {
            errores.rejectValue("objetoId", "subasta.objeto.noAprobado", "El objeto no está aprobado.");
            return null;
        }
        if (subastaRepositorio.existsByObjeto_IdAndEstadoIn(objetoId,
                List.of(EstadoSubasta.PROGRAMADA, EstadoSubasta.ACTIVA))) {
            errores.rejectValue("objetoId", "subasta.objeto.vigente", "El objeto ya tiene una subasta vigente.");
            return null;
        }
        Dictamen dictamen = dictamenRepositorio.findTopByObjeto_IdOrderByEmitidoEnDesc(objetoId).orElse(null);
        if (dictamen == null || !dictamen.esFavorable()) {
            errores.rejectValue("objetoId", "subasta.objeto.sinVerificacion",
                    "Falta verificación: el objeto no tiene dictamen auténtico vigente.");
            return null;
        }
        return objeto;
    }

    private void validarFechas(SubastaFormulario formulario, BindingResult errores) {
        if (formulario.getInicio() == null) {
            errores.rejectValue("inicio", "subasta.inicio.obligatorio", "La fecha de inicio es obligatoria.");
        }
        if (formulario.getFin() == null) {
            errores.rejectValue("fin", "subasta.fin.obligatorio", "La fecha de fin es obligatoria.");
        }
        if (formulario.getInicio() != null && formulario.getFin() != null) {
            Instant inicioUtc = formulario.getInicio().atZone(ZONA_COLOMBIA).toInstant();
            Instant finUtc = formulario.getFin().atZone(ZONA_COLOMBIA).toInstant();
            if (!finUtc.isAfter(inicioUtc)) {
                errores.rejectValue("fin", "subasta.fin.posterior", "La fecha de fin debe ser posterior al inicio.");
            } else if (!finUtc.isAfter(inicioUtc.plus(Duration.ofHours(1)))) {
                errores.rejectValue("fin", "subasta.duracion.minima", "La duración mínima es de 1 hora.");
            }
            if (inicioUtc.isBefore(Instant.now(clock))) {
                errores.rejectValue("inicio", "subasta.inicio.pasado", "La fecha de inicio no puede ser en el pasado.");
            }
        }
    }
}

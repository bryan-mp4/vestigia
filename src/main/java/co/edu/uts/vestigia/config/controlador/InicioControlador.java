package co.edu.uts.vestigia.config.controlador;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.repositorio.CategoriaRepositorio;
import co.edu.uts.vestigia.catalogo.repositorio.ObjetoRepositorio;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.subastas.repositorio.PujaRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio;
import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class InicioControlador {

    private final Clock clock;
    private final SubastaRepositorio subastaRepositorio;
    private final PujaRepositorio pujaRepositorio;
    private final ObjetoRepositorio objetoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public InicioControlador(Clock clock, SubastaRepositorio subastaRepositorio,
                             PujaRepositorio pujaRepositorio, ObjetoRepositorio objetoRepositorio,
                             CategoriaRepositorio categoriaRepositorio, UsuarioRepositorio usuarioRepositorio) {
        this.clock = clock;
        this.subastaRepositorio = subastaRepositorio;
        this.pujaRepositorio = pujaRepositorio;
        this.objetoRepositorio = objetoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @GetMapping("/")
    @Transactional(readOnly = true)
    public String inicio(@AuthenticationPrincipal UsuarioPrincipal principal, Model model) {
        Instant ahora = Instant.now(clock);

        List<Subasta> todas = subastaRepositorio.findAllByOrderByFechaFinAsc();
        List<Subasta> enCurso = todas.stream()
                .filter(s -> !s.getFechaInicio().isAfter(ahora) && s.getFechaFin().isAfter(ahora))
                .sorted(Comparator.comparing(Subasta::getFechaFin))
                .limit(6)
                .collect(Collectors.toList());

        List<Subasta> proximas = todas.stream()
                .filter(s -> s.getEstado() == EstadoSubasta.PROGRAMADA && s.getFechaInicio().isAfter(ahora))
                .sorted(Comparator.comparing(Subasta::getFechaInicio))
                .limit(3)
                .collect(Collectors.toList());

        long subastasActivas = todas.stream()
                .filter(s -> !s.getFechaInicio().isAfter(ahora) && s.getFechaFin().isAfter(ahora))
                .count();
        long objetosCatalogo = objetoRepositorio.countByEstado(EstadoObjeto.APROBADO);
        long coleccionistas = usuarioRepositorio.countByRol_Nombre(NombreRol.COMPRADOR);

        Map<Long, Long> pujasPorSubasta = new HashMap<>();
        Map<Long, Long> precioActualPorSubasta = new HashMap<>();
        List<Long> idsEnCurso = enCurso.stream().map(Subasta::getId).toList();
        if (!idsEnCurso.isEmpty()) {
            for (Object[] resumen : pujaRepositorio.resumenPorSubastas(idsEnCurso)) {
                Long subastaId = (Long) resumen[0];
                pujasPorSubasta.put(subastaId, (Long) resumen[1]);
                precioActualPorSubasta.put(subastaId, (Long) resumen[2]);
            }
        }
        for (Subasta subasta : enCurso) {
            pujasPorSubasta.putIfAbsent(subasta.getId(), 0L);
            precioActualPorSubasta.putIfAbsent(subasta.getId(), subasta.getPrecioBaseCop());
        }

        model.addAttribute("ahora", ahora);
        model.addAttribute("clock", clock);
        model.addAttribute("subastasActivas", subastasActivas);
        model.addAttribute("objetosCatalogo", objetosCatalogo);
        model.addAttribute("coleccionistas", coleccionistas);
        model.addAttribute("destacadas", enCurso);
        model.addAttribute("proximas", proximas);
        model.addAttribute("pujasPorSubasta", pujasPorSubasta);
        model.addAttribute("precioActualPorSubasta", precioActualPorSubasta);

        List<Categoria> categorias = categoriaRepositorio.findByActivaTrueOrderByNombreAsc();
        Map<Long, Long> objetosPorCategoria = new HashMap<>();
        for (Object[] conteo : objetoRepositorio.contarPorCategoria(EstadoObjeto.APROBADO)) {
            objetosPorCategoria.put((Long) conteo[0], (Long) conteo[1]);
        }
        model.addAttribute("categorias", categorias);
        model.addAttribute("objetosPorCategoria", objetosPorCategoria);

        if (principal != null) {
            String rol = principal.getNombreRol();
            String panel = switch (rol) {
                case "ADMINISTRADOR" -> "/admin/inicio";
                case "VENDEDOR" -> "/vendedor/inicio";
                case "COMPRADOR" -> "/comprador/inicio";
                case "TASADOR" -> "/tasador/inicio";
                case "MODERADOR" -> "/moderador/inicio";
                default -> "/";
            };
            model.addAttribute("panelUrl", panel);
            model.addAttribute("nombreUsuario", principal.getNombre());
        }

        return "index";
    }
}

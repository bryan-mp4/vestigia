package co.edu.uts.vestigia.subastas.controlador;

import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.disputas.modelo.Disputa;
import co.edu.uts.vestigia.disputas.repositorio.DisputaRepositorio;
import co.edu.uts.vestigia.seguridad.UsuarioPrincipal;
import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Puja;
import co.edu.uts.vestigia.subastas.modelo.ResultadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.subastas.repositorio.PujaRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.repositorio.UsuarioRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Controller
public class SubastaDetalleControlador {

    private final Clock clock;
    private final SubastaRepositorio subastaRepositorio;
    private final PujaRepositorio pujaRepositorio;
    private final DisputaRepositorio disputaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public SubastaDetalleControlador(Clock clock, SubastaRepositorio subastaRepositorio,
                                    PujaRepositorio pujaRepositorio,
                                    DisputaRepositorio disputaRepositorio,
                                    UsuarioRepositorio usuarioRepositorio) {
        this.clock = clock;
        this.subastaRepositorio = subastaRepositorio;
        this.pujaRepositorio = pujaRepositorio;
        this.disputaRepositorio = disputaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @GetMapping("/subastas/{id:\\d+}")
    @Transactional(readOnly = true)
    public String detalle(@PathVariable Long id,
                          @RequestParam(defaultValue = "0") int page,
                          @AuthenticationPrincipal UsuarioPrincipal principal,
                          Model model) {
        Subasta subasta = subastaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Objeto objeto = subasta.getObjeto();
        long numPujas = pujaRepositorio.countBySubasta_Id(subasta.getId());
        Long mejorMonto = pujaRepositorio.findTopBySubasta_IdOrderByMontoCopDesc(subasta.getId())
                .map(Puja::getMontoCop)
                .orElse(null);
        long precioActual = mejorMonto == null ? subasta.getPrecioBaseCop() : mejorMonto;
        long montoMinimo = mejorMonto == null ? subasta.getPrecioBaseCop()
                : mejorMonto + subasta.getIncrementoMinimoCop();

        Pageable pageable = PageRequest.of(Math.max(page, 0), 10,
                Sort.by(Sort.Direction.DESC, "fechaHora"));
        Page<Puja> historial = pujaRepositorio.findBySubasta_IdOrderByFechaHoraDesc(id, pageable);

        Instant ahora = Instant.now(clock);
        Disputa disputa = disputaRepositorio.findBySubasta_Id(id).orElse(null);
        Usuario usuario = principal == null ? null : usuarioRepositorio
                .findByCorreoIgnoreCase(principal.getUsername()).orElse(null);

        boolean finalizadaConGanador = subasta.getEstado() == EstadoSubasta.FINALIZADA
                && subasta.getResultado() == ResultadoSubasta.CON_GANADOR
                && subasta.getGanador() != null;
        boolean dentroDePlazo = subasta.getFechaFin().plus(7, ChronoUnit.DAYS).isAfter(ahora);
        boolean esGanador = usuario != null && subasta.getGanador() != null
                && subasta.getGanador().getId().equals(usuario.getId());
        boolean esVendedor = usuario != null
                && objeto.getVendedor().getId().equals(usuario.getId());
        boolean puedeAbrirDisputa = finalizadaConGanador && dentroDePlazo
                && (esGanador || esVendedor) && disputa == null;

        model.addAttribute("subasta", subasta);
        model.addAttribute("objeto", objeto);
        model.addAttribute("numPujas", numPujas);
        model.addAttribute("precioActual", precioActual);
        model.addAttribute("montoMinimo", montoMinimo);
        model.addAttribute("estadoEfectivo", subasta.estadoEfectivo(ahora));
        model.addAttribute("ahora", ahora);
        model.addAttribute("clock", clock);
        model.addAttribute("historial", historial);
        model.addAttribute("page", page);
        model.addAttribute("disputa", disputa);
        model.addAttribute("puedeAbrirDisputa", puedeAbrirDisputa);
        model.addAttribute("puedeVerDisputa", disputa != null && usuario != null && disputa.involucraA(usuario));
        return "subastas/detalle";
    }
}

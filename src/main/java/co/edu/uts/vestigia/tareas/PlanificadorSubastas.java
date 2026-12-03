package co.edu.uts.vestigia.tareas;

import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.ResultadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Notificacion;
import co.edu.uts.vestigia.subastas.modelo.Seguimiento;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.subastas.modelo.TipoNotificacion;
import co.edu.uts.vestigia.subastas.repositorio.NotificacionRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.PujaRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SeguimientoRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.SubastaRepositorio;
import co.edu.uts.vestigia.verificacion.modelo.Dictamen;
import co.edu.uts.vestigia.verificacion.repositorio.DictamenRepositorio;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Component
public class PlanificadorSubastas {

    private final Clock clock;
    private final SubastaRepositorio subastaRepositorio;
    private final PujaRepositorio pujaRepositorio;
    private final DictamenRepositorio dictamenRepositorio;
    private final SeguimientoRepositorio seguimientoRepositorio;
    private final NotificacionRepositorio notificacionRepositorio;

    public PlanificadorSubastas(Clock clock, SubastaRepositorio subastaRepositorio, PujaRepositorio pujaRepositorio,
                                DictamenRepositorio dictamenRepositorio, SeguimientoRepositorio seguimientoRepositorio,
                                NotificacionRepositorio notificacionRepositorio) {
        this.clock = clock;
        this.subastaRepositorio = subastaRepositorio;
        this.pujaRepositorio = pujaRepositorio;
        this.dictamenRepositorio = dictamenRepositorio;
        this.seguimientoRepositorio = seguimientoRepositorio;
        this.notificacionRepositorio = notificacionRepositorio;
    }

    @Scheduled(fixedDelay = 30000)
    @Transactional
    public void sincronizarEstados() {
        Instant ahora = Instant.now(clock);
        List<Subasta> subastas = subastaRepositorio.findAll();
        for (Subasta subasta : subastas) {
            if (subasta.getEstado() == EstadoSubasta.PROGRAMADA) {
                Dictamen dictamen = dictamenRepositorio.findTopByObjeto_IdOrderByEmitidoEnDesc(subasta.getObjeto().getId()).orElse(null);
                boolean favorable = dictamen != null && dictamen.esFavorable();
                if (!ahora.isBefore(subasta.getFechaFin())) {
                    subasta.setEstado(EstadoSubasta.FINALIZADA);
                    subasta.setResultado(ResultadoSubasta.DESIERTA);
                    subasta.setSinVerificacion(!favorable);
                    subastaRepositorio.save(subasta);
                } else if (!ahora.isBefore(subasta.getFechaInicio())) {
                    if (favorable) {
                        subasta.setEstado(EstadoSubasta.ACTIVA);
                        subasta.setSinVerificacion(false);
                        subastaRepositorio.save(subasta);
                    } else {
                        subasta.setSinVerificacion(true);
                        subastaRepositorio.save(subasta);
                    }
                } else {
                    subasta.setSinVerificacion(!favorable);
                    subastaRepositorio.save(subasta);
                }
            } else if (subasta.getEstado() == EstadoSubasta.ACTIVA) {
                // aviso por cerrar (una sola vez por seguidor)
                if (ahora.isBefore(subasta.getFechaFin())) {
                    long minutosRestantes = java.time.Duration.between(ahora, subasta.getFechaFin()).toMinutes();
                    if (minutosRestantes <= 60) {
                        String clave = "POR_CERRAR:" + subasta.getId();
                        for (Seguimiento seg : seguimientoRepositorio.findBySubasta_Id(subasta.getId())) {
                            if (!notificacionRepositorio.existsByUsuario_IdAndClaveEvento(seg.getUsuario().getId(), clave)) {
                                notificacionRepositorio.save(new Notificacion(seg.getUsuario(), subasta,
                                        TipoNotificacion.POR_CERRAR, clave,
                                        "La subasta \"" + subasta.getObjeto().getNombre() + "\" cierra en menos de una hora."));
                            }
                        }
                    }
                }
                if (!ahora.isBefore(subasta.getFechaFin())) {
                    subasta.setEstado(EstadoSubasta.FINALIZADA);
                    var pujas = pujaRepositorio.findBySubasta_IdOrderByMontoCopDesc(subasta.getId());
                    if (pujas.isEmpty()) {
                        subasta.setResultado(ResultadoSubasta.DESIERTA);
                    } else {
                        subasta.setResultado(ResultadoSubasta.CON_GANADOR);
                        subasta.setGanador(pujas.get(0).getComprador());
                        subasta.setPrecioFinalCop(pujas.get(0).getMontoCop());
                    }
                    subastaRepositorio.save(subasta);
                }
            }
        }
    }
}

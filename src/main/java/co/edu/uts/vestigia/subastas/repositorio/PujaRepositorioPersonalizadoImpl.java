package co.edu.uts.vestigia.subastas.repositorio;

import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Notificacion;
import co.edu.uts.vestigia.subastas.modelo.Puja;
import co.edu.uts.vestigia.subastas.modelo.ResultadoPuja;
import co.edu.uts.vestigia.subastas.modelo.Seguimiento;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.subastas.modelo.TipoNotificacion;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import co.edu.uts.vestigia.subastas.repositorio.SeguimientoRepositorio;
import co.edu.uts.vestigia.subastas.repositorio.NotificacionRepositorio;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Repository
public class PujaRepositorioPersonalizadoImpl implements PujaRepositorioPersonalizado {

    @PersistenceContext
    private EntityManager entityManager;

    private final Clock clock;
    private final SeguimientoRepositorio seguimientoRepositorio;
    private final NotificacionRepositorio notificacionRepositorio;

    public PujaRepositorioPersonalizadoImpl(Clock clock, SeguimientoRepositorio seguimientoRepositorio,
                                           NotificacionRepositorio notificacionRepositorio) {
        this.clock = clock;
        this.seguimientoRepositorio = seguimientoRepositorio;
        this.notificacionRepositorio = notificacionRepositorio;
    }

    @Override
    @Transactional
    public ResultadoPuja registrarPuja(Long subastaId, Long compradorId, Long monto) {
        Instant ahora = Instant.now(clock);

        Subasta subasta = entityManager.find(Subasta.class, subastaId, LockModeType.PESSIMISTIC_WRITE);
        if (subasta == null) {
            return ResultadoPuja.rechazo("La subasta no existe.", null);
        }

        Usuario comprador = entityManager.find(Usuario.class, compradorId);
        if (comprador == null || comprador.getRol().getNombre() != NombreRol.COMPRADOR) {
            return ResultadoPuja.rechazo("Solo los compradores pueden ofertar.", null);
        }

        if (subasta.getObjeto().getVendedor().getId().equals(compradorId)) {
            return ResultadoPuja.rechazo("El vendedor no puede ofertar por su propio objeto.", null);
        }

        EstadoSubasta estadoEfectivo = subasta.estadoEfectivo(ahora);
        if (estadoEfectivo != EstadoSubasta.ACTIVA) {
            return ResultadoPuja.rechazo("La subasta no está activa.", null);
        }
        if (ahora.isBefore(subasta.getFechaInicio()) || !ahora.isBefore(subasta.getFechaFin())) {
            return ResultadoPuja.rechazo("La subasta está fuera de plazo.", null);
        }

        // actualizar estado persistido si corresponde
        if (subasta.getEstado() != EstadoSubasta.ACTIVA) {
            subasta.setEstado(EstadoSubasta.ACTIVA);
            entityManager.merge(subasta);
        }

        Long mejorMonto = null;
        Usuario compradorAnterior = null;
        var pujas = entityManager.createQuery(
                        "select p from Puja p where p.subasta.id = :sid order by p.montoCop desc", Puja.class)
                .setParameter("sid", subastaId)
                .setMaxResults(1)
                .getResultList();
        if (!pujas.isEmpty()) {
            mejorMonto = pujas.get(0).getMontoCop();
            compradorAnterior = pujas.get(0).getComprador();
            if (compradorAnterior.getId().equals(compradorId)) {
                return ResultadoPuja.rechazo("Ya tienes la puja más alta; no puedes ofertar de nuevo.", mejorMonto);
            }
        }

        long minimo = (mejorMonto == null) ? subasta.getPrecioBaseCop()
                : mejorMonto + subasta.getIncrementoMinimoCop();

        if (monto == null || monto < minimo) {
            return ResultadoPuja.rechazo("El monto es menor que el mínimo vigente.", minimo);
        }

        Puja puja = new Puja(subasta, comprador, monto, ahora);
        entityManager.persist(puja);
        entityManager.flush();

        // seguimiento automático
        if (!seguimientoRepositorio.existsByUsuario_IdAndSubasta_Id(compradorId, subastaId)) {
            seguimientoRepositorio.save(new Seguimiento(comprador, subasta));
        }

        // aviso "Te superaron" al postor anterior
        if (compradorAnterior != null && !compradorAnterior.getId().equals(compradorId)) {
            String clave = "SUPERADO:" + subastaId + ":" + puja.getId();
            if (!notificacionRepositorio.existsByUsuario_IdAndClaveEvento(compradorAnterior.getId(), clave)) {
                notificacionRepositorio.save(new Notificacion(compradorAnterior, subasta,
                        TipoNotificacion.SUPERADO, clave,
                        "Tu oferta en la subasta \"" + subasta.getObjeto().getNombre() + "\" fue superada."));
            }
        }

        return ResultadoPuja.exito(puja, minimo);
    }
}

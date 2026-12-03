package co.edu.uts.vestigia.subastas.repositorio;

import co.edu.uts.vestigia.subastas.modelo.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificacionRepositorio extends JpaRepository<Notificacion, Long> {

    long countByUsuario_IdAndLeidaEnIsNull(Long usuarioId);

    List<Notificacion> findByUsuario_IdOrderByCreadaEnDesc(Long usuarioId);

    boolean existsByUsuario_IdAndClaveEvento(Long usuarioId, String claveEvento);
}

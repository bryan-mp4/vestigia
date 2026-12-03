package co.edu.uts.vestigia.disputas.repositorio;

import co.edu.uts.vestigia.disputas.modelo.MensajeDisputa;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensajeDisputaRepositorio extends JpaRepository<MensajeDisputa, Long> {

    @EntityGraph(attributePaths = {"autor"})
    List<MensajeDisputa> findByDisputa_IdOrderByCreadoEnAsc(Long disputaId);
}

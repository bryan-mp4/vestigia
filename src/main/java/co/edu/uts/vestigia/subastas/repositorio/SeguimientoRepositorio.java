package co.edu.uts.vestigia.subastas.repositorio;

import co.edu.uts.vestigia.subastas.modelo.Seguimiento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeguimientoRepositorio extends JpaRepository<Seguimiento, Long> {

    Optional<Seguimiento> findByUsuario_IdAndSubasta_Id(Long usuarioId, Long subastaId);

    @EntityGraph(attributePaths = {"subasta", "subasta.objeto"})
    List<Seguimiento> findByUsuario_IdOrderByCreadoEnDesc(Long usuarioId);

    boolean existsByUsuario_IdAndSubasta_Id(Long usuarioId, Long subastaId);

    List<Seguimiento> findBySubasta_Id(Long subastaId);
}

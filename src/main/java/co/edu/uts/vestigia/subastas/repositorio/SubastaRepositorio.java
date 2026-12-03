package co.edu.uts.vestigia.subastas.repositorio;

import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
import co.edu.uts.vestigia.subastas.modelo.Subasta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SubastaRepositorio extends JpaRepository<Subasta, Long> {

    @EntityGraph(attributePaths = {"objeto", "objeto.categoria", "ganador"})
    @Query("select distinct s from Subasta s order by s.creadoEn desc")
    List<Subasta> findAllByOrderByCreadoEnDesc();

    @EntityGraph(attributePaths = {"objeto", "objeto.categoria", "objeto.imagenes", "ganador"})
    @Query("select distinct s from Subasta s order by s.fechaFin asc")
    List<Subasta> findAllByOrderByFechaFinAsc();

    long countByFechaInicioLessThanEqualAndFechaFinGreaterThan(Instant inicio, Instant fin);

    @EntityGraph(attributePaths = {"objeto", "objeto.categoria", "ganador"})
    @Query("select distinct s from Subasta s where s.estado = :estado order by s.fechaInicio asc")
    List<Subasta> findByEstadoOrderByFechaInicioAsc(@Param("estado") EstadoSubasta estado);

    @EntityGraph(attributePaths = {"objeto", "objeto.categoria", "objeto.imagenes", "ganador"})
    @Query("select distinct s from Subasta s where s.objeto.id = :objetoId order by s.creadoEn desc")
    List<Subasta> findByObjeto_IdOrderByCreadoEnDesc(@Param("objetoId") Long objetoId);

    boolean existsByObjeto_IdAndEstadoIn(Long objetoId, Collection<EstadoSubasta> estados);

    @EntityGraph(attributePaths = {"objeto", "objeto.categoria", "objeto.imagenes", "ganador"})
    Optional<Subasta> findById(Long id);
}

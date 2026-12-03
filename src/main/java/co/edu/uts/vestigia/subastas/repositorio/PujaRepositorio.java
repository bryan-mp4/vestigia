package co.edu.uts.vestigia.subastas.repositorio;

import co.edu.uts.vestigia.subastas.modelo.Puja;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PujaRepositorio extends JpaRepository<Puja, Long>, PujaRepositorioPersonalizado {

    @EntityGraph(attributePaths = {"comprador"})
    List<Puja> findBySubasta_IdOrderByMontoCopDesc(Long subastaId);

    @EntityGraph(attributePaths = {"comprador"})
    Page<Puja> findBySubasta_IdOrderByFechaHoraDesc(Long subastaId, Pageable pageable);

    Optional<Puja> findTopBySubasta_IdOrderByMontoCopDesc(Long subastaId);

    long countBySubasta_Id(Long subastaId);

    @Query("""
            select p.subasta.id, count(p), max(p.montoCop)
            from Puja p
            where p.subasta.id in :subastaIds
            group by p.subasta.id
            """)
    List<Object[]> resumenPorSubastas(@Param("subastaIds") Collection<Long> subastaIds);
}

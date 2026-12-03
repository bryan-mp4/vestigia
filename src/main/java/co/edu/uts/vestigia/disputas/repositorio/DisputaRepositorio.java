package co.edu.uts.vestigia.disputas.repositorio;

import co.edu.uts.vestigia.disputas.modelo.Disputa;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DisputaRepositorio extends JpaRepository<Disputa, Long> {

    @EntityGraph(attributePaths = {"subasta", "subasta.objeto", "subasta.objeto.vendedor",
            "subasta.ganador", "iniciadaPor", "moderador"})
    Optional<Disputa> findBySubasta_Id(Long subastaId);

    boolean existsBySubasta_Id(Long subastaId);

    @EntityGraph(attributePaths = {"subasta", "subasta.objeto", "subasta.objeto.vendedor",
            "subasta.ganador", "iniciadaPor", "moderador"})
    List<Disputa> findAllByOrderByCreadaEnDesc();

    @EntityGraph(attributePaths = {"subasta", "subasta.objeto", "subasta.objeto.vendedor",
            "subasta.ganador", "iniciadaPor", "moderador"})
    @Query("""
            select d from Disputa d
            where d.iniciadaPor.id = :usuarioId
               or d.subasta.ganador.id = :usuarioId
               or d.subasta.objeto.vendedor.id = :usuarioId
            order by d.creadaEn desc
            """)
    List<Disputa> buscarParaParte(@Param("usuarioId") Long usuarioId);

    @Override
    @EntityGraph(attributePaths = {"subasta", "subasta.objeto", "subasta.objeto.vendedor",
            "subasta.ganador", "iniciadaPor", "moderador"})
    Optional<Disputa> findById(Long id);
}

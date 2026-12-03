package co.edu.uts.vestigia.catalogo.repositorio;

import co.edu.uts.vestigia.catalogo.modelo.RevisionPublicacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RevisionPublicacionRepositorio extends JpaRepository<RevisionPublicacion, Long> {

    List<RevisionPublicacion> findByObjeto_IdOrderByDecididaEnDesc(Long objetoId);

    @EntityGraph(attributePaths = {"objeto"})
    List<RevisionPublicacion> findByObjeto_Vendedor_IdOrderByDecididaEnDesc(Long vendedorId);
}

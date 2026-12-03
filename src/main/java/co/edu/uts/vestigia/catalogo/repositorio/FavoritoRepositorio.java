package co.edu.uts.vestigia.catalogo.repositorio;

import co.edu.uts.vestigia.catalogo.modelo.Favorito;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoritoRepositorio extends JpaRepository<Favorito, Long> {

    Optional<Favorito> findByUsuario_IdAndObjeto_Id(Long usuarioId, Long objetoId);

    @EntityGraph(attributePaths = {"objeto", "objeto.categoria"})
    List<Favorito> findByUsuario_IdOrderByCreadoEnDesc(Long usuarioId);

    boolean existsByUsuario_IdAndObjeto_Id(Long usuarioId, Long objetoId);
}

package co.edu.uts.vestigia.catalogo.repositorio;

import co.edu.uts.vestigia.catalogo.modelo.ImagenObjeto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ImagenObjetoRepositorio extends JpaRepository<ImagenObjeto, Long> {

    List<ImagenObjeto> findByObjeto_IdOrderByOrdenAsc(Long objetoId);

    List<ImagenObjeto> findByObjeto_IdInOrderByObjeto_IdAscOrdenAsc(Collection<Long> objetoIds);
}

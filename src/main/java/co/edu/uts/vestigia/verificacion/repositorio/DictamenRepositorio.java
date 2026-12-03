package co.edu.uts.vestigia.verificacion.repositorio;

import co.edu.uts.vestigia.verificacion.modelo.Dictamen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DictamenRepositorio extends JpaRepository<Dictamen, Long> {

    Optional<Dictamen> findTopByObjeto_IdOrderByEmitidoEnDesc(Long objetoId);
}

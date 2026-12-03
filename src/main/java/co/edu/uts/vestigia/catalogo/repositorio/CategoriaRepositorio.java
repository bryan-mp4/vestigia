package co.edu.uts.vestigia.catalogo.repositorio;

import co.edu.uts.vestigia.catalogo.modelo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByNombreIgnoreCase(String nombre);

    List<Categoria> findByActivaTrueOrderByNombreAsc();
}

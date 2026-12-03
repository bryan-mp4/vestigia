package co.edu.uts.vestigia.usuarios.repositorio;

import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import co.edu.uts.vestigia.usuarios.modelo.NombreRol;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    @EntityGraph(attributePaths = "rol")
    Page<Usuario> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "rol")
    Page<Usuario> findByRol_Nombre(NombreRol nombreRol, Pageable pageable);

    @EntityGraph(attributePaths = "rol")
    Page<Usuario> findByActivo(boolean activo, Pageable pageable);

    @EntityGraph(attributePaths = "rol")
    Page<Usuario> findByRol_NombreAndActivo(NombreRol nombreRol, boolean activo, Pageable pageable);

    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findById(Long id);

    long countByRol_Nombre(NombreRol nombreRol);
}

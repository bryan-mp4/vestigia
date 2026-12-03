package co.edu.uts.vestigia.catalogo.repositorio;

import co.edu.uts.vestigia.catalogo.modelo.EstadoObjeto;
import co.edu.uts.vestigia.catalogo.modelo.Objeto;
import co.edu.uts.vestigia.subastas.modelo.EstadoSubasta;
import co.edu.uts.vestigia.verificacion.modelo.ResultadoDictamen;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ObjetoRepositorio extends JpaRepository<Objeto, Long> {

    @EntityGraph(attributePaths = {"imagenes", "categoria"})
    @Query("select distinct o from Objeto o where o.vendedor.id = :vendedorId order by o.creadoEn desc")
    List<Objeto> findByVendedor_IdOrderByCreadoEnDesc(@Param("vendedorId") Long vendedorId);

    @EntityGraph(attributePaths = {"categoria", "vendedor"})
    List<Objeto> findByEstadoOrderByCreadoEnDesc(EstadoObjeto estado);

    long countByEstado(EstadoObjeto estado);

    long countByCategoria_IdAndEstado(Long categoriaId, EstadoObjeto estado);

    @EntityGraph(attributePaths = {"imagenes", "categoria", "vendedor"})
    Optional<Objeto> findById(Long id);

    @EntityGraph(attributePaths = {"categoria"})
    @Query("select o from Objeto o where o.estado = :estado " +
            "and (:categoriaId is null or o.categoria.id = :categoriaId) " +
            "and (:q = '' or lower(o.nombre) like lower(concat('%', :q, '%')) " +
            "or lower(o.descripcion) like lower(concat('%', :q, '%')))")
    Page<Objeto> buscarCatalogo(@Param("estado") EstadoObjeto estado,
                                @Param("q") String q,
                                @Param("categoriaId") Long categoriaId,
                                Pageable pageable);

    @Query("""
            select o.categoria.id, count(o)
            from Objeto o
            where o.estado = :estado
            group by o.categoria.id
            """)
    List<Object[]> contarPorCategoria(@Param("estado") EstadoObjeto estado);

    @EntityGraph(attributePaths = {"categoria", "vendedor"})
    @Query("""
            select o from Objeto o
            where o.estado = :estado
              and (
                not exists (select 1 from Dictamen d where d.objeto.id = o.id)
                or exists (
                  select 1 from Dictamen d
                  where d.objeto.id = o.id
                    and d.resultado = :resultado
                    and d.emitidoEn = (
                      select max(d2.emitidoEn) from Dictamen d2 where d2.objeto.id = o.id
                    )
                )
              )
            order by o.creadoEn desc
            """)
    List<Objeto> buscarColaTasador(@Param("estado") EstadoObjeto estado,
                                   @Param("resultado") ResultadoDictamen resultado);

    @EntityGraph(attributePaths = {"categoria", "vendedor"})
    @Query("""
            select o from Objeto o
            where o.estado = :estado
              and not exists (
                select 1 from Subasta s
                where s.objeto.id = o.id and s.estado in :estadosVigentes
              )
              and exists (
                select 1 from Dictamen d
                where d.objeto.id = o.id
                  and d.resultado = :resultado
                  and d.emitidoEn = (
                    select max(d2.emitidoEn) from Dictamen d2 where d2.objeto.id = o.id
                  )
              )
            order by o.creadoEn desc
            """)
    List<Objeto> buscarDisponiblesParaSubasta(@Param("estado") EstadoObjeto estado,
                                              @Param("estadosVigentes") Collection<EstadoSubasta> estadosVigentes,
                                              @Param("resultado") ResultadoDictamen resultado);
}

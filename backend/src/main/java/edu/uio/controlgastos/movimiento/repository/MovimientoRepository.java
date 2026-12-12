package edu.uio.controlgastos.movimiento.repository;

import edu.uio.controlgastos.movimiento.model.Movimiento;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Acceso a datos de los movimientos. Las consultas filtran por usuario:
 * nadie puede ver ni tocar los movimientos de otro.
 */
public interface MovimientoRepository extends JpaRepository<Movimiento, Long>, JpaSpecificationExecutor<Movimiento> {

    /**
     * Búsqueda paginada: Spring Data agrega LIMIT/OFFSET y hace el COUNT(*) con los mismos filtros.
     * La categoría se trae en la misma consulta (evita una consulta extra por movimiento).
     */
    @Override
    @EntityGraph(attributePaths = "categoria")
    Page<Movimiento> findAll(Specification<Movimiento> filtros, Pageable pagina);

    Optional<Movimiento> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByCategoriaId(Long categoriaId);

    /** Suma por categoría de los movimientos del usuario entre dos fechas (incluidas). */
    @Query("""
            select new edu.uio.controlgastos.movimiento.repository.TotalPorCategoria(
                       c.id, c.nombre, c.tipo, sum(m.monto))
            from Movimiento m join m.categoria c
            where m.usuarioId = :usuarioId and m.fecha between :desde and :hasta
            group by c.id, c.nombre, c.tipo
            order by sum(m.monto) desc, c.nombre
            """)
    List<TotalPorCategoria> totalesPorCategoria(
            @Param("usuarioId") Long usuarioId, @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    /** Asigna al usuario los movimientos creados antes de que existiera el login. */
    @Modifying
    @Query("update Movimiento m set m.usuarioId = :usuarioId where m.usuarioId is null")
    int asignarSinDueno(@Param("usuarioId") Long usuarioId);
}

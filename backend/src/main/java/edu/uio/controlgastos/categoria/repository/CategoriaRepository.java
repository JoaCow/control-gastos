package edu.uio.controlgastos.categoria.repository;

import edu.uio.controlgastos.categoria.model.Categoria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Acceso a datos de las categorías. Todas las consultas filtran por usuario:
 * nadie puede ver ni tocar las categorías de otro.
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findAllByUsuarioIdOrderByNombreAsc(Long usuarioId);

    Optional<Categoria> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByUsuarioIdAndNombreIgnoreCase(Long usuarioId, String nombre);

    boolean existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(Long usuarioId, String nombre, Long id);

    /** Asigna al usuario las categorías creadas antes de que existiera el login. */
    @Modifying
    @Query("update Categoria c set c.usuarioId = :usuarioId where c.usuarioId is null")
    int asignarSinDueno(@Param("usuarioId") Long usuarioId);
}

package edu.uio.controlgastos.gastofijo.repository;

import edu.uio.controlgastos.gastofijo.model.GastoFijo;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a los gastos fijos. El servicio depende de esta interfaz y no de
 * {@link JdbcGastoFijoRepository}: se podría cambiar JDBC por JPA (o por una lista en memoria
 * en las pruebas) sin tocar el servicio (inversión de dependencias).
 */
public interface GastoFijoRepository {

    /** Los gastos fijos del usuario, del próximo pago más cercano al más lejano. */
    List<GastoFijo> listarPorUsuario(Long usuarioId);

    /** Un gasto fijo solo si es de ese usuario. */
    Optional<GastoFijo> buscarPorId(Long usuarioId, Long id);

    /** Si el usuario ya tiene un gasto fijo con ese nombre (sin distinguir mayúsculas). */
    boolean existeNombre(Long usuarioId, String nombre);

    /** Inserta el gasto fijo y le asigna el id que generó la base. */
    GastoFijo guardar(GastoFijo gastoFijo);

    /** Entrega al usuario los gastos fijos sin dueño; devuelve cuántos se asignaron. */
    int asignarSinDueno(Long usuarioId);
}

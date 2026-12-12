package edu.uio.controlgastos.movimiento.service;

import edu.uio.controlgastos.movimiento.dto.FiltroMovimientos;
import edu.uio.controlgastos.movimiento.dto.MovimientoRequest;
import edu.uio.controlgastos.movimiento.dto.MovimientoResponse;
import edu.uio.controlgastos.movimiento.dto.ResumenResponse;
import edu.uio.controlgastos.shared.response.Pagina;
import java.time.LocalDate;
import java.util.List;

/**
 * Casos de uso de los movimientos de un usuario. El servlet depende de esta
 * interfaz y no de la implementación (principio de inversión de dependencias).
 */
public interface MovimientoService {

    /**
     * Búsqueda con filtros, orden y paginación hecha por la base de datos.
     *
     * @param orden  "fecha" (por defecto), "monto" o "categoria"
     * @param pagina desde 0
     * @param tamano entre 1 y {@link MovimientoServiceImpl#TAMANO_MAXIMO}
     */
    Pagina<MovimientoResponse> buscar(Long usuarioId, FiltroMovimientos filtro, String orden, int pagina, int tamano);

    /** Totales de ingresos, gastos y gastos por categoría entre dos fechas (incluidas). */
    ResumenResponse resumir(Long usuarioId, LocalDate desde, LocalDate hasta);

    MovimientoResponse obtener(Long usuarioId, Long id);

    MovimientoResponse crear(Long usuarioId, MovimientoRequest request);

    /**
     * Registra un lote de movimientos en una sola transacción: se guardan todos o ninguno.
     * Lo usa el servicio SOAP para cargas masivas.
     *
     * @param requests entre 1 y {@link MovimientoServiceImpl#LOTE_MAXIMO} movimientos ya validados
     * @return los movimientos guardados, en el mismo orden en que llegaron
     */
    List<MovimientoResponse> crearVarios(Long usuarioId, List<MovimientoRequest> requests);

    MovimientoResponse actualizar(Long usuarioId, Long id, MovimientoRequest request);

    void eliminar(Long usuarioId, Long id);
}

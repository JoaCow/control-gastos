package edu.uio.controlgastos.movimiento.dto;

import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import java.time.LocalDate;

/**
 * Filtros opcionales de la búsqueda de movimientos. Un valor null significa "sin ese filtro";
 * los que vienen se combinan con AND.
 *
 * @param texto       busca en la descripción y en el nombre de la categoría (sin mayúsculas ni tildes)
 * @param tipo        solo ingresos o solo gastos
 * @param categoriaId solo una categoría
 * @param desde       fecha mínima, incluida
 * @param hasta       fecha máxima, incluida
 */
public record FiltroMovimientos(
        String texto,
        TipoMovimiento tipo,
        Long categoriaId,
        LocalDate desde,
        LocalDate hasta
) {
}

package edu.uio.controlgastos.movimiento.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Totales de un período, calculados por PostgreSQL (no hace falta traer todos los movimientos).
 *
 * @param gastosPorCategoria de la categoría en la que más se gastó a la que menos
 */
public record ResumenResponse(
        LocalDate desde,
        LocalDate hasta,
        BigDecimal ingresos,
        BigDecimal gastos,
        BigDecimal balance,
        List<TotalCategoriaResponse> gastosPorCategoria
) {
}

package edu.uio.controlgastos.movimiento.dto;

import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Vista (la "V" de MVC en una API JSON): la forma en que un movimiento se devuelve en JSON.
 * Incluye el nombre y el tipo de la categoría para que el frontend no tenga que pedirlos aparte.
 */
public record MovimientoResponse(
        Long id,
        BigDecimal monto,
        LocalDate fecha,
        String descripcion,
        TipoMovimiento tipo,
        Long categoriaId,
        String categoriaNombre
) {
}

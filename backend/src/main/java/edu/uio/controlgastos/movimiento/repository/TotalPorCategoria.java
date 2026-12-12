package edu.uio.controlgastos.movimiento.repository;

import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import java.math.BigDecimal;

/** Una fila del resumen: la suma de los movimientos de una categoría (resultado de un GROUP BY). */
public record TotalPorCategoria(Long categoriaId, String nombre, TipoMovimiento tipo, BigDecimal total) {
}

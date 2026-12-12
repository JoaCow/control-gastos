package edu.uio.controlgastos.categoria.model;

/**
 * Indica si una categoría agrupa dinero que entra (INGRESO) o que sale (GASTO).
 * Cada movimiento hereda el tipo de su categoría.
 */
public enum TipoMovimiento {
    INGRESO,
    GASTO
}

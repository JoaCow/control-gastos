package edu.uio.controlgastos.movimiento.dto;

import java.math.BigDecimal;

/** Cuánto se movió en una categoría durante el período del resumen. */
public record TotalCategoriaResponse(Long categoriaId, String nombre, BigDecimal total) {
}

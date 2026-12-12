package edu.uio.controlgastos.categoria.dto;

import edu.uio.controlgastos.categoria.model.Categoria;
import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos que el cliente envía para crear o editar una categoría.
 * Ejemplo: {"nombre":"Comida","tipo":"GASTO","descripcion":"Almuerzos y supermercado"}
 */
public record CategoriaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = Categoria.LONGITUD_MAXIMA_NOMBRE,
                message = "El nombre no puede tener más de {max} caracteres")
        String nombre,

        @NotNull(message = "El tipo es obligatorio (INGRESO o GASTO)")
        TipoMovimiento tipo,

        @Size(max = Categoria.LONGITUD_MAXIMA_DESCRIPCION,
                message = "La descripción no puede tener más de {max} caracteres")
        String descripcion
) {
}

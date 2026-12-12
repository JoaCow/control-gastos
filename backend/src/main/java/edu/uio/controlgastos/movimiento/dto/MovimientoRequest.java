package edu.uio.controlgastos.movimiento.dto;

import edu.uio.controlgastos.movimiento.model.Movimiento;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos que el cliente envía para registrar o editar un movimiento.
 * Ejemplo: {"monto":3.50,"fecha":"2026-11-17","descripcion":"Almuerzo","categoriaId":1}
 */
public record MovimientoRequest(
        @NotNull(message = "El monto es obligatorio")
        @Positive(message = "El monto debe ser mayor que cero")
        @Digits(integer = Movimiento.DIGITOS_ENTEROS_MONTO, fraction = Movimiento.DECIMALES_MONTO,
                message = "El monto admite hasta {integer} dígitos enteros y {fraction} decimales")
        BigDecimal monto,

        @NotNull(message = "La fecha es obligatoria (formato AAAA-MM-DD)")
        @PastOrPresent(message = "La fecha no puede estar en el futuro")
        LocalDate fecha,

        @Size(max = Movimiento.LONGITUD_MAXIMA_DESCRIPCION,
                message = "La descripción no puede tener más de {max} caracteres")
        String descripcion,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId
) {
}

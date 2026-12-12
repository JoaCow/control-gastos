package edu.uio.controlgastos.gastofijo.dto;

import edu.uio.controlgastos.gastofijo.model.Frecuencia;
import edu.uio.controlgastos.gastofijo.model.GastoFijo;
import edu.uio.controlgastos.gastofijo.model.MedioPago;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos que el cliente envía para registrar un gasto fijo. Ejemplo:
 * {"nombre":"Internet","monto":28.50,"frecuencia":"MENSUAL","medioPago":"TARJETA_DEBITO","proximoPago":"2026-12-15"}
 */
public record GastoFijoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = GastoFijo.LONGITUD_MAXIMA_NOMBRE,
                message = "El nombre no puede tener más de {max} caracteres")
        String nombre,

        @NotNull(message = "El monto es obligatorio")
        @Positive(message = "El monto debe ser mayor que cero")
        @Digits(integer = GastoFijo.DIGITOS_ENTEROS_MONTO, fraction = GastoFijo.DECIMALES_MONTO,
                message = "El monto admite hasta {integer} dígitos enteros y {fraction} decimales")
        BigDecimal monto,

        @NotNull(message = "La frecuencia es obligatoria (SEMANAL, MENSUAL, TRIMESTRAL o ANUAL)")
        Frecuencia frecuencia,

        @NotNull(message = "El medio de pago es obligatorio "
                + "(EFECTIVO, TARJETA_DEBITO, TARJETA_CREDITO o TRANSFERENCIA)")
        MedioPago medioPago,

        @NotNull(message = "La fecha del próximo pago es obligatoria (formato AAAA-MM-DD)")
        @FutureOrPresent(message = "La fecha del próximo pago no puede estar en el pasado")
        LocalDate proximoPago
) {
}

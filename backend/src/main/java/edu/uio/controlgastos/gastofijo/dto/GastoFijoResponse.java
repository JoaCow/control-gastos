package edu.uio.controlgastos.gastofijo.dto;

import edu.uio.controlgastos.gastofijo.model.Frecuencia;
import edu.uio.controlgastos.gastofijo.model.MedioPago;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Vista (la "V" de MVC en una API JSON): la forma en que un gasto fijo se devuelve en JSON.
 * No incluye el {@code usuarioId}: el cliente ya sabe que todo lo que recibe es suyo.
 */
public record GastoFijoResponse(
        Long id,
        String nombre,
        BigDecimal monto,
        Frecuencia frecuencia,
        MedioPago medioPago,
        LocalDate proximoPago
) {
}

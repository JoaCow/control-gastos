package edu.uio.controlgastos.gastofijo.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Record (inmutable): cuánto cuestan los gastos fijos de un usuario y cuáles hay que pagar pronto.
 *
 * @param totalAnual   lo que suman todos los gastos fijos en un año
 * @param totalMensual el promedio por mes ({@code totalAnual / 12})
 * @param porPagar     los gastos cuyo próximo pago vence en {@value #DIAS_AVISO} días o menos
 *                     (incluye los atrasados), del más urgente al menos urgente
 */
public record ResumenGastosFijos(BigDecimal totalAnual, BigDecimal totalMensual, List<GastoFijo> porPagar) {

    /** Con cuántos días de anticipación un gasto aparece en {@code porPagar}. */
    public static final int DIAS_AVISO = 7;
    private static final BigDecimal MESES_POR_ANIO = BigDecimal.valueOf(12);
    private static final int DECIMALES = 2;

    public ResumenGastosFijos {
        porPagar = List.copyOf(porPagar);
    }

    /** Calcula el resumen de una lista de gastos fijos tomando {@code hoy} como referencia. */
    public static ResumenGastosFijos calcular(List<GastoFijo> gastos, LocalDate hoy) {
        BigDecimal totalAnual = gastos.stream()
                .map(gasto -> gasto.getFrecuencia().anualizar(gasto.getMonto()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(DECIMALES, RoundingMode.HALF_UP);
        BigDecimal totalMensual = totalAnual.divide(MESES_POR_ANIO, DECIMALES, RoundingMode.HALF_UP);

        LocalDate limiteAviso = hoy.plusDays(DIAS_AVISO);
        List<GastoFijo> porPagar = gastos.stream()
                .filter(gasto -> !gasto.getProximoPago().isAfter(limiteAviso))
                .sorted(Comparator.comparing(GastoFijo::getProximoPago))
                .toList();

        return new ResumenGastosFijos(totalAnual, totalMensual, porPagar);
    }
}

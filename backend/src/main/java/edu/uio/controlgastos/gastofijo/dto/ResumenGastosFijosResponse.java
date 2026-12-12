package edu.uio.controlgastos.gastofijo.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * El JSON de {@code GET /api/v1/gastos-fijos/resumen}. Ejemplo:
 * {"totalAnual":4642.00,"totalMensual":386.83,"diasAviso":7,"porPagar":[{...}]}
 *
 * @param diasAviso con cuántos días de anticipación un gasto entra en {@code porPagar}
 */
public record ResumenGastosFijosResponse(
        BigDecimal totalAnual,
        BigDecimal totalMensual,
        int diasAviso,
        List<GastoFijoResponse> porPagar
) {
}

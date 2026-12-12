package edu.uio.controlgastos.gastofijo.model;

import java.math.BigDecimal;

/**
 * Cada cuánto se repite un gasto fijo. Cada valor sabe cuántas veces se paga en un año,
 * lo que permite comparar gastos con frecuencias distintas (por ejemplo, semanal contra anual).
 */
public enum Frecuencia {
    SEMANAL(52),
    MENSUAL(12),
    TRIMESTRAL(4),
    ANUAL(1);

    private final int vecesPorAnio;

    Frecuencia(int vecesPorAnio) {
        this.vecesPorAnio = vecesPorAnio;
    }

    public int getVecesPorAnio() {
        return vecesPorAnio;
    }

    /** Cuánto suma en un año un pago de {@code monto} con esta frecuencia. */
    public BigDecimal anualizar(BigDecimal monto) {
        return monto.multiply(BigDecimal.valueOf(vecesPorAnio));
    }
}

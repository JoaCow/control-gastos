package edu.uio.controlgastos.gastofijo.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Pruebas del cálculo del resumen: totales por frecuencia y qué gastos entran en "por pagar". */
class ResumenGastosFijosTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 1);

    private static GastoFijo gasto(String nombre, String monto, Frecuencia frecuencia, LocalDate proximoPago) {
        GastoFijo gastoFijo = new GastoFijo();
        gastoFijo.setNombre(nombre);
        gastoFijo.setMonto(new BigDecimal(monto));
        gastoFijo.setFrecuencia(frecuencia);
        gastoFijo.setMedioPago(MedioPago.EFECTIVO);
        gastoFijo.setProximoPago(proximoPago);
        return gastoFijo;
    }

    @Test
    void sumaCadaGastoSegunCuantasVecesSePagaEnElAnio() {
        List<GastoFijo> gastos = List.of(
                gasto("Arriendo", "250.00", Frecuencia.MENSUAL, HOY.plusDays(30)),     // 3000.00
                gasto("Bus", "5.00", Frecuencia.SEMANAL, HOY.plusDays(30)),            //  260.00
                gasto("Gimnasio", "90.00", Frecuencia.TRIMESTRAL, HOY.plusDays(30)),   //  360.00
                gasto("Dominio", "12.00", Frecuencia.ANUAL, HOY.plusDays(30)));        //   12.00

        ResumenGastosFijos resumen = ResumenGastosFijos.calcular(gastos, HOY);

        assertThat(resumen.totalAnual()).isEqualByComparingTo("3632.00");
        assertThat(resumen.totalMensual()).isEqualByComparingTo("302.67"); // 3632 / 12 = 302.666…
        assertThat(resumen.totalMensual().scale()).isEqualTo(2);
    }

    @Test
    void porPagarIncluyeLosAtrasadosYLosQueVencenDentroDelAvisoOrdenadosPorFecha() {
        GastoFijo atrasado = gasto("Luz", "20.00", Frecuencia.MENSUAL, HOY.minusDays(2));
        GastoFijo enElLimite = gasto("Internet", "28.50", Frecuencia.MENSUAL,
                HOY.plusDays(ResumenGastosFijos.DIAS_AVISO));
        GastoFijo hoy = gasto("Bus", "5.00", Frecuencia.SEMANAL, HOY);
        GastoFijo lejano = gasto("Gimnasio", "90.00", Frecuencia.TRIMESTRAL,
                HOY.plusDays(ResumenGastosFijos.DIAS_AVISO + 1L));

        ResumenGastosFijos resumen = ResumenGastosFijos.calcular(List.of(enElLimite, lejano, hoy, atrasado), HOY);

        assertThat(resumen.porPagar()).containsExactly(atrasado, hoy, enElLimite);
    }

    @Test
    void sinGastosLosTotalesSonCeroYNoHayNadaPorPagar() {
        ResumenGastosFijos resumen = ResumenGastosFijos.calcular(List.of(), HOY);

        assertThat(resumen.totalAnual()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(resumen.totalMensual()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(resumen.porPagar()).isEmpty();
    }
}

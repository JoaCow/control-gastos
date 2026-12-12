package edu.uio.controlgastos.movimiento.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import edu.uio.controlgastos.shared.exception.SolicitudInvalidaException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

/** Pruebas de la lista blanca de órdenes. */
class OrdenMovimientosTest {

    @Test
    void sinOrdenSeUsaLaFecha() {
        assertThat(OrdenMovimientos.desdeTexto(null)).isEqualTo(OrdenMovimientos.FECHA);
        assertThat(OrdenMovimientos.desdeTexto("  ")).isEqualTo(OrdenMovimientos.FECHA);
    }

    @Test
    void aceptaLosValoresPermitidosSinImportarMayusculas() {
        assertThat(OrdenMovimientos.desdeTexto("MONTO")).isEqualTo(OrdenMovimientos.MONTO);
        assertThat(OrdenMovimientos.desdeTexto(" categoria ")).isEqualTo(OrdenMovimientos.CATEGORIA);
    }

    @Test
    void cualquierOtroValorSeRechazaSinLlegarAlSql() {
        assertThatThrownBy(() -> OrdenMovimientos.desdeTexto("descripcion; DROP TABLE movimientos"))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("fecha, monto, categoria");
    }

    @Test
    void todosLosOrdenesTerminanEnElIdParaQueSeanEstables() {
        for (OrdenMovimientos orden : OrdenMovimientos.values()) {
            Sort.Order ultimo = orden.criterio().stream().reduce((primero, segundo) -> segundo).orElseThrow();
            assertThat(ultimo.getProperty()).isEqualTo("id");
        }
    }
}

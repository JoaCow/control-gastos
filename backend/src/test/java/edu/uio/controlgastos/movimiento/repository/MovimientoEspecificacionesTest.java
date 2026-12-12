package edu.uio.controlgastos.movimiento.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Pruebas de cómo se prepara el texto de búsqueda antes de enviarlo como parámetro. */
class MovimientoEspecificacionesTest {

    @Test
    void normalizarQuitaEspaciosMayusculasYTildes() {
        assertThat(MovimientoEspecificaciones.normalizar("  Almuerzo ECONÓMICO Ñandú ")).isEqualTo("almuerzo economico nandu");
    }

    @Test
    void escaparComodinesHaceQueSeBusquenComoTexto() {
        assertThat(MovimientoEspecificaciones.escaparComodines("50%_off\\")).isEqualTo("50\\%\\_off\\\\");
    }

    @Test
    void unIntentoDeInyeccionQuedaComoTextoNormal() {
        // No se concatena al SQL: solo se normaliza y viaja como parámetro del LIKE.
        assertThat(MovimientoEspecificaciones.escaparComodines(MovimientoEspecificaciones.normalizar("' OR '1'='1")))
                .isEqualTo("' or '1'='1");
    }
}

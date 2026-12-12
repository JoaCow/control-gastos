package edu.uio.controlgastos.autenticacion.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Pruebas de la validación de cédula. Las cédulas son números que cumplen (o no) el algoritmo;
 * no se usan cédulas de personas reales conocidas.
 */
class CedulaEcuatorianaTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "0931811087", // la del ejemplo del gist
            "1710034065", // Pichincha
            "3000000004", // provincia 30: emitida en el exterior
            "0900000001", // suma 9: el gist la rechaza por error (calcula 91); el dígito correcto es 1
    })
    void aceptaCedulasQueCumplenElAlgoritmo(String cedula) {
        assertThat(CedulaEcuatoriana.motivoInvalida(cedula)).isEmpty();
        assertThat(CedulaEcuatoriana.esValida(cedula)).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"123", "17100340651", "17100340a5", "171003406 ", "１７１００３４０６５"})
    void exigeExactamenteDiezNumeros(String cedula) {
        assertThat(CedulaEcuatoriana.motivoInvalida(cedula)).contains(CedulaEcuatoriana.MENSAJE_LONGITUD);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0010034065", "2510034065", "2910034065", "9910034065"})
    void exigeUnaProvinciaValida(String cedula) {
        assertThat(CedulaEcuatoriana.motivoInvalida(cedula)).contains(CedulaEcuatoriana.MENSAJE_PROVINCIA);
    }

    @Test
    void elTercerDigitoDebeSerMenorQueSeis() {
        assertThat(CedulaEcuatoriana.motivoInvalida("1760034065")).contains(CedulaEcuatoriana.MENSAJE_TERCER_DIGITO);
    }

    @Test
    void rechazaUnDigitoVerificadorEquivocado() {
        assertThat(CedulaEcuatoriana.motivoInvalida("1710034064")).contains(CedulaEcuatoriana.MENSAJE_VERIFICADOR);
    }

    @Test
    void calculaElDigitoVerificadorPasoAPaso() {
        // 1 7 1 0 0 3 4 0 6 × 2 1 2 1 2 1 2 1 2 → 2 7 2 0 0 3 8 0 12→3 → suma 25 → 30 − 25 = 5
        assertThat(CedulaEcuatoriana.digitoVerificador("1710034065")).isEqualTo(5);
        // Suma 10 (múltiplo de 10): el dígito es 0, no 10.
        assertThat(CedulaEcuatoriana.digitoVerificador("0109000000")).isZero();
    }
}

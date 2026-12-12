package edu.uio.controlgastos.autenticacion.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/** Pruebas del cifrado de contraseñas (con pocas iteraciones para que sean rápidas). */
class CifradorPbkdf2Test {

    private static final int ITERACIONES_DE_PRUEBA = 1_000;

    private final CifradorPbkdf2 cifrador = new CifradorPbkdf2(ITERACIONES_DE_PRUEBA);

    @Test
    void laContrasenaCorrectaCoincideYUnaIncorrectaNo() {
        String cifrada = cifrador.cifrar("clave-secreta-123");

        assertThat(cifrador.coincide("clave-secreta-123", cifrada)).isTrue();
        assertThat(cifrador.coincide("clave-secreta-124", cifrada)).isFalse();
    }

    @Test
    void noGuardaLaContrasenaYUsaUnaSalDistintaCadaVez() {
        String primera = cifrador.cifrar("clave-secreta-123");
        String segunda = cifrador.cifrar("clave-secreta-123");

        assertThat(primera).doesNotContain("clave-secreta-123").startsWith("pbkdf2-sha256$1000$");
        assertThat(primera).isNotEqualTo(segunda);
    }

    @Test
    void unTextoConFormatoDesconocidoNoCoincide() {
        assertThat(cifrador.coincide("clave", "texto-cualquiera")).isFalse();
    }

    @Test
    void rechazaIteracionesInvalidas() {
        assertThatThrownBy(() -> new CifradorPbkdf2(0)).isInstanceOf(IllegalArgumentException.class);
    }
}

package edu.uio.controlgastos.autenticacion.service;

import java.util.Optional;

/**
 * Valida una cédula de identidad ecuatoriana (persona natural, 10 dígitos).
 *
 * <p>Sigue el algoritmo del gist de vickoman (https://gist.github.com/vickoman/7800717), es decir,
 * el "módulo 10" del Registro Civil:</p>
 * <ol>
 *   <li>Deben ser exactamente 10 números.</li>
 *   <li>Los dos primeros son la provincia: 01 a 24 (o 30, cédulas emitidas en el exterior).</li>
 *   <li>El tercero es menor que 6 (6 y 9 se usan en el RUC de instituciones públicas y sociedades).</li>
 *   <li>Los 9 primeros se multiplican por 2, 1, 2, 1…; si un producto pasa de 9 se le resta 9, y se suma todo.</li>
 *   <li>El décimo dígito (verificador) debe ser lo que le falta a esa suma para llegar a la decena
 *       siguiente: {@code (10 - suma % 10) % 10}.</li>
 * </ol>
 * Diferencias con el gist: el gist no revisa que sean solo números ni el tercer dígito, no acepta la
 * provincia 30, y calcula la decena con el primer dígito de la suma, lo que falla cuando la suma es
 * exactamente 9 (da 91 en vez de 1). Aquí se usa el módulo, que da el mismo resultado en los demás casos.
 */
public final class CedulaEcuatoriana {

    public static final int LONGITUD = 10;
    static final String MENSAJE_LONGITUD = "La cédula debe tener exactamente 10 números";
    static final String MENSAJE_PROVINCIA =
            "Los dos primeros números de la cédula deben ser una provincia (01 a 24, o 30 si se emitió en el exterior)";
    static final String MENSAJE_TERCER_DIGITO = "El tercer número de la cédula debe ser menor que 6";
    static final String MENSAJE_VERIFICADOR = "La cédula no es válida: revisa que la hayas escrito bien";

    private static final String PATRON_DIEZ_NUMEROS = "\\d{" + LONGITUD + "}";
    private static final int PROVINCIA_MINIMA = 1;
    private static final int PROVINCIA_MAXIMA = 24;
    private static final int PROVINCIA_EXTERIOR = 30;
    private static final int TERCER_DIGITO_MAXIMO = 5;
    private static final int[] COEFICIENTES = {2, 1, 2, 1, 2, 1, 2, 1, 2};
    private static final int MAXIMO_UN_DIGITO = 9;
    private static final int DECENA = 10;

    private CedulaEcuatoriana() {
    }

    /**
     * Revisa la cédula y devuelve el motivo por el que no es válida, o vacío si es correcta.
     * No lanza excepciones: decide qué hacer quien la llama (el servicio responde 400).
     */
    public static Optional<String> motivoInvalida(String cedula) {
        if (cedula == null || !cedula.matches(PATRON_DIEZ_NUMEROS)) {
            return Optional.of(MENSAJE_LONGITUD);
        }
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        boolean provinciaValida = (provincia >= PROVINCIA_MINIMA && provincia <= PROVINCIA_MAXIMA)
                || provincia == PROVINCIA_EXTERIOR;
        if (!provinciaValida) {
            return Optional.of(MENSAJE_PROVINCIA);
        }
        if (digito(cedula, 2) > TERCER_DIGITO_MAXIMO) {
            return Optional.of(MENSAJE_TERCER_DIGITO);
        }
        if (digitoVerificador(cedula) != digito(cedula, LONGITUD - 1)) {
            return Optional.of(MENSAJE_VERIFICADOR);
        }
        return Optional.empty();
    }

    public static boolean esValida(String cedula) {
        return motivoInvalida(cedula).isEmpty();
    }

    /** El dígito que debería tener la posición 10 según los 9 primeros. */
    static int digitoVerificador(String cedula) {
        int suma = 0;
        for (int posicion = 0; posicion < COEFICIENTES.length; posicion++) {
            int producto = digito(cedula, posicion) * COEFICIENTES[posicion];
            suma += producto > MAXIMO_UN_DIGITO ? producto - MAXIMO_UN_DIGITO : producto;
        }
        return (DECENA - suma % DECENA) % DECENA;
    }

    private static int digito(String cedula, int posicion) {
        return Character.digit(cedula.charAt(posicion), DECENA);
    }
}

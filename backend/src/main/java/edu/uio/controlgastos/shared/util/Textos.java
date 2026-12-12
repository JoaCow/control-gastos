package edu.uio.controlgastos.shared.util;

/** Utilidades para normalizar el texto que llega en las peticiones. */
public final class Textos {

    private Textos() {
    }

    /**
     * Quita los espacios de los extremos. Devuelve {@code null} si el texto es nulo
     * o queda vacío, para no guardar descripciones en blanco.
     */
    public static String limpiar(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.strip();
    }
}

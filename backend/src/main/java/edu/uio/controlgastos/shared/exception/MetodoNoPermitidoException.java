package edu.uio.controlgastos.shared.exception;

/**
 * Se lanza cuando la ruta existe pero no acepta el método HTTP usado (por ejemplo, PUT sobre
 * una colección). Los servlets responden 405 con la cabecera {@code Allow} y los métodos permitidos.
 */
public class MetodoNoPermitidoException extends RuntimeException {

    private final String metodosPermitidos;

    public MetodoNoPermitidoException(String metodo, String metodosPermitidos) {
        super("El método %s no está permitido en esta ruta; usa: %s".formatted(metodo, metodosPermitidos));
        this.metodosPermitidos = metodosPermitidos;
    }

    public String getMetodosPermitidos() {
        return metodosPermitidos;
    }
}

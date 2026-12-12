package edu.uio.controlgastos.shared.exception;

/**
 * Se lanza cuando los parámetros de una consulta no cumplen una regla del negocio
 * (por ejemplo, un tamaño de página mayor al permitido o un orden desconocido).
 * La base de los servlets ({@code ServletApi}) la convierte en una respuesta HTTP 400.
 */
public class SolicitudInvalidaException extends RuntimeException {

    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}

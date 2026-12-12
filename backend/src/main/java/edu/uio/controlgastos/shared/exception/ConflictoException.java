package edu.uio.controlgastos.shared.exception;

/**
 * Se lanza cuando una operación choca con una regla de negocio o con el estado actual
 * de los datos (por ejemplo, un nombre repetido o borrar una categoría que está en uso).
 * La base de los servlets ({@code ServletApi}) la convierte en una respuesta HTTP 409.
 */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}

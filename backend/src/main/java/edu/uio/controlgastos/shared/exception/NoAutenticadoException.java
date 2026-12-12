package edu.uio.controlgastos.shared.exception;

/**
 * Se lanza cuando falta la sesión, venció o las credenciales no son correctas.
 * La base de los servlets ({@code ServletApi}) la convierte en una respuesta HTTP 401.
 */
public class NoAutenticadoException extends RuntimeException {

    public NoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}

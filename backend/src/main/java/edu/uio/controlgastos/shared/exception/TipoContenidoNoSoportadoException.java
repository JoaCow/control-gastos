package edu.uio.controlgastos.shared.exception;

/** Se lanza cuando el cuerpo de la petición no viene en JSON. Se responde 415. */
public class TipoContenidoNoSoportadoException extends RuntimeException {

    public TipoContenidoNoSoportadoException() {
        super("Envía el cuerpo en JSON (Content-Type: application/json)");
    }
}

package edu.uio.controlgastos.shared.exception;

/** Se lanza cuando la URL no corresponde a ninguna ruta del servlet. Se responde 404. */
public class RutaNoEncontradaException extends RuntimeException {

    public RutaNoEncontradaException(String ruta) {
        super("No existe la ruta %s".formatted(ruta));
    }
}

package edu.uio.controlgastos.shared.exception;

import java.util.Map;

/**
 * Se lanza cuando el cuerpo JSON no cumple las validaciones del DTO (@NotBlank, @Positive...).
 * Lleva el mensaje de cada campo con error. Los servlets la convierten en HTTP 400.
 */
public class DatosInvalidosException extends RuntimeException {

    private final Map<String, String> campos;

    public DatosInvalidosException(String mensaje, Map<String, String> campos) {
        super(mensaje);
        this.campos = Map.copyOf(campos);
    }

    public Map<String, String> getCampos() {
        return campos;
    }
}

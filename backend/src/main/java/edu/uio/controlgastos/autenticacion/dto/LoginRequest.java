package edu.uio.controlgastos.autenticacion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para iniciar sesión.
 * Ejemplo: {"usuario":"joaquin","contrasena":"una-clave-larga"}
 */
public record LoginRequest(
        @NotBlank(message = "El usuario es obligatorio")
        String usuario,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(max = LONGITUD_MAXIMA_CONTRASENA, message = "La contraseña no puede tener más de {max} caracteres")
        String contrasena
) {

    public static final int LONGITUD_MINIMA_CONTRASENA = 8;
    /** Límite para que nadie envíe textos enormes y haga trabajar de más al cifrado. */
    public static final int LONGITUD_MAXIMA_CONTRASENA = 100;
}

package edu.uio.controlgastos.autenticacion.dto;

import edu.uio.controlgastos.autenticacion.model.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear una cuenta.
 * Ejemplo: {"nombre":"Joaquín","usuario":"joaquin","contrasena":"una-clave-larga","cedula":"1710034065"}
 * Aquí solo se exige que la cédula venga; el servicio revisa si es una cédula ecuatoriana válida.
 */
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = Usuario.LONGITUD_MAXIMA_NOMBRE, message = "El nombre no puede tener más de {max} caracteres")
        String nombre,

        @NotBlank(message = "El usuario es obligatorio")
        @Size(min = Usuario.LONGITUD_MINIMA_USUARIO, max = Usuario.LONGITUD_MAXIMA_USUARIO,
                message = "El usuario debe tener entre {min} y {max} caracteres")
        @Pattern(regexp = Usuario.PATRON_USUARIO,
                message = "El usuario solo puede tener letras sin tilde, números, punto, guion y guion bajo")
        String usuario,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = LoginRequest.LONGITUD_MINIMA_CONTRASENA, max = LoginRequest.LONGITUD_MAXIMA_CONTRASENA,
                message = "La contraseña debe tener entre {min} y {max} caracteres")
        String contrasena,

        @NotBlank(message = "La cédula es obligatoria")
        String cedula
) {
}

package edu.uio.controlgastos.autenticacion.dto;

import java.time.Instant;

/**
 * Respuesta al registrarse o iniciar sesión. El cliente guarda el token y lo envía
 * en cada petición con la cabecera {@code Authorization: Bearer <token>}.
 */
public record SesionResponse(String token, Instant expiraEn, UsuarioResponse usuario) {
}

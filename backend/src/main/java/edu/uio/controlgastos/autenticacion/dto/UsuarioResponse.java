package edu.uio.controlgastos.autenticacion.dto;

/** Datos públicos de un usuario (nunca incluye la contraseña). */
public record UsuarioResponse(Long id, String usuario, String nombre) {
}

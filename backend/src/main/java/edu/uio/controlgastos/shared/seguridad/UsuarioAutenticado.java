package edu.uio.controlgastos.shared.seguridad;

/**
 * El usuario dueño de la petición actual. Lo obtiene cada servlet a partir del token
 * y lo usa para trabajar solo con los datos de ese usuario.
 *
 * @param id      id del usuario (se usa para filtrar categorías y movimientos)
 * @param usuario nombre de usuario con el que inicia sesión
 * @param nombre  nombre para mostrar
 */
public record UsuarioAutenticado(Long id, String usuario, String nombre) {
}

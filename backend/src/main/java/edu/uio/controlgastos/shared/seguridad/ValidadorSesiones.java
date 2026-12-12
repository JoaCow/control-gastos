package edu.uio.controlgastos.shared.seguridad;

/**
 * Lo único que necesitan los servlets para proteger sus rutas: saber a quién pertenece un token.
 * Interfaz pequeña a propósito (principio de segregación de interfaces). La implementa
 * {@code AutenticacionServiceImpl}; así la base de los servlets no depende del módulo de autenticación.
 */
public interface ValidadorSesiones {

    /**
     * @throws edu.uio.controlgastos.shared.exception.NoAutenticadoException si el token no existe o venció
     */
    UsuarioAutenticado validar(String token);
}

/** Datos públicos del usuario (UsuarioResponse). */
export interface Usuario {
  id: number
  usuario: string
  nombre: string
}

/** Respuesta al entrar o registrarse (SesionResponse). */
export interface Sesion {
  token: string
  /** Fecha y hora ISO en que vence el token. */
  expiraEn: string
  usuario: Usuario
}

/** LoginRequest */
export interface DatosLogin {
  usuario: string
  contrasena: string
}

/** RegistroRequest */
export interface DatosRegistro extends DatosLogin {
  nombre: string
  /** Cédula ecuatoriana de 10 dígitos (solo se pide al crear la cuenta). */
  cedula: string
}

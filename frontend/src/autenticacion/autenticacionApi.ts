import { peticion } from '../shared/api/clienteHttp.ts'
import type { DatosLogin, DatosRegistro, Sesion, Usuario } from './autenticacionTypes.ts'

const RUTA = '/auth'

export function registrar(datos: DatosRegistro): Promise<Sesion> {
  return peticion<Sesion>(`${RUTA}/registro`, { metodo: 'POST', cuerpo: datos })
}

export function iniciarSesion(datos: DatosLogin): Promise<Sesion> {
  return peticion<Sesion>(`${RUTA}/login`, { metodo: 'POST', cuerpo: datos })
}

export function cerrarSesion(): Promise<void> {
  return peticion<void>(`${RUTA}/logout`, { metodo: 'POST' })
}

/** Sirve para comprobar si el token guardado sigue vigente. */
export function obtenerUsuarioActual(): Promise<Usuario> {
  return peticion<Usuario>(`${RUTA}/yo`)
}

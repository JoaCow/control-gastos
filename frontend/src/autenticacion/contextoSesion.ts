import { createContext, useContext } from 'react'
import type { DatosLogin, DatosRegistro, Usuario } from './autenticacionTypes.ts'

/** En qué punto está la sesión. */
export type EstadoSesion =
  | { tipo: 'verificando' }
  | { tipo: 'anonimo'; aviso: string | null }
  | { tipo: 'autenticado'; usuario: Usuario }

export interface ValorSesion {
  estado: EstadoSesion
  entrar: (datos: DatosLogin) => Promise<void>
  crearCuenta: (datos: DatosRegistro) => Promise<void>
  salir: () => void
}

export const ContextoSesion = createContext<ValorSesion | null>(null)

/** Estado de la sesión y acciones para entrar, crear cuenta y salir. */
export function useSesion(): ValorSesion {
  const valor = useContext(ContextoSesion)
  if (!valor) {
    throw new Error('useSesion debe usarse dentro de <ProveedorSesion>')
  }
  return valor
}

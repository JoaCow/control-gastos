import type { Sesion, Usuario } from './autenticacionTypes.ts'

/*
 * Guarda la sesión para que siga abierta al recargar la página.
 * Se mantiene una copia en memoria y otra en localStorage; si el navegador no deja
 * usar localStorage (por ejemplo, en modo privado), la app sigue funcionando hasta recargar.
 */

const CLAVE = 'control-gastos.sesion'

let sesionEnMemoria: Sesion | null = leerDelNavegador()

function leerDelNavegador(): Sesion | null {
  try {
    const texto = window.localStorage.getItem(CLAVE)
    if (!texto) {
      return null
    }
    const sesion = JSON.parse(texto) as Sesion
    const vencida = new Date(sesion.expiraEn).getTime() <= Date.now()
    return vencida ? null : sesion
  } catch {
    return null
  }
}

export function leerSesion(): Sesion | null {
  return sesionEnMemoria
}

export function leerToken(): string | null {
  return sesionEnMemoria?.token ?? null
}

export function guardarSesion(sesion: Sesion): void {
  sesionEnMemoria = sesion
  try {
    window.localStorage.setItem(CLAVE, JSON.stringify(sesion))
  } catch {
    // Sin localStorage la sesión dura hasta recargar la página.
  }
}

/** Actualiza el nombre y el usuario guardados (por si cambiaron en el servidor). */
export function actualizarUsuarioGuardado(usuario: Usuario): void {
  if (sesionEnMemoria) {
    guardarSesion({ ...sesionEnMemoria, usuario })
  }
}

export function borrarSesion(): void {
  sesionEnMemoria = null
  try {
    window.localStorage.removeItem(CLAVE)
  } catch {
    // Nada que borrar si el navegador no permite localStorage.
  }
}

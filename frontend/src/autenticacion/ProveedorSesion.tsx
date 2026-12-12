import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { ApiError, alPerderSesion, mensajeDeError } from '../shared/api/clienteHttp.ts'
import { cerrarSesion, iniciarSesion, obtenerUsuarioActual, registrar } from './autenticacionApi.ts'
import type { DatosLogin, DatosRegistro, Sesion } from './autenticacionTypes.ts'
import { actualizarUsuarioGuardado, borrarSesion, guardarSesion, leerSesion } from './almacenSesion.ts'
import { ContextoSesion, type EstadoSesion, type ValorSesion } from './contextoSesion.ts'

const MENSAJE_SESION_TERMINADA = 'Tu sesión terminó. Vuelve a iniciar sesión.'
const NO_AUTORIZADO = 401

function estadoInicial(): EstadoSesion {
  return leerSesion() ? { tipo: 'verificando' } : { tipo: 'anonimo', aviso: null }
}

/**
 * Maneja la sesión de toda la app: al abrir comprueba con el servidor si el token guardado
 * sigue vigente, y si alguna petición responde 401 vuelve a la pantalla de acceso.
 */
export function ProveedorSesion({ children }: { children: ReactNode }) {
  const [estado, setEstado] = useState<EstadoSesion>(estadoInicial)

  // Si el servidor rechaza el token en cualquier pantalla, se cierra la sesión aquí.
  useEffect(
    () =>
      alPerderSesion(() => {
        borrarSesion()
        setEstado({ tipo: 'anonimo', aviso: MENSAJE_SESION_TERMINADA })
      }),
    [],
  )

  // Al abrir la app con una sesión guardada, se confirma que siga vigente.
  useEffect(() => {
    if (!leerSesion()) {
      return
    }
    let vigente = true
    obtenerUsuarioActual().then(
      (usuario) => {
        if (vigente) {
          actualizarUsuarioGuardado(usuario)
          setEstado({ tipo: 'autenticado', usuario })
        }
      },
      (error: unknown) => {
        // Un 401 ya lo atendió alPerderSesion. Si el servidor no responde, se conserva el
        // token guardado (no se borra) para que al recargar se pueda volver a intentar.
        if (vigente && !(error instanceof ApiError && error.estado === NO_AUTORIZADO)) {
          setEstado({ tipo: 'anonimo', aviso: mensajeDeError(error) })
        }
      },
    )
    return () => {
      vigente = false
    }
  }, [])

  const abrir = useCallback((sesion: Sesion) => {
    guardarSesion(sesion)
    setEstado({ tipo: 'autenticado', usuario: sesion.usuario })
  }, [])

  const entrar = useCallback(async (datos: DatosLogin) => abrir(await iniciarSesion(datos)), [abrir])

  const crearCuenta = useCallback(async (datos: DatosRegistro) => abrir(await registrar(datos)), [abrir])

  const salir = useCallback(() => {
    // La petición toma el token al llamarse, antes de borrarlo. Si falla, el token igual vence solo.
    cerrarSesion().catch(() => {})
    borrarSesion()
    setEstado({ tipo: 'anonimo', aviso: null })
  }, [])

  const valor = useMemo<ValorSesion>(
    () => ({ estado, entrar, crearCuenta, salir }),
    [estado, entrar, crearCuenta, salir],
  )

  return <ContextoSesion value={valor}>{children}</ContextoSesion>
}

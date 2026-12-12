import { useState } from 'react'
import { ApiError, mensajeDeError } from '../api/clienteHttp.ts'

/**
 * Ejecuta el guardado de un formulario y recuerda el error general y los errores
 * por campo que devolvió la API, para mostrarlos junto a cada input.
 */
export function useGuardado() {
  const [guardando, setGuardando] = useState(false)
  const [mensaje, setMensaje] = useState<string | null>(null)
  const [campos, setCampos] = useState<Record<string, string>>({})

  async function guardar(accion: () => Promise<void>): Promise<void> {
    setGuardando(true)
    setMensaje(null)
    setCampos({})
    try {
      await accion()
    } catch (e) {
      setMensaje(mensajeDeError(e))
      setCampos(e instanceof ApiError ? e.campos : {})
    } finally {
      setGuardando(false)
    }
  }

  return { guardar, guardando, mensaje, campos }
}

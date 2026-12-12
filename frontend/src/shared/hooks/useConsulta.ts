import { useCallback, useEffect, useRef, useState } from 'react'
import { mensajeDeError } from '../api/clienteHttp.ts'

/**
 * Pide datos a la API y los vuelve a pedir cada vez que cambia `clave` (por ejemplo, los filtros
 * escritos como texto) o cuando se llama a `recargar`. Mientras llega la respuesta nueva se siguen
 * mostrando los datos anteriores, para que la pantalla no parpadee.
 */
export function useConsulta<T>(clave: string, cargar: () => Promise<T>, inicial: T) {
  const [datos, setDatos] = useState<T>(inicial)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [version, setVersion] = useState(0)
  // Siempre la última función de carga, sin tener que repetir la petición cada vez que se crea de nuevo.
  const cargarActual = useRef(cargar)

  useEffect(() => {
    cargarActual.current = cargar
  })

  useEffect(() => {
    // Si llega una respuesta vieja (de filtros anteriores), se ignora para no pisar la nueva.
    let vigente = true
    cargarActual.current().then(
      (resultado) => {
        if (vigente) {
          setDatos(resultado)
          setError(null)
          setCargando(false)
        }
      },
      (e: unknown) => {
        if (vigente) {
          setError(mensajeDeError(e))
          setCargando(false)
        }
      },
    )
    return () => {
      vigente = false
    }
  }, [clave, version])

  const recargar = useCallback(() => {
    setCargando(true)
    setVersion((anterior) => anterior + 1)
  }, [])

  return { datos, cargando, error, recargar }
}

import { useEffect, useState } from 'react'

/**
 * Devuelve `valor` solo cuando deja de cambiar durante `esperaMs`. Sirve para el buscador:
 * no se hace una petición por cada letra, sino cuando la persona deja de escribir.
 */
export function useValorDiferido<T>(valor: T, esperaMs: number): T {
  const [diferido, setDiferido] = useState(valor)

  useEffect(() => {
    const temporizador = window.setTimeout(() => setDiferido(valor), esperaMs)
    return () => window.clearTimeout(temporizador)
  }, [valor, esperaMs])

  return diferido
}

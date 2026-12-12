import { useConsulta } from './useConsulta.ts'

const SIN_DATOS: never[] = []

/**
 * Carga una lista completa (sin filtros) al montar el componente y permite recargarla.
 * Se usa para listas cortas, como las categorías de un usuario.
 */
export function useLista<T>(cargar: () => Promise<T[]>) {
  return useConsulta<T[]>('lista', cargar, SIN_DATOS)
}

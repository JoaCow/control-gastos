/** Respuesta paginada del backend (Pagina.java en shared/response). */
export interface Pagina<T> {
  contenido: T[]
  /** Número de página, empezando en 0. */
  pagina: number
  tamano: number
  totalElementos: number
  totalPaginas: number
}

/** Página sin datos, para mostrar mientras llega la primera respuesta. */
export function paginaVacia<T>(tamano: number): Pagina<T> {
  return { contenido: [], pagina: 0, tamano, totalElementos: 0, totalPaginas: 0 }
}

/**
 * Arma "?a=1&b=2" con los valores que vienen; los vacíos, null o undefined se omiten
 * (así el backend aplica solo los filtros que el usuario eligió).
 */
export function aQuery(parametros: Record<string, string | number | null | undefined>): string {
  const busqueda = new URLSearchParams()
  for (const [nombre, valor] of Object.entries(parametros)) {
    if (valor !== null && valor !== undefined && String(valor).trim() !== '') {
      busqueda.set(nombre, String(valor))
    }
  }
  const texto = busqueda.toString()
  return texto ? `?${texto}` : ''
}

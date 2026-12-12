import type { TipoMovimiento } from '../categorias/categoriaTypes.ts'

/** Movimiento tal como lo devuelve la API (MovimientoResponse). */
export interface Movimiento {
  id: number
  monto: number
  /** Fecha en formato AAAA-MM-DD. */
  fecha: string
  descripcion: string | null
  tipo: TipoMovimiento
  categoriaId: number
  categoriaNombre: string
}

/**
 * Datos para registrar o editar un movimiento (MovimientoRequest).
 * Los campos vacíos se envían como null y la API responde qué falta en cada uno.
 */
export interface MovimientoDatos {
  monto: number | null
  fecha: string | null
  descripcion: string
  categoriaId: number | null
}

/** Criterios de orden que acepta el backend (lista blanca de OrdenMovimientos.java). */
export type OrdenMovimientos = 'fecha' | 'monto' | 'categoria'

/** Filtros y paginación de GET /movimientos. Los vacíos no se envían. */
export interface ConsultaMovimientos {
  q?: string
  tipo?: TipoMovimiento
  desde?: string
  hasta?: string
  orden?: OrdenMovimientos
  pagina: number
  tamano: number
}

/** Suma de una categoría en el período (TotalCategoriaResponse). */
export interface TotalCategoriaApi {
  categoriaId: number
  nombre: string
  total: number
}

/** Totales del período calculados por el backend (ResumenResponse). */
export interface ResumenMovimientos {
  desde: string
  hasta: string
  ingresos: number
  gastos: number
  balance: number
  gastosPorCategoria: TotalCategoriaApi[]
}

/** Cuánto se gastó en una categoría y qué parte del total de gastos representa. */
export interface TotalCategoria extends TotalCategoriaApi {
  /** De 0 a 100. */
  porcentaje: number
}

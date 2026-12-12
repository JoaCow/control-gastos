import type { TipoMovimiento } from '../categorias/categoriaTypes.ts'
import type { Movimiento } from './movimientoTypes.ts'

/*
 * El filtrado y la paginación los hace el backend. Aquí solo queda cómo se presenta
 * la página que llega: agrupada por día.
 */

export type FiltroTipo = 'TODOS' | TipoMovimiento

/** Movimientos de un mismo día, para dibujarlos bajo un encabezado con la fecha. */
export interface GrupoPorFecha {
  fecha: string
  movimientos: Movimiento[]
}

/** Agrupa por día manteniendo el orden que trae la página (del más reciente al más antiguo). */
export function agruparPorFecha(movimientos: Movimiento[]): GrupoPorFecha[] {
  const grupos: GrupoPorFecha[] = []
  for (const movimiento of movimientos) {
    const ultimo = grupos.at(-1)
    if (ultimo?.fecha === movimiento.fecha) {
      ultimo.movimientos.push(movimiento)
    } else {
      grupos.push({ fecha: movimiento.fecha, movimientos: [movimiento] })
    }
  }
  return grupos
}

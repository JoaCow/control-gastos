import { peticion } from '../shared/api/clienteHttp.ts'
import { aQuery, type Pagina } from '../shared/api/pagina.ts'
import type { ConsultaMovimientos, Movimiento, MovimientoDatos, ResumenMovimientos } from './movimientoTypes.ts'

const RUTA = '/movimientos'

/** Una página de movimientos con los filtros indicados (los filtra y pagina PostgreSQL). */
export function buscarMovimientos(consulta: ConsultaMovimientos): Promise<Pagina<Movimiento>> {
  return peticion<Pagina<Movimiento>>(RUTA + aQuery({ ...consulta }))
}

/** Totales del período: ingresos, gastos, balance y gastos por categoría. */
export function obtenerResumen(desde: string, hasta: string): Promise<ResumenMovimientos> {
  return peticion<ResumenMovimientos>(`${RUTA}/resumen${aQuery({ desde, hasta })}`)
}

export function crearMovimiento(datos: MovimientoDatos): Promise<Movimiento> {
  return peticion<Movimiento>(RUTA, { metodo: 'POST', cuerpo: datos })
}

export function actualizarMovimiento(id: number, datos: MovimientoDatos): Promise<Movimiento> {
  return peticion<Movimiento>(`${RUTA}/${id}`, { metodo: 'PUT', cuerpo: datos })
}

export function eliminarMovimiento(id: number): Promise<void> {
  return peticion<void>(`${RUTA}/${id}`, { metodo: 'DELETE' })
}

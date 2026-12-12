import { peticion } from '../shared/api/clienteHttp.ts'
import type { GastoFijo, GastoFijoDatos, ResumenGastosFijos } from './gastoFijoTypes.ts'

const RUTA = '/gastos-fijos'

export function listarGastosFijos(): Promise<GastoFijo[]> {
  return peticion<GastoFijo[]>(RUTA)
}

export function crearGastoFijo(datos: GastoFijoDatos): Promise<GastoFijo> {
  return peticion<GastoFijo>(RUTA, { metodo: 'POST', cuerpo: datos })
}

export function obtenerResumenGastosFijos(): Promise<ResumenGastosFijos> {
  return peticion<ResumenGastosFijos>(`${RUTA}/resumen`)
}

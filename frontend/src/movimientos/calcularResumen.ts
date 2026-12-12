import type { TotalCategoria, TotalCategoriaApi } from './movimientoTypes.ts'

const PORCENTAJE_TOTAL = 100

/**
 * Agrega a cada categoría qué parte del total de gastos representa, para dibujar las barras.
 * Las sumas ya vienen hechas por el backend; aquí solo se calcula la proporción para la vista.
 */
export function conPorcentajes(gastos: TotalCategoriaApi[], totalGastos: number): TotalCategoria[] {
  return gastos.map((gasto) => ({
    ...gasto,
    porcentaje: totalGastos > 0 ? (gasto.total / totalGastos) * PORCENTAJE_TOTAL : 0,
  }))
}

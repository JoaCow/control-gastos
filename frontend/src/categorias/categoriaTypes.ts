export type TipoMovimiento = 'INGRESO' | 'GASTO'

/** Orden en que se muestran los tipos en la interfaz. */
export const TIPOS: TipoMovimiento[] = ['GASTO', 'INGRESO']

/** Etiqueta en español de cada tipo, para mostrar en la interfaz. */
export const ETIQUETA_TIPO: Record<TipoMovimiento, string> = {
  INGRESO: 'Ingreso',
  GASTO: 'Gasto',
}

export const ETIQUETA_TIPO_PLURAL: Record<TipoMovimiento, string> = {
  INGRESO: 'Ingresos',
  GASTO: 'Gastos',
}

/** Categoría tal como la devuelve la API (CategoriaResponse). */
export interface Categoria {
  id: number
  nombre: string
  tipo: TipoMovimiento
  descripcion: string | null
}

/** Datos para crear o editar una categoría (CategoriaRequest). */
export interface CategoriaDatos {
  nombre: string
  tipo: TipoMovimiento
  descripcion: string
}

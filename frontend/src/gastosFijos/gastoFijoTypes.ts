export type Frecuencia = 'SEMANAL' | 'MENSUAL' | 'TRIMESTRAL' | 'ANUAL'

export type MedioPago = 'EFECTIVO' | 'TARJETA_DEBITO' | 'TARJETA_CREDITO' | 'TRANSFERENCIA'

/** Orden en que se ofrecen las opciones en los formularios. */
export const FRECUENCIAS: Frecuencia[] = ['SEMANAL', 'MENSUAL', 'TRIMESTRAL', 'ANUAL']
export const MEDIOS_PAGO: MedioPago[] = ['EFECTIVO', 'TARJETA_DEBITO', 'TARJETA_CREDITO', 'TRANSFERENCIA']

/** Etiquetas en español para mostrar en la interfaz. */
export const ETIQUETA_FRECUENCIA: Record<Frecuencia, string> = {
  SEMANAL: 'Semanal',
  MENSUAL: 'Mensual',
  TRIMESTRAL: 'Trimestral',
  ANUAL: 'Anual',
}

export const ETIQUETA_MEDIO_PAGO: Record<MedioPago, string> = {
  EFECTIVO: 'Efectivo',
  TARJETA_DEBITO: 'Tarjeta de débito',
  TARJETA_CREDITO: 'Tarjeta de crédito',
  TRANSFERENCIA: 'Transferencia',
}

/** Gasto fijo tal como lo devuelve la API (GastoFijoResponse). */
export interface GastoFijo {
  id: number
  nombre: string
  monto: number
  frecuencia: Frecuencia
  medioPago: MedioPago
  /** Fecha AAAA-MM-DD. */
  proximoPago: string
}

/**
 * Datos para registrar un gasto fijo (GastoFijoRequest). Un valor null significa "no lo llenó":
 * el backend responde con el mensaje de "es obligatorio" de ese campo.
 */
export interface GastoFijoDatos {
  nombre: string
  monto: number | null
  frecuencia: Frecuencia | null
  medioPago: MedioPago | null
  proximoPago: string | null
}

/** GET /gastos-fijos/resumen (ResumenGastosFijosResponse). */
export interface ResumenGastosFijos {
  totalAnual: number
  totalMensual: number
  /** Con cuántos días de anticipación un gasto entra en `porPagar`. */
  diasAviso: number
  porPagar: GastoFijo[]
}

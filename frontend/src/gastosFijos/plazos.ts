/*
 * Cuánto falta para el próximo pago de un gasto fijo. Las fechas se arman en hora local
 * (igual que en shared/fechas.ts) para que no cambien de día por la zona horaria.
 */

const MILISEGUNDOS_POR_DIA = 24 * 60 * 60 * 1000
/** Desde cuántos días faltantes (o menos) un pago se marca como urgente. */
const DIAS_URGENTE = 2

function aFechaLocal(fechaIso: string): Date {
  const [anio, mes, dia] = fechaIso.split('-').map(Number)
  return new Date(anio, mes - 1, dia)
}

/** Días desde hoy hasta la fecha: 0 = hoy, 1 = mañana, negativo = atrasado. */
export function diasHasta(fechaIso: string, hoy: Date = new Date()): number {
  const inicioDeHoy = new Date(hoy.getFullYear(), hoy.getMonth(), hoy.getDate())
  // Math.round compensa la hora de diferencia en los cambios de horario de verano (en Ecuador no hay, pero por si acaso).
  return Math.round((aFechaLocal(fechaIso).getTime() - inicioDeHoy.getTime()) / MILISEGUNDOS_POR_DIA)
}

/** 0 → "Hoy", 1 → "Mañana", 5 → "En 5 días", -2 → "Atrasado 2 días". */
export function textoPlazo(dias: number): string {
  if (dias < 0) {
    const atraso = Math.abs(dias)
    return `Atrasado ${atraso} ${atraso === 1 ? 'día' : 'días'}`
  }
  if (dias === 0) {
    return 'Hoy'
  }
  if (dias === 1) {
    return 'Mañana'
  }
  return `En ${dias} días`
}

export function esUrgente(dias: number): boolean {
  return dias <= DIAS_URGENTE
}

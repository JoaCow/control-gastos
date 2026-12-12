/*
 * Utilidades de fechas. La API usa fechas "AAAA-MM-DD" y aquí los meses se representan
 * como "AAAA-MM". Siempre se arma la fecha en hora local para que no cambie de día
 * por la zona horaria (new Date("2026-11-17") sería medianoche UTC = 16 de noviembre en Ecuador).
 */

const LOCALE = 'es-EC'
const MESES_POR_ANIO = 12
const LARGO_MES = 7 // "AAAA-MM"

const formatoDia = new Intl.DateTimeFormat(LOCALE, { weekday: 'long', day: 'numeric', month: 'long' })
const formatoMes = new Intl.DateTimeFormat(LOCALE, { month: 'long', year: 'numeric' })

function dosDigitos(numero: number): string {
  return String(numero).padStart(2, '0')
}

function capitalizar(texto: string): string {
  return texto.charAt(0).toUpperCase() + texto.slice(1)
}

function aFechaLocal(fechaIso: string): Date {
  const [anio, mes, dia] = fechaIso.split('-').map(Number)
  return new Date(anio, mes - 1, dia ?? 1)
}

/** Fecha de hoy en formato AAAA-MM-DD (la que usan la API y los <input type="date">). */
export function fechaDeHoy(): string {
  const hoy = new Date()
  return `${hoy.getFullYear()}-${dosDigitos(hoy.getMonth() + 1)}-${dosDigitos(hoy.getDate())}`
}

/** Mes actual en formato AAAA-MM. */
export function mesActual(): string {
  return fechaDeHoy().slice(0, LARGO_MES)
}

/** "2026-11-17" → "2026-11" */
export function mesDeFecha(fechaIso: string): string {
  return fechaIso.slice(0, LARGO_MES)
}

/** Suma (o resta, con un número negativo) meses: ("2026-01", -1) → "2025-12". */
export function moverMes(mes: string, cantidad: number): string {
  const [anio, numeroMes] = mes.split('-').map(Number)
  const indice = anio * MESES_POR_ANIO + (numeroMes - 1) + cantidad
  return `${Math.floor(indice / MESES_POR_ANIO)}-${dosDigitos((indice % MESES_POR_ANIO) + 1)}`
}

/** "2026-11" → "2026-11-01" */
export function primerDiaDelMes(mes: string): string {
  return `${mes}-01`
}

/** "2026-02" → "2026-02-28" (el día 0 del mes siguiente es el último de este). */
export function ultimoDiaDelMes(mes: string): string {
  const [anio, numeroMes] = mes.split('-').map(Number)
  const ultimoDia = new Date(anio, numeroMes, 0).getDate()
  return `${mes}-${dosDigitos(ultimoDia)}`
}

/** "2026-11" → "Noviembre de 2026" */
export function nombreMes(mes: string): string {
  return capitalizar(formatoMes.format(aFechaLocal(mes)))
}

/** "2026-11-17" → "Martes, 17 de noviembre" */
export function formatearDia(fechaIso: string): string {
  return capitalizar(formatoDia.format(aFechaLocal(fechaIso)))
}

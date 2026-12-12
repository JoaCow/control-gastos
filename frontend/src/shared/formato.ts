const LOCALE = 'es-EC'
const MONEDA = 'USD'
const DECIMALES = 2

const formatoMoneda = new Intl.NumberFormat(LOCALE, { style: 'currency', currency: MONEDA })

/** Un número con hasta 2 decimales, separados con punto o coma: "3", "3.5", "3,50". */
const PATRON_MONTO = /^\d+([.,]\d{1,2})?$/

/** 3.5 → "$3,50"; -35 → "−$35,00" (el signo va antes del símbolo, como en la lista de movimientos). */
export function formatearMonto(monto: number): string {
  const texto = formatoMoneda.format(Math.abs(monto))
  return monto < 0 ? `−${texto}` : texto
}

/** 3.5 → "3,50" (para mostrar un monto dentro de un input). */
export function montoATexto(monto: number): string {
  return monto.toFixed(DECIMALES).replace('.', ',')
}

/** "3,50" o "3.50" → 3.5. Devuelve null si el texto no es un monto válido. */
export function parsearMonto(texto: string): number | null {
  const limpio = texto.trim()
  if (!PATRON_MONTO.test(limpio)) {
    return null
  }
  return Number(limpio.replace(',', '.'))
}

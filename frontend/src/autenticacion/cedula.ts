/*
 * Validación de la cédula ecuatoriana (persona natural, 10 dígitos), igual que CedulaEcuatoriana.java
 * en el backend. Se basa en el gist de vickoman (https://gist.github.com/vickoman/7800717):
 * provincia, coeficientes 2-1-2-1… y dígito verificador. Se revisa aquí para avisar al instante,
 * pero el backend la vuelve a revisar: la validación del navegador se puede saltar.
 */

export const LONGITUD_CEDULA = 10

const PATRON_DIEZ_NUMEROS = /^\d{10}$/
const PROVINCIA_MINIMA = 1
const PROVINCIA_MAXIMA = 24
const PROVINCIA_EXTERIOR = 30
const TERCER_DIGITO_MAXIMO = 5
const COEFICIENTES = [2, 1, 2, 1, 2, 1, 2, 1, 2]
const MAXIMO_UN_DIGITO = 9
const DECENA = 10

const MENSAJE_LONGITUD = 'La cédula debe tener exactamente 10 números'
const MENSAJE_PROVINCIA =
  'Los dos primeros números de la cédula deben ser una provincia (01 a 24, o 30 si se emitió en el exterior)'
const MENSAJE_TERCER_DIGITO = 'El tercer número de la cédula debe ser menor que 6'
const MENSAJE_VERIFICADOR = 'La cédula no es válida: revisa que la hayas escrito bien'

/** El dígito que debería tener la posición 10 según los 9 primeros. */
function digitoVerificador(cedula: string): number {
  const suma = COEFICIENTES.reduce((total, coeficiente, posicion) => {
    const producto = Number(cedula[posicion]) * coeficiente
    return total + (producto > MAXIMO_UN_DIGITO ? producto - MAXIMO_UN_DIGITO : producto)
  }, 0)
  return (DECENA - (suma % DECENA)) % DECENA
}

/** Devuelve el motivo por el que la cédula no es válida, o null si es correcta. */
export function motivoCedulaInvalida(texto: string): string | null {
  const cedula = texto.trim()
  if (!PATRON_DIEZ_NUMEROS.test(cedula)) {
    return MENSAJE_LONGITUD
  }
  const provincia = Number(cedula.slice(0, 2))
  const provinciaValida =
    (provincia >= PROVINCIA_MINIMA && provincia <= PROVINCIA_MAXIMA) || provincia === PROVINCIA_EXTERIOR
  if (!provinciaValida) {
    return MENSAJE_PROVINCIA
  }
  if (Number(cedula[2]) > TERCER_DIGITO_MAXIMO) {
    return MENSAJE_TERCER_DIGITO
  }
  if (digitoVerificador(cedula) !== Number(cedula[LONGITUD_CEDULA - 1])) {
    return MENSAJE_VERIFICADOR
  }
  return null
}

import { ApiError } from './api/clienteHttp.ts'
import { parsearMonto } from './formato.ts'

/*
 * Revisiones que se hacen en el navegador antes de llamar a la API. Cuando algo está mal lanzan
 * un ApiError con el mismo formato que usa el backend (mensaje general + error por campo), así
 * useGuardado lo muestra debajo del campo igual que un error que viniera del servidor.
 */

export const MENSAJE_REVISAR = 'Revisa los datos marcados'
const MENSAJE_MONTO_INVALIDO = 'Escribe un monto válido, por ejemplo 3,50'

/** Lanza el error de un solo campo. */
export function errorEnCampo(campo: string, mensaje: string): ApiError {
  return new ApiError(MENSAJE_REVISAR, 0, { [campo]: mensaje })
}

/**
 * Convierte el texto del monto ("3,50" o "3.50"). Vacío → null (la API responde "es obligatorio");
 * con formato incorrecto → error en el campo `monto`, sin llamar a la API.
 */
export function leerMonto(texto: string): number | null {
  if (texto.trim() === '') {
    return null
  }
  const monto = parsearMonto(texto)
  if (monto === null) {
    throw errorEnCampo('monto', MENSAJE_MONTO_INVALIDO)
  }
  return monto
}

/*
 * Validación reactiva: cada formulario arma sus errores con estas funciones en cada render
 * (las mismas reglas que Bean Validation en el backend) y deshabilita Guardar mientras haya alguno.
 */

/** Error de cada campo; un campo sin error no aparece o vale undefined. */
export type Errores = Record<string, string | undefined>

const PATRON_PARTE_ENTERA = /^\d+/

/** true si al menos un campo tiene error. */
export function hayErrores(errores: Errores): boolean {
  return Object.values(errores).some(Boolean)
}

/** Texto obligatorio con un largo máximo. */
export function errorDeTexto(texto: string, mensajeObligatorio: string, maximo: number): string | undefined {
  if (texto.trim() === '') {
    return mensajeObligatorio
  }
  return texto.length > maximo ? `No puede tener más de ${maximo} caracteres` : undefined
}

/** Monto obligatorio, mayor que cero, con hasta 2 decimales y `digitosEnteros` enteros. */
export function errorDeMonto(texto: string, digitosEnteros: number): string | undefined {
  if (texto.trim() === '') {
    return 'El monto es obligatorio'
  }
  const monto = parsearMonto(texto)
  if (monto === null) {
    return MENSAJE_MONTO_INVALIDO
  }
  if (monto <= 0) {
    return 'El monto debe ser mayor que cero'
  }
  const enteros = PATRON_PARTE_ENTERA.exec(texto.trim())?.[0].length ?? 0
  return enteros > digitosEnteros ? `El monto admite hasta ${digitosEnteros} dígitos enteros` : undefined
}

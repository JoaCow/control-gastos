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

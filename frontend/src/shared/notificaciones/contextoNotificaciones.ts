import { createContext, useContext } from 'react'

/** Muestra un mensaje breve de confirmación (por ejemplo, "Gasto registrado"). */
export type Notificar = (mensaje: string) => void

export const ContextoNotificaciones = createContext<Notificar>(() => {})

/** Devuelve la función para mostrar notificaciones desde cualquier componente. */
export function useNotificar(): Notificar {
  return useContext(ContextoNotificaciones)
}

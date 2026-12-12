import { useCallback, useRef, useState, type ReactNode } from 'react'
import { ContextoNotificaciones } from './contextoNotificaciones.ts'

const DURACION_MS = 3000

interface Notificacion {
  id: number
  mensaje: string
}

/** Guarda las notificaciones activas y las dibuja abajo de la pantalla; cada una se borra sola. */
export function ProveedorNotificaciones({ children }: { children: ReactNode }) {
  const [notificaciones, setNotificaciones] = useState<Notificacion[]>([])
  const siguienteId = useRef(0)

  const notificar = useCallback((mensaje: string) => {
    siguienteId.current += 1
    const id = siguienteId.current
    setNotificaciones((anteriores) => [...anteriores, { id, mensaje }])
    window.setTimeout(() => {
      setNotificaciones((anteriores) => anteriores.filter((notificacion) => notificacion.id !== id))
    }, DURACION_MS)
  }, [])

  return (
    <ContextoNotificaciones value={notificar}>
      {children}
      <div className="notificaciones" role="status" aria-live="polite">
        {notificaciones.map((notificacion) => (
          <div key={notificacion.id} className="notificacion">
            {notificacion.mensaje}
          </div>
        ))}
      </div>
    </ContextoNotificaciones>
  )
}

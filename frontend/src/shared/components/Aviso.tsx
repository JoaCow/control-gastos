interface AvisoProps {
  mensaje: string | null
}

/** Franja roja con un mensaje de error. No muestra nada si no hay mensaje. */
export function Aviso({ mensaje }: AvisoProps) {
  if (!mensaje) {
    return null
  }
  return (
    <p className="aviso" role="alert">
      {mensaje}
    </p>
  )
}

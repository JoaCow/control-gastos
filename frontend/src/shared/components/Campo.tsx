import type { ReactNode } from 'react'

interface CampoProps {
  etiqueta: string
  error?: string
  /** Texto de ayuda gris debajo del control (se oculta si hay error). */
  ayuda?: ReactNode
  /**
   * Usar true cuando el contenido son varios botones (por ejemplo, un selector):
   * se dibuja un <div> en vez de un <label>, porque un <label> activaría el primer botón al tocar el texto.
   */
  agrupa?: boolean
  children: ReactNode
}

/** Etiqueta + control + mensaje de error debajo, con el mismo estilo en todos los formularios. */
export function Campo({ etiqueta, error, ayuda, agrupa = false, children }: CampoProps) {
  const Contenedor = agrupa ? 'div' : 'label'
  return (
    <Contenedor className="campo">
      <span className="campo__etiqueta">{etiqueta}</span>
      {children}
      {error ? <span className="campo__error">{error}</span> : ayuda && <span className="campo__ayuda">{ayuda}</span>}
    </Contenedor>
  )
}

import { useEffect, useId, useRef, type MouseEvent, type ReactNode, type SyntheticEvent } from 'react'

interface DialogoProps {
  titulo: string
  onCerrar: () => void
  children: ReactNode
}

/** Primer control que recibe el foco al abrir (no el botón de cerrar). */
const SELECTOR_PRIMER_CAMPO = 'input, select, textarea'

/**
 * Ventana modal con el elemento nativo <dialog>: oscurece el fondo, atrapa el foco
 * y se cierra con Escape, con la × o tocando fuera. El padre decide si se muestra
 * renderizándolo o no; al cerrarse se llama a `onCerrar`.
 */
export function Dialogo({ titulo, onCerrar, children }: DialogoProps) {
  const referencia = useRef<HTMLDialogElement>(null)
  const pulsoEnElFondo = useRef(false)
  const idTitulo = useId()

  useEffect(() => {
    const dialogo = referencia.current
    // En modo estricto React ejecuta el efecto dos veces: no volver a abrirlo si ya está abierto.
    if (dialogo && !dialogo.open) {
      dialogo.showModal()
      dialogo.querySelector<HTMLElement>(SELECTOR_PRIMER_CAMPO)?.focus()
    }
  }, [])

  function cancelar(evento: SyntheticEvent) {
    // Escape: se evita el cierre nativo para que el padre controle el estado.
    evento.preventDefault()
    onCerrar()
  }

  // Solo se cierra si el clic empezó y terminó en el fondo (no al arrastrar para seleccionar texto).
  function presionar(evento: MouseEvent<HTMLDialogElement>) {
    pulsoEnElFondo.current = evento.target === evento.currentTarget
  }

  function soltar(evento: MouseEvent<HTMLDialogElement>) {
    if (pulsoEnElFondo.current && evento.target === evento.currentTarget) {
      onCerrar()
    }
  }

  return (
    <dialog
      ref={referencia}
      className="dialogo"
      aria-labelledby={idTitulo}
      onCancel={cancelar}
      onMouseDown={presionar}
      onClick={soltar}
    >
      <div className="dialogo__contenido">
        <header className="dialogo__encabezado">
          <h2 id={idTitulo}>{titulo}</h2>
          <button type="button" className="boton-icono" aria-label="Cerrar" onClick={onCerrar}>
            ×
          </button>
        </header>
        {children}
      </div>
    </dialog>
  )
}

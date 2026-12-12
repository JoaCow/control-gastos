import { useState } from 'react'

interface AccionesFormularioProps {
  textoGuardar: string
  guardando: boolean
  /** true mientras el formulario tenga errores: Guardar queda deshabilitado. */
  deshabilitado?: boolean
  onCancelar: () => void
  /** Si se pasa, aparece "Eliminar" con una confirmación en el mismo lugar. */
  onEliminar?: () => void
  textoConfirmar?: string
}

/** Botones del pie de un formulario: Eliminar (opcional), Cancelar y Guardar. */
export function AccionesFormulario({
  textoGuardar,
  guardando,
  deshabilitado = false,
  onCancelar,
  onEliminar,
  textoConfirmar = '¿Seguro que quieres eliminarlo?',
}: AccionesFormularioProps) {
  const [confirmando, setConfirmando] = useState(false)

  if (onEliminar && confirmando) {
    return (
      <div className="acciones acciones--confirmar">
        <span className="acciones__pregunta">{textoConfirmar}</span>
        <button type="button" className="boton" onClick={() => setConfirmando(false)} disabled={guardando}>
          No
        </button>
        <button type="button" className="boton boton--peligro" onClick={onEliminar} disabled={guardando}>
          {guardando ? 'Eliminando…' : 'Sí, eliminar'}
        </button>
      </div>
    )
  }

  return (
    <div className="acciones">
      {onEliminar && (
        <button type="button" className="boton boton--texto-peligro" onClick={() => setConfirmando(true)}>
          Eliminar
        </button>
      )}
      <span className="acciones__espacio" />
      <button type="button" className="boton" onClick={onCancelar}>
        Cancelar
      </button>
      <button type="submit" className="boton boton--principal" disabled={guardando || deshabilitado}>
        {guardando ? 'Guardando…' : textoGuardar}
      </button>
    </div>
  )
}

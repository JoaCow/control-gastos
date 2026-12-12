import { ETIQUETA_TIPO, TIPOS, type TipoMovimiento } from './categoriaTypes.ts'

interface SelectorTipoProps {
  valor: TipoMovimiento
  onCambiar: (tipo: TipoMovimiento) => void
}

/** Dos botones unidos (Gasto | Ingreso) para elegir el tipo con un solo toque. */
export function SelectorTipo({ valor, onCambiar }: SelectorTipoProps) {
  return (
    <div className="segmentado" role="radiogroup" aria-label="Tipo">
      {TIPOS.map((tipo) => {
        const activo = valor === tipo
        return (
          <button
            key={tipo}
            type="button"
            role="radio"
            aria-checked={activo}
            className={`segmentado__opcion segmentado__opcion--${tipo.toLowerCase()}${activo ? ' segmentado__opcion--activa' : ''}`}
            onClick={() => onCambiar(tipo)}
          >
            {ETIQUETA_TIPO[tipo]}
          </button>
        )
      })}
    </div>
  )
}

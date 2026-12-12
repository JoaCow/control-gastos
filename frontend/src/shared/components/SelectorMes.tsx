import { mesActual, moverMes, nombreMes } from '../fechas.ts'

interface SelectorMesProps {
  /** Mes elegido en formato AAAA-MM. */
  mes: string
  onCambiar: (mes: string) => void
}

/** ‹ Noviembre de 2026 › — no deja avanzar a meses futuros. */
export function SelectorMes({ mes, onCambiar }: SelectorMesProps) {
  const esMesActual = mes >= mesActual()

  return (
    <div className="selector-mes">
      <button type="button" className="boton-icono" aria-label="Mes anterior" onClick={() => onCambiar(moverMes(mes, -1))}>
        ‹
      </button>
      <span className="selector-mes__nombre">{nombreMes(mes)}</span>
      <button
        type="button"
        className="boton-icono"
        aria-label="Mes siguiente"
        disabled={esMesActual}
        onClick={() => onCambiar(moverMes(mes, 1))}
      >
        ›
      </button>
      {!esMesActual && (
        <button type="button" className="boton boton--chico" onClick={() => onCambiar(mesActual())}>
          Hoy
        </button>
      )}
    </div>
  )
}

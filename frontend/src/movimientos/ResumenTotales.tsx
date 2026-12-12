import { formatearMonto } from '../shared/formato.ts'
import type { ResumenMovimientos } from './movimientoTypes.ts'

interface ResumenTotalesProps {
  resumen: Pick<ResumenMovimientos, 'ingresos' | 'gastos' | 'balance'>
}

/** Tres tarjetas con el total de ingresos, de gastos y el balance del mes (calculados por el backend). */
export function ResumenTotales({ resumen }: ResumenTotalesProps) {
  const balanceNegativo = resumen.balance < 0

  return (
    <section className="resumen" aria-label="Resumen del mes">
      <div className="tarjeta resumen__item">
        <span className="resumen__titulo">Ingresos</span>
        <strong className="monto monto--ingreso">{formatearMonto(resumen.ingresos)}</strong>
      </div>
      <div className="tarjeta resumen__item">
        <span className="resumen__titulo">Gastos</span>
        <strong className="monto monto--gasto">{formatearMonto(resumen.gastos)}</strong>
      </div>
      <div className={`tarjeta resumen__item resumen__item--balance${balanceNegativo ? ' resumen__item--negativo' : ''}`}>
        <span className="resumen__titulo">Balance</span>
        <strong className="monto">{formatearMonto(resumen.balance)}</strong>
      </div>
    </section>
  )
}

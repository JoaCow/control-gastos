import { formatearDia } from '../shared/fechas.ts'
import { formatearMonto } from '../shared/formato.ts'
import { agruparPorFecha } from './filtrarMovimientos.ts'
import type { Movimiento } from './movimientoTypes.ts'

interface ListaMovimientosProps {
  movimientos: Movimiento[]
  /** Con orden por fecha se agrupan por día; con otro orden, la fecha va en cada fila. */
  agruparPorDia: boolean
  onSeleccionar: (movimiento: Movimiento) => void
}

interface FilaMovimientoProps {
  movimiento: Movimiento
  mostrarFecha: boolean
  onSeleccionar: (movimiento: Movimiento) => void
}

/** Una fila que se toca para editar el movimiento. */
function FilaMovimiento({ movimiento, mostrarFecha, onSeleccionar }: FilaMovimientoProps) {
  const esIngreso = movimiento.tipo === 'INGRESO'
  const detalle = [movimiento.descripcion ? movimiento.categoriaNombre : null, mostrarFecha ? formatearDia(movimiento.fecha) : null]
    .filter(Boolean)
    .join(' · ')

  return (
    <li>
      <button type="button" className="fila" onClick={() => onSeleccionar(movimiento)}>
        <span className={`punto punto--${movimiento.tipo.toLowerCase()}`} aria-hidden="true" />
        <span className="fila__principal">
          <span className="fila__titulo">{movimiento.descripcion ?? movimiento.categoriaNombre}</span>
          {detalle && <span className="fila__detalle">{detalle}</span>}
        </span>
        <span className={`monto ${esIngreso ? 'monto--ingreso' : 'monto--gasto'}`}>
          {esIngreso ? '+' : '−'}
          {formatearMonto(movimiento.monto)}
        </span>
      </button>
    </li>
  )
}

/** Los movimientos de la página actual, agrupados por día o en una sola lista. */
export function ListaMovimientos({ movimientos, agruparPorDia, onSeleccionar }: ListaMovimientosProps) {
  if (!agruparPorDia) {
    return (
      <ul className="filas">
        {movimientos.map((movimiento) => (
          <FilaMovimiento key={movimiento.id} movimiento={movimiento} mostrarFecha onSeleccionar={onSeleccionar} />
        ))}
      </ul>
    )
  }

  return (
    <div className="grupos">
      {agruparPorFecha(movimientos).map((grupo) => (
        <div key={grupo.fecha}>
          <h3 className="grupos__fecha">{formatearDia(grupo.fecha)}</h3>
          <ul className="filas">
            {grupo.movimientos.map((movimiento) => (
              <FilaMovimiento
                key={movimiento.id}
                movimiento={movimiento}
                mostrarFecha={false}
                onSeleccionar={onSeleccionar}
              />
            ))}
          </ul>
        </div>
      ))}
    </div>
  )
}

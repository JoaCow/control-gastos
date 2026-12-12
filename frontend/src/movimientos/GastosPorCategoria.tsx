import { formatearMonto } from '../shared/formato.ts'
import type { TotalCategoria } from './movimientoTypes.ts'

interface GastosPorCategoriaProps {
  totales: TotalCategoria[]
}

/** Barras horizontales con lo que se gastó en cada categoría durante el mes. */
export function GastosPorCategoria({ totales }: GastosPorCategoriaProps) {
  return (
    <section className="tarjeta">
      <h2 className="tarjeta__titulo">¿En qué se fue el dinero?</h2>
      {totales.length === 0 ? (
        <p className="vacio">No hay gastos en este mes.</p>
      ) : (
        <ul className="barras">
          {totales.map((total) => (
            <li key={total.categoriaId}>
              <div className="barras__fila">
                <span>{total.nombre}</span>
                <span className="monto">{formatearMonto(total.total)}</span>
              </div>
              <div className="barras__pista" aria-hidden="true">
                <div className="barras__relleno" style={{ width: `${total.porcentaje}%` }} />
              </div>
              <span className="barras__porcentaje">{Math.round(total.porcentaje)} % de los gastos</span>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

import { useState } from 'react'
import { Aviso } from '../shared/components/Aviso.tsx'
import { formatearDia } from '../shared/fechas.ts'
import { formatearMonto } from '../shared/formato.ts'
import { useConsulta } from '../shared/hooks/useConsulta.ts'
import { useLista } from '../shared/hooks/useLista.ts'
import { useNotificar } from '../shared/notificaciones/contextoNotificaciones.ts'
import { GastoFijoFormulario } from './GastoFijoFormulario.tsx'
import { ETIQUETA_FRECUENCIA, ETIQUETA_MEDIO_PAGO, type GastoFijo, type ResumenGastosFijos } from './gastoFijoTypes.ts'
import { listarGastosFijos, obtenerResumenGastosFijos } from './gastosFijosApi.ts'
import { diasHasta, esUrgente, textoPlazo } from './plazos.ts'

const CLAVE_RESUMEN = 'resumen-gastos-fijos'

function cargarResumen(): Promise<ResumenGastosFijos | null> {
  return obtenerResumenGastosFijos()
}

function sumarMontos(gastos: GastoFijo[]): number {
  return gastos.reduce((total, gasto) => total + gasto.monto, 0)
}

/** Una fila de la lista completa: nombre, frecuencia, medio de pago, próxima fecha y monto. */
function FilaGastoFijo({ gasto }: { gasto: GastoFijo }) {
  return (
    <li className="fila">
      <span className="fila__principal">
        <span className="fila__titulo">{gasto.nombre}</span>
        <span className="fila__detalle">
          {ETIQUETA_FRECUENCIA[gasto.frecuencia]} · {ETIQUETA_MEDIO_PAGO[gasto.medioPago]} · Próximo:{' '}
          {formatearDia(gasto.proximoPago)}
        </span>
      </span>
      <span className="monto monto--gasto">{formatearMonto(gasto.monto)}</span>
    </li>
  )
}

/** Una fila de "por pagar": cuánto falta (rojo si es urgente), la fecha y el monto. */
function FilaPorPagar({ gasto }: { gasto: GastoFijo }) {
  const dias = diasHasta(gasto.proximoPago)
  return (
    <li className="fila">
      <span className={`plazo${esUrgente(dias) ? ' plazo--urgente' : ''}`}>{textoPlazo(dias)}</span>
      <span className="fila__principal">
        <span className="fila__titulo">{gasto.nombre}</span>
        <span className="fila__detalle">{formatearDia(gasto.proximoPago)}</span>
      </span>
      <span className="monto">{formatearMonto(gasto.monto)}</span>
    </li>
  )
}

/**
 * Pantalla de gastos fijos (arriendo, internet, gimnasio…): cuánto cuestan al mes y al año,
 * cuáles hay que pagar pronto y la lista completa.
 */
export function GastosFijosPagina() {
  const lista = useLista(listarGastosFijos)
  const resumen = useConsulta<ResumenGastosFijos | null>(CLAVE_RESUMEN, cargarResumen, null)
  const [formularioAbierto, setFormularioAbierto] = useState(false)
  const notificar = useNotificar()
  const porPagar = resumen.datos?.porPagar ?? []

  function terminar(mensaje: string) {
    setFormularioAbierto(false)
    notificar(mensaje)
    lista.recargar()
    resumen.recargar()
  }

  return (
    <>
      <div className="barra">
        <p className="barra__texto">Pagos que se repiten: arriendo, internet, suscripciones…</p>
        <button type="button" className="boton boton--principal" onClick={() => setFormularioAbierto(true)}>
          + Nuevo gasto fijo
        </button>
      </div>

      <Aviso mensaje={lista.error ?? resumen.error} />

      {resumen.datos && (
        <section className="resumen" aria-label="Resumen de gastos fijos">
          <div className="tarjeta resumen__item">
            <span className="resumen__titulo">Al mes (promedio)</span>
            <strong className="monto monto--gasto">{formatearMonto(resumen.datos.totalMensual)}</strong>
          </div>
          <div className="tarjeta resumen__item">
            <span className="resumen__titulo">Al año</span>
            <strong className="monto monto--gasto">{formatearMonto(resumen.datos.totalAnual)}</strong>
          </div>
          <div className="tarjeta resumen__item resumen__item--balance">
            <span className="resumen__titulo">Por pagar en {resumen.datos.diasAviso} días</span>
            <strong className="monto">{formatearMonto(sumarMontos(porPagar))}</strong>
          </div>
        </section>
      )}

      <div className="columnas">
        <section className="tarjeta">
          <h2 className="tarjeta__titulo">
            Tus gastos fijos
            <span className="contador">{lista.datos.length}</span>
          </h2>
          {lista.datos.length > 0 ? (
            <ul className={`filas${lista.cargando ? ' lista-cargando' : ''}`}>
              {lista.datos.map((gasto) => (
                <FilaGastoFijo key={gasto.id} gasto={gasto} />
              ))}
            </ul>
          ) : (
            !lista.cargando &&
            !lista.error && (
              <div className="vacio">
                <p>Todavía no registras gastos fijos.</p>
                <button type="button" className="boton boton--chico" onClick={() => setFormularioAbierto(true)}>
                  + Agregar
                </button>
              </div>
            )
          )}
        </section>

        <section className="tarjeta">
          <h2 className="tarjeta__titulo">
            Por pagar pronto
            <span className="contador">{porPagar.length}</span>
          </h2>
          {porPagar.length > 0 ? (
            <ul className="filas">
              {porPagar.map((gasto) => (
                <FilaPorPagar key={gasto.id} gasto={gasto} />
              ))}
            </ul>
          ) : (
            resumen.datos && (
              <div className="vacio">
                <p>Nada por pagar en los próximos {resumen.datos.diasAviso} días.</p>
              </div>
            )
          )}
        </section>
      </div>

      {formularioAbierto && (
        <GastoFijoFormulario onTerminar={terminar} onCerrar={() => setFormularioAbierto(false)} />
      )}
    </>
  )
}

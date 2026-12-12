import { useState } from 'react'
import { listarCategorias } from '../categorias/categoriasApi.ts'
import { paginaVacia } from '../shared/api/pagina.ts'
import { Aviso } from '../shared/components/Aviso.tsx'
import { Paginacion } from '../shared/components/Paginacion.tsx'
import { SelectorMes } from '../shared/components/SelectorMes.tsx'
import { mesActual, mesDeFecha, nombreMes, primerDiaDelMes, ultimoDiaDelMes } from '../shared/fechas.ts'
import { useConsulta } from '../shared/hooks/useConsulta.ts'
import { useLista } from '../shared/hooks/useLista.ts'
import { useValorDiferido } from '../shared/hooks/useValorDiferido.ts'
import { useNotificar } from '../shared/notificaciones/contextoNotificaciones.ts'
import { conPorcentajes } from './calcularResumen.ts'
import type { FiltroTipo } from './filtrarMovimientos.ts'
import { GastosPorCategoria } from './GastosPorCategoria.tsx'
import { ListaMovimientos } from './ListaMovimientos.tsx'
import { MovimientoFormulario } from './MovimientoFormulario.tsx'
import { buscarMovimientos, obtenerResumen } from './movimientosApi.ts'
import type { ConsultaMovimientos, Movimiento, OrdenMovimientos, ResumenMovimientos } from './movimientoTypes.ts'
import { ResumenTotales } from './ResumenTotales.tsx'

const TAMANO_PAGINA = 10
/** Espera después de la última tecla antes de buscar, para no hacer una petición por letra. */
const ESPERA_BUSQUEDA_MS = 350

const OPCIONES_FILTRO: { valor: FiltroTipo; etiqueta: string }[] = [
  { valor: 'TODOS', etiqueta: 'Todos' },
  { valor: 'GASTO', etiqueta: 'Gastos' },
  { valor: 'INGRESO', etiqueta: 'Ingresos' },
]

const OPCIONES_ORDEN: { valor: OrdenMovimientos; etiqueta: string }[] = [
  { valor: 'fecha', etiqueta: 'Más recientes' },
  { valor: 'monto', etiqueta: 'Mayor monto' },
  { valor: 'categoria', etiqueta: 'Por categoría' },
]

const RESUMEN_EN_CERO: Pick<ResumenMovimientos, 'ingresos' | 'gastos' | 'balance' | 'gastosPorCategoria'> = {
  ingresos: 0,
  gastos: 0,
  balance: 0,
  gastosPorCategoria: [],
}

/** La ventana del formulario: cerrada, para uno nuevo, o para editar un movimiento. */
type FormularioAbierto = 'nuevo' | Movimiento | null

/**
 * Pantalla principal. El backend filtra, ordena, pagina y suma; esta pantalla solo
 * elige los parámetros y muestra la página que llega.
 */
export function MovimientosPagina() {
  const [mes, setMes] = useState(mesActual)
  const [filtroTipo, setFiltroTipo] = useState<FiltroTipo>('TODOS')
  const [busqueda, setBusqueda] = useState('')
  const [orden, setOrden] = useState<OrdenMovimientos>('fecha')
  const [pagina, setPagina] = useState(0)
  const [formulario, setFormulario] = useState<FormularioAbierto>(null)
  const notificar = useNotificar()
  const busquedaDiferida = useValorDiferido(busqueda.trim(), ESPERA_BUSQUEDA_MS)

  const desde = primerDiaDelMes(mes)
  const hasta = ultimoDiaDelMes(mes)
  const consulta: ConsultaMovimientos = {
    q: busquedaDiferida,
    tipo: filtroTipo === 'TODOS' ? undefined : filtroTipo,
    desde,
    hasta,
    orden,
    pagina,
    tamano: TAMANO_PAGINA,
  }

  const movimientos = useConsulta(JSON.stringify(consulta), () => buscarMovimientos(consulta), paginaVacia<Movimiento>(TAMANO_PAGINA))
  const resumen = useConsulta(`${desde}|${hasta}`, () => obtenerResumen(desde, hasta), RESUMEN_EN_CERO)
  const categorias = useLista(listarCategorias)

  const sinCategorias = !categorias.cargando && !categorias.error && categorias.datos.length === 0
  const hayFiltros = filtroTipo !== 'TODOS' || busqueda.trim() !== ''
  const { contenido, totalElementos, totalPaginas } = movimientos.datos

  /** Cambiar cualquier filtro vuelve a la primera página. */
  function cambiarFiltro(aplicar: () => void) {
    aplicar()
    setPagina(0)
  }

  function terminar(mensaje: string, fechaGuardada?: string) {
    setFormulario(null)
    notificar(mensaje)
    if (fechaGuardada && mesDeFecha(fechaGuardada) !== mes) {
      // Se guardó en otro mes: se muestra ese mes para que el usuario lo vea en la lista.
      cambiarFiltro(() => setMes(mesDeFecha(fechaGuardada)))
    } else if (!fechaGuardada && contenido.length === 1 && pagina > 0) {
      // Se eliminó el último movimiento de la página: se vuelve a la anterior.
      setPagina(pagina - 1)
    }
    movimientos.recargar()
    resumen.recargar()
  }

  function limpiarFiltros() {
    cambiarFiltro(() => {
      setFiltroTipo('TODOS')
      setBusqueda('')
    })
  }

  function mensajeListaVacia(): string {
    if (hayFiltros) {
      return 'Ningún movimiento coincide con los filtros.'
    }
    return `No hay movimientos en ${nombreMes(mes).toLowerCase()}.`
  }

  return (
    <>
      <div className="barra">
        <SelectorMes mes={mes} onCambiar={(nuevo) => cambiarFiltro(() => setMes(nuevo))} />
        <button
          type="button"
          className="boton boton--principal"
          onClick={() => setFormulario('nuevo')}
          disabled={sinCategorias}
        >
          + Nuevo movimiento
        </button>
      </div>

      {sinCategorias && (
        <p className="tarjeta vacio">
          Para empezar, crea al menos una categoría (por ejemplo «Comida» o «Sueldo») en la pestaña «Categorías».
        </p>
      )}

      <Aviso mensaje={movimientos.error ?? resumen.error ?? categorias.error} />

      <ResumenTotales resumen={resumen.datos} />

      <div className="columnas">
        <section className="tarjeta" aria-busy={movimientos.cargando}>
          <div className="tarjeta__cabecera">
            <h2 className="tarjeta__titulo">Movimientos</h2>
            <div className="chips" role="group" aria-label="Filtrar por tipo">
              {OPCIONES_FILTRO.map(({ valor, etiqueta }) => (
                <button
                  key={valor}
                  type="button"
                  className={`chip${filtroTipo === valor ? ' chip--activo' : ''}`}
                  aria-pressed={filtroTipo === valor}
                  onClick={() => cambiarFiltro(() => setFiltroTipo(valor))}
                >
                  {etiqueta}
                </button>
              ))}
            </div>
          </div>

          <div className="buscador-fila">
            <input
              type="search"
              className="buscador"
              placeholder="Buscar por descripción o categoría…"
              aria-label="Buscar movimientos"
              value={busqueda}
              onChange={(e) => cambiarFiltro(() => setBusqueda(e.target.value))}
            />
            <select
              className="selector-orden"
              aria-label="Ordenar movimientos"
              value={orden}
              onChange={(e) => cambiarFiltro(() => setOrden(e.target.value as OrdenMovimientos))}
            >
              {OPCIONES_ORDEN.map(({ valor, etiqueta }) => (
                <option key={valor} value={valor}>
                  {etiqueta}
                </option>
              ))}
            </select>
          </div>

          <div className={movimientos.cargando ? 'lista-cargando' : undefined}>
            {movimientos.cargando && contenido.length === 0 ? (
              <p className="vacio">Cargando…</p>
            ) : contenido.length > 0 ? (
              <ListaMovimientos movimientos={contenido} agruparPorDia={orden === 'fecha'} onSeleccionar={setFormulario} />
            ) : (
              !movimientos.error && (
                <div className="vacio">
                  <p>{mensajeListaVacia()}</p>
                  {hayFiltros && (
                    <button type="button" className="boton boton--chico" onClick={limpiarFiltros}>
                      Quitar filtros
                    </button>
                  )}
                </div>
              )
            )}
          </div>

          {totalElementos > 0 && (
            <Paginacion
              pagina={pagina}
              totalPaginas={totalPaginas}
              totalElementos={totalElementos}
              nombrePlural={totalElementos === 1 ? 'movimiento' : 'movimientos'}
              onCambiar={setPagina}
            />
          )}
        </section>

        <GastosPorCategoria totales={conPorcentajes(resumen.datos.gastosPorCategoria, resumen.datos.gastos)} />
      </div>

      {formulario && (
        <MovimientoFormulario
          movimiento={formulario === 'nuevo' ? null : formulario}
          categorias={categorias.datos}
          onTerminar={terminar}
          onCerrar={() => setFormulario(null)}
        />
      )}
    </>
  )
}

import { useState } from 'react'
import { Aviso } from '../shared/components/Aviso.tsx'
import { useLista } from '../shared/hooks/useLista.ts'
import { useNotificar } from '../shared/notificaciones/contextoNotificaciones.ts'
import { CategoriaFormulario } from './CategoriaFormulario.tsx'
import { listarCategorias } from './categoriasApi.ts'
import { ETIQUETA_TIPO, ETIQUETA_TIPO_PLURAL, TIPOS, type Categoria, type TipoMovimiento } from './categoriaTypes.ts'

/** Qué muestra la ventana: una categoría a editar, o una nueva de cierto tipo. */
interface FormularioAbierto {
  categoria: Categoria | null
  tipo: TipoMovimiento
}

/** Pantalla de categorías: una columna para gastos y otra para ingresos. */
export function CategoriasPagina() {
  const { datos: categorias, cargando, error, recargar } = useLista(listarCategorias)
  const [formulario, setFormulario] = useState<FormularioAbierto | null>(null)
  const notificar = useNotificar()

  function terminar(mensaje: string) {
    setFormulario(null)
    notificar(mensaje)
    recargar()
  }

  return (
    <>
      <div className="barra">
        <p className="barra__texto">Toca una categoría para editarla o eliminarla.</p>
        <button
          type="button"
          className="boton boton--principal"
          onClick={() => setFormulario({ categoria: null, tipo: 'GASTO' })}
        >
          + Nueva categoría
        </button>
      </div>

      <Aviso mensaje={error} />

      <div className="columnas columnas--iguales">
        {TIPOS.map((tipo) => {
          const delTipo = categorias.filter((categoria) => categoria.tipo === tipo)
          return (
            <section key={tipo} className="tarjeta">
              <h2 className="tarjeta__titulo">
                {ETIQUETA_TIPO_PLURAL[tipo]}
                <span className="contador">{delTipo.length}</span>
              </h2>

              {delTipo.length > 0 ? (
                <ul className="filas">
                  {delTipo.map((categoria) => (
                    <li key={categoria.id}>
                      <button type="button" className="fila" onClick={() => setFormulario({ categoria, tipo })}>
                        <span className={`punto punto--${tipo.toLowerCase()}`} aria-hidden="true" />
                        <span className="fila__principal">
                          <span className="fila__titulo">{categoria.nombre}</span>
                          {categoria.descripcion && <span className="fila__detalle">{categoria.descripcion}</span>}
                        </span>
                        <span className="fila__flecha" aria-hidden="true">
                          ›
                        </span>
                      </button>
                    </li>
                  ))}
                </ul>
              ) : (
                !cargando &&
                !error && (
                  <div className="vacio">
                    <p>No tienes categorías de {ETIQUETA_TIPO[tipo].toLowerCase()}.</p>
                    <button
                      type="button"
                      className="boton boton--chico"
                      onClick={() => setFormulario({ categoria: null, tipo })}
                    >
                      + Agregar
                    </button>
                  </div>
                )
              )}
            </section>
          )
        })}
      </div>

      {formulario && (
        <CategoriaFormulario
          categoria={formulario.categoria}
          tipoInicial={formulario.tipo}
          onTerminar={terminar}
          onCerrar={() => setFormulario(null)}
        />
      )}
    </>
  )
}

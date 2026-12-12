import { useState, type FormEvent } from 'react'
import { ETIQUETA_TIPO, type Categoria, type TipoMovimiento } from '../categorias/categoriaTypes.ts'
import { SelectorTipo } from '../categorias/SelectorTipo.tsx'
import { AccionesFormulario } from '../shared/components/AccionesFormulario.tsx'
import { Aviso } from '../shared/components/Aviso.tsx'
import { Campo } from '../shared/components/Campo.tsx'
import { Dialogo } from '../shared/components/Dialogo.tsx'
import { fechaDeHoy } from '../shared/fechas.ts'
import { formatearMonto, montoATexto } from '../shared/formato.ts'
import { useCamposTocados } from '../shared/hooks/useCamposTocados.ts'
import { useGuardado } from '../shared/hooks/useGuardado.ts'
import { errorDeMonto, hayErrores, leerMonto, type Errores } from '../shared/validacionCampos.ts'
import { actualizarMovimiento, crearMovimiento, eliminarMovimiento } from './movimientosApi.ts'
import type { Movimiento, MovimientoDatos } from './movimientoTypes.ts'

interface MovimientoFormularioProps {
  /** Movimiento a editar; si es null, el formulario registra uno nuevo. */
  movimiento: Movimiento | null
  categorias: Categoria[]
  /** Se llama después de guardar o eliminar, con el mensaje y la fecha del movimiento guardado. */
  onTerminar: (mensaje: string, fechaGuardada?: string) => void
  onCerrar: () => void
}

/** Lo que el usuario escribe en los controles (como texto, igual que lo entregan los <input>). */
interface Valores {
  tipo: TipoMovimiento
  monto: string
  fecha: string
  categoriaId: string
  descripcion: string
}

/** Igual que MovimientoRequest en el backend: monto NUMERIC(12,2). */
const DIGITOS_ENTEROS_MONTO = 10

/** Las mismas reglas del DTO del backend, revisadas mientras se escribe. */
function validar(valores: Valores): Errores {
  return {
    monto: errorDeMonto(valores.monto, DIGITOS_ENTEROS_MONTO),
    categoriaId: valores.categoriaId === '' ? 'Elige una categoría' : undefined,
    fecha: !valores.fecha
      ? 'La fecha es obligatoria'
      : valores.fecha > fechaDeHoy()
        ? 'La fecha no puede estar en el futuro'
        : undefined,
  }
}

function valoresIniciales(movimiento: Movimiento | null): Valores {
  if (!movimiento) {
    return { tipo: 'GASTO', monto: '', fecha: fechaDeHoy(), categoriaId: '', descripcion: '' }
  }
  return {
    tipo: movimiento.tipo,
    monto: montoATexto(movimiento.monto),
    fecha: movimiento.fecha,
    categoriaId: String(movimiento.categoriaId),
    descripcion: movimiento.descripcion ?? '',
  }
}

/** Ventana para registrar, editar o eliminar un ingreso o un gasto. */
export function MovimientoFormulario({ movimiento, categorias, onTerminar, onCerrar }: MovimientoFormularioProps) {
  const [valores, setValores] = useState<Valores>(() => valoresIniciales(movimiento))
  const { guardar, guardando, mensaje, campos } = useGuardado()
  const { eventosFormulario, tocado } = useCamposTocados()
  const errores = validar(valores)
  /** Primero el error de esta pantalla (si el campo ya se tocó); si no, el que devolvió el backend. */
  const errorDe = (campo: string) => (tocado(campo) ? errores[campo] : undefined) ?? campos[campo]
  const categoriasDelTipo = categorias.filter((categoria) => categoria.tipo === valores.tipo)
  const nombreTipo = ETIQUETA_TIPO[valores.tipo].toLowerCase()

  function cambiar(campo: Exclude<keyof Valores, 'tipo'>, valor: string) {
    setValores((anteriores) => ({ ...anteriores, [campo]: valor }))
  }

  /** Al cambiar de tipo se borra la categoría si ya no corresponde (una de gasto no sirve para un ingreso). */
  function cambiarTipo(tipo: TipoMovimiento) {
    setValores((anteriores) => {
      const categoriaElegida = categorias.find((categoria) => String(categoria.id) === anteriores.categoriaId)
      const sigueValida = categoriaElegida?.tipo === tipo
      return { ...anteriores, tipo, categoriaId: sigueValida ? anteriores.categoriaId : '' }
    })
  }

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    void guardar(async () => {
      const datos: MovimientoDatos = {
        monto: leerMonto(valores.monto),
        fecha: valores.fecha || null,
        descripcion: valores.descripcion,
        categoriaId: valores.categoriaId === '' ? null : Number(valores.categoriaId),
      }
      const guardado = movimiento
        ? await actualizarMovimiento(movimiento.id, datos)
        : await crearMovimiento(datos)
      const accion = movimiento ? 'actualizado' : 'registrado'
      onTerminar(`${ETIQUETA_TIPO[guardado.tipo]} ${accion}: ${formatearMonto(guardado.monto)}`, guardado.fecha)
    })
  }

  function eliminar(id: number) {
    void guardar(async () => {
      await eliminarMovimiento(id)
      onTerminar('Movimiento eliminado')
    })
  }

  return (
    <Dialogo titulo={movimiento ? 'Editar movimiento' : 'Nuevo movimiento'} onCerrar={onCerrar}>
      <form className="formulario" onSubmit={enviar} noValidate {...eventosFormulario}>
        <Aviso mensaje={mensaje} />

        <SelectorTipo valor={valores.tipo} onCambiar={cambiarTipo} />

        <Campo etiqueta="Monto (USD)" error={errorDe('monto')}>
          <input
            name="monto"
            className="input-monto"
            inputMode="decimal"
            autoComplete="off"
            value={valores.monto}
            onChange={(e) => cambiar('monto', e.target.value)}
            placeholder="0,00"
          />
        </Campo>

        <Campo
          etiqueta="Categoría"
          error={errorDe('categoriaId')}
          ayuda={
            categoriasDelTipo.length === 0 &&
            `No tienes categorías de ${nombreTipo}. Créalas en la pestaña «Categorías».`
          }
        >
          <select name="categoriaId" value={valores.categoriaId} onChange={(e) => cambiar('categoriaId', e.target.value)}>
            <option value="">Elige una categoría de {nombreTipo}</option>
            {categoriasDelTipo.map((categoria) => (
              <option key={categoria.id} value={categoria.id}>
                {categoria.nombre}
              </option>
            ))}
          </select>
        </Campo>

        <div className="formulario__fila">
          <Campo etiqueta="Fecha" error={errorDe('fecha')}>
            <input name="fecha" type="date" max={fechaDeHoy()} value={valores.fecha} onChange={(e) => cambiar('fecha', e.target.value)} />
          </Campo>

          <Campo etiqueta="Descripción (opcional)" error={campos.descripcion}>
            <input
              value={valores.descripcion}
              onChange={(e) => cambiar('descripcion', e.target.value)}
              maxLength={255}
              placeholder={valores.tipo === 'GASTO' ? 'Ej.: Almuerzo' : 'Ej.: Pago de la quincena'}
            />
          </Campo>
        </div>

        <AccionesFormulario
          textoGuardar={movimiento ? 'Guardar' : `Agregar ${nombreTipo}`}
          guardando={guardando}
          deshabilitado={hayErrores(errores)}
          onCancelar={onCerrar}
          onEliminar={movimiento ? () => eliminar(movimiento.id) : undefined}
          textoConfirmar="¿Eliminar este movimiento?"
        />
      </form>
    </Dialogo>
  )
}

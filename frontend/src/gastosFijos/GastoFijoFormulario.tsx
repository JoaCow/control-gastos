import { useState, type FormEvent } from 'react'
import { AccionesFormulario } from '../shared/components/AccionesFormulario.tsx'
import { Aviso } from '../shared/components/Aviso.tsx'
import { Campo } from '../shared/components/Campo.tsx'
import { Dialogo } from '../shared/components/Dialogo.tsx'
import { fechaDeHoy } from '../shared/fechas.ts'
import { formatearMonto } from '../shared/formato.ts'
import { useCamposTocados } from '../shared/hooks/useCamposTocados.ts'
import { useGuardado } from '../shared/hooks/useGuardado.ts'
import { errorDeMonto, errorDeTexto, hayErrores, leerMonto, type Errores } from '../shared/validacionCampos.ts'
import {
  ETIQUETA_FRECUENCIA,
  ETIQUETA_MEDIO_PAGO,
  FRECUENCIAS,
  MEDIOS_PAGO,
  type Frecuencia,
  type GastoFijoDatos,
  type MedioPago,
} from './gastoFijoTypes.ts'
import { crearGastoFijo } from './gastosFijosApi.ts'

interface GastoFijoFormularioProps {
  /** Se llama después de guardar, con el mensaje para notificar. */
  onTerminar: (mensaje: string) => void
  onCerrar: () => void
}

/** Lo que el usuario escribe en los controles (como texto, igual que lo entregan los <input> y <select>). */
interface Valores {
  nombre: string
  monto: string
  frecuencia: Frecuencia | ''
  medioPago: MedioPago | ''
  proximoPago: string
}

const LARGO_MAXIMO_NOMBRE = 60
/** Igual que GastoFijoRequest en el backend: monto NUMERIC(10,2). */
const DIGITOS_ENTEROS_MONTO = 8

function validar(valores: Valores): Errores {
  return {
    nombre: errorDeTexto(valores.nombre, 'El nombre es obligatorio', LARGO_MAXIMO_NOMBRE),
    monto: errorDeMonto(valores.monto, DIGITOS_ENTEROS_MONTO),
    frecuencia: valores.frecuencia === '' ? 'Elige cada cuánto se paga' : undefined,
    medioPago: valores.medioPago === '' ? 'Elige el medio de pago' : undefined,
    proximoPago: !valores.proximoPago
      ? 'La fecha del próximo pago es obligatoria'
      : valores.proximoPago < fechaDeHoy()
        ? 'La fecha del próximo pago no puede estar en el pasado'
        : undefined,
  }
}

/** Se arma al abrir la ventana (no al cargar la app), para que "hoy" sea siempre la fecha actual. */
function valoresIniciales(): Valores {
  return { nombre: '', monto: '', frecuencia: 'MENSUAL', medioPago: '', proximoPago: fechaDeHoy() }
}

/** Ventana para registrar un gasto fijo (la API todavía no permite editarlos ni eliminarlos). */
export function GastoFijoFormulario({ onTerminar, onCerrar }: GastoFijoFormularioProps) {
  const [valores, setValores] = useState<Valores>(valoresIniciales)
  const { guardar, guardando, mensaje, campos } = useGuardado()
  const { eventosFormulario, tocado } = useCamposTocados()
  const errores = validar(valores)
  const errorDe = (campo: string) => (tocado(campo) ? errores[campo] : undefined) ?? campos[campo]

  function cambiar<K extends keyof Valores>(campo: K, valor: Valores[K]) {
    setValores((anteriores) => ({ ...anteriores, [campo]: valor }))
  }

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    void guardar(async () => {
      const datos: GastoFijoDatos = {
        nombre: valores.nombre,
        monto: leerMonto(valores.monto),
        frecuencia: valores.frecuencia || null,
        medioPago: valores.medioPago || null,
        proximoPago: valores.proximoPago || null,
      }
      const creado = await crearGastoFijo(datos)
      onTerminar(`Gasto fijo «${creado.nombre}» registrado: ${formatearMonto(creado.monto)}`)
    })
  }

  return (
    <Dialogo titulo="Nuevo gasto fijo" onCerrar={onCerrar}>
      <form className="formulario" onSubmit={enviar} noValidate {...eventosFormulario}>
        <Aviso mensaje={mensaje} />

        <Campo etiqueta="Nombre" error={errorDe('nombre')}>
          <input
            name="nombre"
            value={valores.nombre}
            onChange={(e) => cambiar('nombre', e.target.value)}
            maxLength={LARGO_MAXIMO_NOMBRE}
            placeholder="Ej.: Arriendo, Internet, Gimnasio"
          />
        </Campo>

        <Campo etiqueta="Monto de cada pago (USD)" error={errorDe('monto')}>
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

        <div className="formulario__fila">
          <Campo etiqueta="Se paga" error={errorDe('frecuencia')}>
            <select
              name="frecuencia"
              value={valores.frecuencia}
              onChange={(e) => cambiar('frecuencia', e.target.value as Frecuencia | '')}
            >
              {FRECUENCIAS.map((frecuencia) => (
                <option key={frecuencia} value={frecuencia}>
                  {ETIQUETA_FRECUENCIA[frecuencia]}
                </option>
              ))}
            </select>
          </Campo>

          <Campo etiqueta="Próximo pago" error={errorDe('proximoPago')}>
            <input
              name="proximoPago"
              type="date"
              min={fechaDeHoy()}
              value={valores.proximoPago}
              onChange={(e) => cambiar('proximoPago', e.target.value)}
            />
          </Campo>
        </div>

        <Campo etiqueta="Medio de pago" error={errorDe('medioPago')}>
          <select
            name="medioPago"
            value={valores.medioPago}
            onChange={(e) => cambiar('medioPago', e.target.value as MedioPago | '')}
          >
            <option value="">Elige cómo lo pagas</option>
            {MEDIOS_PAGO.map((medio) => (
              <option key={medio} value={medio}>
                {ETIQUETA_MEDIO_PAGO[medio]}
              </option>
            ))}
          </select>
        </Campo>

        <AccionesFormulario
          textoGuardar="Registrar gasto fijo"
          guardando={guardando}
          deshabilitado={hayErrores(errores)}
          onCancelar={onCerrar}
        />
      </form>
    </Dialogo>
  )
}

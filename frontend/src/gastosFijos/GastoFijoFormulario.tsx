import { useState, type FormEvent } from 'react'
import { AccionesFormulario } from '../shared/components/AccionesFormulario.tsx'
import { Aviso } from '../shared/components/Aviso.tsx'
import { Campo } from '../shared/components/Campo.tsx'
import { Dialogo } from '../shared/components/Dialogo.tsx'
import { fechaDeHoy } from '../shared/fechas.ts'
import { formatearMonto } from '../shared/formato.ts'
import { useGuardado } from '../shared/hooks/useGuardado.ts'
import { leerMonto } from '../shared/validacionCampos.ts'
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

/** Se arma al abrir la ventana (no al cargar la app), para que "hoy" sea siempre la fecha actual. */
function valoresIniciales(): Valores {
  return { nombre: '', monto: '', frecuencia: 'MENSUAL', medioPago: '', proximoPago: fechaDeHoy() }
}

/** Ventana para registrar un gasto fijo (la API todavía no permite editarlos ni eliminarlos). */
export function GastoFijoFormulario({ onTerminar, onCerrar }: GastoFijoFormularioProps) {
  const [valores, setValores] = useState<Valores>(valoresIniciales)
  const { guardar, guardando, mensaje, campos } = useGuardado()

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
      <form className="formulario" onSubmit={enviar} noValidate>
        <Aviso mensaje={mensaje} />

        <Campo etiqueta="Nombre" error={campos.nombre}>
          <input
            value={valores.nombre}
            onChange={(e) => cambiar('nombre', e.target.value)}
            maxLength={60}
            placeholder="Ej.: Arriendo, Internet, Gimnasio"
          />
        </Campo>

        <Campo etiqueta="Monto de cada pago (USD)" error={campos.monto}>
          <input
            className="input-monto"
            inputMode="decimal"
            autoComplete="off"
            value={valores.monto}
            onChange={(e) => cambiar('monto', e.target.value)}
            placeholder="0,00"
          />
        </Campo>

        <div className="formulario__fila">
          <Campo etiqueta="Se paga" error={campos.frecuencia}>
            <select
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

          <Campo etiqueta="Próximo pago" error={campos.proximoPago}>
            <input
              type="date"
              min={fechaDeHoy()}
              value={valores.proximoPago}
              onChange={(e) => cambiar('proximoPago', e.target.value)}
            />
          </Campo>
        </div>

        <Campo etiqueta="Medio de pago" error={campos.medioPago}>
          <select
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

        <AccionesFormulario textoGuardar="Registrar gasto fijo" guardando={guardando} onCancelar={onCerrar} />
      </form>
    </Dialogo>
  )
}

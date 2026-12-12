import { useState, type FormEvent } from 'react'
import { AccionesFormulario } from '../shared/components/AccionesFormulario.tsx'
import { Aviso } from '../shared/components/Aviso.tsx'
import { Campo } from '../shared/components/Campo.tsx'
import { Dialogo } from '../shared/components/Dialogo.tsx'
import { useCamposTocados } from '../shared/hooks/useCamposTocados.ts'
import { useGuardado } from '../shared/hooks/useGuardado.ts'
import { errorDeTexto, hayErrores, type Errores } from '../shared/validacionCampos.ts'
import { actualizarCategoria, crearCategoria, eliminarCategoria } from './categoriasApi.ts'
import type { Categoria, CategoriaDatos, TipoMovimiento } from './categoriaTypes.ts'
import { SelectorTipo } from './SelectorTipo.tsx'

interface CategoriaFormularioProps {
  /** Categoría a editar; si es null, el formulario crea una nueva. */
  categoria: Categoria | null
  /** Tipo con el que empieza una categoría nueva. */
  tipoInicial: TipoMovimiento
  /** Se llama después de guardar o eliminar, con el mensaje para notificar. */
  onTerminar: (mensaje: string) => void
  onCerrar: () => void
}

const LARGO_MAXIMO_NOMBRE = 50

function validar(datos: CategoriaDatos): Errores {
  return { nombre: errorDeTexto(datos.nombre, 'El nombre es obligatorio', LARGO_MAXIMO_NOMBRE) }
}

function datosIniciales(categoria: Categoria | null, tipoInicial: TipoMovimiento): CategoriaDatos {
  if (!categoria) {
    return { nombre: '', tipo: tipoInicial, descripcion: '' }
  }
  return { nombre: categoria.nombre, tipo: categoria.tipo, descripcion: categoria.descripcion ?? '' }
}

/** Ventana para crear, editar o eliminar una categoría. */
export function CategoriaFormulario({ categoria, tipoInicial, onTerminar, onCerrar }: CategoriaFormularioProps) {
  const [datos, setDatos] = useState<CategoriaDatos>(() => datosIniciales(categoria, tipoInicial))
  const { guardar, guardando, mensaje, campos } = useGuardado()
  const { eventosFormulario, tocado } = useCamposTocados()
  const errores = validar(datos)
  const errorDe = (campo: string) => (tocado(campo) ? errores[campo] : undefined) ?? campos[campo]

  function cambiar<K extends keyof CategoriaDatos>(campo: K, valor: CategoriaDatos[K]) {
    setDatos((anteriores) => ({ ...anteriores, [campo]: valor }))
  }

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    void guardar(async () => {
      if (categoria) {
        const guardada = await actualizarCategoria(categoria.id, datos)
        onTerminar(`Categoría «${guardada.nombre}» actualizada`)
      } else {
        const creada = await crearCategoria(datos)
        onTerminar(`Categoría «${creada.nombre}» creada`)
      }
    })
  }

  function eliminar(id: number) {
    void guardar(async () => {
      await eliminarCategoria(id)
      onTerminar('Categoría eliminada')
    })
  }

  return (
    <Dialogo titulo={categoria ? 'Editar categoría' : 'Nueva categoría'} onCerrar={onCerrar}>
      <form className="formulario" onSubmit={enviar} noValidate {...eventosFormulario}>
        <Aviso mensaje={mensaje} />

        <Campo etiqueta="Tipo" error={campos.tipo} agrupa>
          <SelectorTipo valor={datos.tipo} onCambiar={(tipo) => cambiar('tipo', tipo)} />
        </Campo>

        <Campo etiqueta="Nombre" error={errorDe('nombre')}>
          <input
            name="nombre"
            value={datos.nombre}
            onChange={(e) => cambiar('nombre', e.target.value)}
            maxLength={LARGO_MAXIMO_NOMBRE}
            placeholder={datos.tipo === 'GASTO' ? 'Ej.: Comida, Transporte' : 'Ej.: Sueldo, Ventas'}
          />
        </Campo>

        <Campo etiqueta="Descripción (opcional)" error={campos.descripcion}>
          <input value={datos.descripcion} onChange={(e) => cambiar('descripcion', e.target.value)} maxLength={255} />
        </Campo>

        <AccionesFormulario
          textoGuardar={categoria ? 'Guardar' : 'Crear categoría'}
          guardando={guardando}
          deshabilitado={hayErrores(errores)}
          onCancelar={onCerrar}
          onEliminar={categoria ? () => eliminar(categoria.id) : undefined}
          textoConfirmar="¿Eliminar esta categoría?"
        />
      </form>
    </Dialogo>
  )
}

import { useState, type SyntheticEvent } from 'react'

/**
 * Recuerda qué campos ya tocó el usuario (los marca al escribir o al salir del campo), para mostrar
 * el error de un campo solo después de tocarlo y no apenas se abre el formulario.
 * Los campos se reconocen por el atributo `name` del input o select.
 */
export function useCamposTocados() {
  const [tocados, setTocados] = useState<ReadonlySet<string>>(new Set())

  function marcar(evento: SyntheticEvent) {
    const nombre = (evento.target as HTMLInputElement).name
    if (nombre && !tocados.has(nombre)) {
      setTocados(new Set(tocados).add(nombre))
    }
  }

  return {
    /** Se ponen en el <form>: los eventos de sus campos suben hasta él. */
    eventosFormulario: { onChange: marcar, onBlur: marcar },
    tocado: (campo: string) => tocados.has(campo),
  }
}

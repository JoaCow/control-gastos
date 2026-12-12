import { peticion } from '../shared/api/clienteHttp.ts'
import type { Categoria, CategoriaDatos } from './categoriaTypes.ts'

const RUTA = '/categorias'

export function listarCategorias(): Promise<Categoria[]> {
  return peticion<Categoria[]>(RUTA)
}

export function crearCategoria(datos: CategoriaDatos): Promise<Categoria> {
  return peticion<Categoria>(RUTA, { metodo: 'POST', cuerpo: datos })
}

export function actualizarCategoria(id: number, datos: CategoriaDatos): Promise<Categoria> {
  return peticion<Categoria>(`${RUTA}/${id}`, { metodo: 'PUT', cuerpo: datos })
}

export function eliminarCategoria(id: number): Promise<void> {
  return peticion<void>(`${RUTA}/${id}`, { metodo: 'DELETE' })
}

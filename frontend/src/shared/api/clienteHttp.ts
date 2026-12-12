/** Formato de los errores que devuelve el backend (ver RespuestaError.java). */
interface RespuestaError {
  estado: number
  error: string
  mensaje: string
  campos: Record<string, string>
  ruta: string
  fecha: string
}

type MetodoHttp = 'GET' | 'POST' | 'PUT' | 'DELETE'

interface OpcionesPeticion {
  metodo?: MetodoHttp
  cuerpo?: unknown
}

const URL_BASE = import.meta.env.VITE_API_URL ?? '/api/v1'
const SIN_CONTENIDO = 204
const NO_AUTORIZADO = 401
const PRIMER_ERROR_DE_SERVIDOR = 500
const MENSAJE_SIN_CONEXION = 'No se pudo conectar con el servidor. ¿Está encendido el backend?'

/** Error de la API con el mensaje en español y los errores por campo, si los hay. */
export class ApiError extends Error {
  readonly estado: number
  readonly campos: Record<string, string>

  constructor(mensaje: string, estado: number, campos: Record<string, string> = {}) {
    super(mensaje)
    this.name = 'ApiError'
    this.estado = estado
    this.campos = campos
  }
}

/*
 * Conexión con la sesión. Este módulo no sabe cómo se guarda la sesión: el módulo de
 * autenticación le indica de dónde sacar el token y se suscribe para enterarse si se pierde.
 */
let obtenerToken: () => string | null = () => null
const oyentesSesionPerdida = new Set<() => void>()

/** Indica de dónde leer el token que se enviará en cada petición. */
export function usarToken(obtener: () => string | null): void {
  obtenerToken = obtener
}

/** Avisa cuando una petición con token recibe 401 (sesión vencida o cerrada). Devuelve cómo dejar de escuchar. */
export function alPerderSesion(oyente: () => void): () => void {
  oyentesSesionPerdida.add(oyente)
  return () => oyentesSesionPerdida.delete(oyente)
}

/** Hace una petición a la API y devuelve el JSON de la respuesta ya tipado. */
export async function peticion<T>(ruta: string, opciones: OpcionesPeticion = {}): Promise<T> {
  const { metodo = 'GET', cuerpo } = opciones
  const token = obtenerToken()
  const cabeceras: Record<string, string> = {}
  if (cuerpo !== undefined) {
    cabeceras['Content-Type'] = 'application/json'
  }
  if (token) {
    cabeceras.Authorization = `Bearer ${token}`
  }

  let respuesta: Response
  try {
    respuesta = await fetch(URL_BASE + ruta, {
      method: metodo,
      headers: cabeceras,
      body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined,
    })
  } catch {
    throw new ApiError(MENSAJE_SIN_CONEXION, 0)
  }

  if (!respuesta.ok) {
    if (respuesta.status === NO_AUTORIZADO && token) {
      oyentesSesionPerdida.forEach((oyente) => oyente())
    }
    throw await crearError(respuesta)
  }
  if (respuesta.status === SIN_CONTENIDO) {
    return undefined as T
  }
  return (await respuesta.json()) as T
}

/** Convierte una respuesta fallida en ApiError, aunque el cuerpo no sea el JSON esperado. */
async function crearError(respuesta: Response): Promise<ApiError> {
  try {
    const cuerpo = (await respuesta.json()) as RespuestaError
    return new ApiError(cuerpo.mensaje, respuesta.status, cuerpo.campos ?? {})
  } catch {
    const mensaje =
      respuesta.status >= PRIMER_ERROR_DE_SERVIDOR
        ? MENSAJE_SIN_CONEXION
        : `Error inesperado (${respuesta.status})`
    return new ApiError(mensaje, respuesta.status)
  }
}

/** Texto para mostrar al usuario a partir de cualquier error. */
export function mensajeDeError(error: unknown): string {
  return error instanceof Error ? error.message : 'Ocurrió un error inesperado'
}

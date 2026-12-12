import { useState, type FormEvent } from 'react'
import { Aviso } from '../shared/components/Aviso.tsx'
import { Campo } from '../shared/components/Campo.tsx'
import { useCamposTocados } from '../shared/hooks/useCamposTocados.ts'
import { useGuardado } from '../shared/hooks/useGuardado.ts'
import { errorDeTexto, hayErrores, type Errores } from '../shared/validacionCampos.ts'
import type { DatosRegistro } from './autenticacionTypes.ts'
import { LONGITUD_CEDULA, motivoCedulaInvalida } from './cedula.ts'
import { useSesion } from './contextoSesion.ts'

type Modo = 'entrar' | 'registro'

const VALORES_VACIOS: DatosRegistro = { nombre: '', cedula: '', usuario: '', contrasena: '' }
const NO_NUMEROS = /\D/g

const LARGO_MAXIMO_NOMBRE = 60
const LARGO_MINIMO_USUARIO = 3
const LARGO_MAXIMO_USUARIO = 30
const LARGO_MINIMO_CONTRASENA = 8
const LARGO_MAXIMO_CONTRASENA = 100
const PATRON_USUARIO = /^[A-Za-z0-9._-]+$/

/** Al entrar solo se exige llenar los campos; al crear cuenta, las mismas reglas que RegistroRequest. */
function validar(valores: DatosRegistro, esRegistro: boolean): Errores {
  if (!esRegistro) {
    return {
      usuario: valores.usuario.trim() === '' ? 'El usuario es obligatorio' : undefined,
      contrasena: valores.contrasena === '' ? 'La contraseña es obligatoria' : undefined,
    }
  }
  const usuario = valores.usuario.trim()
  return {
    nombre: errorDeTexto(valores.nombre, 'El nombre es obligatorio', LARGO_MAXIMO_NOMBRE),
    cedula: motivoCedulaInvalida(valores.cedula) ?? undefined,
    usuario:
      usuario.length < LARGO_MINIMO_USUARIO || usuario.length > LARGO_MAXIMO_USUARIO
        ? `El usuario debe tener entre ${LARGO_MINIMO_USUARIO} y ${LARGO_MAXIMO_USUARIO} caracteres`
        : !PATRON_USUARIO.test(usuario)
          ? 'Solo letras sin tilde, números, punto, guion y guion bajo'
          : undefined,
    contrasena:
      valores.contrasena.length < LARGO_MINIMO_CONTRASENA
        ? `La contraseña debe tener al menos ${LARGO_MINIMO_CONTRASENA} caracteres`
        : undefined,
  }
}

/** Pantalla para iniciar sesión o crear una cuenta. */
export function PantallaAcceso() {
  const { estado, entrar, crearCuenta } = useSesion()
  const [modo, setModo] = useState<Modo>('entrar')
  const [valores, setValores] = useState<DatosRegistro>(VALORES_VACIOS)
  const { guardar, guardando, mensaje, campos } = useGuardado()
  const { eventosFormulario, tocado } = useCamposTocados()
  const esRegistro = modo === 'registro'
  const avisoSesion = estado.tipo === 'anonimo' ? estado.aviso : null
  const errores = validar(valores, esRegistro)
  const errorDe = (campo: string) => (tocado(campo) ? errores[campo] : undefined) ?? campos[campo]

  function cambiar(campo: keyof DatosRegistro, valor: string) {
    setValores((anteriores) => ({ ...anteriores, [campo]: valor }))
  }

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    void guardar(async () => {
      if (esRegistro) {
        await crearCuenta(valores)
      } else {
        await entrar({ usuario: valores.usuario, contrasena: valores.contrasena })
      }
    })
  }

  return (
    <main className="acceso">
      <div className="acceso__marca">
        <span className="encabezado__logo" aria-hidden="true">
          $
        </span>
        <h1>Control de Gastos</h1>
        <p className="acceso__lema">Lleva la cuenta de lo que entra y lo que sale.</p>
      </div>

      <section className="tarjeta acceso__tarjeta">
        <div className="segmentado" role="tablist" aria-label="Acceso">
          <button
            type="button"
            role="tab"
            aria-selected={!esRegistro}
            className={`segmentado__opcion${!esRegistro ? ' segmentado__opcion--activa' : ''}`}
            onClick={() => setModo('entrar')}
          >
            Iniciar sesión
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={esRegistro}
            className={`segmentado__opcion${esRegistro ? ' segmentado__opcion--activa' : ''}`}
            onClick={() => setModo('registro')}
          >
            Crear cuenta
          </button>
        </div>

        <form className="formulario" onSubmit={enviar} noValidate {...eventosFormulario}>
          <Aviso mensaje={mensaje ?? avisoSesion} />

          {esRegistro && (
            <Campo etiqueta="Tu nombre" error={errorDe('nombre')}>
              <input
                name="nombre"
                value={valores.nombre}
                onChange={(e) => cambiar('nombre', e.target.value)}
                maxLength={LARGO_MAXIMO_NOMBRE}
                autoComplete="name"
                placeholder="Ej.: Joaquín"
              />
            </Campo>
          )}

          {esRegistro && (
            <Campo etiqueta="Cédula" error={errorDe('cedula')} ayuda="Los 10 números, sin guion.">
              <input
                name="cedula"
                value={valores.cedula}
                // Se quitan guiones y espacios y luego se corta a 10. No se usa maxLength porque el navegador
                // cortaría antes de quitar los guiones y al pegar "171-003-4065" se perderían números.
                onChange={(e) => cambiar('cedula', e.target.value.replace(NO_NUMEROS, '').slice(0, LONGITUD_CEDULA))}
                inputMode="numeric"
                autoComplete="off"
                placeholder="Ej.: 1712345678"
              />
            </Campo>
          )}

          <Campo
            etiqueta="Usuario"
            error={errorDe('usuario')}
            ayuda={esRegistro && 'Letras sin tilde, números, punto, guion o guion bajo.'}
          >
            <input
              name="usuario"
              value={valores.usuario}
              onChange={(e) => cambiar('usuario', e.target.value)}
              maxLength={LARGO_MAXIMO_USUARIO}
              autoComplete="username"
              autoCapitalize="none"
              spellCheck={false}
            />
          </Campo>

          <Campo
            etiqueta="Contraseña"
            error={errorDe('contrasena')}
            ayuda={esRegistro && 'Mínimo 8 caracteres.'}
          >
            <input
              name="contrasena"
              type="password"
              value={valores.contrasena}
              onChange={(e) => cambiar('contrasena', e.target.value)}
              maxLength={LARGO_MAXIMO_CONTRASENA}
              autoComplete={esRegistro ? 'new-password' : 'current-password'}
            />
          </Campo>

          <button type="submit" className="boton boton--principal boton--ancho" disabled={guardando || hayErrores(errores)}>
            {guardando ? 'Un momento…' : esRegistro ? 'Crear cuenta' : 'Entrar'}
          </button>
        </form>
      </section>
    </main>
  )
}

import { useState, type FormEvent } from 'react'
import { Aviso } from '../shared/components/Aviso.tsx'
import { Campo } from '../shared/components/Campo.tsx'
import { useGuardado } from '../shared/hooks/useGuardado.ts'
import { errorEnCampo } from '../shared/validacionCampos.ts'
import type { DatosRegistro } from './autenticacionTypes.ts'
import { LONGITUD_CEDULA, motivoCedulaInvalida } from './cedula.ts'
import { useSesion } from './contextoSesion.ts'

type Modo = 'entrar' | 'registro'

const VALORES_VACIOS: DatosRegistro = { nombre: '', cedula: '', usuario: '', contrasena: '' }
const NO_NUMEROS = /\D/g

/** Revisa la cédula antes de llamar a la API; si no es válida, el motivo aparece debajo del campo. */
function revisarCedula(cedula: string): void {
  const motivo = motivoCedulaInvalida(cedula)
  if (motivo) {
    throw errorEnCampo('cedula', motivo)
  }
}

/** Pantalla para iniciar sesión o crear una cuenta. */
export function PantallaAcceso() {
  const { estado, entrar, crearCuenta } = useSesion()
  const [modo, setModo] = useState<Modo>('entrar')
  const [valores, setValores] = useState<DatosRegistro>(VALORES_VACIOS)
  const { guardar, guardando, mensaje, campos } = useGuardado()
  const esRegistro = modo === 'registro'
  const avisoSesion = estado.tipo === 'anonimo' ? estado.aviso : null

  function cambiar(campo: keyof DatosRegistro, valor: string) {
    setValores((anteriores) => ({ ...anteriores, [campo]: valor }))
  }

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    void guardar(async () => {
      if (esRegistro) {
        revisarCedula(valores.cedula)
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

        <form className="formulario" onSubmit={enviar} noValidate>
          <Aviso mensaje={mensaje ?? avisoSesion} />

          {esRegistro && (
            <Campo etiqueta="Tu nombre" error={campos.nombre}>
              <input
                value={valores.nombre}
                onChange={(e) => cambiar('nombre', e.target.value)}
                maxLength={60}
                autoComplete="name"
                placeholder="Ej.: Joaquín"
              />
            </Campo>
          )}

          {esRegistro && (
            <Campo etiqueta="Cédula" error={campos.cedula} ayuda="Los 10 números, sin guion.">
              <input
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
            error={campos.usuario}
            ayuda={esRegistro && 'Letras sin tilde, números, punto, guion o guion bajo.'}
          >
            <input
              value={valores.usuario}
              onChange={(e) => cambiar('usuario', e.target.value)}
              maxLength={30}
              autoComplete="username"
              autoCapitalize="none"
              spellCheck={false}
            />
          </Campo>

          <Campo
            etiqueta="Contraseña"
            error={campos.contrasena}
            ayuda={esRegistro && 'Mínimo 8 caracteres.'}
          >
            <input
              type="password"
              value={valores.contrasena}
              onChange={(e) => cambiar('contrasena', e.target.value)}
              maxLength={100}
              autoComplete={esRegistro ? 'new-password' : 'current-password'}
            />
          </Campo>

          <button type="submit" className="boton boton--principal boton--ancho" disabled={guardando}>
            {guardando ? 'Un momento…' : esRegistro ? 'Crear cuenta' : 'Entrar'}
          </button>
        </form>
      </section>
    </main>
  )
}

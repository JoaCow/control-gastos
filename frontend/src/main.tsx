import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.tsx'
import { leerToken } from './autenticacion/almacenSesion.ts'
import { usarToken } from './shared/api/clienteHttp.ts'

// Antes de dibujar nada: cada petición a la API enviará el token de la sesión guardada.
usarToken(leerToken)

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
)

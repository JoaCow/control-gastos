import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

/**
 * Dirección del backend de Spring Boot en desarrollo. Se puede cambiar sin tocar
 * el código, por ejemplo: BACKEND_URL=http://localhost:8081 pnpm dev
 */
const BACKEND_URL = process.env.BACKEND_URL ?? 'http://localhost:8080'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      // Las peticiones a /api las reenvía Vite al backend, así el navegador las ve
      // como del mismo origen. Se quita la cabecera Origin para que el backend no las
      // trate como peticiones CORS (si no, fallarían con 403 al usar otro puerto).
      '/api': {
        target: BACKEND_URL,
        configure: (proxy) => {
          proxy.on('proxyReq', (peticion) => peticion.removeHeader('origin'))
        },
      },
    },
  },
})

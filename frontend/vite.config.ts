import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3004,
    strictPort: true,
    host: true,
    headers: {
      'Content-Security-Policy': "frame-ancestors 'self' http://localhost http://*.localhost https://ip14.be https://*.ip14.be",
    },
    proxy: {
      '/api': {
        target: 'http://localhost:8085',
        changeOrigin: true,
        secure: false,
      }
    }
  }
})

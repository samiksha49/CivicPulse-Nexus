import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy: {
    '/api/citizens': 'http://localhost:8081',
    '/api/grievances': 'http://localhost:8082',
    '/api/dashboard': 'http://localhost:8082',
    '/api/v1': 'http://localhost:8083',
    '/api/welfare': 'http://localhost:8080',
    '/api/budgets': 'http://localhost:8080',
    '/api/reports': 'http://localhost:8087'
  }}
})

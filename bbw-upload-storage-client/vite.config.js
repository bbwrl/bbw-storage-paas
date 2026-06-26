import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Proxy /api an das Spring-Boot-Backend, um CORS im Dev zu vermeiden.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})

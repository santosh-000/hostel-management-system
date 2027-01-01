import react from '@vitejs/plugin-react'
import { fileURLToPath } from 'node:url'
import { defineConfig, loadEnv } from 'vite'

const envDirectory = fileURLToPath(new URL('.', import.meta.url))

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, envDirectory, 'VITE_')

  if (mode === 'production') {
    const apiBaseUrl = env.VITE_API_BASE_URL?.trim()
    if (!apiBaseUrl) {
      throw new Error('VITE_API_BASE_URL is required for production builds.')
    }

    let apiUrl: URL
    try {
      apiUrl = new URL(apiBaseUrl)
    } catch {
      throw new Error('VITE_API_BASE_URL must be an absolute HTTPS URL ending in /api.')
    }

    const apiPath = apiUrl.pathname.replace(/\/+$/, '')
    if (apiUrl.protocol !== 'https:' || !apiPath.endsWith('/api')) {
      throw new Error('VITE_API_BASE_URL must be an absolute HTTPS URL ending in /api.')
    }
  }

  return {
    plugins: [react()],
  }
})

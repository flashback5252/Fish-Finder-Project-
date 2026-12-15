import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  // Read the shared .env in the repo root; only VITE_ variables reach the browser
  envDir: '..',
})

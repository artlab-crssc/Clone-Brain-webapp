import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

// Use relative base './' so the built site works cleanly on GitHub Pages
// under any repository subpath (https://<user>.github.io/<repo>/) or custom domain.
export default defineConfig({
  base: './',
  plugins: [react(), tailwindcss()],
})

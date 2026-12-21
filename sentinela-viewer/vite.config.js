import { defineConfig } from 'vite';

// Serve os assets do port corrigido SOMENTE PARA LEITURA (publicDir nao altera nada).
export default defineConfig({
  publicDir: '../sentinela-forge-1.20.1/src/main/resources',
  server: {
    host: '0.0.0.0',
    port: 5173,
    strictPort: false,
    allowedHosts: true,
  },
  preview: {
    host: '0.0.0.0',
    port: 5173,
    allowedHosts: true,
  },
});

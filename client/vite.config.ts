import path from "path";
import { fileURLToPath } from "url";
import { defineConfig, type PluginOption } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

export default defineConfig(({ command }) => {
  const plugins: PluginOption[] = [
    react(),
    tailwindcss(),
  ];

  // Add source map stripper plugin only in dev
  if (command === 'serve') {
    plugins.push({
      name: 'strip-inline-sourcemaps',
      enforce: 'post',
      transform(code, id) {
        if (id.endsWith('.js') || id.endsWith('.ts') || id.endsWith('.tsx')) {
          return {
            code: code.replace(/\/\/# sourceMappingURL=.*?(\r?\n|$)/g, ''),
            map: null,
          };
        }
      },
    });
  }

  return {
    base: '/jklr',
    plugins,
    resolve: {
      alias: {
        "@": path.resolve(__dirname, "./src"), // <-- Add this line
      },
    },
    build: {
      sourcemap: false, // no .map files in dist/
    },
    esbuild: {
      sourcemap: false, // prevent esbuild map generation
    },
    define: {
      __DEV__: command === 'serve',
    },
  };
});

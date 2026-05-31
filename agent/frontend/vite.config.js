import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import glsl from 'vite-plugin-glsl'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import { resolve } from 'path'
import { fileURLToPath } from 'url'

const __dirname = fileURLToPath(new URL('.', import.meta.url))

export default defineConfig({
  plugins: [
    vue(),
    glsl({
      include: [
        '**/*.glsl',
        '**/*.wgsl',
        '**/*.vert',
        '**/*.frag',
        '**/*.vs',
        '**/*.fs'
      ],
      exclude: undefined,
      warnDuplicatedImports: true,
      defaultExtension: 'glsl',
      compress: false,
      watch: true,
      root: '/'
    }),
    AutoImport({
      resolvers: [
        // 自动导入 Element Plus API
        ElementPlusResolver(),
        // 自动导入图标组件的类型(可选)
        (name) => {
          if (name.startsWith('ElIcon')) {
            return { importName: name.slice(6), path: '@element-plus/icons-vue' }
          }
        },
      ],
    }),
    Components({
      resolvers: [
        // 自动注册 Element Plus 组件
        ElementPlusResolver({
          // 自动导入样式
          importStyle: 'sass'
        }),
        // 自动注册图标组件
        (name) => {
          if (name.startsWith('ElIcon')) {
            return { importName: name.slice(6), path: '@element-plus/icons-vue' }
          }
        },
      ],
    }),
  ],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 5173,
    host: true,
    strictPort: false,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    },
    hmr: {
      overlay: true
    },
    watch: {
      usePolling: false,
      ignored: ['**/38/**'] // 忽略 38 文件夹
    }
  },
  optimizeDeps: {
    include: [
      'vue',
      'vue-router',
      'pinia',
      'axios',
      'element-plus',
      '@element-plus/icons-vue',
      'three'
    ]
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          'element-plus': ['element-plus'],
          'element-icons': ['@element-plus/icons-vue'],
          'three': ['three']
        }
      }
    }
  },
  // 支持 GLSL 文件导入
  assetsInclude: ['**/*.glsl']
})

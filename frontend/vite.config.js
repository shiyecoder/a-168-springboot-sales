import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Vite 配置文件
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5176, // 前端服务端口
    proxy: {
      // 代理 /api 请求到后端服务
      '/api': {
        target: 'http://localhost:8083',
        changeOrigin: true
      }
    }
  }
})

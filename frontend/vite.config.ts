import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      // 新增：代理头像路径
      '/avatars': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
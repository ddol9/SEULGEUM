import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'
import path from 'path'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  // .env 파일에서 환경변수 로드 (process.env는 .env를 자동으로 읽지 않음)
  const env = loadEnv(mode, process.cwd(), '')

  return {
    plugins: [react(), tailwindcss()],
    resolve: {
      alias: {
        '@': path.resolve(__dirname, 'src'),
      },
    },
    server: {
      proxy: {
        // 개발 서버 프록시: /api/* 요청을 백엔드 서버로 전달
        // VITE_API_BASE_URL 이 설정되어 있으면 프록시 사용 안 함
        '/api': {
          target: env.VITE_BACKEND_URL ?? 'http://localhost:8080',
          changeOrigin: true,
          rewrite: (p) => p.replace(/^\/api/, '/api'),
        },
      },
    },
  }
})

import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// 11_02: 개발할 때만 API를 8080 앱으로 넘긴다. 11_02 배포는 Traefik이 같은 주소로 묶고, 11_04 배포는 VITE_API_URL(서버 주소)로 직접 부른다
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    proxy: { '/product': 'http://localhost:8080' },
  },
})

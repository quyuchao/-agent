import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'
import path from 'path'

export default defineConfig({
  plugins: [uni()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        // uni-app 会将所有组件样式拼接为一个样式表，因此不能用 @use
        // （@use 必须出现在文件顶部，拼接后第二个组件的 @use 会在中间，违反规则）
        // 使用 @import 并配置 silenceDeprecations 消除 Sass 2.0 废弃警告
        additionalData: `@import "${path.resolve(__dirname, 'src/styles/variables.scss').replace(/\\/g, '/')}";`,
        // 静默依赖包的 Sass 废弃警告
        quietDeps: true,
        // 消除 @import 和 legacy-js-api 的废弃警告（需 sass >= 1.71）
        silenceDeprecations: ['import', 'legacy-js-api']
      }
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8123',
        changeOrigin: true,
        // rewrite: (path) => path.replace(/^\\/api/, '')
      }
    }
  }
})

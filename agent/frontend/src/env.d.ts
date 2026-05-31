/// <reference types="vite/client" />

// 声明 .vue 模块，让 TS 认识 .vue 文件
declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}
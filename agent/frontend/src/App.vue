<script setup>
import { RouterView } from 'vue-router'
import { onMounted } from 'vue'
import { useUserStore } from './stores/user'
import { useRouter } from 'vue-router'
import { useThemeStore } from './stores/theme'
import RouteLoadingOverlay from './components/RouteLoadingOverlay.vue'

const userStore = useUserStore()
const router = useRouter()
const themeStore = useThemeStore()

// 应用启动时恢复会话
onMounted(async () => {
  themeStore.updateThemeClass()
  const restored = await userStore.restoreSession()
  if (!restored && router.currentRoute.value.meta.requiresAuth) {
    router.push('/login')
  }
})
</script>

<template>
  <RouterView />
  <RouteLoadingOverlay />
</template>

<style>
@import './styles/design-tokens.css';

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: var(--font-system);
  font-size: var(--text-base);
  line-height: 1.5;
  color: var(--gray-900);
  background: var(--gray-50);
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-rendering: optimizeLegibility;
  overflow: hidden;
  position: fixed;
  width: 100%;
  height: 100%;
}

#app {
  width: 100%;
  height: 100vh;
  overflow: hidden;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

/* 全局滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb {
  background: var(--gray-300);
  border-radius: var(--radius-full);
  border: 2px solid transparent;
  background-clip: padding-box;
}

:where(.dark, [data-theme='dark']) ::webkit-scrollbar-thumb {
  background: var(--gray-400);
  background-clip: padding-box;
}

::-webkit-scrollbar-thumb:hover {
  background: var(--gray-400);
  background-clip: padding-box;
}

:where(.dark, [data-theme='dark']) ::webkit-scrollbar-thumb:hover {
  background: var(--gray-500);
  background-clip: padding-box;
}

/* 选中文本样式 */
::selection {
  background: var(--accent-100);
  color: var(--gray-900);
}

:where(.dark, [data-theme='dark']) ::selection {
  background: var(--primary-700);
  color: #ffffff;
}
</style>

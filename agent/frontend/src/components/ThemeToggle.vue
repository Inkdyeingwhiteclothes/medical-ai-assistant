<template>
  <button 
    class="theme-toggle" 
    :title="themeStore.isDark ? '切换到明亮模式' : '切换到暗色模式'"
    @click="themeStore.toggleTheme"
  >
    <div class="icon-container">
      <SunIcon v-if="!themeStore.isDark" class="icon sun" :size="20" />
      <MoonIcon v-else class="icon moon" :size="20" />
    </div>
  </button>
</template>

<script setup>
import { SunIcon, MoonIcon } from 'lucide-vue-next'
import { useThemeStore } from '../stores/theme'

const themeStore = useThemeStore()
</script>

<style scoped>
.theme-toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: var(--radius-full);
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border: var(--glass-border);
  color: var(--text-primary);
  cursor: pointer;
  transition: all var(--transition-base);
  box-shadow: var(--shadow-sm);
  padding: 0;
  position: relative;
  overflow: hidden;
}

.theme-toggle:hover {
  transform: translateY(-2px) scale(1.05);
  background: var(--glass-bg-hover);
  box-shadow: var(--shadow-md);
  border-color: var(--primary-400);
}

.theme-toggle:active {
  transform: translateY(0) scale(0.95);
}

.icon-container {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.icon {
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.sun {
  color: #f59e0b;
}

.moon {
  color: #7dd3fc;
}

/* 进场动画 */
.theme-toggle .icon {
  animation: iconEnter 0.5s var(--ease-out);
}

@keyframes iconEnter {
  from {
    opacity: 0;
    transform: rotate(-90deg) scale(0.5);
  }
  to {
    opacity: 1;
    transform: rotate(0) scale(1);
  }
}
</style>

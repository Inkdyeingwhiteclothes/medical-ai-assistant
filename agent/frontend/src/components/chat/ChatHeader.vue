<template>
  <header class="chat-header">
    <h1 class="header-title">
      {{ isHealth3DPage ? '二十四节气与身体健康 · 3D 可视化' : '医疗问答 AI 助手' }}
    </h1>
    <div class="header-actions">
      <ThemeToggle />
      <div v-if="!isHealth3DPage && models.length > 0" class="model-selector">
        <select
          :value="selectedModel"
          class="model-select"
          title="选择 AI 模型"
          @change="handleModelChange"
        >
          <option v-for="model in models" :key="model.key" :value="model.key">
            {{ model.label }}
          </option>
        </select>
      </div>
      <router-link v-if="isHealth3DPage" class="btn-nav primary" to="/chat">返回聊天</router-link>
      <router-link class="btn-nav" to="/home">返回总览</router-link>
      <span class="username">欢迎，{{ username }}</span>
      <button class="btn-logout" @click="$emit('logout')">退出登录</button>
    </div>
  </header>
</template>

<script setup>
import ThemeToggle from '../ThemeToggle.vue'

defineProps({
  isHealth3DPage: {
    type: Boolean,
    default: false,
  },
  models: {
    type: Array,
    default: () => [],
  },
  selectedModel: {
    type: String,
    default: '',
  },
  username: {
    type: String,
    default: '',
  },
})

const emit = defineEmits(['logout', 'update:selectedModel'])

const handleModelChange = (event) => {
  emit('update:selectedModel', event.target.value)
}
</script>

<style scoped>
.chat-header {
  min-height: 64px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-4) var(--space-6);
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-bottom: var(--glass-border);
  box-shadow: var(--shadow-sm);
}

:where(.dark, [data-theme='dark']) .chat-header {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.25);
}

.header-title {
  margin: 0;
  color: var(--text-primary);
  font-size: var(--text-lg);
  font-weight: var(--font-weight-semibold);
  letter-spacing: -0.01em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
  min-width: 0;
  margin-right: var(--space-4);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  flex-shrink: 0;
  flex-wrap: nowrap;
}

.btn-logout,
.btn-nav {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-2) var(--space-4);
  border: 1px solid rgba(0, 0, 0, 0.1);
  border-radius: var(--radius-full);
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  color: var(--text-primary) !important;
  cursor: pointer;
  font-family: var(--font-system);
  font-size: var(--text-sm);
  font-weight: 600;
  text-decoration: none;
  transition: all var(--transition-base);
}

:where(.dark, [data-theme='dark']) .btn-logout,
:where(.dark, [data-theme='dark']) .btn-nav {
  border-color: rgba(255, 255, 255, 0.1);
}

.btn-nav.primary {
  background: var(--primary-600);
  color: #ffffff !important;
  border-color: var(--primary-600);
}

.btn-nav.primary:hover {
  background: var(--primary-700);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(230, 107, 91, 0.3);
}

.model-selector {
  display: flex;
  align-items: center;
}

.model-select {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-2) var(--space-3);
  border: 1px solid #000000;
  border-radius: var(--radius-md);
  background: var(--color-white);
  color: #000000;
  font-family: var(--font-system);
  font-size: var(--text-sm);
  font-weight: var(--font-weight-bold);
  cursor: pointer;
  transition: all var(--transition-base);
  min-width: 120px;
  appearance: none;
  -webkit-appearance: none;
}

.model-select:hover {
  background: #000000;
  color: #ffffff;
  border-color: #000000;
}

.model-select:focus {
  outline: none;
}

@media (max-width: 768px) {
  .chat-header {
    padding: var(--space-3) var(--space-4);
    flex-wrap: nowrap;
  }

  .header-title {
    font-size: var(--text-base);
  }

  .username {
    font-size: var(--text-xs);
  }

  .model-select {
    min-width: 100px;
    font-size: var(--text-xs);
    padding: var(--space-1) var(--space-2);
  }
}
</style>

<template>
  <div class="page">
    <header class="topbar">
      <div class="left">
        <h2>管理员 - 提示词工程</h2>
        <p class="desc">修改后立即在运行时生效（后端重启会恢复为配置文件默认值）。</p>
      </div>
      <div class="right">
        <router-link class="btn btn-ghost" to="/home">返回总览</router-link>
        <router-link class="btn btn-ghost" to="/chat">返回聊天</router-link>
      </div>
    </header>

    <div class="card">
      <div class="actions">
        <button class="btn btn-ghost" :disabled="loading" @click="load">
          {{ loading ? '加载中...' : '刷新配置' }}
        </button>
        <button class="btn btn-primary" :disabled="saving" @click="save">
          {{ saving ? '保存中...' : '保存修改' }}
        </button>
      </div>

      <div class="form-group">
        <label>基础系统提示词（无RAG）</label>
        <textarea v-model="form.baseSystemPrompt" class="textarea" rows="4"></textarea>
      </div>

      <div class="form-group">
        <label>增强系统提示词（有RAG）</label>
        <textarea v-model="form.systemPromptWithContext" class="textarea" rows="4"></textarea>
      </div>

      <div class="form-group">
        <label>医疗免责声明</label>
        <textarea v-model="form.medicalDisclaimer" class="textarea" rows="3"></textarea>
      </div>

      <div v-if="message" :class="['message', ok ? 'ok' : 'err']">
        {{ message }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getPromptConfig, updatePromptConfig } from '../api/admin'

const form = ref({
  baseSystemPrompt: '',
  systemPromptWithContext: '',
  medicalDisclaimer: ''
})

const loading = ref(false)
const saving = ref(false)
const message = ref('')
const ok = ref(true)

const load = async () => {
  message.value = ''
  ok.value = true
  loading.value = true
  try {
    const res = await getPromptConfig()
    if (res.code === 200 && res.data) {
      form.value.baseSystemPrompt = res.data.baseSystemPrompt || ''
      form.value.systemPromptWithContext = res.data.systemPromptWithContext || ''
      form.value.medicalDisclaimer = res.data.medicalDisclaimer || ''
    } else {
      ok.value = false
      message.value = res.message || '加载失败'
    }
  } catch (e) {
    ok.value = false
    message.value = e.message || '加载失败'
  } finally {
    loading.value = false
  }
}

const save = async () => {
  message.value = ''
  ok.value = true
  saving.value = true
  try {
    const res = await updatePromptConfig({
      baseSystemPrompt: form.value.baseSystemPrompt,
      systemPromptWithContext: form.value.systemPromptWithContext,
      medicalDisclaimer: form.value.medicalDisclaimer
    })
    if (res.code === 200) {
      ok.value = true
      message.value = '保存成功'
    } else {
      ok.value = false
      message.value = res.message || '保存失败'
    }
  } catch (e) {
    ok.value = false
    message.value = e.message || '保存失败'
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  load()
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: var(--space-8);
  position: relative;
  overflow: hidden;
  background: 
    radial-gradient(at 0% 0%, var(--aurora-1) 0px, transparent 50%),
    radial-gradient(at 100% 0%, var(--aurora-2) 0px, transparent 50%),
    radial-gradient(at 100% 100%, var(--aurora-3) 0px, transparent 50%),
    radial-gradient(at 0% 100%, var(--aurora-4) 0px, transparent 50%),
    var(--gray-50);
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--space-4);
  margin-bottom: var(--space-8);
  padding: var(--space-6) var(--space-8);
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-radius: var(--radius-2xl);
  border: var(--glass-border);
  box-shadow: var(--glass-shadow);
  color: var(--text-primary);
}

.left h2 {
  margin: 0;
  font-size: var(--text-2xl);
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.02em;
}

.desc {
  margin: var(--space-1) 0 0;
  color: var(--text-secondary);
  font-size: var(--text-sm);
}

.right {
  display: flex;
  gap: var(--space-3);
}

.card {
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-radius: var(--radius-2xl);
  padding: var(--space-8);
  box-shadow: var(--glass-shadow);
  border: var(--glass-border);
  max-width: 1000px;
  margin-left: auto;
  margin-right: auto;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-3);
  margin-bottom: var(--space-8);
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
  margin-bottom: var(--space-6);
}

label {
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 0.01em;
}

.textarea {
  padding: var(--space-4);
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: var(--radius-xl);
  color: var(--text-primary);
  font-size: var(--text-base);
  font-family: var(--font-system);
  line-height: 1.6;
  resize: vertical;
  transition: all 0.2s ease;
}

.textarea:focus {
  outline: none;
  border-color: var(--primary-500);
  background: rgba(255, 255, 255, 0.08);
  box-shadow: 0 0 0 4px rgba(14, 165, 233, 0.15);
}

.btn {
  padding: var(--space-2) var(--space-6);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: var(--radius-full);
  cursor: pointer;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-2);
  font-size: var(--text-sm);
  font-weight: 600;
  transition: all var(--transition-base);
  font-family: var(--font-system);
}

.btn-primary {
  background: #0071e3;
  color: #ffffff;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 113, 227, 0.3);
}

.btn-primary:hover:not(:disabled) {
  background: #0077ed;
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(0, 113, 227, 0.4);
}

.btn-ghost {
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  color: var(--text-primary);
}

.btn-ghost:hover:not(:disabled) {
  background: var(--color-white);
  color: #000000;
  border-color: var(--color-white);
  transform: translateY(-1px);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.message {
  margin-top: var(--space-4);
  padding: var(--space-3) var(--space-4);
  border-radius: var(--radius-lg);
  font-size: var(--text-sm);
  font-weight: 600;
  text-align: center;
}

.ok {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
  border: 1px solid rgba(34, 197, 94, 0.2);
}

.err {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
  border: 1px solid rgba(239, 68, 68, 0.2);
}
</style>


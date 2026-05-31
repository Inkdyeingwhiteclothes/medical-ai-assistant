<template>
  <div class="chat-input-area">
    <input
      v-if="isAdmin"
      :value="metadataFilter"
      class="metadata-filter-input"
      type="text"
      placeholder='可选：按元数据过滤召回，例如 {"source":"manual","category":"medical"}'
      @input="emit('update:metadataFilter', $event.target.value)"
    />
    <div class="input-wrapper">
      <textarea
        :value="inputText"
        class="input-textarea"
        rows="2"
        placeholder="输入您的医疗问题，按 Enter 发送，Shift + Enter 换行..."
        @input="emit('update:inputText', $event.target.value)"
        @keydown="handleKeydown"
      ></textarea>
      <button
        class="btn-send"
        :disabled="loading || !inputText.trim()"
        @click="emit('send')"
      >
        {{ loading ? '发送中...' : '发送' }}
      </button>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  loading: {
    type: Boolean,
    default: false,
  },
  inputText: {
    type: String,
    default: '',
  },
  metadataFilter: {
    type: String,
    default: '',
  },
  isAdmin: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['send', 'update:inputText', 'update:metadataFilter'])

const handleKeydown = (event) => {
  if (event.key !== 'Enter') {
    return
  }

  if (event.shiftKey) {
    event.preventDefault()
    emit('update:inputText', `${props.inputText}\n`)
    return
  }

  event.preventDefault()
  emit('send')
}
</script>

<style scoped>
.chat-input-area {
  min-height: 80px;
  flex-shrink: 0;
  padding: var(--space-6) var(--space-10);
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-top: var(--glass-border);
  box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.04);
  z-index: 5;
}

:where(.dark, [data-theme='dark']) .chat-input-area {
  background: rgba(26, 15, 18, 0.7);
  box-shadow: 0 -8px 32px rgba(0, 0, 0, 0.35);
}

.metadata-filter-input {
  width: 100%;
  margin-bottom: var(--space-4);
  padding: var(--space-3) var(--space-4);
  border: 1px solid var(--gray-200);
  border-radius: var(--radius-lg);
  background: rgba(0, 0, 0, 0.03);
  color: var(--text-primary);
  font-family: var(--font-system);
  font-size: 13px;
  transition: all var(--transition-base);
}

:where(.dark, [data-theme='dark']) .metadata-filter-input {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.1);
}

.metadata-filter-input::placeholder {
  color: var(--text-muted);
}

.metadata-filter-input:focus {
  outline: none;
  border-color: var(--primary-500);
  background: var(--glass-bg-hover);
  box-shadow: 0 0 0 2px rgba(230, 107, 91, 0.2);
}

.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: var(--space-4);
  width: 100%;
}

.input-textarea {
  flex: 1;
  min-height: 52px;
  max-height: 160px;
  resize: none;
  padding: 14px var(--space-5);
  border: 1px solid var(--gray-200);
  border-radius: var(--radius-xl);
  background: rgba(0, 0, 0, 0.03);
  color: var(--text-primary);
  caret-color: var(--primary-500);
  font-family: var(--font-system);
  font-size: var(--text-base);
  line-height: 1.5;
  transition: all 0.2s ease;
  overflow-y: auto;
}

:where(.dark, [data-theme='dark']) .input-textarea {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.1);
  color: #ffffff;
}

.input-textarea::placeholder {
  color: var(--text-muted);
  opacity: 0.6;
}

.input-textarea:focus {
  outline: none;
  border-color: var(--primary-500);
  background: var(--glass-bg-hover);
  box-shadow: 0 0 0 1px var(--primary-500);
}

.btn-send {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0 var(--space-8);
  height: 48px;
  min-width: 90px;
  border: none;
  border-radius: var(--radius-full);
  background: linear-gradient(135deg, var(--primary-400) 0%, var(--primary-600) 100%);
  color: #ffffff;
  cursor: pointer;
  white-space: nowrap;
  font-family: var(--font-system);
  font-size: var(--text-base);
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
  margin-bottom: 2px;
}

:where(.dark, [data-theme='dark']) .btn-send {
  background: linear-gradient(135deg, var(--accent-500) 0%, var(--primary-500) 100%);
  box-shadow: 0 8px 24px rgba(230, 107, 91, 0.3);
}

.btn-send:hover:not(:disabled) {
  filter: brightness(1.1);
  transform: translateY(-2px);
  box-shadow: 0 10px 28px rgba(230, 107, 91, 0.4);
}

.btn-send:active:not(:disabled) {
  transform: translateY(0);
}

.btn-send:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .chat-input-area {
    padding: var(--space-3) var(--space-4);
  }

  .btn-send {
    padding: var(--space-3) var(--space-4);
    font-size: var(--text-xs);
  }
}
</style>

<template>
  <div :class="['message', isUser ? 'message-user' : 'message-ai']">
    <div class="message-content">
      <div class="message-avatar" aria-hidden="true">
        <span v-if="isUser">U</span>
        <span v-else>AI</span>
      </div>

      <div class="message-text">
        <div class="message-label">{{ isUser ? '您' : 'AI助手' }}</div>

        <div
          v-if="!isUser && hasVisibleReasoning"
          class="message-reasoning"
        >
          <div class="message-reasoning-header" @click="toggleReasoning">
            <div class="message-reasoning-title">
              <el-icon class="toggle-icon" :class="{ rotated: isReasoningExpanded }">
                <ArrowRight />
              </el-icon>
              思考过程
            </div>
          </div>
          <div v-show="isReasoningExpanded" class="message-reasoning-body-wrapper">
            <MarkdownRenderer
              v-if="hasMarkdown(message.reasoning)"
              :content="message.reasoning"
            />
            <div v-else class="plain-text plain-text-reasoning">
              {{ message.reasoning }}
            </div>
          </div>
        </div>

        <div ref="messageBodyRef" class="message-body-wrapper">
          <MarkdownRenderer
            v-if="hasMarkdown(message.content)"
            :content="message.content"
          />
          <div v-else-if="shouldRevealBody" class="revealed-text">
            <span
              v-for="(line, index) in bodyLines"
              :key="`line-${index}`"
              class="revealed-line"
              :style="getLineStyle(index)"
            >
              {{ line }}
            </span>
          </div>
          <div v-else class="plain-text">
            {{ message.content }}
          </div>

          <button
            v-if="message.content && !message.loading"
            class="copy-button"
            :class="{ copied: copySuccess }"
            :title="copySuccess ? '已复制' : '复制内容'"
            @click="handleCopy"
          >
            {{ copySuccess ? '已复制' : '复制' }}
          </button>
        </div>

        <div
          v-if="message.createTime"
          class="message-time"
          :class="isUser ? 'message-time-user' : 'message-time-ai'"
        >
          {{ formatTime(message.createTime) }}
        </div>

        <div v-if="message.loading" class="message-loading" aria-label="加载中">
          <span></span>
          <span></span>
          <span></span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ArrowRight } from '@element-plus/icons-vue'
import { getTextLines } from '../utils/textLayout'
import MarkdownRenderer from './MarkdownRenderer.vue'

const props = defineProps({
  message: {
    type: Object,
    required: true,
  },
  maxWidth: {
    type: Number,
    default: 600,
  },
})

const copySuccess = ref(false)
const messageBodyRef = ref(null)
const bodyLines = ref([])
const isReasoningExpanded = ref(!!props.message.reasoningExpanded)
const hasManuallyToggled = ref(false)
let resizeObserver = null

const isUser = computed(() => props.message.type === 'user')
const hasVisibleReasoning = computed(() => !!props.message.reasoning?.trim())

const syncReasoningExpanded = (expanded) => {
  isReasoningExpanded.value = expanded

  if (props.message.reasoningExpanded !== expanded) {
    props.message.reasoningExpanded = expanded
  }
}

const toggleReasoning = () => {
  hasManuallyToggled.value = true
  syncReasoningExpanded(!isReasoningExpanded.value)
}

// 自动控制逻辑：回答时展开，完毕后收起
watch(() => props.message.loading, (isLoading) => {
  if (hasManuallyToggled.value) return
  
  if (isLoading) {
    // 只有当有思考过程且正在加载时展开
    if (hasVisibleReasoning.value) {
      syncReasoningExpanded(true)
    }
  } else {
    // 加载完毕自动收起
    syncReasoningExpanded(false)
  }
}, { immediate: true })

// 监听 reasoning 变化，确保正在加载且刚开始有内容时也能展开
watch(hasVisibleReasoning, (hasContent) => {
  if (hasManuallyToggled.value) return
  if (hasContent && props.message.loading) {
    syncReasoningExpanded(true)
  }
})

watch(
  () => props.message.reasoningExpanded,
  (expanded) => {
    if (typeof expanded === 'boolean' && expanded !== isReasoningExpanded.value) {
      isReasoningExpanded.value = expanded
    }
  },
)

const shouldRevealBody = computed(
  () => !isUser.value && !!props.message.content && !hasMarkdown(props.message.content),
)

const markdownPatterns = [
  /\|.*\|.*\|/,
  /^#{1,6}\s/m,
  /```[\s\S]*?```/,
  /`[^`]+`/,
  /^\s*[-*+]\s/m,
  /^\s*\d+\.\s/m,
  /\[.*?\]\(.*?\)/,
  /!\[.*?\]\(.*?\)/,
  /^\s*>\s/m,
  /\*\*.*?\*\*/,
  /\*.*?\*/,
  /~~.*?~~/,
  /^---+$/m,
]

const hasMarkdown = (text) => {
  if (!text) {
    return false
  }

  return markdownPatterns.some((pattern) => pattern.test(text))
}

const syncBodyLines = () => {
  if (!shouldRevealBody.value) {
    bodyLines.value = []
    return
  }

  nextTick(() => {
    const containerWidth = Math.max(
      200,
      Math.floor(messageBodyRef.value?.clientWidth || props.maxWidth),
    )

    try {
      const { lines } = getTextLines(
        props.message.content,
        '14px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
        containerWidth,
        22.4,
      )

      bodyLines.value = (lines || []).map((line) => line.text || ' ')

      if (!bodyLines.value.length && props.message.content) {
        bodyLines.value = [props.message.content]
      }
    } catch (error) {
      console.warn('pretext line layout failed:', error)
      bodyLines.value = [props.message.content]
    }
  })
}

const getLineStyle = (index) => ({
  '--line-delay': `${Math.min(index * 70, 560)}ms`,
})

const formatTime = (value) => {
  if (!value) return ''

  const date = value instanceof Date ? value : new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)

  const pad = (num) => String(num).padStart(2, '0')
  return `${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

const handleCopy = async () => {
  const content = props.message.content || ''
  if (!content) return

  try {
    await navigator.clipboard.writeText(content)
  } catch {
    const textarea = document.createElement('textarea')
    textarea.value = content
    textarea.style.position = 'fixed'
    textarea.style.opacity = '0'
    document.body.appendChild(textarea)
    textarea.select()
    document.execCommand('copy')
    document.body.removeChild(textarea)
  }

  copySuccess.value = true
  window.setTimeout(() => {
    copySuccess.value = false
  }, 2000)
}

watch(() => props.message.content, syncBodyLines)
watch(() => props.maxWidth, syncBodyLines)
watch(shouldRevealBody, syncBodyLines)

onMounted(() => {
  syncBodyLines()

  if (typeof ResizeObserver !== 'undefined' && messageBodyRef.value) {
    resizeObserver = new ResizeObserver(() => {
      syncBodyLines()
    })
    resizeObserver.observe(messageBodyRef.value)
  }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
})
</script>

<style scoped>
.message {
  display: flex;
  width: 100%;
}

.message-user {
  justify-content: flex-end;
}

.message-ai {
  justify-content: flex-start;
}

.message-content {
  display: flex;
  align-items: flex-start;
  gap: var(--space-3);
  max-width: min(75%, 720px);
}

.message-user .message-content {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-full);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 12px;
  font-weight: var(--font-weight-bold);
  background: var(--primary-100);
  border: 2px solid var(--primary-200);
  color: var(--primary-700);
}

:where(.dark, [data-theme='dark']) .message-avatar {
  background: rgba(133, 172, 155, 0.12);
  border-color: rgba(133, 172, 155, 0.2);
  color: var(--primary-400);
}

.message-ai .message-text {
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  color: var(--text-primary);
  border-radius: var(--radius-xl) var(--radius-xl) var(--radius-xl) var(--radius-sm);
  border: var(--glass-border);
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-base);
}

:where(.dark, [data-theme='dark']) .message-ai .message-text {
  box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.3);
  border-color: rgba(171, 215, 197, 0.15);
}

.message-ai .message-text:hover {
  box-shadow: var(--shadow-md);
  background: var(--glass-bg-hover);
}

.message-user .message-text {
  background: #0071e3;
  color: #ffffff;
  border-radius: var(--radius-xl) var(--radius-xl) var(--radius-sm) var(--radius-xl);
  box-shadow: 0 4px 15px rgba(0, 113, 227, 0.3);
  position: relative;
  overflow: hidden;
}

:where(.dark, [data-theme='dark']) .message-user .message-text {
  background: linear-gradient(135deg, #3c6951 0%, #2a4d3a 100%);
  box-shadow: 0 8px 24px rgba(10, 33, 25, 0.5);
}

.message-user .message-text::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(45deg, transparent, rgba(255, 255, 255, 0.05), transparent);
  pointer-events: none;
}

.message-label {
  margin-bottom: var(--space-2);
  font-size: var(--text-xs);
  font-weight: var(--font-weight-medium);
  letter-spacing: 0.02em;
  opacity: 0.72;
  text-transform: uppercase;
}

.message-ai .message-body-wrapper {
  padding-bottom: var(--space-10);
}

.message-user .message-body-wrapper {
  padding-bottom: 36px;
}

.message-body-wrapper,
.message-reasoning-body-wrapper {
  position: relative;
  line-height: 1.6;
}

.plain-text {
  white-space: pre-wrap;
  color: inherit;
  line-height: 1.6;
}

.revealed-text {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.revealed-line {
  display: block;
  min-height: 22.4px;
  white-space: pre-wrap;
  color: inherit;
  opacity: 0;
  transform: translateY(8px);
  animation: reveal-line 480ms var(--ease-out) forwards;
  animation-delay: var(--line-delay, 0ms);
  will-change: opacity, transform;
}

.plain-text:empty::before {
  content: '';
  display: block;
  min-height: 22px;
}

.plain-text-reasoning {
  font-size: 13px;
  line-height: 1.5;
  color: var(--gray-800);
}

.message-user .plain-text-reasoning {
  color: rgba(255, 255, 255, 0.92);
}

.message-user .message-body-wrapper :deep(.markdown-content),
.message-user .message-body-wrapper :deep(.markdown-content *) {
  color: #ffffff;
}

.message-user .message-body-wrapper :deep(table th),
.message-user .message-body-wrapper :deep(table td) {
  border-color: rgba(255, 255, 255, 0.3);
}

.message-user .message-body-wrapper :deep(table th) {
  background: rgba(255, 255, 255, 0.2);
}

.message-user .message-body-wrapper :deep(code) {
  background: rgba(255, 255, 255, 0.2);
  color: #ffffff;
}

.message-user .message-body-wrapper :deep(pre) {
  background: rgba(0, 0, 0, 0.2);
  color: #ffffff;
}

.message-user .message-body-wrapper :deep(blockquote) {
  border-left-color: rgba(255, 255, 255, 0.5);
  color: #ffffff;
}

.message-user .message-body-wrapper :deep(a) {
  color: #a5f3fc;
}

.message-reasoning {
  margin-bottom: var(--space-3);
  background: rgba(0, 0, 0, 0.03);
  border-left: 3px solid var(--primary-500);
  border-radius: var(--radius-lg);
  color: var(--text-primary);
  font-size: var(--text-sm);
  position: relative;
  overflow: hidden;
  transition: all var(--transition-base);
}

:where(.dark, [data-theme='dark']) .message-reasoning {
  background: rgba(133, 172, 155, 0.08);
  border-left-color: var(--primary-600);
}

.message-reasoning-header {
  padding: var(--space-3) var(--space-4);
  cursor: pointer;
  user-select: none;
  display: flex;
  align-items: center;
  transition: background-color 0.2s ease;
}

.message-reasoning-header:hover {
  background: rgba(0, 0, 0, 0.05);
}

:where(.dark, [data-theme='dark']) .message-reasoning-header:hover {
  background: rgba(133, 172, 155, 0.12);
}

.message-reasoning-title {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-weight: 600;
  color: var(--text-secondary);
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.toggle-icon {
  font-size: 14px;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.toggle-icon.rotated {
  transform: rotate(90deg);
}

.message-reasoning-body-wrapper {
  padding: 0 var(--space-4) var(--space-4);
}

.copy-button {
  position: absolute;
  right: -4px;
  bottom: -4px;
  padding: 4px 10px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  border-radius: var(--radius-full);
  background: rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(8px);
  color: rgba(255, 255, 255, 0.9);
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  opacity: 0.7;
  transition: all 0.2s ease;
  z-index: 10;
  transform: scale(0.9);
}

.message-text {
  max-width: 85%;
  padding: 12px 16px;
  font-size: var(--text-base);
  line-height: 1.5;
  position: relative;
  min-width: 120px;
  display: flex;
  flex-direction: column;
}

.chat-message {
  display: flex;
  margin-bottom: var(--space-6);
  width: 100%;
  animation: messageEnter 0.4s var(--ease-out);
}

.message-user {
  flex-direction: row-reverse;
  justify-content: flex-start;
}

.message-ai {
  flex-direction: row;
  justify-content: flex-start;
}

.message-user .message-text {
  background: #0071e3;
  color: #ffffff;
  border-radius: 18px 18px 4px 18px;
  box-shadow: 0 4px 12px rgba(0, 113, 227, 0.2);
  margin-right: var(--space-3);
}

.message-ai .message-text {
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  color: var(--text-primary);
  border-radius: 18px 18px 18px 4px;
  border: var(--glass-border);
  box-shadow: var(--shadow-sm);
  margin-left: var(--space-3);
}

.message-body-wrapper {
  position: relative;
  width: 100%;
  min-height: 1.5em;
  padding-bottom: 24px;
}

.copy-button {
  position: absolute;
  right: 0;
  bottom: 0;
  padding: 3px 8px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  background: rgba(0, 0, 0, 0.25);
  backdrop-filter: blur(4px);
  color: rgba(255, 255, 255, 0.9);
  font-size: 10px;
  font-weight: 600;
  cursor: pointer;
  opacity: 0.6;
  transition: all 0.2s ease;
  z-index: 5;
}

.copy-button:hover {
  background: rgba(255, 255, 255, 0.15);
  opacity: 1;
}

.copy-button.copied {
  background: var(--color-success);
  border-color: transparent;
  color: #ffffff;
  opacity: 1;
}

.message-time {
  margin-top: 4px;
  font-size: 11px;
  opacity: 0.5;
  user-select: none;
}

.message-time-user {
  text-align: right;
  color: rgba(255, 255, 255, 0.8);
}

.message-time-ai {
  text-align: left;
  color: var(--text-muted);
}

.message-time-user {
  text-align: right;
  color: rgba(255, 255, 255, 0.86);
}

.message-time-ai {
  text-align: left;
  color: var(--gray-600);
}

.message-loading {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
}

.message-loading span {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #9ca3af;
  animation: loading 1.4s infinite ease-in-out;
}

.message-user .message-loading span {
  background: rgba(255, 255, 255, 0.82);
}

.message-ai .message-loading span {
  background: #6b7280;
}

.message-loading span:nth-child(1) {
  animation-delay: -0.32s;
}

.message-loading span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes loading {
  0%,
  80%,
  100% {
    transform: scale(0.6);
    opacity: 0.4;
  }

  40% {
    transform: scale(1.2);
    opacity: 1;
  }
}

@keyframes reveal-line {
  from {
    opacity: 0;
    transform: translateY(8px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>

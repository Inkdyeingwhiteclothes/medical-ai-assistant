<template>
  <div ref="containerRef" class="virtual-list" @scroll="handleScroll">
    <div class="virtual-list-spacer" :style="{ height: `${totalHeight}px` }">
      <div
        class="virtual-list-content"
        :style="{ transform: `translateY(${offsetY}px)` }"
      >
        <ChatMessage
          v-for="item in visibleMessages"
          :key="item.index"
          :message="item.message"
          :max-width="messageMaxWidth"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import ChatMessage from './ChatMessage.vue'
import { measureTextHeight } from '../utils/textLayout'

const props = defineProps({
  messages: {
    type: Array,
    default: () => [],
  },
  itemHeight: {
    type: Number,
    default: 120,
  },
  buffer: {
    type: Number,
    default: 4,
  },
})

const containerRef = ref(null)
const scrollTop = ref(0)
const containerHeight = ref(600)
const messageMaxWidth = ref(600)
const messageHeights = ref([])
const stickToBottom = ref(true)

const verticalGap = 24
const verticalPadding = 32
const bottomThreshold = 96
const bodyFont = '14px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif'
const reasoningFont = '13px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif'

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

const normalizeText = (text = '') =>
  text
    .replace(/```[\s\S]*?```/g, ' code block ')
    .replace(/`([^`]+)`/g, '$1')
    .replace(/\[([^\]]+)\]\(([^)]+)\)/g, '$1')
    .replace(/[>*_~]/g, '')
    .trim()

const estimateBlockHeight = (
  text,
  {
    font = bodyFont,
    lineHeight = 22.4,
    minHeight = lineHeight,
    markdownBoost = 0,
  } = {},
) => {
  if (!text || !text.trim()) {
    return minHeight
  }

  try {
    const normalized = normalizeText(text)
    const { height } = measureTextHeight(
      normalized || text,
      font,
      messageMaxWidth.value,
      lineHeight,
    )

    return Math.max(minHeight, height + markdownBoost)
  } catch {
    return minHeight
  }
}

const calculateMessageHeights = () => {
  messageHeights.value = props.messages.map((message) => {
    let height = 32
    height += 18

    if (message.reasoning) {
      height += 12
      height += 40

      if (message.reasoningExpanded) {
        height += estimateBlockHeight(message.reasoning, {
          font: reasoningFont,
          lineHeight: 21,
          minHeight: 21,
          markdownBoost: hasMarkdown(message.reasoning) ? 28 : 0,
        })
        height += 16
      }
    }

    if (!message.content || !message.content.trim()) {
      height += message.loading ? 18 : 22
    } else {
      height += estimateBlockHeight(message.content, {
        markdownBoost: hasMarkdown(message.content) ? 32 : 0,
      })
      height += 28
    }

    if (message.createTime) {
      height += 18
    }

    if (message.loading) {
      height += 18
    }

    return Math.max(84, Math.ceil(height))
  })
}

const totalHeight = computed(() => {
  if (!messageHeights.value.length) {
    return 0
  }

  const contentHeight = messageHeights.value.reduce((sum, height) => sum + height, 0)
  const gapHeight = Math.max(0, messageHeights.value.length - 1) * verticalGap
  return contentHeight + gapHeight + verticalPadding * 2
})

const visibleMessages = computed(() => {
  if (!messageHeights.value.length) {
    return []
  }

  const visible = []
  const viewportTop = scrollTop.value
  const viewportBottom = scrollTop.value + containerHeight.value
  const bufferHeight = props.buffer * props.itemHeight
  let currentY = verticalPadding

  for (let index = 0; index < props.messages.length; index += 1) {
    const height = messageHeights.value[index] || props.itemHeight
    const itemTop = currentY
    const itemBottom = itemTop + height

    if (itemBottom >= viewportTop - bufferHeight && itemTop <= viewportBottom + bufferHeight) {
      visible.push({
        index,
        message: props.messages[index],
        top: itemTop,
        height,
      })
    }

    currentY += height + verticalGap
  }

  return visible
})

const offsetY = computed(() => {
  if (!visibleMessages.value.length) {
    return verticalPadding
  }

  return visibleMessages.value[0].top
})

const handleScroll = () => {
  if (containerRef.value) {
    scrollTop.value = containerRef.value.scrollTop
    const maxScrollTop = Math.max(
      0,
      containerRef.value.scrollHeight - containerRef.value.clientHeight,
    )
    stickToBottom.value = maxScrollTop - scrollTop.value <= bottomThreshold
  }
}

const scrollToBottom = (force = false) => {
  nextTick(() => {
    if (!containerRef.value) {
      return
    }

    if (!force && !stickToBottom.value) {
      return
    }

    containerRef.value.scrollTop = containerRef.value.scrollHeight
    scrollTop.value = containerRef.value.scrollTop
    stickToBottom.value = true
  })
}

const updateDimensions = () => {
  if (!containerRef.value) {
    return
  }

  containerHeight.value = containerRef.value.clientHeight
  const calculatedWidth = Math.min(containerRef.value.clientWidth * 0.75, 600)
  messageMaxWidth.value = Math.max(200, Math.floor(calculatedWidth))
}

watch(
  () => props.messages,
  () => {
    calculateMessageHeights()
    scrollToBottom()
  },
  { deep: true },
)

let resizeObserver = null

onMounted(() => {
  updateDimensions()
  calculateMessageHeights()

  if (typeof ResizeObserver !== 'undefined' && containerRef.value) {
    resizeObserver = new ResizeObserver(() => {
      updateDimensions()
      calculateMessageHeights()
    })
    resizeObserver.observe(containerRef.value)
  }

  scrollToBottom(true)
})

onUnmounted(() => {
  resizeObserver?.disconnect()
})

defineExpose({
  scrollToBottom,
})
</script>

<style scoped>
.virtual-list {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  position: relative;
}

.virtual-list-spacer {
  position: relative;
  width: 100%;
}

.virtual-list-content {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 32px 32px 120px 32px;
}
</style>

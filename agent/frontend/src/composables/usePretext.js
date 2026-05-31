/**
 * Pretext Composable
 * 提供 Pretext 文本布局功能的 Vue 组合式 API
 */
import { ref, computed, watch } from 'vue'
import { 
  measureTextHeight, 
  getTextLines, 
  willTextOverflow, 
  truncateText,
  clearLayoutCache 
} from '../utils/textLayout'

/**
 * 使用文本测量
 * @param {Object} options - 配置选项
 * @returns {Object} 文本测量相关的响应式数据和方法
 */
export function useTextMeasure(options = {}) {
  const {
    font = '14px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
    lineHeight = 22.4,
    maxWidth = 600
  } = options

  const text = ref('')
  const measuredHeight = ref(0)
  const lineCount = ref(0)

  const measure = (newText) => {
    if (!newText) {
      measuredHeight.value = 0
      lineCount.value = 0
      return
    }

    try {
      const result = measureTextHeight(newText, font, maxWidth, lineHeight)
      measuredHeight.value = result.height
      lineCount.value = result.lineCount
    } catch (error) {
      console.warn('Text measurement failed:', error)
      measuredHeight.value = 0
      lineCount.value = 0
    }
  }

  watch(text, (newText) => {
    measure(newText)
  }, { immediate: true })

  return {
    text,
    measuredHeight,
    lineCount,
    measure
  }
}

/**
 * 使用文本截断
 * @param {Object} options - 配置选项
 * @returns {Object} 文本截断相关的响应式数据和方法
 */
export function useTextTruncate(options = {}) {
  const {
    font = '14px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
    lineHeight = 22.4,
    maxWidth = 600,
    maxLines = 3,
    ellipsis = '...'
  } = options

  const originalText = ref('')
  const truncatedText = ref('')
  const isOverflowing = ref(false)

  const truncate = (newText) => {
    if (!newText) {
      truncatedText.value = ''
      isOverflowing.value = false
      return
    }

    try {
      const overflow = willTextOverflow(newText, font, maxWidth, maxLines, lineHeight)
      isOverflowing.value = overflow

      if (overflow) {
        truncatedText.value = truncateText(newText, font, maxWidth, maxLines, lineHeight, ellipsis)
      } else {
        truncatedText.value = newText
      }
    } catch (error) {
      console.warn('Text truncation failed:', error)
      truncatedText.value = newText
      isOverflowing.value = false
    }
  }

  watch(originalText, (newText) => {
    truncate(newText)
  }, { immediate: true })

  return {
    originalText,
    truncatedText,
    isOverflowing,
    truncate
  }
}

/**
 * 使用文本行
 * @param {Object} options - 配置选项
 * @returns {Object} 文本行相关的响应式数据和方法
 */
export function useTextLines(options = {}) {
  const {
    font = '14px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
    lineHeight = 22.4,
    maxWidth = 600
  } = options

  const text = ref('')
  const lines = ref([])
  const totalHeight = ref(0)

  const getLines = (newText) => {
    if (!newText) {
      lines.value = []
      totalHeight.value = 0
      return
    }

    try {
      const result = getTextLines(newText, font, maxWidth, lineHeight)
      lines.value = result.lines
      totalHeight.value = result.height
    } catch (error) {
      console.warn('Get text lines failed:', error)
      lines.value = []
      totalHeight.value = 0
    }
  }

  watch(text, (newText) => {
    getLines(newText)
  }, { immediate: true })

  return {
    text,
    lines,
    totalHeight,
    getLines
  }
}

/**
 * 清除 Pretext 缓存
 */
export function useClearCache() {
  return {
    clearCache: clearLayoutCache
  }
}

/**
 * Pretext 文本布局工具类
 * 用于高性能的文本测量和布局计算
 */
import { prepare, layout, prepareWithSegments, layoutWithLines } from '@chenglou/pretext'

/**
 * 文本布局缓存
 */
const layoutCache = new Map()

/**
 * 生成缓存键
 */
function getCacheKey(text, font, maxWidth, lineHeight) {
  return `${text}|${font}|${maxWidth}|${lineHeight}`
}

/**
 * 测量文本高度（无需 DOM）
 * @param {string} text - 文本内容
 * @param {string} font - 字体样式，如 '16px Inter'
 * @param {number} maxWidth - 最大宽度（像素）
 * @param {number} lineHeight - 行高（像素）
 * @returns {{ height: number, lineCount: number }}
 */
export function measureTextHeight(text, font, maxWidth, lineHeight) {
  const cacheKey = getCacheKey(text, font, maxWidth, lineHeight)
  
  if (layoutCache.has(cacheKey)) {
    return layoutCache.get(cacheKey)
  }

  const prepared = prepare(text, font, { whiteSpace: 'pre-wrap' })
  const result = layout(prepared, maxWidth, lineHeight)
  
  layoutCache.set(cacheKey, result)
  
  // 限制缓存大小
  if (layoutCache.size > 100) {
    const firstKey = layoutCache.keys().next().value
    layoutCache.delete(firstKey)
  }
  
  return result
}

/**
 * 获取文本的所有行（用于 Canvas 渲染等）
 * @param {string} text - 文本内容
 * @param {string} font - 字体样式
 * @param {number} maxWidth - 最大宽度
 * @param {number} lineHeight - 行高
 * @returns {{ height: number, lineCount: number, lines: Array }}
 */
export function getTextLines(text, font, maxWidth, lineHeight) {
  const prepared = prepareWithSegments(text, font, { whiteSpace: 'pre-wrap' })
  return layoutWithLines(prepared, maxWidth, lineHeight)
}

/**
 * 计算文本是否会溢出
 * @param {string} text - 文本内容
 * @param {string} font - 字体样式
 * @param {number} maxWidth - 最大宽度
 * @param {number} maxLines - 最大行数
 * @param {number} lineHeight - 行高
 * @returns {boolean}
 */
export function willTextOverflow(text, font, maxWidth, maxLines, lineHeight) {
  const { lineCount } = measureTextHeight(text, font, maxWidth, lineHeight)
  return lineCount > maxLines
}

/**
 * 截断文本到指定行数
 * @param {string} text - 文本内容
 * @param {string} font - 字体样式
 * @param {number} maxWidth - 最大宽度
 * @param {number} maxLines - 最大行数
 * @param {number} lineHeight - 行高
 * @param {string} ellipsis - 省略符号
 * @returns {string}
 */
export function truncateText(text, font, maxWidth, maxLines, lineHeight, ellipsis = '...') {
  const prepared = prepareWithSegments(text, font, { whiteSpace: 'pre-wrap' })
  const { lines } = layoutWithLines(prepared, maxWidth, lineHeight)
  
  if (lines.length <= maxLines) {
    return text
  }
  
  const truncatedLines = lines.slice(0, maxLines)
  const lastLine = truncatedLines[truncatedLines.length - 1]
  
  // 移除最后一行的部分文本以腾出省略符号的空间
  let truncatedText = truncatedLines.slice(0, -1).map(l => l.text).join('')
  truncatedText += lastLine.text.slice(0, -ellipsis.length) + ellipsis
  
  return truncatedText
}

/**
 * 清除缓存
 */
export function clearLayoutCache() {
  layoutCache.clear()
}

/**
 * 预计算消息列表的布局信息
 * @param {Array} messages - 消息数组
 * @param {string} font - 字体样式
 * @param {number} maxWidth - 最大宽度
 * @param {number} lineHeight - 行高
 * @returns {Array} 带有布局信息的消息数组
 */
export function precomputeMessageLayouts(messages, font, maxWidth, lineHeight) {
  return messages.map(message => {
    const layoutInfo = measureTextHeight(message.content, font, maxWidth, lineHeight)
    return {
      ...message,
      layoutInfo
    }
  })
}

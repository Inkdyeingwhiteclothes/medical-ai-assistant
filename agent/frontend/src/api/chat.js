import request from './request'
import { getToken } from '../utils/auth'

const apiBaseURL = import.meta.env.VITE_API_BASE_URL || ''

function buildApiUrl(path) {
  return apiBaseURL ? `${apiBaseURL}${path}` : path
}

function normalizeSessionId(sessionId) {
  if (sessionId == null) {
    return ''
  }

  const normalized = String(sessionId).trim()
  if (!normalized || normalized === 'undefined' || normalized === 'null') {
    return ''
  }

  return normalized
}

/**
 * 聊天API
 */

/**
 * 发送医疗问题
 */
export function sendQuestion(question, sessionId, metadataFilter = '') {
  return request({
    url: '/api/chat/question',
    method: 'post',
    data: { question, sessionId: normalizeSessionId(sessionId), metadataFilter }
  })
}

/**
 * 流式发送医疗问题（更快响应）- 旧版一次性返回，保留兼容
 */
export function sendQuestionStream(question, sessionId, metadataFilter = '') {
  return request({
    url: '/api/chat/question',
    method: 'post',
    data: { question, sessionId: normalizeSessionId(sessionId), metadataFilter }
  })
}

/**
 * 真正的流式发送（SSE），通过回调逐块接收内容
 * @param {string} question - 用户问题
 * @param {string|null} sessionId - 会话 ID，可为空
 * @param {string|null} modelKey - 模型标识，可为空
 * @param {object} callbacks - { onMessage(contentDelta), onReasoning(reasoningDelta), onSessionId(id), onError(message), onDone() }
 * @returns {Promise<void>}
 */
export async function sendQuestionStreamSSE(question, sessionId, modelKey, metadataFilter = '', callbacks = {}) {
  const { onMessage, onReasoning, onSessionId, onError, onDone } = callbacks
  const token = getToken()
  const res = await fetch(buildApiUrl('/api/chat/question/stream'), {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {})
    },
    body: JSON.stringify({
      question,
      sessionId: normalizeSessionId(sessionId),
      model: modelKey || '',
      metadataFilter: metadataFilter || ''
    })
  })
  if (!res.ok) {
    const err = await res.text()
    onError?.(err || `请求失败 ${res.status}`)
    onDone?.()
    return
  }
  const reader = res.body.getReader()
  const decoder = new TextDecoder()
  let buffer = ''
  const flushEvent = (raw) => {
    let data = ''
    for (const line of raw.split('\n')) {
      if (line.startsWith('data:')) {
        data = line.slice(5).trim()
        break
      }
    }
    if (!data) return
    try {
      const payload = JSON.parse(data)
      if (payload.type === 'content' && payload.text != null) onMessage?.(payload.text)
      else if (payload.type === 'reasoning' && payload.text != null) onReasoning?.(payload.text)
      else if (payload.type === 'done' && payload.sessionId != null) onSessionId?.(payload.sessionId)
      else if (payload.type === 'error' && payload.message != null) onError?.(payload.message)
    } catch (_) {}
  }
  try {
    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      buffer += decoder.decode(value, { stream: true })
      const parts = buffer.split('\n\n')
      buffer = parts.pop() || ''
      for (const part of parts) {
        if (part.trim()) flushEvent(part)
      }
    }
    if (buffer.trim()) flushEvent(buffer)
  } catch (e) {
    onError?.(e.message || '流式读取失败')
  } finally {
    onDone?.()
  }
}

/**
 * 获取会话列表
 */
export function getSessions() {
  return request({
    url: '/api/chat/sessions',
    method: 'get'
  })
}

/**
 * 创建新会话
 */
export function createSession() {
  return request({
    url: '/api/chat/sessions',
    method: 'post'
  })
}

/**
 * 删除会话
 */
export function deleteSession(sessionId) {
  const normalizedSessionId = normalizeSessionId(sessionId)
  return request({
    url: `/api/chat/sessions/${normalizedSessionId}`,
    method: 'delete'
  })
}

/**
 * 获取会话历史消息
 */
export function getSessionMessages(sessionId) {
  const normalizedSessionId = normalizeSessionId(sessionId)
  return request({
    url: `/api/chat/sessions/${normalizedSessionId}/messages`,
    method: 'get'
  })
}

/**
 * 获取可用模型列表
 */
export function getModels() {
  return request({
    url: '/api/chat/models',
    method: 'get'
  })
}

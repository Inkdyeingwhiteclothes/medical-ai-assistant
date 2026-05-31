import { ref } from 'vue'
import { getModels, getSessionMessages, sendQuestionStreamSSE } from '../api/chat'
import { createThinkStreamParser, parseThinkTaggedText } from '../utils/thinkParser'
import { useUserStore } from '../stores/user'

function createUserMessage(content) {
  return {
    type: 'user',
    content,
    reasoning: '',
    reasoningExpanded: false,
    createTime: new Date(),
  }
}

function createPendingAiMessage() {
  return {
    type: 'ai',
    content: '',
    reasoning: '',
    reasoningExpanded: false,
    loading: true,
    createTime: null,
  }
}

function mapSessionMessage(message) {
  return {
    ...(message.role === 'user'
      ? { content: message.content, reasoning: '' }
      : parseThinkTaggedText(message.content)),
    type: message.role === 'user' ? 'user' : 'ai',
    reasoningExpanded: false,
    createTime: message.createTime,
  }
}

function appendAiChunk(message, chunk) {
  if (!message || !chunk) {
    return
  }

  if (chunk.reasoning) {
    message.reasoning += chunk.reasoning
    message.reasoningExpanded = true
  }

  if (chunk.content) {
    message.content += chunk.content
  }
}

function finalizeAiMessage(message, fallbackText) {
  if (!message) {
    return
  }

  message.loading = false
  message.createTime = new Date()

  if (!message.content) {
    message.content = fallbackText
  }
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

function normalizeModel(model) {
  if (!model || typeof model !== 'object') {
    return null
  }

  const key = typeof model.key === 'string' ? model.key.trim() : ''
  if (!key) {
    return null
  }

  const label = typeof model.label === 'string' && model.label.trim() ? model.label.trim() : key
  return {
    ...model,
    key,
    label,
    default: Boolean(model.default),
  }
}

export function useChat(options = {}) {
  const {
    scrollToBottom = () => {},
    loadSessions = async () => {},
  } = options

  const userStore = useUserStore()
  const messages = ref([])
  const inputText = ref('')
  const metadataFilter = ref('')
  const loading = ref(false)
  const currentSessionId = ref(null)
  const models = ref([])
  const selectedModel = ref('')

  const loadSessionMessages = async (sessionId) => {
    const normalizedSessionId = normalizeSessionId(sessionId)
    if (!normalizedSessionId) {
      messages.value = []
      return
    }

    try {
      const response = await getSessionMessages(normalizedSessionId)

      if (response.code === 200) {
        messages.value = (response.data || []).map(mapSessionMessage)
        scrollToBottom(true)
      }
    } catch (error) {
      console.error('加载消息失败', error)
    }
  }

  const handleSessionChange = async (sessionId) => {
    const normalizedSessionId = normalizeSessionId(sessionId)
    if (!normalizedSessionId) {
      currentSessionId.value = null
      messages.value = []
      return
    }

    if (currentSessionId.value === normalizedSessionId) {
      return
    }

    currentSessionId.value = normalizedSessionId
    await loadSessionMessages(normalizedSessionId)
  }

  const handleSessionDelete = async (sessionId) => {
    if (currentSessionId.value === sessionId) {
      currentSessionId.value = null
      messages.value = []
    }
  }

  const loadModelsList = async () => {
    try {
      const response = await getModels()
      if (response.code === 200) {
        models.value = (response.data || []).map(normalizeModel).filter(Boolean)
        const defaultModel = models.value.find((model) => model.default)
        if (defaultModel) {
          selectedModel.value = defaultModel.key
        } else if (models.value.length > 0) {
          selectedModel.value = models.value[0].key
        } else {
          selectedModel.value = ''
        }
      }
    } catch (error) {
      console.error('加载模型列表失败', error)
    }
  }

  const handleSend = async () => {
    const question = inputText.value.trim()
    if (!question || loading.value) {
      return
    }

    messages.value.push(createUserMessage(question))
    inputText.value = ''
    scrollToBottom(true)

    const aiMessageIndex = messages.value.length
    messages.value.push(createPendingAiMessage())

    loading.value = true
    scrollToBottom(true)

    try {
      const thinkStreamParser = createThinkStreamParser()

      await sendQuestionStreamSSE(
        question,
        normalizeSessionId(currentSessionId.value),
        selectedModel.value,
        userStore.isAdmin ? metadataFilter.value : '',
        {
          onReasoning: (reasoningDelta) => {
            const message = messages.value[aiMessageIndex]
            if (!message) {
              return
            }

            appendAiChunk(message, { reasoning: reasoningDelta })
            scrollToBottom()
          },
          onMessage: (contentDelta) => {
            const message = messages.value[aiMessageIndex]
            if (!message) {
              return
            }

            appendAiChunk(message, thinkStreamParser.consume(contentDelta))
            scrollToBottom()
          },
          onSessionId: (sessionId) => {
            const normalizedSessionId = normalizeSessionId(sessionId)
            if (normalizedSessionId && !currentSessionId.value) {
              currentSessionId.value = normalizedSessionId
            }
          },
          onError: (errorMessage) => {
            const message = messages.value[aiMessageIndex]
            if (!message) {
              return
            }

            message.content = `抱歉，获取回答失败：${errorMessage}`
            message.loading = false
            message.createTime = new Date()
            scrollToBottom()
          },
          onDone: () => {
            const message = messages.value[aiMessageIndex]
            if (message) {
              appendAiChunk(message, thinkStreamParser.flush())
              finalizeAiMessage(message, '抱歉，没有获取到回答')
            }

            loading.value = false
            loadSessions()
            scrollToBottom()
          },
        },
      )
    } catch (error) {
      const message = messages.value[aiMessageIndex]
      if (message) {
        message.content = `抱歉，获取回答失败：${error.message || '未知错误'}`
        message.reasoning = ''
        message.reasoningExpanded = false
        message.loading = false
        message.createTime = new Date()
      }

      loading.value = false
      scrollToBottom()
    }
  }

  return {
    currentSessionId,
    handleSend,
    handleSessionChange,
    handleSessionDelete,
    inputText,
    loadModels: loadModelsList,
    loadSessionMessages,
    loading,
    messages,
    metadataFilter,
    models,
    selectedModel,
    userStore,
  }
}

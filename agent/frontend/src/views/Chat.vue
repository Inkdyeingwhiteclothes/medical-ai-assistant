<template>
  <div class="chat-container">
    <aside class="chat-sidebar" v-if="!isHealth3DPage">
      <Sidebar
        ref="sidebarRef"
        :current-session-id="currentSessionId"
        @session-change="handleSessionChange"
        @session-delete="handleSessionDelete"
      />
    </aside>
    <aside class="chat-sidebar mini" v-else>
      <Sidebar
        ref="sidebarRef"
        hide-sessions
        :current-session-id="currentSessionId"
      />
    </aside>

    <div class="chat-main">
      <ChatHeader
        v-model:selected-model="selectedModel"
        :is-health3-d-page="isHealth3DPage"
        :models="models"
        :username="userStore.username"
        @logout="handleLogout"
      />

      <template v-if="!isHealth3DPage">
        <ChatConversation ref="messagesContainer" :messages="messages" />
        <ChatComposer
          v-model:input-text="inputText"
          v-model:metadata-filter="metadataFilter"
          :is-admin="userStore.isAdmin"
          :loading="loading"
          @send="handleSend"
        />
      </template>

      <div v-else class="three-page-wrapper">
        <HealthSolarTerms3D />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Sidebar from '../components/Sidebar.vue'
import ChatComposer from '../components/chat/ChatComposer.vue'
import ChatConversation from '../components/chat/ChatConversation.vue'
import ChatHeader from '../components/chat/ChatHeader.vue'
import { useChat } from '../composables/useChat'
import HealthSolarTerms3D from './HealthSolarTerms3D.vue'

const router = useRouter()
const route = useRoute()
const messagesContainer = ref(null)
const sidebarRef = ref(null)

const isHealth3DPage = computed(() => route.path === '/health-solar-terms-3d')

const loadSessions = async () => {
  if (sidebarRef.value?.loadSessions) {
    await sidebarRef.value.loadSessions()
  }
}

const scrollToBottom = (force = false) => {
  nextTick(() => {
    if (!messagesContainer.value) {
      return
    }

    if (typeof messagesContainer.value.scrollToBottom === 'function') {
      messagesContainer.value.scrollToBottom(force)
      return
    }

    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  })
}

const {
  currentSessionId,
  handleSend,
  handleSessionChange,
  handleSessionDelete,
  inputText,
  loadModels,
  loading,
  messages,
  metadataFilter,
  models,
  selectedModel,
  userStore,
} = useChat({
  scrollToBottom,
  loadSessions,
})

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  loadModels()
  scrollToBottom(true)
})
</script>

<style scoped>
.chat-container {
  display: flex;
  position: fixed;
  inset: 0;
  height: 100vh;
  overflow: hidden;
  background:
    radial-gradient(at 60% 40%, rgba(255, 106, 61, 0.15) 0px, transparent 65%),
    radial-gradient(at 20% 30%, rgba(230, 73, 115, 0.12) 0px, transparent 60%),
    radial-gradient(at 0% 0%, var(--aurora-1) 0px, transparent 50%),
    radial-gradient(at 100% 0%, var(--aurora-2) 0px, transparent 50%),
    radial-gradient(at 100% 100%, var(--aurora-3) 0px, transparent 50%),
    radial-gradient(at 0% 100%, var(--aurora-4) 0px, transparent 50%),
    var(--gray-50);
}

.chat-sidebar {
  width: 280px;
  height: 100vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-right: var(--glass-border);
  box-shadow: var(--glass-shadow);
  z-index: 10;
}

.chat-sidebar.mini {
  width: 240px;
}

.chat-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  height: 100vh;
  position: relative;
}

.three-page-wrapper {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

@media (max-width: 768px) {
  .chat-sidebar {
    width: 240px;
  }
}
</style>

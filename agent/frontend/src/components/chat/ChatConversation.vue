<template>
  <div class="chat-messages">
    <div class="virtual-messages-container">
      <VirtualMessageList
        v-if="messages.length > 0"
        ref="messagesListRef"
        class="chat-messages-list"
        :messages="messages"
        :item-height="120"
        :buffer="4"
      />
      <div v-else class="chat-messages-empty">
        <div class="empty-state">
          <p>您好，我是医疗 AI 助手，请告诉我您想咨询的问题。</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import VirtualMessageList from '../VirtualMessageList.vue'

defineProps({
  messages: {
    type: Array,
    default: () => [],
  },
})

const messagesListRef = ref(null)

defineExpose({
  scrollToBottom(force = false) {
    messagesListRef.value?.scrollToBottom(force)
  },
})
</script>

<style scoped>
.chat-messages {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  background: transparent;
  position: relative;
  overflow: hidden;
  z-index: 1;
  width: 100%;
}

.virtual-messages-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  width: 100%;
}

.chat-messages-list {
  flex: 1;
  width: 100%;
  min-height: 0;
}

.chat-messages-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: var(--space-8);
  min-height: 0;
}

@media (max-width: 768px) {
  .chat-messages-empty {
    padding: var(--space-4);
  }
}
</style>

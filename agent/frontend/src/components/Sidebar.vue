<template>
  <el-menu
    :default-active="activeIndex"
    :default-openeds="['sessions']"
    class="sidebar-menu"
    @open="handleOpen"
    @close="handleClose"
    @select="handleSelect"
    unique-opened
  >
    <el-menu-item index="/chat">
      <el-icon><ChatDotRound /></el-icon>
      <template #title>医疗问答</template>
    </el-menu-item>

    <el-menu-item index="/health-solar-terms-3d">
      <el-icon><Sunny /></el-icon>
      <template #title>节气健康 3D</template>
    </el-menu-item>

    <el-menu-item index="/usage">
      <el-icon><DataLine /></el-icon>
      <template #title>使用情况</template>
    </el-menu-item>

    <el-sub-menu v-if="userStore.isAdmin" index="admin">
      <template #title>
        <el-icon><Management /></el-icon>
        <span>系统管理</span>
      </template>
      <el-menu-item index="/admin/document">
        <el-icon><DocumentAdd /></el-icon>
        <template #title>文档上传</template>
      </el-menu-item>
      <el-menu-item index="/admin/prompt">
        <el-icon><EditPen /></el-icon>
        <template #title>提示词工程</template>
      </el-menu-item>
      <el-menu-item index="/admin/users">
        <el-icon><User /></el-icon>
        <template #title>账号管理</template>
      </el-menu-item>
    </el-sub-menu>

    <el-sub-menu v-if="!hideSessions" index="sessions">
      <template #title>
        <el-icon><ChatLineRound /></el-icon>
        <span>会话列表</span>
        <el-button
          circle
          class="new-session-btn"
          @click.stop="handleNewSession"
          title="新建会话"
        >
          <el-icon><Plus /></el-icon>
        </el-button>
      </template>

      <div v-if="sessions.length === 0" class="no-sessions">
        <el-text size="small" type="info">暂无会话，点击 + 新建</el-text>
      </div>

      <el-menu-item-group v-else>
        <el-menu-item
          v-for="session in sessions"
          :key="session.sessionId"
          :index="'session-' + session.sessionId"
          :router="false"
          class="session-item"
        >
          <template #title>
            <div class="session-content">
              <span class="session-title">{{ session.title }}</span>
              <el-button
                size="small"
                type="danger"
                text
                @click.stop="handleDeleteSession(session.sessionId)"
                class="delete-btn"
                title="删除会话"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </template>
        </el-menu-item>
      </el-menu-item-group>
    </el-sub-menu>
  </el-menu>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import {
  ChatDotRound,
  DataLine,
  Management,
  DocumentAdd,
  EditPen,
  User,
  ChatLineRound,
  Plus,
  Delete,
  Sunny
} from '@element-plus/icons-vue'
import { getSessions, createSession, deleteSession } from '../api/chat'

const props = defineProps({
  currentSessionId: {
    type: String,
    default: null
  },
  hideSessions: {
    type: Boolean,
    default: false
  }
})

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const emit = defineEmits(['session-change', 'session-delete'])

const sessions = ref([])

const normalizeSessionId = (sessionId) => {
  if (sessionId == null) {
    return ''
  }

  const normalized = String(sessionId).trim()
  if (!normalized || normalized === 'undefined' || normalized === 'null') {
    return ''
  }

  return normalized
}

const normalizeSession = (session) => {
  if (!session || typeof session !== 'object') {
    return null
  }

  const sessionId = normalizeSessionId(session.sessionId)
  if (!sessionId) {
    return null
  }

  return {
    ...session,
    sessionId,
    title: typeof session.title === 'string' && session.title.trim() ? session.title.trim() : '新会话'
  }
}

const activeIndex = computed(() => {
  if (route.path.startsWith('/admin')) {
    return route.path
  }
  if (route.path === '/usage') {
    return '/usage'
  }
  if (route.path === '/health-solar-terms-3d') {
    return '/health-solar-terms-3d'
  }
  if (route.path === '/chat') {
    const normalizedSessionId = normalizeSessionId(props.currentSessionId)
    if (normalizedSessionId) {
      return 'session-' + normalizedSessionId
    }
    return '/chat'
  }
  return ''
})

const loadSessions = async () => {
  try {
    const response = await getSessions()
    if (response.code === 200) {
      sessions.value = (response.data || []).map(normalizeSession).filter(Boolean)

      if (!normalizeSessionId(props.currentSessionId) && sessions.value.length > 0) {
        emit('session-change', sessions.value[0].sessionId)
      }
    }
  } catch (error) {
    console.error('加载会话列表失败', error)
  }
}

const handleNewSession = async () => {
  try {
    const response = await createSession()
    const sessionId = normalizeSessionId(response?.data?.sessionId)
    if (response.code === 200 && sessionId) {
      await loadSessions()
      emit('session-change', sessionId)
    }
  } catch (error) {
    console.error('创建会话失败', error)
  }
}

const handleDeleteSession = async (sessionId) => {
  const normalizedSessionId = normalizeSessionId(sessionId)
  if (!normalizedSessionId) return
  if (!confirm('确定删除该会话吗？')) return

  try {
    const response = await deleteSession(normalizedSessionId)
    if (response.code === 200) {
      await loadSessions()
      emit('session-delete', normalizedSessionId)
    }
  } catch (error) {
    console.error('删除会话失败', error)
  }
}

const handleSelect = (key) => {
  if (key && key.startsWith('session-')) {
    const sessionId = normalizeSessionId(key.replace('session-', ''))
    if (!sessionId) {
      return
    }

    if (route.path !== '/chat') {
      router.push('/chat').then(() => {
        emit('session-change', sessionId)
      })
    } else {
      emit('session-change', sessionId)
    }
    return
  }

  if (key && key.startsWith('/')) {
    router.push(key)
  }
}

const handleOpen = (key, keyPath) => {
  console.log('Menu opened:', key, keyPath)
}

const handleClose = (key, keyPath) => {
  console.log('Menu closed:', key, keyPath)
}

watch(() => route.path, () => {
  if (route.path === '/chat') {
    loadSessions()
  }
}, { immediate: true })

defineExpose({
  loadSessions
})
</script>

<style scoped>
.sidebar-menu {
  height: 100%;
  border-right: none;
  --el-menu-item-height: 44px;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: var(--text-primary);
  --el-menu-hover-bg-color: rgba(14, 165, 233, 0.08);
  --el-menu-active-color: var(--primary-600);
  overflow-y: auto;
  flex: 1;
  padding: var(--space-6) var(--space-3);
  display: flex;
  flex-direction: column;
  gap: var(--space-1);
}

.sidebar-menu .el-menu-item {
  height: 44px;
  line-height: 44px;
  font-size: var(--text-sm);
  font-weight: var(--font-weight-medium);
  border-radius: var(--radius-md);
  margin: 4px 8px;
  padding: 0 16px !important;
  transition: all var(--transition-base);
  color: var(--text-secondary) !important;
  border: 1px solid transparent;
}

.sidebar-menu .el-menu-item:hover {
  background: rgba(0, 0, 0, 0.04) !important;
  color: var(--text-primary) !important;
}

:where(.dark, [data-theme='dark']) .sidebar-menu .el-menu-item:hover {
  background: rgba(133, 172, 155, 0.1) !important;
}

:deep(.el-menu-item.is-active) {
  background: rgba(0, 0, 0, 0.06) !important;
  color: var(--primary-700) !important;
  font-weight: 600;
}

:where(.dark, [data-theme='dark']) :deep(.el-menu-item.is-active) {
  background: rgba(133, 172, 155, 0.15) !important;
  color: var(--primary-400) !important;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  border: 1px solid rgba(133, 172, 155, 0.1);
}

:deep(.el-menu-item.is-active)::before {
  content: '';
  position: absolute;
  left: 0;
  top: 10px;
  bottom: 10px;
  width: 3px;
  background: var(--primary-500);
  border-radius: 0 4px 4px 0;
  box-shadow: 0 0 10px var(--primary-300);
}

:where(.dark, [data-theme='dark']) :deep(.el-menu-item.is-active)::before {
  background: var(--primary-400);
  box-shadow: 0 0 12px var(--primary-600);
}

.session-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.session-title {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: var(--text-sm);
  margin-right: var(--space-2);
  color: var(--text-secondary);
  font-weight: var(--font-weight-medium);
}

.delete-btn {
  opacity: 0;
  transition: opacity var(--transition-base);
  flex-shrink: 0;
}

.session-item:hover .delete-btn {
  opacity: 1;
}

.no-sessions {
  padding: var(--space-6);
  text-align: center;
  color: var(--text-muted);
  font-size: var(--text-sm);
}

:deep(.el-menu) {
  overflow-y: auto;
  background: transparent;
  border: none;
}

:deep(.el-sub-menu.is-active .el-sub-menu__title) {
  color: var(--text-primary) !important;
}

:deep(.el-menu-item-group__title) {
  padding: 0;
}

:deep(.el-icon) {
  color: var(--text-secondary);
  transition: color var(--transition-base);
  font-size: 18px;
}

:deep(.el-menu-item.is-active .el-icon) {
  color: var(--primary-700);
}

:deep(.el-menu-item:hover .el-icon) {
  color: var(--primary-600);
}

:deep(.el-button) {
  --el-button-bg-color: var(--gray-100);
  --el-button-border-color: var(--gray-200);
  --el-button-text-color: var(--text-primary);
  --el-button-hover-bg-color: var(--gray-200);
  font-weight: var(--font-weight-bold);
}

.new-session-btn {
  margin-left: auto;
  width: 28px;
  height: 28px;
  min-height: 28px;
  padding: 0;
  border: none;
  background: rgba(0, 0, 0, 0.05);
  color: var(--text-primary);
  transition: all var(--transition-base);
  display: flex;
  align-items: center;
  justify-content: center;
}

.new-session-btn:hover {
  background: #000 !important;
  color: #fff !important;
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.new-session-btn :deep(.el-icon) {
  font-size: 16px;
  color: inherit;
  transform: translateX(2.5px);
}

:deep(.el-button--primary) {
  background: #000 !important;
  border-color: #000 !important;
  color: #fff !important;
}

:deep(.el-button--primary:hover) {
  opacity: 0.8;
}
</style>

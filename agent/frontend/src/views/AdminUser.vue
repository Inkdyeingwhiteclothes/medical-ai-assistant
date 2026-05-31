<template>
  <div class="page">
    <header class="topbar">
      <div class="left">
        <div class="title-group">
          <UsersIcon class="icon-title" :size="28" />
          <h2>管理员 - 账号管理</h2>
        </div>
        <p class="desc">集中管理系统用户与权限，支持创建、编辑、删除和分页查询。</p>
      </div>
      <div class="right">
        <ThemeToggle />
        <router-link class="btn btn-ghost" to="/home">
          <HomeIcon :size="16" />
          返回首页
        </router-link>
        <router-link class="btn btn-ghost" to="/chat">
          <MessageSquareIcon :size="16" />
          进入聊天
        </router-link>
      </div>
    </header>

    <div class="main-content">
      <aside class="side-panel">
        <div class="card form-card">
          <div class="card-header">
            <h3 class="section-title">
              <component :is="editing ? Edit3Icon : UserPlusIcon" :size="20" />
              {{ editing ? '编辑账号' : '新增账号' }}
            </h3>
          </div>

          <div class="form-body">
            <div class="form-group">
              <label>用户名</label>
              <div class="input-wrapper">
                <UserIcon class="input-icon" :size="16" />
                <input v-model="form.username" class="input" :disabled="editing" placeholder="请输入用户名" />
              </div>
            </div>

            <div class="form-group">
              <label>密码</label>
              <div class="input-wrapper">
                <LockIcon class="input-icon" :size="16" />
                <input
                  v-model="form.password"
                  type="password"
                  class="input"
                  :placeholder="editing ? '留空表示不修改密码' : '请输入密码'"
                />
              </div>
            </div>

            <div class="form-group">
              <label>角色权限</label>
              <div class="input-wrapper">
                <ShieldCheckIcon class="input-icon" :size="16" />
                <select v-model="form.role" class="input">
                  <option value="USER">普通用户 (User)</option>
                  <option value="ADMIN">管理员 (Admin)</option>
                </select>
              </div>
            </div>

            <div class="form-group">
              <label>电子邮箱</label>
              <div class="input-wrapper">
                <MailIcon class="input-icon" :size="16" />
                <input v-model="form.email" class="input" placeholder="example@domain.com" />
              </div>
            </div>
          </div>

          <div class="card-footer">
            <button class="btn btn-primary btn-block" :disabled="creating" @click="handleSubmit">
              <Loader2Icon v-if="creating" class="animate-spin" :size="18" />
              <template v-else>
                <SaveIcon v-if="editing" :size="18" />
                <PlusIcon v-else :size="18" />
              </template>
              {{ creating ? (editing ? '保存中...' : '创建中...') : (editing ? '保存修改' : '立即创建') }}
            </button>

            <div class="secondary-actions">
              <button class="btn btn-ghost" :disabled="loading" @click="reloadPage">
                <RefreshCwIcon :class="{ 'animate-spin': loading }" :size="16" />
                刷新列表
              </button>
              <button v-if="editing" class="btn btn-ghost danger" @click="cancelEdit">
                <XIcon :size="16" />
                取消编辑
              </button>
            </div>
          </div>

          <Transition name="fade">
            <div v-if="message" :class="['message-toast', ok ? 'ok' : 'err']">
              <CheckCircleIcon v-if="ok" :size="16" />
              <AlertCircleIcon v-else :size="16" />
              {{ message }}
            </div>
          </Transition>
        </div>
      </aside>

      <section class="list-panel">
        <div class="card list-card">
          <div class="list-toolbar">
            <div>
              <h3 class="section-title">账号列表</h3>
              <p class="toolbar-meta">共 {{ total }} 条记录</p>
            </div>
            <div class="search-group">
              <div class="input-wrapper search-input">
                <SearchIcon class="input-icon" :size="16" />
                <input
                  v-model="keyword"
                  class="input"
                  placeholder="按用户名搜索"
                  @keyup.enter="handleSearch"
                />
              </div>
              <button class="btn btn-primary" :disabled="loading" @click="handleSearch">
                <SearchIcon :size="16" />
                查询
              </button>
              <button class="btn btn-ghost" :disabled="loading" @click="handleReset">
                <RotateCcwIcon :size="16" />
                重置
              </button>
            </div>
          </div>

          <div class="table-container">
            <table class="modern-table">
              <thead>
                <tr>
                  <th>用户信息</th>
                  <th>权限等级</th>
                  <th>联系邮箱</th>
                  <th>创建时间</th>
                  <th class="center-text">操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="users.length === 0" class="empty-row">
                  <td colspan="5">
                    <div class="empty-state">
                      <InboxIcon :size="48" />
                      <p>暂无账号数据</p>
                    </div>
                  </td>
                </tr>
                <tr v-for="u in users" :key="u.username" class="data-row">
                  <td>
                    <div class="user-info-cell">
                      <div class="avatar-mini">
                        {{ u.username.charAt(0).toUpperCase() }}
                      </div>
                      <span class="username-text">{{ u.username }}</span>
                    </div>
                  </td>
                  <td>
                    <span :class="['role-badge', u.role === 'ADMIN' ? 'admin' : 'user']">
                      <ShieldAlertIcon v-if="u.role === 'ADMIN'" :size="12" />
                      <UserIcon v-else :size="12" />
                      {{ u.role === 'ADMIN' ? '管理员' : '普通用户' }}
                    </span>
                  </td>
                  <td class="email-cell">{{ u.email || '-' }}</td>
                  <td class="time-cell">{{ formatTime(u.createTime) }}</td>
                  <td class="center-text">
                    <div class="row-actions">
                      <button class="action-btn edit" title="编辑" @click="startEdit(u)">
                        <Edit3Icon :size="16" />
                      </button>
                      <button
                        class="action-btn delete"
                        title="删除"
                        :disabled="deleting === u.username"
                        @click="handleDelete(u.username)"
                      >
                        <Trash2Icon v-if="deleting !== u.username" :size="16" />
                        <Loader2Icon v-else class="animate-spin" :size="16" />
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="pageSizeOptions"
              :total="total"
              :background="true"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="handleCurrentChange"
              @size-change="handleSizeChange"
            />
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import {
  AlertCircleIcon,
  CheckCircleIcon,
  Edit3Icon,
  HomeIcon,
  InboxIcon,
  Loader2Icon,
  LockIcon,
  MailIcon,
  MessageSquareIcon,
  PlusIcon,
  RefreshCwIcon,
  RotateCcwIcon,
  SaveIcon,
  SearchIcon,
  ShieldAlertIcon,
  ShieldCheckIcon,
  Trash2Icon,
  UserIcon,
  UserPlusIcon,
  UsersIcon,
  XIcon
} from 'lucide-vue-next'
import { createUser, deleteUser, listUsers, updateUser } from '../api/admin'
import ThemeToggle from '../components/ThemeToggle.vue'

const users = ref([])
const loading = ref(false)
const creating = ref(false)
const deleting = ref('')
const editing = ref(false)
const message = ref('')
const ok = ref(true)
const keyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const pageSizeOptions = [10, 20, 50]

const form = ref({
  username: '',
  password: '',
  role: 'USER',
  email: ''
})

let messageTimer = null

const resetForm = () => {
  form.value = {
    username: '',
    password: '',
    role: 'USER',
    email: ''
  }
}

const showMessage = (success, text) => {
  ok.value = success
  message.value = text
  if (messageTimer) {
    clearTimeout(messageTimer)
  }
  messageTimer = setTimeout(() => {
    message.value = ''
  }, 3000)
}

const formatTime = (time) => {
  if (!time) return '-'
  try {
    const d = new Date(time)
    return d.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    }).replace(/\//g, '-')
  } catch (e) {
    return time
  }
}

const load = async (page = currentPage.value) => {
  loading.value = true
  try {
    const res = await listUsers({
      current: page,
      size: pageSize.value,
      username: keyword.value.trim() || undefined
    })
    if (res.code === 200) {
      const data = res.data || {}
      users.value = data.records || []
      total.value = Number(data.total || 0)
      currentPage.value = Number(data.current || page || 1)
      pageSize.value = Number(data.size || pageSize.value)
      return true
    }
    showMessage(false, res.message || '加载失败')
    return false
  } catch (e) {
    showMessage(false, e.message || '加载失败')
    return false
  } finally {
    loading.value = false
  }
}

const reloadPage = async () => {
  await load(currentPage.value)
}

const handleSearch = async () => {
  currentPage.value = 1
  await load(1)
}

const handleReset = async () => {
  keyword.value = ''
  currentPage.value = 1
  pageSize.value = 10
  await load(1)
}

const handleCurrentChange = async (page) => {
  currentPage.value = page
  await load(page)
}

const handleSizeChange = async (size) => {
  pageSize.value = size
  currentPage.value = 1
  await load(1)
}

const handleSubmit = async () => {
  if (!form.value.username.trim()) {
    showMessage(false, '用户名不能为空')
    return
  }
  if (!editing.value && !form.value.password.trim()) {
    showMessage(false, '密码不能为空')
    return
  }

  creating.value = true
  try {
    if (editing.value) {
      const res = await updateUser(form.value.username, {
        password: form.value.password,
        role: form.value.role,
        email: form.value.email
      })
      if (res.code === 200) {
        editing.value = false
        form.value.password = ''
        showMessage(true, '保存成功')
        await load(currentPage.value)
      } else {
        showMessage(false, res.message || '保存失败')
      }
    } else {
      const res = await createUser({
        username: form.value.username,
        password: form.value.password,
        role: form.value.role,
        email: form.value.email
      })
      if (res.code === 200) {
        resetForm()
        currentPage.value = 1
        showMessage(true, '创建成功')
        await load(1)
      } else {
        showMessage(false, res.message || '创建失败')
      }
    }
  } catch (e) {
    showMessage(false, e.message || (editing.value ? '保存失败' : '创建失败'))
  } finally {
    creating.value = false
  }
}

const startEdit = (u) => {
  editing.value = true
  form.value.username = u.username
  form.value.password = ''
  form.value.role = u.role
  form.value.email = u.email || ''
  message.value = ''
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const cancelEdit = () => {
  editing.value = false
  resetForm()
}

const handleDelete = async (username) => {
  if (!window.confirm(`确定要删除账号 "${username}" 吗？此操作不可撤销。`)) {
    return
  }

  deleting.value = username
  try {
    const res = await deleteUser(username)
    if (res.code === 200) {
      const shouldBackPage = users.value.length === 1 && currentPage.value > 1
      const nextPage = shouldBackPage ? currentPage.value - 1 : currentPage.value
      currentPage.value = nextPage
      showMessage(true, `已成功删除账号：${username}`)
      await load(nextPage)
    } else {
      showMessage(false, res.message || '删除失败')
    }
  } catch (e) {
    showMessage(false, e.message || '删除失败')
  } finally {
    deleting.value = ''
  }
}

onMounted(() => {
  load()
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: var(--space-6) var(--space-8);
  background:
    radial-gradient(at 0% 0%, var(--aurora-1) 0px, transparent 50%),
    radial-gradient(at 100% 0%, var(--aurora-2) 0px, transparent 50%),
    radial-gradient(at 100% 100%, var(--aurora-3) 0px, transparent 50%),
    radial-gradient(at 0% 100%, var(--aurora-4) 0px, transparent 50%),
    var(--gray-50);
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--space-4);
  margin-bottom: var(--space-8);
  padding: var(--space-6) var(--space-8);
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-radius: var(--radius-2xl);
  border: var(--glass-border);
  box-shadow: var(--glass-shadow);
}

.title-group {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-bottom: var(--space-1);
}

.icon-title {
  color: var(--primary-500);
}

.topbar h2 {
  margin: 0;
  font-size: var(--text-2xl);
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.02em;
}

.desc {
  margin: 0;
  font-size: var(--text-sm);
  color: var(--text-secondary);
}

.right {
  display: flex;
  gap: var(--space-3);
  flex-wrap: wrap;
}

.main-content {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: var(--space-6);
  align-items: start;
}

@media (max-width: 1024px) {
  .main-content {
    grid-template-columns: 1fr;
  }
}

.card {
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-radius: var(--radius-xl);
  border: var(--glass-border);
  box-shadow: var(--glass-shadow);
  overflow: hidden;
  transition: all var(--transition-base);
}

.side-panel {
  position: sticky;
  top: var(--space-6);
}

.form-card {
  position: relative;
  display: flex;
  flex-direction: column;
}

.card-header {
  padding: var(--space-6) var(--space-6) var(--space-4);
}

.section-title {
  margin: 0;
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--text-primary);
}

.form-body {
  padding: 0 var(--space-6);
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.form-group label {
  font-size: var(--text-xs);
  font-weight: 700;
  color: var(--text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: var(--space-4);
  color: var(--text-muted);
  pointer-events: none;
}

.input {
  width: 100%;
  padding: var(--space-3) var(--space-4) var(--space-3) calc(var(--space-4) * 2.5);
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(0, 0, 0, 0.05);
  border-radius: var(--radius-lg);
  color: var(--text-primary);
  font-size: var(--text-sm);
  transition: all 0.2s ease;
}

.input:focus {
  outline: none;
  border-color: var(--primary-500);
  background: white;
  box-shadow: 0 0 0 4px rgba(14, 165, 233, 0.1);
}

.input:disabled {
  background: rgba(0, 0, 0, 0.05);
  cursor: not-allowed;
  color: var(--text-muted);
}

.card-footer {
  padding: var(--space-6);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.secondary-actions {
  display: flex;
  gap: var(--space-2);
}

.secondary-actions .btn {
  flex: 1;
}

.list-card {
  min-height: 400px;
}

.list-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: end;
  gap: var(--space-4);
  padding: var(--space-6);
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.toolbar-meta {
  margin: var(--space-2) 0 0;
  font-size: var(--text-sm);
  color: var(--text-secondary);
}

.search-group {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  flex-wrap: wrap;
}

.search-input {
  width: min(280px, 100%);
}

.table-container {
  width: 100%;
  overflow-x: auto;
}

.modern-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.modern-table th {
  padding: var(--space-4) var(--space-6);
  font-size: var(--text-xs);
  font-weight: 700;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.05em;
  background: rgba(0, 0, 0, 0.02);
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.modern-table td {
  padding: var(--space-4) var(--space-6);
  vertical-align: middle;
  border-bottom: 1px solid rgba(0, 0, 0, 0.03);
  font-size: var(--text-sm);
}

.data-row:hover {
  background: rgba(255, 255, 255, 0.4);
}

.user-info-cell {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.avatar-mini {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-md);
  background: var(--primary-100);
  color: var(--primary-700);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: var(--text-base);
}

.username-text {
  font-weight: 600;
  color: var(--text-primary);
}

.role-badge {
  display: inline-flex;
  align-items: center;
  gap: var(--space-1);
  padding: 4px 10px;
  border-radius: var(--radius-full);
  font-size: var(--text-xs);
  font-weight: 600;
}

.role-badge.admin {
  background: #fdf2f8;
  color: #db2777;
  border: 1px solid #fbcfe8;
}

.role-badge.user {
  background: #f0f9ff;
  color: #0284c7;
  border: 1px solid #bae6fd;
}

.email-cell {
  color: var(--text-secondary);
}

.time-cell {
  color: var(--text-muted);
  font-family: var(--font-mono);
  font-size: 12px;
}

.center-text {
  text-align: center;
}

.row-actions {
  display: flex;
  justify-content: center;
  gap: var(--space-2);
}

.action-btn {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
  background: transparent;
}

.action-btn.edit {
  color: var(--primary-600);
}

.action-btn.edit:hover {
  background: var(--primary-50);
  color: var(--primary-700);
}

.action-btn.delete {
  color: #ef4444;
}

.action-btn.delete:hover:not(:disabled) {
  background: #fef2f2;
  color: #dc2626;
}

.action-btn:disabled,
.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding: var(--space-5) var(--space-6) var(--space-6);
}

:deep(.el-pagination) {
  flex-wrap: wrap;
  justify-content: flex-end;
  row-gap: 12px;
}

.btn {
  padding: var(--space-2) var(--space-4);
  border-radius: var(--radius-lg);
  font-size: var(--text-sm);
  font-weight: 600;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-2);
  transition: all 0.2s;
  border: 1px solid transparent;
}

.btn-block {
  width: 100%;
  padding: var(--space-3);
}

.btn-primary {
  background: linear-gradient(180deg, #7db285 0%, #5f9770 100%);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  filter: brightness(1.05);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(95, 151, 112, 0.24);
}

.btn-ghost {
  background: transparent;
  color: var(--text-secondary);
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.btn-ghost:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.8);
  color: var(--text-primary);
  border-color: rgba(0, 0, 0, 0.1);
}

.btn-ghost.danger:hover {
  color: #ef4444;
  background: #fef2f2;
  border-color: #fecdd3;
}

.message-toast {
  position: absolute;
  bottom: var(--space-4);
  left: var(--space-6);
  right: var(--space-6);
  padding: var(--space-3) var(--space-4);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-size: var(--text-sm);
  font-weight: 600;
  animation: slideUp 0.3s ease-out;
}

.message-toast.ok {
  background: #f0fdf4;
  color: #166534;
  border: 1px solid #bbf7d0;
}

.message-toast.err {
  background: #fef2f2;
  color: #991b1b;
  border: 1px solid #fecdd3;
}

.animate-spin {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes slideUp {
  from { transform: translateY(10px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.empty-state {
  padding: var(--space-16) 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--text-muted);
  gap: var(--space-4);
}

.empty-state p {
  margin: 0;
  font-weight: 500;
}

@media (max-width: 960px) {
  .topbar,
  .list-toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .search-group {
    width: 100%;
  }

  .search-input {
    width: 100%;
    min-width: 0;
  }

  .pagination-wrap {
    justify-content: center;
  }

  :deep(.el-pagination) {
    justify-content: center;
  }
}
</style>

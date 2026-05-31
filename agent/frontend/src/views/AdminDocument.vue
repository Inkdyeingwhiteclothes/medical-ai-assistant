<template>
  <div class="page">
    <header class="topbar">
      <div class="left">
        <div class="title-group">
          <FileTextIcon class="icon-title" :size="28" />
          <h2>管理员 - 知识文档中心</h2>
        </div>
        <p class="desc">集中管理 RAG 知识库，支持 PDF、文本文档的分块、向量化与检索。</p>
      </div>
      <div class="right">
        <router-link class="btn btn-ghost" to="/home">
          <HomeIcon :size="16" />
          返回总览
        </router-link>
        <router-link class="btn btn-ghost" to="/chat">
          <MessageSquareIcon :size="16" />
          进入聊天
        </router-link>
      </div>
    </header>

    <div class="main-content">
      <!-- 上传与编辑区域 -->
      <aside class="side-panel">
        <!-- PDF文件上传 -->
        <div class="card upload-card" v-if="!editingId">
          <div class="card-header">
            <h3 class="section-title">
              <FileUpIcon :size="20" />
              上传 PDF 知识
            </h3>
          </div>
          <div class="card-body">
            <div class="upload-area" @click="triggerFileInput" @dragover.prevent @drop.prevent="handleDrop" :class="{ 'has-file': pdfFile }">
              <input 
                ref="fileInput" 
                type="file" 
                accept=".pdf" 
                @change="handleFileSelect" 
                style="display: none"
              />
              <div v-if="!pdfFile" class="upload-placeholder">
                <div class="upload-icon-box">
                  <CloudUploadIcon :size="40" />
                </div>
                <p class="upload-text">点击或拖拽 PDF 文件</p>
                <p class="upload-hint">支持最大 10MB 的 PDF 文件</p>
              </div>
              <div v-else class="file-info-active">
                <FileIcon class="active-file-icon" :size="48" />
                <div class="active-file-details">
                  <p class="file-name">{{ pdfFile.name }}</p>
                  <p class="file-size">{{ formatFileSize(pdfFile.size) }}</p>
                </div>
                <button class="btn-remove-file" @click.stop="removePdfFile">
                  <XIcon :size="14" />
                </button>
              </div>
            </div>

            <div class="form-group">
              <label>知识元数据 (JSON)</label>
              <div class="input-wrapper">
                <DatabaseIcon class="input-icon" :size="16" />
                <input v-model="pdfMetadata" class="input" placeholder='{"source":"manual","category":"medical"}' />
              </div>
              <p class="field-hint">用于多维检索过滤召回。</p>
            </div>

            <Transition name="fade">
              <div v-if="pdfMessage" :class="['message-inline', pdfOk ? 'ok' : 'err']">
                <component :is="pdfOk ? CheckCircleIcon : AlertCircleIcon" :size="14" />
                {{ pdfMessage }}
              </div>
            </Transition>
          </div>
          <div class="card-footer">
            <button class="btn btn-primary btn-block" :disabled="!pdfFile || pdfLoading" @click="handlePdfUpload">
              <Loader2Icon v-if="pdfLoading" class="animate-spin" :size="18" />
              <UploadIcon v-else :size="18" />
              {{ pdfLoading ? '正在分析并索引...' : '开始解析 PDF' }}
            </button>
          </div>
        </div>

        <!-- 文本上传/编辑 -->
        <div class="card form-card" :class="{ 'editing': editingId }">
          <div class="card-header">
            <h3 class="section-title">
              <component :is="editingId ? Edit3Icon : FilePlusIcon" :size="20" />
              {{ editingId ? '编辑知识文档' : '录入文本文档' }}
            </h3>
          </div>
          
          <div class="form-body">
            <div class="form-group">
              <label>文档标题</label>
              <div class="input-wrapper">
                <TypeIcon class="input-icon" :size="16" />
                <input v-model="form.title" class="input" placeholder="请输入文档标题" />
              </div>
            </div>

            <div class="form-group">
              <label>元数据 (JSON)</label>
              <div class="input-wrapper">
                <DatabaseIcon class="input-icon" :size="16" />
                <input v-model="form.metadata" class="input" placeholder='例如：{"type":"faq"}' />
              </div>
            </div>

            <div class="form-group">
              <label>正文内容</label>
              <textarea
                v-model="form.content"
                class="textarea"
                rows="8"
                :placeholder="isEditingPdf ? 'PDF 文档的正文内容暂不支持在线修改' : '请输入或粘贴文档正文内容...'"
                :disabled="isEditingPdf"
              ></textarea>
              <p v-if="isEditingPdf" class="field-hint-warn">
                <AlertTriangleIcon :size="12" />
                PDF 提取的文本需通过重新上传文件覆盖。
              </p>
            </div>

            <Transition name="fade">
              <div v-if="message" :class="['message-inline', ok ? 'ok' : 'err']">
                <component :is="ok ? CheckCircleIcon : AlertCircleIcon" :size="14" />
                {{ message }}
              </div>
            </Transition>
          </div>

          <div class="card-footer">
            <button class="btn btn-primary btn-block" :disabled="loading" @click="handleSubmit">
              <Loader2Icon v-if="loading" class="animate-spin" :size="18" />
              <template v-else>
                <SaveIcon v-if="editingId" :size="18" />
                <PlusIcon v-else :size="18" />
              </template>
              {{ loading ? (editingId ? '保存中...' : '录入中...') : (editingId ? '更新文档内容' : '提交并索引') }}
            </button>
            
            <div class="secondary-actions">
              <button v-if="!editingId" class="btn btn-ghost" :disabled="listLoading" @click="loadList">
                <RefreshCwIcon :class="{'animate-spin': listLoading}" :size="16" />
                刷新列表
              </button>
              <button v-if="editingId" class="btn btn-ghost danger" @click="cancelEdit">
                <XIcon :size="16" />
                取消编辑
              </button>
            </div>
          </div>
        </div>
      </aside>

      <!-- 列表区域 -->
      <section class="list-panel">
        <div class="card list-card">
          <div class="table-container">
            <table class="modern-table">
              <thead>
                <tr>
                  <th>文档标题</th>
                  <th>文件名</th>
                  <th>解析状态</th>
                  <th>分块数</th>
                  <th>创建时间</th>
                  <th class="center-text">操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="docs.length === 0" class="empty-row">
                  <td colspan="6">
                    <div class="empty-state">
                      <InboxIcon :size="48" />
                      <p>知识库空空如也</p>
                    </div>
                  </td>
                </tr>
                <tr v-for="d in docs" :key="d.documentId" class="data-row">
                  <td>
                    <div class="doc-info-cell">
                      <FileTextIcon v-if="!d.fileName" class="doc-type-icon text" :size="20" />
                      <div v-else class="doc-type-icon pdf">PDF</div>
                      <div class="doc-meta">
                        <span class="doc-title-text" :title="d.title">{{ d.title }}</span>
                        <span class="doc-id-mini">{{ d.documentId.substring(0, 8) }}</span>
                      </div>
                    </div>
                  </td>
                  <td class="filename-cell">
                    <span class="text-ellipsis" :title="d.fileName">{{ d.fileName || '-' }}</span>
                    <span v-if="d.fileSize" class="size-mini">{{ formatFileSize(d.fileSize) }}</span>
                  </td>
                  <td>
                    <span :class="['status-badge', d.processStatus?.toLowerCase()]">
                      <template v-if="d.processStatus === 'PROCESSING'">
                        <Loader2Icon class="animate-spin" :size="12" />
                        处理中
                      </template>
                      <template v-else-if="d.processStatus === 'COMPLETED'">
                        <CheckIcon :size="12" />
                        已就绪
                      </template>
                      <template v-else-if="d.processStatus === 'FAILED'">
                        <AlertTriangleIcon :size="12" />
                        失败
                      </template>
                      <template v-else>-</template>
                    </span>
                  </td>
                  <td class="center-text">
                    <span class="chunk-count">{{ d.chunkCount || 0 }}</span>
                  </td>
                  <td class="time-cell">{{ formatDateTime(d.createTime) }}</td>
                  <td class="center-text">
                    <div class="row-actions">
                      <button v-if="d.fileName && d.processStatus === 'COMPLETED'" class="action-btn download" @click="handleDownload(d.documentId, d.fileName)" title="下载">
                        <DownloadIcon :size="16" />
                      </button>
                      <button v-if="d.fileName && d.processStatus === 'COMPLETED'" class="action-btn preview" @click="handlePreview(d.documentId)" title="预览">
                        <EyeIcon :size="16" />
                      </button>
                      <button v-if="d.processStatus !== 'PROCESSING'" class="action-btn edit" @click="startEdit(d)" title="编辑">
                        <Edit3Icon :size="16" />
                      </button>
                      <button class="action-btn delete" :disabled="deletingId === d.documentId" @click="handleDelete(d.documentId)" title="删除">
                        <Trash2Icon v-if="deletingId !== d.documentId" :size="16" />
                        <Loader2Icon v-else class="animate-spin" :size="16" />
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { 
  FileTextIcon, FileUpIcon, FilePlusIcon, UploadIcon, CloudUploadIcon,
  FileIcon, XIcon, DatabaseIcon, TypeIcon, SaveIcon, PlusIcon,
  RefreshCwIcon, DownloadIcon, EyeIcon, Trash2Icon, Loader2Icon,
  CheckCircleIcon, AlertCircleIcon, InboxIcon, AlertTriangleIcon,
  MessageSquareIcon, HomeIcon, CheckIcon, Edit3Icon
} from 'lucide-vue-next'
import { uploadDocument, uploadPdfDocument, listDocuments, deleteDocument, updateDocument, updateDocumentMetadata, downloadDocument, getDocumentStatus } from '../api/admin'

const form = ref({
  title: '',
  content: '',
  metadata: ''
})

const loading = ref(false)
const listLoading = ref(false)
const message = ref('')
const ok = ref(true)
const docs = ref([])
const deletingId = ref('')
const editingId = ref('')

// PDF上传相关
const pdfFile = ref(null)
const pdfMetadata = ref('')
const pdfLoading = ref(false)
const pdfMessage = ref('')
const pdfOk = ref(true)
const fileInput = ref(null)

// 状态轮询相关
const pollingDocuments = ref(new Set())
let pollingTimer = null

const loadList = async () => {
  listLoading.value = true
  try {
    const res = await listDocuments()
    if (res.code === 200) {
      docs.value = res.data || []
    }
  } catch (error) {
    console.error('加载文档列表失败:', error)
  } finally {
    listLoading.value = false
  }
}

const handleSubmit = async () => {
  message.value = ''
  ok.value = true

  if (!form.value.title.trim()) {
    ok.value = false
    message.value = '标题不能为空'
    return
  }

  if (!isEditingPdf.value && !form.value.content.trim()) {
    ok.value = false
    message.value = '正文内容不能为空'
    return
  }

  loading.value = true
  try {
    let res
    if (editingId.value) {
      if (isEditingPdf.value) {
        res = await updateDocumentMetadata(editingId.value, {
          title: form.value.title,
          metadata: form.value.metadata || ''
        })
      } else {
        res = await updateDocument(editingId.value, {
          title: form.value.title,
          content: form.value.content,
          metadata: form.value.metadata || ''
        })
      }
    } else {
      res = await uploadDocument({
        title: form.value.title,
        content: form.value.content,
        metadata: form.value.metadata || ''
      })
    }
    
    if (res.code === 200) {
      ok.value = true
      message.value = `${editingId.value ? '更新' : '录入'}成功`
      form.value = { title: '', content: '', metadata: '' }
      editingId.value = ''
      isEditingPdf.value = false
      await loadList()
    } else {
      ok.value = false
      message.value = res.message || '操作失败'
    }
  } catch (e) {
    ok.value = false
    message.value = e.message || '系统错误'
  } finally {
    loading.value = false
    setTimeout(() => { message.value = '' }, 3000)
  }
}

const handleDelete = async (id) => {
  if (!confirm('确定要从知识库中移除该文档吗？这将同步删除所有相关的向量分块。')) return
  
  deletingId.value = id
  try {
    const res = await deleteDocument(id)
    if (res.code === 200) {
      await loadList()
    }
  } catch (e) {
    console.error('删除失败:', e)
  } finally {
    deletingId.value = ''
  }
}

const isEditingPdf = ref(false)

const startEdit = (doc) => {
  editingId.value = doc.documentId
  form.value.title = doc.title
  form.value.metadata = doc.metadata || ''
  form.value.content = ''
  
  isEditingPdf.value = !!(doc.fileName && doc.fileName.toLowerCase().endsWith('.pdf'))
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const cancelEdit = () => {
  editingId.value = ''
  isEditingPdf.value = false
  form.value = { title: '', content: '', metadata: '' }
  message.value = ''
}

const triggerFileInput = () => fileInput.value?.click()

const handleFileSelect = (event) => {
  const file = event.target.files?.[0]
  if (file) validateAndSetFile(file)
}

const handleDrop = (event) => {
  const file = event.dataTransfer.files?.[0]
  if (file) validateAndSetFile(file)
}

const validateAndSetFile = (file) => {
  pdfMessage.value = ''
  pdfOk.value = true
  if (!file.name.toLowerCase().endsWith('.pdf')) {
    pdfOk.value = false
    pdfMessage.value = '仅支持 PDF 格式'
    return
  }
  if (file.size > 10 * 1024 * 1024) {
    pdfOk.value = false
    pdfMessage.value = '文件需小于 10MB'
    return
  }
  pdfFile.value = file
}

const removePdfFile = () => {
  pdfFile.value = null
  pdfMessage.value = ''
  if (fileInput.value) fileInput.value.value = ''
}

const formatFileSize = (bytes) => {
  if (!bytes) return '-'
  if (bytes < 1024) return bytes + ' B'
  const kb = bytes / 1024
  if (kb < 1024) return kb.toFixed(1) + ' KB'
  return (kb / 1024).toFixed(1) + ' MB'
}

const formatDateTime = (str) => {
  if (!str) return '-'
  const d = new Date(str)
  return d.toLocaleString('zh-CN', {
    month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit'
  }).replace(/\//g, '-')
}

const handlePdfUpload = async () => {
  if (!pdfFile.value) return
  pdfLoading.value = true
  pdfMessage.value = ''
  try {
    const formData = new FormData()
    formData.append('file', pdfFile.value)
    if (pdfMetadata.value.trim()) formData.append('metadata', pdfMetadata.value.trim())

    const res = await uploadPdfDocument(formData)
    if (res.code === 200) {
      pdfOk.value = true
      pdfMessage.value = '文件已提交，正在后台解析...'
      const docId = res.data?.documentId
      removePdfFile()
      pdfMetadata.value = ''
      await loadList()
      if (docId) {
        pollingDocuments.value.add(docId)
        startPolling()
      }
    } else {
      pdfOk.value = false
      pdfMessage.value = res.message || '上传失败'
    }
  } catch (e) {
    pdfOk.value = false
    pdfMessage.value = e.message || '上传失败'
  } finally {
    pdfLoading.value = false
    setTimeout(() => { pdfMessage.value = '' }, 5000)
  }
}

const startPolling = () => {
  if (pollingTimer) return
  pollingTimer = setInterval(async () => {
    if (pollingDocuments.value.size === 0) return stopPolling()
    for (const id of pollingDocuments.value) {
      try {
        const res = await getDocumentStatus(id)
        if (res.code === 200) {
          const status = res.data?.status
          if (status === 'COMPLETED' || status === 'FAILED') {
            pollingDocuments.value.delete(id)
            await loadList()
          }
        }
      } catch (e) { console.error(e) }
    }
  }, 3000)
}

const stopPolling = () => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
    pollingTimer = null
  }
}

const handleDownload = async (documentId, fileName) => {
  try {
    const res = await downloadDocument(documentId)
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', fileName)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (e) {
    alert('下载失败: ' + e.message)
  }
}

const handlePreview = (documentId) => {
  const previewUrl = `http://localhost:8080/api/document/preview/${documentId}`
  window.open(previewUrl, '_blank')
}

onMounted(() => {
  loadList()
  setTimeout(() => {
    docs.value.filter(d => d.processStatus === 'PROCESSING').forEach(d => pollingDocuments.value.add(d.documentId))
    if (pollingDocuments.value.size > 0) startPolling()
  }, 1000)
})

onUnmounted(stopPolling)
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

/* Header */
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
}

/* Layout */
.main-content {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: var(--space-6);
  align-items: start;
}

@media (max-width: 1200px) {
  .main-content {
    grid-template-columns: 1fr;
  }
}

/* Card Common */
.card {
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-radius: var(--radius-xl);
  border: var(--glass-border);
  box-shadow: var(--glass-shadow);
  overflow: hidden;
  margin-bottom: var(--space-6);
  transition: all var(--transition-base);
}

.card-header {
  padding: var(--space-5) var(--space-6) var(--space-3);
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

.card-body, .form-body {
  padding: var(--space-3) var(--space-6);
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}

.card-footer {
  padding: var(--space-5) var(--space-6);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

/* Upload Area */
.upload-area {
  border: 2px dashed rgba(0, 0, 0, 0.1);
  border-radius: var(--radius-lg);
  padding: var(--space-8) var(--space-4);
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.3);
}

.upload-area:hover {
  border-color: var(--primary-400);
  background: rgba(255, 255, 255, 0.6);
}

.upload-area.has-file {
  border-style: solid;
  border-color: var(--primary-200);
  background: var(--primary-50);
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2);
}

.upload-icon-box {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-full);
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary-500);
  box-shadow: var(--shadow-sm);
  margin-bottom: var(--space-2);
}

.upload-text {
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.upload-hint {
  font-size: var(--text-xs);
  color: var(--text-muted);
  margin: 0;
}

.file-info-active {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  text-align: left;
  position: relative;
}

.active-file-icon {
  color: var(--primary-500);
}

.active-file-details {
  flex: 1;
  overflow: hidden;
}

.file-name {
  font-weight: 700;
  font-size: var(--text-sm);
  color: var(--text-primary);
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.file-size {
  font-size: var(--text-xs);
  color: var(--text-muted);
  margin: 0;
}

.btn-remove-file {
  width: 24px;
  height: 24px;
  border-radius: var(--radius-full);
  background: white;
  border: 1px solid rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--color-error);
  transition: all 0.2s;
}

.btn-remove-file:hover {
  background: var(--color-error);
  color: white;
  transform: scale(1.1);
}

/* Form Styling */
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
}

.textarea {
  width: 100%;
  padding: var(--space-4);
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(0, 0, 0, 0.05);
  border-radius: var(--radius-lg);
  color: var(--text-primary);
  font-size: var(--text-sm);
  font-family: inherit;
  line-height: 1.6;
  resize: vertical;
  transition: all 0.2s ease;
}

.textarea:focus {
  outline: none;
  border-color: var(--primary-500);
  background: white;
}

.textarea:disabled {
  background: rgba(0, 0, 0, 0.05);
  cursor: not-allowed;
  opacity: 0.7;
}

.field-hint {
  font-size: 11px;
  color: var(--text-muted);
  margin-top: 2px;
}

.field-hint-warn {
  font-size: 11px;
  color: #f59e0b;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 4px;
}

/* Table Area */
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
  padding: var(--space-5) var(--space-6);
  vertical-align: middle;
  border-bottom: 1px solid rgba(0, 0, 0, 0.03);
  font-size: var(--text-sm);
}

.data-row:hover {
  background: rgba(255, 255, 255, 0.4);
}

.doc-info-cell {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.doc-type-icon {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 10px;
  flex-shrink: 0;
}

.doc-type-icon.pdf {
  background: #fef2f2;
  color: #ef4444;
  border: 1px solid #fee2e2;
}

.doc-type-icon.text {
  background: #f0fdf4;
  color: #16a34a;
  border: 1px solid #dcfce7;
}

.doc-meta {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.doc-title-text {
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.doc-id-mini {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--text-muted);
}

.filename-cell {
  max-width: 200px;
}

.size-mini {
  display: block;
  font-size: 10px;
  color: var(--text-muted);
}

.chunk-count {
  font-weight: 700;
  color: var(--primary-600);
  background: var(--primary-50);
  padding: 2px 8px;
  border-radius: var(--radius-full);
  font-size: 12px;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: var(--radius-full);
  font-size: 11px;
  font-weight: 700;
}

.status-badge.processing {
  background: #fffbeb;
  color: #d97706;
}

.status-badge.completed {
  background: #f0fdf4;
  color: #16a34a;
}

.status-badge.failed {
  background: #fef2f2;
  color: #ef4444;
}

.time-cell {
  color: var(--text-muted);
  font-size: 12px;
}

/* Buttons & Actions */
.row-actions {
  display: flex;
  justify-content: center;
  gap: 4px;
}

.action-btn {
  width: 30px;
  height: 30px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid transparent;
  background: transparent;
  cursor: pointer;
  transition: all 0.2s;
  color: var(--text-secondary);
}

.action-btn:hover {
  background: white;
  box-shadow: var(--shadow-sm);
  color: var(--primary-600);
}

.action-btn.delete:hover {
  color: var(--color-error);
  background: #fef2f2;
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
  background: var(--primary-600);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: var(--primary-700);
  transform: translateY(-1px);
}

.btn-ghost {
  background: transparent;
  color: var(--text-secondary);
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.btn-ghost:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.8);
  color: var(--text-primary);
}

.btn-ghost.danger:hover {
  color: var(--color-error);
  background: #fef2f2;
  border-color: #fecdd3;
}

.secondary-actions {
  display: flex;
  gap: var(--space-2);
}

.secondary-actions .btn {
  flex: 1;
}

/* Messages */
.message-inline {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: var(--space-3);
  border-radius: var(--radius-md);
  font-size: 12px;
  font-weight: 600;
  margin-top: var(--space-2);
}

.message-inline.ok {
  background: #f0fdf4;
  color: #16a34a;
}

.message-inline.err {
  background: #fef2f2;
  color: #ef4444;
}

/* Animations */
.animate-spin {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

/* Empty State */
.empty-state {
  padding: var(--space-16) 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--text-muted);
  gap: var(--space-4);
}

.center-text {
  text-align: center;
}
</style>


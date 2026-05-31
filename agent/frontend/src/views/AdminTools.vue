<template>
  <div class="page">
    <header class="topbar">
      <div class="left">
        <div class="title-group">
          <Settings2Icon class="icon-title" :size="28" />
          <h2>管理员 - AI 工具管理</h2>
        </div>
        <p class="desc">统一管理知识文档与提示词工程配置，仅管理员可访问。</p>
      </div>
      <div class="right">
        <router-link class="btn btn-ghost" to="/home">
          <HomeIcon :size="16" />
          返回总览
        </router-link>
        <router-link class="btn btn-ghost" to="/chat">
          <MessageSquareIcon :size="16" />
          返回聊天
        </router-link>
      </div>
    </header>

    <section class="grid">
      <div class="card" @click="go('/admin/document')">
        <div class="card-head">
          <div class="icon-box docs">
            <LibraryIcon :size="28" />
          </div>
          <div class="card-title-group">
            <h3 class="card-title">知识文档管理</h3>
            <span class="card-tag">KNOWLEDGE BASE</span>
          </div>
        </div>
        <p class="card-desc">
          上传 PDF 或文本知识文档，系统自动提取分块并生成向量索引，构建本地医疗知识库。
        </p>
        <div class="card-footer">
          <button class="action-btn">
            <FileUpIcon :size="18" />
            上传与维护
          </button>
        </div>
      </div>

      <div class="card" @click="go('/admin/prompt')">
        <div class="card-head">
          <div class="icon-box prompt">
            <Wand2Icon :size="28" />
          </div>
          <div class="card-title-group">
            <h3 class="card-title">提示词工程</h3>
            <span class="card-tag">PROMPT ENGINEERING</span>
          </div>
        </div>
        <p class="card-desc">
          配置基础系统提示词、角色设定和医疗免责声明，通过 Prompt 工程实时精准调优 AI 行为。
        </p>
        <div class="card-footer">
          <button class="action-btn">
            <Edit3Icon :size="18" />
            进入配置
          </button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { 
  Settings2Icon, HomeIcon, MessageSquareIcon, LibraryIcon, 
  Wand2Icon, FileUpIcon, Edit3Icon 
} from 'lucide-vue-next'

const router = useRouter()

const go = (path) => {
  router.push(path)
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: var(--space-8);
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
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: var(--space-8);
  max-width: 1200px;
}

.card {
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-radius: var(--radius-2xl);
  padding: var(--space-8);
  border: var(--glass-border);
  box-shadow: var(--glass-shadow);
  cursor: pointer;
  transition: all var(--transition-base);
  display: flex;
  flex-direction: column;
}

.card:hover {
  transform: translateY(-8px);
  background: var(--glass-bg-hover);
  border-color: var(--primary-300);
  box-shadow: var(--shadow-2xl);
}

.card-head {
  display: flex;
  align-items: center;
  gap: var(--space-5);
  margin-bottom: var(--space-6);
}

.icon-box {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-xl);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.icon-box.docs {
  background: linear-gradient(135deg, var(--primary-400), var(--primary-600));
}

.icon-box.prompt {
  background: linear-gradient(135deg, var(--secondary-400), var(--secondary-600));
}

.card-title-group {
  display: flex;
  flex-direction: column;
}

.card-title {
  margin: 0;
  font-size: var(--text-xl);
  font-weight: 700;
  color: var(--text-primary);
}

.card-tag {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.1em;
  color: var(--text-muted);
  margin-top: 2px;
}

.card-desc {
  font-size: var(--text-base);
  line-height: 1.6;
  color: var(--text-secondary);
  margin: 0 0 var(--space-8);
  flex-grow: 1;
}

.action-btn {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-3) var(--space-8);
  background: var(--primary-600);
  color: white;
  border-radius: var(--radius-full);
  border: none;
  font-weight: 600;
  font-size: var(--text-sm);
  transition: all 0.2s;
}

.card:hover .action-btn {
  background: var(--primary-700);
  box-shadow: 0 4px 12px rgba(2, 132, 199, 0.3);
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

.btn-ghost {
  background: transparent;
  color: var(--text-secondary);
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.btn-ghost:hover {
  background: white;
  color: var(--text-primary);
  border-color: rgba(0, 0, 0, 0.1);
}

@media (max-width: 640px) {
  .page {
    padding: var(--space-4);
  }
  .grid {
    grid-template-columns: 1fr;
  }
  .topbar {
    flex-direction: column;
    align-items: stretch;
    padding: var(--space-4);
  }
}
</style>

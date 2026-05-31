<template>
  <div class="page">
    <header class="topbar">
      <div class="left">
        <h1 class="title">医疗问答 AI 助手</h1>
        <p class="subtitle">
          欢迎，{{ userStore.username || '用户' }}。请选择你要使用的功能。
        </p>
      </div>
      <div class="right">
        <ThemeToggle />
        <button class="btn btn-ghost" type="button" @click="handleLogout">退出登录</button>
      </div>
    </header>

    <section class="grid" aria-label="功能入口">
      <button class="card" type="button" @click="go('/chat')">
        <div class="card-head">
          <div class="icon" aria-hidden="true">💬</div>
          <div class="card-title">医疗问答</div>
        </div>
        <div class="card-desc">向 AI 提问，获取健康相关的解释与建议。</div>
        <div class="card-action">进入</div>
      </button>

      <button class="card" type="button" @click="go('/usage')">
        <div class="card-head">
          <div class="icon" aria-hidden="true">📊</div>
          <div class="card-title">使用情况</div>
        </div>
        <div class="card-desc">查看最近一段时间的每日使用次数统计。</div>
        <div class="card-action">查看</div>
      </button>

      <button class="card" type="button" @click="go('/health-solar-terms-3d')">
        <div class="card-head">
          <div class="icon" aria-hidden="true">🌏</div>
          <div class="card-title">二十四节气 3D</div>
        </div>
        <div class="card-desc">节气与身体健康的 3D 可视化展示。</div>
        <div class="card-action">打开</div>
      </button>

      <button v-if="userStore.isAdmin" class="card admin-card" type="button" @click="go('/admin/tools')">
        <div class="card-head">
          <div class="icon admin-icon" aria-hidden="true">🧠</div>
          <div class="card-title">AI 工具管理</div>
        </div>
        <div class="card-desc">
          管理员专属入口，可上传知识文档并配置提示词工程，统一维护 AI 工具能力。
        </div>
        <div class="card-action">进入管理</div>
      </button>

      <button v-if="userStore.isAdmin" class="card" type="button" @click="go('/admin/users')">
        <div class="card-head">
          <div class="icon" aria-hidden="true">🛠</div>
          <div class="card-title">系统管理</div>
        </div>
        <div class="card-desc">管理员专属：账号、提示词与知识库等功能维护。</div>
        <div class="card-action">进入</div>
      </button>

      <button class="card" type="button" @click="go('/pretext-demo')">
        <div class="card-head">
          <div class="icon" aria-hidden="true">🧪</div>
          <div class="card-title">Pretext 演示</div>
        </div>
        <div class="card-desc">高性能文本布局演示：文本测量、截断、多语言支持。</div>
        <div class="card-action">体验</div>
      </button>

      <button class="card" type="button" @click="go('/loading-demo')">
        <div class="card-head">
          <div class="icon" aria-hidden="true">ECG</div>
          <div class="card-title">加载动画演示</div>
        </div>
        <div class="card-desc">预览医疗问答、AI 工具管理、系统管理三种心电图路由加载动画。</div>
        <div class="card-action">体验</div>
      </button>
    </section>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import ThemeToggle from '../components/ThemeToggle.vue'

const router = useRouter()
const userStore = useUserStore()

const go = (path) => router.push(path)

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: 
    radial-gradient(at 70% 20%, rgba(255, 106, 61, 0.18) 0px, transparent 60%),
    radial-gradient(at 10% 10%, rgba(230, 73, 115, 0.15) 0px, transparent 55%),
    radial-gradient(at 0% 0%, var(--aurora-1) 0px, transparent 50%),
    radial-gradient(at 100% 0%, var(--aurora-2) 0px, transparent 50%),
    radial-gradient(at 100% 100%, var(--aurora-3) 0px, transparent 50%),
    radial-gradient(at 0% 100%, var(--aurora-4) 0px, transparent 50%),
    var(--gray-50);
  padding: var(--space-8);
  transition: background 0.5s ease;
}

:where(.dark, [data-theme='dark']) .page {
  /* 暗色模式下显著增加光效亮度 */
  background: 
    radial-gradient(at 70% 30%, rgba(255, 120, 80, 0.25) 0px, transparent 65%),
    radial-gradient(at 20% 15%, rgba(230, 73, 115, 0.2) 0px, transparent 60%),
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
  padding: var(--space-6) var(--space-8);
  border-radius: var(--radius-2xl);
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border: var(--glass-border);
  box-shadow: var(--glass-shadow);
  margin-bottom: var(--space-8);
  position: relative;
  z-index: 2;
}

:where(.dark, [data-theme='dark']) .topbar {
  background: rgba(42, 30, 35, 0.45);
}

.left {
  flex: 1;
}

.title {
  margin: 0;
  font-size: var(--text-2xl);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  letter-spacing: -0.02em;
  text-shadow: 0 1px 1px rgba(0, 0, 0, 0.05);
}

.subtitle {
  margin: var(--space-2) 0 0;
  font-size: var(--text-sm);
  color: var(--text-secondary);
  font-weight: var(--font-weight-medium);
}

.btn {
  padding: var(--space-2) var(--space-4);
  border-radius: var(--radius-lg);
  border: 1.5px solid var(--gray-200);
  cursor: pointer;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: var(--text-sm);
  font-weight: var(--font-weight-medium);
  user-select: none;
  transition: all var(--transition-base);
  font-family: var(--font-system);
}

.btn-ghost {
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  color: var(--text-primary) !important;
  font-weight: 600;
  border: 1px solid rgba(255, 255, 255, 0.2);
  padding: var(--space-2) var(--space-6);
  border-radius: var(--radius-full);
}

.btn-ghost:hover {
  background: var(--color-white);
  color: #000 !important;
  border-color: var(--color-white);
  transform: translateY(-1px);
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: var(--space-6);
}

.card {
  text-align: left;
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border-radius: var(--radius-xl);
  padding: var(--space-8);
  box-shadow: var(--shadow-sm);
  border: var(--glass-border);
  transition: all var(--transition-base);
  cursor: pointer;
  position: relative;
  overflow: hidden;
  animation: cardEnter 0.6s var(--ease-out) backwards;
  z-index: 1;
}

:where(.dark, [data-theme='dark']) .card {
  background: rgba(42, 30, 35, 0.4);
  border-color: rgba(255, 120, 80, 0.12);
}

:where(.dark, [data-theme='dark']) .card:hover {
  background: rgba(56, 40, 46, 0.55);
  border-color: rgba(255, 120, 80, 0.35);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.4);
}

.card:nth-child(1) { animation-delay: 0.1s; }
.card:nth-child(2) { animation-delay: 0.15s; }
.card:nth-child(3) { animation-delay: 0.2s; }
.card:nth-child(4) { animation-delay: 0.25s; }
.card:nth-child(5) { animation-delay: 0.3s; }
.card:nth-child(6) { animation-delay: 0.35s; }
.card:nth-child(7) { animation-delay: 0.4s; }

@keyframes cardEnter {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: var(--shadow-xl);
  border-color: var(--primary-500);
  background: var(--glass-bg-hover);
}

.card:active {
  transform: translateY(0);
  box-shadow: var(--shadow-sm);
}

.admin-card {
  border-color: rgba(125, 178, 133, 0.15);
  background:
    radial-gradient(circle at top right, rgba(125, 178, 133, 0.12), transparent 40%),
    var(--glass-bg);
}

.admin-card:hover {
  border-color: rgba(125, 178, 133, 0.4);
  background:
    radial-gradient(circle at top right, rgba(125, 178, 133, 0.2), transparent 50%),
    var(--glass-bg-hover);
}

.card-head {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  margin-bottom: var(--space-5);
}

.icon {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--text-2xl);
  background: var(--color-white);
  box-shadow: var(--shadow-sm);
  flex-shrink: 0;
  transition: all var(--transition-base);
  position: relative;
  overflow: hidden;
}

.admin-icon {
  background: var(--color-white);
}

.icon::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: linear-gradient(45deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transform: rotate(45deg);
  transition: all 0.6s;
}

.card:hover .icon {
  background: linear-gradient(135deg, var(--primary-200) 0%, var(--secondary-200) 100%);
  transform: scale(1.08) rotate(-5deg);
}

.card:hover .admin-icon {
  background: linear-gradient(135deg, #a5f3fc 0%, #7dd3fc 100%);
}

.card:hover .icon::before {
  left: 100%;
}

.card-title {
  font-size: var(--text-lg);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  letter-spacing: -0.01em;
}

.card-desc {
  color: var(--text-secondary);
  font-size: var(--text-sm);
  line-height: 1.6;
  margin-bottom: var(--space-6);
  min-height: 40px;
  font-weight: var(--font-weight-medium);
}

.card-action {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-2) var(--space-6);
  border-radius: var(--radius-full);
  background: linear-gradient(180deg, #7db285 0%, #5f9770 100%);
  color: var(--color-white);
  font-weight: 600;
  font-size: var(--text-sm);
  transition: all var(--transition-base);
  border: none;
}

.card:hover .card-action {
  filter: brightness(1.05);
  box-shadow: 0 4px 12px rgba(95, 151, 112, 0.3);
  transform: translateY(-1px);
}

@media (max-width: 980px) {
  .grid {
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  }
}

@media (max-width: 640px) {
  .page {
    padding: var(--space-4);
  }

  .topbar {
    flex-direction: column;
    align-items: stretch;
    gap: var(--space-4);
  }

  .grid {
    grid-template-columns: 1fr;
    gap: var(--space-4);
  }

  .card {
    padding: var(--space-6);
  }
}
</style>

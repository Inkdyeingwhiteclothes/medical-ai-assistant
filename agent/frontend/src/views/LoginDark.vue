<template>
  <div class="login-container">
    <div class="background-media" aria-hidden="true">
      <video
        class="background-video"
        autoplay
        muted
        loop
        playsinline
        preload="auto"
      >
        <source src="/videos/login-bg-twilight-forest-loop.mp4" type="video/mp4" />
      </video>
    </div>
    <div class="page-wash"></div>
    <div class="theme-toggle-wrap">
      <ThemeToggle />
    </div>

    <section class="login-shell">
      <div class="story-copy" :class="{ 'is-visible': revealLogin }">
        <p class="eyebrow">Twilight Forest</p>
        <h1 class="hero-title">医疗问答 AI 助手</h1>
        <p class="hero-text">
          暮光落进森林边缘，湖面只留一束安静的微光。愿夜色里的每一次登录，也一样稳妥安心。
        </p>
      </div>

      <div class="login-box" :class="{ 'is-visible': revealLogin }">
        <h2 class="title">用户登录</h2>
        <p class="subtitle">健康是生命的基石，安心从这里开始。</p>

        <form class="login-form" @submit.prevent="$emit('submit')">
          <div class="form-group">
            <label>登录身份</label>
            <div class="role-group">
              <label class="role-item">
                <input v-model="form.role" type="radio" value="USER" />
                <span>普通用户</span>
              </label>
              <label class="role-item">
                <input v-model="form.role" type="radio" value="ADMIN" />
                <span>管理员</span>
              </label>
            </div>
          </div>

          <div class="form-group">
            <label for="dark-username">用户名</label>
            <input
              id="dark-username"
              v-model="form.username"
              class="input"
              type="text"
              placeholder="请输入用户名"
              required
            />
          </div>

          <div class="form-group">
            <label for="dark-password">密码</label>
            <input
              id="dark-password"
              v-model="form.password"
              class="input"
              type="password"
              placeholder="请输入密码"
              required
            />
          </div>

          <div v-if="errorMessage" class="error-message">
            {{ errorMessage }}
          </div>

          <button class="btn btn-primary" type="submit" :disabled="loading">
            {{ loading ? '登录中...' : '登录' }}
          </button>

          <div class="footer">
            <span>还没有账号？</span>
            <router-link to="/register" class="link">立即注册</router-link>
          </div>
        </form>
      </div>
    </section>
  </div>
</template>

<script setup>
import ThemeToggle from '../components/ThemeToggle.vue'

defineProps({
  form: { type: Object, required: true },
  loading: { type: Boolean, required: true },
  errorMessage: { type: String, default: '' },
  revealLogin: { type: Boolean, default: false }
})

defineEmits(['submit'])
</script>

<style scoped>
.login-container {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background: #07120f;
}

.background-media {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.background-video {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center center;
}

.page-wash {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(180deg, rgba(5, 15, 13, 0.24), rgba(5, 15, 13, 0.08)),
    radial-gradient(circle at 58% 78%, rgba(139, 92, 96, 0.04), transparent 24%);
  pointer-events: none;
  z-index: 0;
}

.theme-toggle-wrap {
  position: absolute;
  top: 20px;
  right: 20px;
  z-index: 3;
}

.login-shell {
  position: relative;
  z-index: 1;
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(280px, 1.1fr) minmax(320px, 440px);
  gap: clamp(24px, 4vw, 56px);
  align-items: center;
  width: min(1180px, calc(100% - 48px));
  margin: 0 auto;
  padding: clamp(32px, 5vw, 72px) 0;
}

.story-copy {
  max-width: 540px;
  color: rgba(231, 241, 237, 0.92);
  text-shadow: 0 12px 30px rgba(0, 0, 0, 0.34);
  opacity: 0;
  transform: translate3d(-40px, 0, 0);
  transition:
    opacity 920ms ease,
    transform 920ms cubic-bezier(0.2, 0.8, 0.2, 1);
}

.story-copy.is-visible {
  opacity: 1;
  transform: translate3d(0, 0, 0);
}

.eyebrow {
  margin: 0 0 12px;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: rgba(210, 158, 130, 0.76);
}

.hero-title {
  margin: 0;
  font-size: clamp(40px, 5vw, 64px);
  line-height: 1.04;
  font-weight: 700;
  color: #ecf6f2;
}

.hero-text {
  margin: 20px 0 0;
  max-width: 28rem;
  font-size: clamp(16px, 2vw, 20px);
  line-height: 1.7;
  color: rgba(205, 224, 217, 0.84);
}

.login-box {
  background: rgba(6, 20, 18, 0.62);
  backdrop-filter: blur(24px) saturate(140%);
  border-radius: 8px;
  padding: clamp(28px, 3vw, 40px);
  border: 1px solid rgba(171, 215, 197, 0.12);
  box-shadow:
    0 24px 60px rgba(0, 0, 0, 0.42),
    inset 0 1px 0 rgba(255, 255, 255, 0.05);
  opacity: 0;
  transform: translate3d(40px, 0, 0) scale(0.96);
  transform-origin: center right;
  pointer-events: none;
  transition:
    opacity 720ms ease,
    transform 720ms cubic-bezier(0.2, 0.8, 0.2, 1);
  transition-delay: 200ms;
}

.login-box.is-visible {
  opacity: 1;
  transform: translate3d(0, 0, 0);
  pointer-events: auto;
}

.title {
  margin: 0;
  text-align: center;
  color: #eef6f2;
  font-size: 30px;
  font-weight: 700;
}

.subtitle {
  margin: 10px 0 0;
  text-align: center;
  color: rgba(201, 223, 214, 0.76);
  font-size: 15px;
  line-height: 1.6;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-top: 28px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  color: rgba(220, 235, 229, 0.88);
  font-size: 13px;
  font-weight: 600;
}

.role-group {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  padding: 6px;
  border-radius: 8px;
  background: rgba(133, 172, 155, 0.12);
}

.role-item {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 42px;
  border-radius: 6px;
  color: rgba(214, 231, 224, 0.8);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition:
    background-color 180ms ease,
    color 180ms ease,
    box-shadow 180ms ease;
}

.role-item:has(input:checked) {
  background: rgba(16, 40, 34, 0.96);
  color: #f0f7f4;
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.24);
}

.role-item input {
  display: none;
}

.input {
  min-height: 46px;
  padding: 0 14px;
  border: 1px solid rgba(130, 172, 155, 0.18);
  border-radius: 8px;
  background: rgba(240, 247, 244, 0.08);
  color: #eff6f3;
  font-size: 15px;
  transition:
    border-color 180ms ease,
    box-shadow 180ms ease,
    background-color 180ms ease;
}

.input::placeholder {
  color: rgba(192, 214, 205, 0.45);
}

.input:focus {
  outline: none;
  border-color: rgba(116, 179, 142, 0.52);
  box-shadow: 0 0 0 4px rgba(73, 119, 95, 0.28);
  background: rgba(240, 247, 244, 0.12);
}

.error-message {
  border-radius: 8px;
  padding: 12px 14px;
  color: #ffd0d0;
  background: rgba(102, 26, 26, 0.52);
  border: 1px solid rgba(233, 102, 102, 0.2);
  font-size: 13px;
  text-align: center;
}

.btn {
  min-height: 48px;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 700;
  font-family: var(--font-system);
  cursor: pointer;
}

.btn-primary {
  color: #fff;
  background: linear-gradient(180deg, #5d9471 0%, #3c6951 100%);
  box-shadow: 0 14px 30px rgba(10, 33, 25, 0.42);
  transition:
    transform 180ms ease,
    box-shadow 180ms ease,
    filter 180ms ease;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 18px 34px rgba(10, 33, 25, 0.48);
  filter: brightness(1.03);
}

.btn-primary:disabled {
  cursor: wait;
  opacity: 0.78;
}

.footer {
  display: flex;
  justify-content: center;
  gap: 6px;
  color: rgba(200, 220, 212, 0.72);
  font-size: 14px;
}

.link {
  color: #8fc6a1;
  font-weight: 700;
  text-decoration: none;
}

.link:hover {
  text-decoration: underline;
}

@media (max-width: 520px) {
  .theme-toggle-wrap {
    top: 14px;
    right: 14px;
  }
}

@media (max-width: 920px) {
  .login-shell {
    grid-template-columns: 1fr;
    width: min(560px, calc(100% - 32px));
    padding: 32px 0 40px;
  }

  .story-copy {
    max-width: none;
    text-align: center;
    transform: translate3d(0, 24px, 0);
  }

  .hero-text {
    max-width: none;
  }
}

@media (max-width: 520px) {
  .login-shell {
    width: calc(100% - 24px);
    gap: 20px;
  }

  .hero-title {
    font-size: 36px;
  }

  .hero-text {
    font-size: 15px;
  }

  .login-box {
    padding: 24px 18px;
    transform: translate3d(0, 28px, 0) scale(0.97);
    transform-origin: center center;
  }
}

@media (prefers-reduced-motion: reduce) {
  .btn-primary,
  .input,
  .role-item {
    transition: none;
  }

  .login-box {
    opacity: 1;
    transform: none;
    pointer-events: auto;
    transition: none;
    transition-delay: 0ms;
  }

  .story-copy {
    opacity: 1;
    transform: none;
    transition: none;
  }
}
</style>

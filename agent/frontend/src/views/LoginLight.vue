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
        <source src="/videos/login-bg-healing-morning-loop.mp4" type="video/mp4" />
      </video>
    </div>
    <div class="page-wash"></div>
    <div class="theme-toggle-wrap">
      <ThemeToggle />
    </div>

    <section class="login-shell">
      <div class="story-copy" :class="{ 'is-visible': revealLogin }">
        <p class="eyebrow">Healing Morning</p>
        <h1 class="hero-title">医疗问答 AI 助手</h1>
        <p class="hero-text">
          晨曦穿过树林，湖面把第一束光轻轻接住。愿每一次登录，都带着一点被照亮的安定感。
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
            <label for="light-username">用户名</label>
            <input
              id="light-username"
              v-model="form.username"
              class="input"
              type="text"
              placeholder="请输入用户名"
              required
            />
          </div>

          <div class="form-group">
            <label for="light-password">密码</label>
            <input
              id="light-password"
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
  background: #fbfcf7;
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
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.14), rgba(255, 255, 255, 0.03));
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
  color: rgba(50, 76, 67, 0.9);
  text-shadow: 0 10px 32px rgba(255, 255, 255, 0.38);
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
  color: rgba(108, 131, 118, 0.8);
}

.hero-title {
  margin: 0;
  font-size: clamp(40px, 5vw, 64px);
  line-height: 1.04;
  font-weight: 700;
  color: #325246;
}

.hero-text {
  margin: 20px 0 0;
  max-width: 28rem;
  font-size: clamp(16px, 2vw, 20px);
  line-height: 1.7;
  color: rgba(61, 90, 78, 0.8);
}

.login-box {
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(22px) saturate(160%);
  border-radius: 8px;
  padding: clamp(28px, 3vw, 40px);
  box-shadow:
    0 22px 60px rgba(107, 139, 135, 0.14),
    inset 0 1px 0 rgba(255, 255, 255, 0.78);
  border: 1px solid rgba(255, 255, 255, 0.58);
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
  color: #243c2c;
  font-size: 30px;
  font-weight: 700;
}

.subtitle {
  margin: 10px 0 0;
  text-align: center;
  color: rgba(54, 83, 65, 0.72);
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
  color: #244130;
  font-size: 13px;
  font-weight: 600;
}

.role-group {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  padding: 6px;
  border-radius: 8px;
  background: rgba(152, 181, 157, 0.12);
}

.role-item {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 42px;
  border-radius: 6px;
  color: rgba(46, 77, 55, 0.86);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition:
    background-color 180ms ease,
    color 180ms ease,
    box-shadow 180ms ease;
}

.role-item:has(input:checked) {
  background: rgba(255, 255, 255, 0.94);
  color: #1f3828;
  box-shadow: 0 6px 18px rgba(110, 140, 118, 0.12);
}

.role-item input {
  display: none;
}

.input {
  min-height: 46px;
  padding: 0 14px;
  border: 1px solid rgba(141, 176, 149, 0.24);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.86);
  color: #1f3527;
  font-size: 15px;
  transition:
    border-color 180ms ease,
    box-shadow 180ms ease,
    background-color 180ms ease;
}

.input::placeholder {
  color: rgba(71, 101, 79, 0.5);
}

.input:focus {
  outline: none;
  border-color: rgba(91, 157, 111, 0.55);
  box-shadow: 0 0 0 4px rgba(199, 229, 203, 0.52);
  background: rgba(255, 255, 255, 0.96);
}

.error-message {
  border-radius: 8px;
  padding: 12px 14px;
  color: #b93b3b;
  background: rgba(255, 235, 235, 0.9);
  border: 1px solid rgba(225, 110, 110, 0.18);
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
  background: linear-gradient(180deg, #7db285 0%, #5f9770 100%);
  box-shadow: 0 12px 28px rgba(95, 151, 112, 0.24);
  transition:
    transform 180ms ease,
    box-shadow 180ms ease,
    filter 180ms ease;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 16px 32px rgba(95, 151, 112, 0.28);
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
  color: rgba(51, 78, 59, 0.74);
  font-size: 14px;
}

.link {
  color: #4f8e63;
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

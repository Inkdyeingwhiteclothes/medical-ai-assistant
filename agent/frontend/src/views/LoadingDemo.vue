<template>
  <div class="loading-demo-page">
    <header class="demo-header">
      <div class="demo-header-copy">
        <h1 class="demo-title">{{ pageTitle }}</h1>
        <p class="demo-subtitle">{{ pageSubtitle }}</p>
      </div>
      <button class="header-button" type="button" @click="goBack">{{ backText }}</button>
    </header>

    <main class="demo-main">
      <section class="demo-card">
        <div class="demo-card-icon" aria-hidden="true">SYS</div>
        <div class="demo-card-body">
          <h2 class="demo-card-title">{{ cardTitle }}</h2>
          <p class="demo-card-desc">{{ cardDescription }}</p>
          <div class="demo-card-meta">Theme: fusion</div>
        </div>
        <button class="demo-card-button" type="button" @click="playPreview">
          {{ previewButtonText }}
        </button>
      </section>

      <section class="preview-section">
        <div class="preview-copy">
          <h2 class="preview-title">{{ stageTitle }}</h2>
          <p class="preview-subtitle">
            {{ isPreviewPlaying ? stagePlayingText : stageIdleText }}
          </p>
        </div>

        <div class="preview-stage-shell">
          <RouteLoadingScene
            class="preview-scene"
            theme="fusion"
            :label="previewLabel"
            mode="preview"
            :active="isPreviewPlaying"
          />
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'
import RouteLoadingScene from '../components/RouteLoadingScene.vue'
import { useRouteLoadingStore } from '../stores/routeLoading'

const pageTitle = '\u52a0\u8f7d\u52a8\u753b\u6f14\u793a'
const pageSubtitle = '\u5f53\u524d\u5168\u7ad9\u7edf\u4e00\u4f7f\u7528\u201c\u7cfb\u7edf\u7ea7\u7ba1\u7406\u201d\u52a0\u8f7d\u52a8\u753b\uff0c\u4e0b\u9762\u662f\u4e0e\u771f\u5b9e\u8df3\u8f6c\u4e00\u81f4\u7684\u9884\u89c8\u6548\u679c\u3002'
const backText = '\u8fd4\u56de\u603b\u89c8'
const cardTitle = '\u7cfb\u7edf\u7ea7\u7ba1\u7406\u52a0\u8f7d\u52a8\u753b'
const cardDescription = '\u878d\u5408\u76d1\u62a4\u4eea\u6ce2\u5f62\u548c\u73bb\u7483\u5c42\u6b21\uff0c\u5f3a\u8c03\u7a33\u5b9a\u3001\u6743\u5a01\u4e0e\u7cfb\u7edf\u8c03\u5ea6\u611f\u3002\u6240\u6709\u5df2\u542f\u7528\u9875\u9762\u52a0\u8f7d\u52a8\u753b\u7684\u5165\u53e3\u90fd\u7edf\u4e00\u4f7f\u7528\u8fd9\u4e00\u5957\u89c6\u89c9\u3002'
const previewButtonText = '\u4f53\u9a8c'
const stageTitle = '\u52a8\u753b\u821e\u53f0'
const stagePlayingText = '\u6b63\u5728\u9884\u89c8\u7cfb\u7edf\u7ea7\u7ba1\u7406\u52a0\u8f7d\u52a8\u753b\u3002'
const stageIdleText = '\u70b9\u51fb\u201c\u4f53\u9a8c\u201d\u91cd\u65b0\u64ad\u653e\u8fd9\u5957\u7edf\u4e00\u7684\u9875\u9762\u52a0\u8f7d\u52a8\u753b\u3002'
const previewLabel = '\u6b63\u5728\u8fdb\u5165\u7cfb\u7edf\u7ea7\u7ba1\u7406'

const router = useRouter()
const routeLoadingStore = useRouteLoadingStore()

const previewDuration = Math.max(routeLoadingStore.minimumVisibleMs, 1600)
const isPreviewPlaying = ref(false)
let previewTimer = null
let previewToken = 0

const clearPreviewTimer = () => {
  if (previewTimer) {
    window.clearTimeout(previewTimer)
    previewTimer = null
  }
}

const playPreview = () => {
  previewToken += 1
  const currentToken = previewToken

  clearPreviewTimer()
  isPreviewPlaying.value = false

  window.setTimeout(() => {
    if (currentToken !== previewToken) {
      return
    }

    isPreviewPlaying.value = true
    previewTimer = window.setTimeout(() => {
      if (currentToken !== previewToken) {
        return
      }

      isPreviewPlaying.value = false
      previewTimer = null
    }, previewDuration)
  }, 40)
}

const goBack = () => {
  router.push('/home')
}

onBeforeUnmount(() => {
  clearPreviewTimer()
})
</script>

<style scoped>
.loading-demo-page {
  min-height: 100vh;
  padding: 32px;
  background:
    radial-gradient(at 70% 20%, rgba(255, 106, 61, 0.14) 0px, transparent 58%),
    radial-gradient(at 10% 10%, rgba(230, 73, 115, 0.1) 0px, transparent 52%),
    radial-gradient(at 0% 0%, var(--aurora-1) 0px, transparent 50%),
    radial-gradient(at 100% 0%, var(--aurora-2) 0px, transparent 50%),
    radial-gradient(at 100% 100%, var(--aurora-3) 0px, transparent 50%),
    radial-gradient(at 0% 100%, var(--aurora-4) 0px, transparent 50%),
    var(--gray-50);
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: rgba(95, 151, 112, 0.55) transparent;
}

.loading-demo-page::-webkit-scrollbar {
  width: 10px;
}

.loading-demo-page::-webkit-scrollbar-track {
  background: transparent;
}

.loading-demo-page::-webkit-scrollbar-thumb {
  background: rgba(95, 151, 112, 0.5);
  border-radius: 999px;
  border: 2px solid transparent;
  background-clip: padding-box;
}

.loading-demo-page::-webkit-scrollbar-thumb:hover {
  background: rgba(95, 151, 112, 0.72);
  background-clip: padding-box;
}

.demo-header,
.demo-main {
  max-width: 1320px;
  margin: 0 auto;
}

.demo-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 32px;
}

.demo-title {
  margin: 0;
  font-size: clamp(32px, 5vw, 48px);
  color: var(--text-primary);
}

.demo-subtitle {
  margin: 10px 0 0;
  max-width: 720px;
  font-size: var(--text-base);
  line-height: 1.7;
  color: var(--text-secondary);
}

.header-button {
  min-width: 112px;
  height: 44px;
  padding: 0 20px;
  border-radius: var(--radius-full);
  border: 1px solid rgba(255, 255, 255, 0.3);
  background: var(--glass-bg);
  color: var(--text-primary);
  backdrop-filter: var(--glass-blur);
  cursor: pointer;
  font-size: var(--text-sm);
  font-weight: var(--font-weight-semibold);
  transition: transform var(--transition-base), box-shadow var(--transition-base);
}

.header-button:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}

.demo-main {
  display: grid;
  grid-template-columns: minmax(320px, 420px) minmax(0, 1fr);
  gap: 28px;
  align-items: stretch;
}

.demo-card {
  min-height: 320px;
  padding: 40px 36px;
  border-radius: 32px;
  border: 1px solid rgba(125, 178, 133, 0.35);
  background: linear-gradient(180deg, rgba(245, 252, 248, 0.92), rgba(239, 249, 244, 0.84));
  box-shadow:
    0 18px 46px rgba(105, 137, 115, 0.14),
    inset 0 1px 0 rgba(255, 255, 255, 0.55);
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

.demo-card::after {
  content: '';
  position: absolute;
  inset: auto -40px -80px auto;
  width: 180px;
  height: 180px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.42), transparent 68%);
  pointer-events: none;
}

.demo-card-icon {
  width: 82px;
  height: 82px;
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
  color: #285245;
  margin-bottom: 28px;
  background: linear-gradient(135deg, #d8f8ec 0%, #d8e9ff 100%);
  box-shadow: 0 14px 30px rgba(137, 219, 233, 0.16);
}

.demo-card-body {
  flex: 1;
}

.demo-card-title {
  margin: 0 0 18px;
  font-size: clamp(28px, 3vw, 36px);
  line-height: 1.18;
  color: #243c2c;
}

.demo-card-desc {
  margin: 0;
  font-size: 18px;
  line-height: 1.7;
  color: #35574b;
}

.demo-card-meta {
  margin-top: 18px;
  font-size: 13px;
  font-weight: 700;
  color: #5f9770;
  text-transform: uppercase;
  letter-spacing: 0.06em;
}

.demo-card-button {
  margin-top: 40px;
  width: 112px;
  height: 48px;
  border: 0;
  border-radius: 999px;
  background: linear-gradient(180deg, #79ba83 0%, #5f9770 100%);
  color: #ffffff;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  box-shadow: 0 10px 22px rgba(95, 151, 112, 0.24);
  transition: transform var(--transition-base), box-shadow var(--transition-base), filter var(--transition-base);
}

.demo-card-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 14px 28px rgba(95, 151, 112, 0.3);
  filter: brightness(1.03);
}

.preview-section {
  padding: 28px;
  border-radius: 32px;
  border: var(--glass-border);
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  box-shadow: var(--glass-shadow);
}

.preview-title {
  margin: 0;
  font-size: 24px;
  color: var(--text-primary);
}

.preview-subtitle {
  margin: 8px 0 0;
  font-size: var(--text-sm);
  line-height: 1.7;
  color: var(--text-secondary);
}

.preview-stage-shell {
  margin-top: 24px;
  min-height: 420px;
  border-radius: 28px;
  overflow: hidden;
  position: relative;
  background: rgba(255, 255, 255, 0.34);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.35);
}

.preview-scene {
  min-height: 420px;
}

:where(.dark, [data-theme='dark']) .loading-demo-page {
  scrollbar-color: rgba(255, 120, 80, 0.55) transparent;
}

:where(.dark, [data-theme='dark']) .loading-demo-page::-webkit-scrollbar-thumb {
  background: rgba(255, 120, 80, 0.46);
  background-clip: padding-box;
}

:where(.dark, [data-theme='dark']) .loading-demo-page::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 120, 80, 0.68);
  background-clip: padding-box;
}

:where(.dark, [data-theme='dark']) .demo-card {
  border-color: rgba(171, 215, 197, 0.18);
  background: linear-gradient(180deg, rgba(29, 24, 27, 0.84), rgba(27, 22, 26, 0.76));
  box-shadow:
    0 24px 56px rgba(0, 0, 0, 0.34),
    inset 0 1px 0 rgba(255, 255, 255, 0.04);
}

:where(.dark, [data-theme='dark']) .demo-card-title {
  color: #f1efeb;
}

:where(.dark, [data-theme='dark']) .demo-card-desc {
  color: rgba(231, 224, 218, 0.78);
}

:where(.dark, [data-theme='dark']) .demo-card-icon {
  color: #18312c;
  box-shadow: none;
}

:where(.dark, [data-theme='dark']) .preview-stage-shell {
  background: rgba(15, 16, 20, 0.45);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.08);
}

@media (max-width: 1120px) {
  .demo-main {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .loading-demo-page {
    padding: 20px;
  }

  .demo-header {
    flex-direction: column;
  }

  .demo-card {
    padding: 28px 24px;
    border-radius: 24px;
  }

  .demo-card-title {
    font-size: 30px;
  }

  .demo-card-desc {
    font-size: 16px;
  }

  .preview-section {
    padding: 20px;
    border-radius: 24px;
  }

  .preview-stage-shell,
  .preview-scene {
    min-height: 320px;
  }
}
</style>

<template>
  <div
    class="route-loading-scene"
    :class="[
      `route-loading-${theme}`,
      `route-loading-${mode}`,
      active ? 'is-playing' : 'is-static',
    ]"
  >
    <div class="route-loading-backdrop"></div>
    <div class="route-loading-panel">
      <div class="route-loading-monitor">
        <div class="monitor-grid" aria-hidden="true"></div>
        <svg
          class="monitor-wave"
          viewBox="0 0 320 120"
          preserveAspectRatio="none"
          aria-hidden="true"
        >
          <defs>
            <linearGradient :id="gradientId" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" :stop-color="waveStops.start"></stop>
              <stop offset="50%" :stop-color="waveStops.middle"></stop>
              <stop offset="100%" :stop-color="waveStops.end"></stop>
            </linearGradient>
          </defs>
          <path
            class="wave-trace wave-trace-shadow"
            d="M0 68 H40 L58 68 L72 38 L90 92 L110 22 L126 68 H176 L192 68 L208 52 L226 76 L242 62 H320"
          />
          <path
            class="wave-trace wave-trace-main"
            :stroke="`url(#${gradientId})`"
            d="M0 68 H40 L58 68 L72 38 L90 92 L110 22 L126 68 H176 L192 68 L208 52 L226 76 L242 62 H320"
          />
          <circle class="wave-pulse" cx="110" cy="22" r="5"></circle>
        </svg>
      </div>

      <div class="route-loading-text">
        <div class="route-loading-label">{{ label }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, getCurrentInstance } from 'vue'

const props = defineProps({
  theme: {
    type: String,
    default: 'medical-monitor',
  },
  label: {
    type: String,
    default: '',
  },
  mode: {
    type: String,
    default: 'overlay',
  },
  active: {
    type: Boolean,
    default: true,
  },
})

const instance = getCurrentInstance()
const gradientId = computed(() => `route-loading-gradient-${props.theme}-${instance?.uid || 'scene'}`)

const themeStops = {
  'medical-monitor': {
    start: '#0ce083',
    middle: '#8efad2',
    end: '#00ffa0',
  },
  glass: {
    start: '#8be9ff',
    middle: '#d6f3ff',
    end: '#9ef7c7',
  },
  fusion: {
    start: '#69f0ae',
    middle: '#baf7ff',
    end: '#f7c7ff',
  },
}

const waveStops = computed(() => themeStops[props.theme] || themeStops['medical-monitor'])
</script>

<style scoped>
.route-loading-scene {
  position: relative;
  overflow: hidden;
}

.route-loading-scene.route-loading-overlay {
  width: 100%;
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.route-loading-scene.route-loading-preview {
  width: 100%;
  height: 100%;
  min-height: 100%;
}

.route-loading-backdrop {
  position: absolute;
  inset: 0;
}

.route-loading-panel {
  position: relative;
  width: min(88vw, 680px);
  min-height: 300px;
  padding: 32px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 28px;
}

.route-loading-preview .route-loading-panel {
  width: 100%;
  min-height: 100%;
  padding: clamp(20px, 4vw, 32px);
}

.route-loading-monitor {
  position: relative;
  height: clamp(160px, 26vw, 220px);
  border-radius: 8px;
  overflow: hidden;
}

.route-loading-preview .route-loading-monitor {
  height: min(220px, 38vw);
  min-height: 180px;
}

.monitor-grid {
  position: absolute;
  inset: 0;
  opacity: 0.32;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.08) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.08) 1px, transparent 1px);
  background-size: 24px 24px;
}

.monitor-wave {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.wave-trace {
  fill: none;
  stroke-linecap: round;
  stroke-linejoin: round;
  vector-effect: non-scaling-stroke;
}

.wave-trace-shadow {
  stroke: rgba(255, 255, 255, 0.12);
  stroke-width: 8;
  filter: blur(1.5px);
}

.wave-trace-main {
  stroke-width: 4;
  stroke-dasharray: 360;
  stroke-dashoffset: 360;
}

.is-playing .wave-trace-main {
  animation: wave-draw 1.25s linear infinite;
}

.is-static .wave-trace-main {
  stroke-dashoffset: 0;
}

.wave-pulse {
  fill: rgba(255, 255, 255, 0.9);
  transform-origin: center;
}

.is-playing .wave-pulse {
  animation: pulse-glow 1.25s ease-out infinite;
}

.is-static .wave-pulse {
  opacity: 0;
}

.route-loading-text {
  display: flex;
  justify-content: center;
}

.route-loading-label {
  font-size: clamp(20px, 2.4vw, 28px);
  font-weight: 700;
  letter-spacing: 0;
  text-align: center;
}

.route-loading-medical-monitor .route-loading-backdrop {
  background:
    radial-gradient(circle at 50% 30%, rgba(13, 187, 102, 0.18), transparent 36%),
    radial-gradient(circle at 20% 80%, rgba(3, 96, 56, 0.24), transparent 34%),
    rgba(4, 12, 9, 0.94);
}

.route-loading-medical-monitor .route-loading-panel {
  border: 1px solid rgba(20, 224, 131, 0.18);
  background: linear-gradient(180deg, rgba(4, 17, 13, 0.92), rgba(5, 12, 10, 0.88));
  box-shadow: 0 28px 80px rgba(0, 0, 0, 0.48);
}

.route-loading-medical-monitor .route-loading-monitor {
  background:
    linear-gradient(180deg, rgba(9, 34, 23, 0.94), rgba(7, 18, 14, 0.98));
  border: 1px solid rgba(27, 199, 120, 0.22);
  box-shadow:
    inset 0 0 0 1px rgba(17, 109, 68, 0.22),
    inset 0 0 48px rgba(18, 179, 108, 0.12);
}

.route-loading-medical-monitor .route-loading-label {
  color: #baf7da;
  text-shadow: 0 0 18px rgba(12, 224, 131, 0.28);
}

.route-loading-glass .route-loading-backdrop {
  background:
    radial-gradient(circle at 30% 25%, rgba(139, 233, 255, 0.22), transparent 30%),
    radial-gradient(circle at 70% 70%, rgba(158, 247, 199, 0.18), transparent 32%),
    rgba(245, 248, 252, 0.72);
  backdrop-filter: blur(18px);
}

.route-loading-glass .route-loading-panel {
  border: 1px solid rgba(255, 255, 255, 0.46);
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.5), rgba(241, 248, 255, 0.28));
  box-shadow: 0 28px 80px rgba(116, 146, 180, 0.22);
  backdrop-filter: blur(22px);
}

.route-loading-glass .route-loading-monitor {
  background:
    linear-gradient(180deg, rgba(240, 249, 255, 0.88), rgba(228, 240, 248, 0.66));
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow:
    inset 0 0 0 1px rgba(255, 255, 255, 0.16),
    inset 0 -18px 48px rgba(122, 205, 231, 0.08);
}

.route-loading-glass .monitor-grid {
  opacity: 0.24;
  background-image:
    linear-gradient(rgba(86, 123, 148, 0.14) 1px, transparent 1px),
    linear-gradient(90deg, rgba(86, 123, 148, 0.14) 1px, transparent 1px);
}

.route-loading-glass .wave-trace-shadow {
  stroke: rgba(107, 151, 184, 0.18);
}

.route-loading-glass .wave-pulse {
  fill: rgba(104, 173, 214, 0.78);
}

.route-loading-glass .route-loading-label {
  color: #274961;
  text-shadow: 0 1px 0 rgba(255, 255, 255, 0.32);
}

.route-loading-fusion .route-loading-backdrop {
  background:
    radial-gradient(circle at 35% 25%, rgba(106, 255, 180, 0.18), transparent 28%),
    radial-gradient(circle at 76% 68%, rgba(221, 185, 255, 0.18), transparent 34%),
    linear-gradient(180deg, rgba(12, 23, 28, 0.86), rgba(18, 20, 36, 0.82));
  backdrop-filter: blur(16px);
}

.route-loading-fusion .route-loading-panel {
  border: 1px solid rgba(168, 238, 222, 0.24);
  background: linear-gradient(180deg, rgba(24, 35, 42, 0.7), rgba(31, 25, 43, 0.62));
  box-shadow: 0 32px 90px rgba(10, 18, 24, 0.42);
  backdrop-filter: blur(24px);
}

.route-loading-fusion .route-loading-monitor {
  background:
    linear-gradient(180deg, rgba(16, 38, 43, 0.8), rgba(35, 29, 48, 0.74));
  border: 1px solid rgba(173, 233, 228, 0.18);
  box-shadow:
    inset 0 0 0 1px rgba(154, 236, 214, 0.1),
    inset 0 -14px 38px rgba(64, 176, 161, 0.08);
}

.route-loading-fusion .route-loading-label {
  color: #d8f9f6;
  text-shadow: 0 0 14px rgba(137, 245, 207, 0.16);
}

@keyframes wave-draw {
  0% {
    stroke-dashoffset: 360;
  }

  100% {
    stroke-dashoffset: -360;
  }
}

@keyframes pulse-glow {
  0% {
    opacity: 0.15;
    transform: scale(0.78) translateX(-62px);
  }

  30% {
    opacity: 1;
    transform: scale(1.16) translateX(0);
  }

  100% {
    opacity: 0;
    transform: scale(0.92) translateX(120px);
  }
}

@media (prefers-reduced-motion: reduce) {
  .is-playing .wave-trace-main {
    animation: none;
  }

  .wave-trace-main {
    stroke-dasharray: none;
    stroke-dashoffset: 0;
  }

  .is-playing .wave-pulse {
    animation: none;
    opacity: 0.75;
  }
}

@media (max-width: 720px) {
  .route-loading-panel {
    width: min(92vw, 560px);
    min-height: 260px;
    padding: 24px;
    gap: 20px;
  }

  .route-loading-monitor,
  .route-loading-preview .route-loading-monitor {
    height: 160px;
    min-height: 160px;
  }
}
</style>

<template>
  <div class="twilight-forest-scene" :class="{ 'is-ready': isReady }" aria-hidden="true">
    <canvas ref="canvasRef" class="scene-canvas"></canvas>
    <div class="scene-haze"></div>
    <div class="scene-glow"></div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { createTwilightForestScene } from '../motion/twilightForestScene.mjs'

const isReady = ref(false)
const canvasRef = ref(null)
let sceneController = null

const markReady = () => {
  isReady.value = true
}

onMounted(() => {
  const canvas = canvasRef.value
  if (!canvas) return

  sceneController = createTwilightForestScene(canvas)
  sceneController.start()
  window.setTimeout(markReady, 120)
})

onBeforeUnmount(() => {
  sceneController?.stop()
  sceneController = null
})
</script>

<style scoped>
.twilight-forest-scene {
  position: absolute;
  inset: 0;
  overflow: hidden;
  background: linear-gradient(180deg, #130d12 0%, #24151d 24%, #172421 48%, #173633 74%, #204743 100%);
  opacity: 0.999;
  transform: scale(1.02);
  transition:
    opacity 800ms ease,
    transform 1200ms ease;
}

.twilight-forest-scene.is-ready {
  opacity: 1;
  transform: scale(1);
}

.scene-canvas,
.scene-haze,
.scene-glow {
  position: absolute;
  inset: 0;
}

.scene-canvas {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  filter: saturate(1.03) brightness(0.88);
}

.scene-haze {
  background:
    linear-gradient(180deg, rgba(174, 103, 84, 0.018), rgba(0, 0, 0, 0)),
    radial-gradient(circle at 58% 64%, rgba(199, 129, 97, 0.012), transparent 14%);
  mix-blend-mode: normal;
  pointer-events: none;
}

.scene-glow {
  background:
    linear-gradient(90deg, rgba(7, 17, 16, 0.34), rgba(0, 0, 0, 0) 18%, transparent 26%, transparent 74%, rgba(0, 0, 0, 0) 82%, rgba(7, 17, 16, 0.3)),
    linear-gradient(180deg, transparent 60%, rgba(170, 102, 90, 0.018) 80%, transparent 100%);
  pointer-events: none;
}
</style>

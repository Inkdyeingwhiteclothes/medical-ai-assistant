<template>
  <div class="healing-morning-scene" :class="{ 'is-ready': isReady }" aria-hidden="true">
    <canvas ref="canvasRef" class="scene-canvas"></canvas>
    <div class="scene-haze"></div>
    <div class="scene-glow"></div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { createHealingDawnScene } from '../motion/healingDawnScene.mjs'

const isReady = ref(false)
const canvasRef = ref(null)
let sceneController = null

const markReady = () => {
  isReady.value = true
}

onMounted(() => {
  const canvas = canvasRef.value
  if (!canvas) return

  sceneController = createHealingDawnScene(canvas)
  sceneController.start()
  window.setTimeout(markReady, 180)
})

onBeforeUnmount(() => {
  sceneController?.stop()
  sceneController = null
})
</script>

<style scoped>
.healing-morning-scene {
  position: absolute;
  inset: 0;
  overflow: hidden;
  background:
    radial-gradient(circle at 52% 18%, rgba(224, 205, 156, 0.08), transparent 6%),
    linear-gradient(180deg, #bfb8aa 0%, #a99f81 22%, #a3b5a8 48%, #92b0b1 74%, #7a9fab 100%);
  opacity: 0.999;
  transform: scale(1.02);
  transition:
    opacity 800ms ease,
    transform 1200ms ease;
}

.healing-morning-scene.is-ready {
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
  filter: saturate(1.04) brightness(1.05);
}

.scene-haze {
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.006), rgba(255, 255, 255, 0.001));
  mix-blend-mode: screen;
  pointer-events: none;
}

.scene-glow {
  background: none;
  pointer-events: none;
}
</style>

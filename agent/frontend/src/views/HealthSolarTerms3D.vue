<template>
  <div class="health-solar-terms-3d" ref="canvasContainer"></div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useSimpleEarth } from '../composables/useSimpleEarth'

const canvasContainer = ref(null)

const three = useSimpleEarth({
  containerRef: canvasContainer
})

let cleanup = null

onMounted(() => {
  cleanup = three.start()
})

onBeforeUnmount(() => {
  if (cleanup) cleanup()
  three.dispose()
})
</script>

<style scoped>
.health-solar-terms-3d {
  position: relative;
  width: 100%;
  height: 100%;
  margin: 0;
  padding: 0;
  overflow: hidden;
  z-index: 1;
}

.health-solar-terms-3d :deep(.webgl) {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  outline: none;
}
</style>

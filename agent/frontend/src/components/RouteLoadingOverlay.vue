<template>
  <transition name="route-loading-fade" @after-leave="handleAfterLeave">
    <div
      v-if="store.active"
      class="route-loading-overlay"
      role="status"
      aria-live="polite"
      :aria-label="store.loadingMessage"
    >
      <RouteLoadingScene
        :theme="store.theme"
        :label="store.loadingMessage"
        mode="overlay"
        :active="store.active"
      />
    </div>
  </transition>
</template>

<script setup>
import { useRouteLoadingStore } from '../stores/routeLoading'
import RouteLoadingScene from './RouteLoadingScene.vue'

const store = useRouteLoadingStore()

const handleAfterLeave = () => {
  store.resetLoading()
}
</script>

<style scoped>
.route-loading-overlay {
  position: fixed;
  inset: 0;
  z-index: 9999;
  overflow: hidden;
  pointer-events: auto;
}

.route-loading-fade-enter-active {
  transition: opacity 220ms ease;
}

.route-loading-fade-leave-active {
  transition: opacity 160ms ease;
}

.route-loading-fade-enter-from,
.route-loading-fade-leave-to {
  opacity: 0;
}

@media (prefers-reduced-motion: reduce) {
  .route-loading-fade-enter-active,
  .route-loading-fade-leave-active {
    transition-duration: 120ms;
  }
}
</style>

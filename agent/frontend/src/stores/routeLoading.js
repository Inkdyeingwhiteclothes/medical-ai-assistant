import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export const useRouteLoadingStore = defineStore('routeLoading', () => {
  const active = ref(false)
  const theme = ref('medical-monitor')
  const label = ref('')
  const targetPath = ref('')
  const transitionId = ref(0)
  const shownAt = ref(0)
  const minimumVisibleMs = 720

  const loadingMessage = computed(() => (label.value ? `正在进入${label.value}` : ''))

  const showLoading = ({ theme: nextTheme, label: nextLabel, targetPath: nextTargetPath }) => {
    transitionId.value += 1
    active.value = true
    theme.value = nextTheme
    label.value = nextLabel
    targetPath.value = nextTargetPath
    shownAt.value = Date.now()
    return transitionId.value
  }

  const hideLoading = async (id) => {
    if (id !== transitionId.value) {
      return
    }

    const elapsed = Date.now() - shownAt.value
    const remaining = Math.max(0, minimumVisibleMs - elapsed)

    if (remaining > 0) {
      await new Promise((resolve) => {
        window.setTimeout(resolve, remaining)
      })
    }

    if (id !== transitionId.value) {
      return
    }

    active.value = false
  }

  const resetLoading = () => {
    active.value = false
    label.value = ''
    targetPath.value = ''
    shownAt.value = 0
  }

  return {
    active,
    theme,
    label,
    targetPath,
    transitionId,
    minimumVisibleMs,
    loadingMessage,
    showLoading,
    hideLoading,
    resetLoading,
  }
})

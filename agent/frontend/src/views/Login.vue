<template>
  <component
    :is="currentView"
    :form="form"
    :loading="loading"
    :error-message="errorMessage"
    :reveal-login="revealLogin"
    @submit="handleLogin"
  />
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import LoginDark from './LoginDark.vue'
import LoginLight from './LoginLight.vue'
import { useUserStore } from '../stores/user'
import { useThemeStore } from '../stores/theme'

const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()
const { isDark } = storeToRefs(themeStore)
const currentView = computed(() => (isDark.value ? LoginDark : LoginLight))

const form = ref({
  role: 'USER',
  username: '',
  password: ''
})

const loading = ref(false)
const errorMessage = ref('')
const revealLogin = ref(false)
let revealTimer = null
const prefersReducedMotion = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches ?? false

const clearRevealTimer = () => {
  if (revealTimer !== null) {
    window.clearTimeout(revealTimer)
    revealTimer = null
  }
}

const playEntrance = async () => {
  clearRevealTimer()

  if (prefersReducedMotion) {
    revealLogin.value = true
    return
  }

  revealLogin.value = false
  await nextTick()

  revealTimer = window.setTimeout(() => {
    revealLogin.value = true
    revealTimer = null
  }, 2000)
}

onMounted(() => {
  playEntrance()
})

onBeforeUnmount(() => {
  clearRevealTimer()
})

watch(isDark, async () => {
  await playEntrance()
})

const handleLogin = async () => {
  errorMessage.value = ''
  loading.value = true

  try {
    const result = await userStore.login(form.value)
    if (result.success) {
      router.push('/home')
    } else {
      errorMessage.value = result.message || '登录失败'
    }
  } catch (error) {
    errorMessage.value = error.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

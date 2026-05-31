import { createRouter, createWebHistory } from 'vue-router'
import { nextTick } from 'vue'
import { getRole, isAuthenticated } from '../utils/auth'
import { getRouteLoadingEntry } from '../config/routeLoading'
import { useRouteLoadingStore } from '../stores/routeLoading'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('../views/Chat.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/health-solar-terms-3d',
    name: 'HealthSolarTerms3D',
    component: () => import('../views/Chat.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/usage',
    name: 'Usage',
    component: () => import('../views/Usage.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/admin/tools',
    name: 'AdminTools',
    component: () => import('../views/AdminTools.vue'),
    meta: { requiresAuth: true, requiresRole: 'ADMIN' }
  },
  {
    path: '/admin/document',
    name: 'AdminDocument',
    component: () => import('../views/AdminDocument.vue'),
    meta: { requiresAuth: true, requiresRole: 'ADMIN' }
  },
  {
    path: '/admin/prompt',
    name: 'AdminPrompt',
    component: () => import('../views/AdminPrompt.vue'),
    meta: { requiresAuth: true, requiresRole: 'ADMIN' }
  },
  {
    path: '/admin/users',
    name: 'AdminUsers',
    component: () => import('../views/AdminUser.vue'),
    meta: { requiresAuth: true, requiresRole: 'ADMIN' }
  },
  {
    path: '/pretext-demo',
    name: 'PretextDemo',
    component: () => import('../views/PretextDemo.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/loading-demo',
    name: 'LoadingDemo',
    component: () => import('../views/LoadingDemo.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

router.beforeEach((to, from, next) => {
  const routeLoadingStore = useRouteLoadingStore()

  if (to.path.startsWith('/session-')) {
    routeLoadingStore.resetLoading()
    next('/chat')
    return
  }

  if (to.meta.requiresAuth && !isAuthenticated()) {
    routeLoadingStore.resetLoading()
    next('/login')
    return
  }

  if (to.meta.requiresRole) {
    const role = getRole()
    if (role !== to.meta.requiresRole) {
      routeLoadingStore.resetLoading()
      next('/chat')
      return
    }
  }

  const loadingEntry = from.path === '/home' ? getRouteLoadingEntry(to.path) : null

  if (loadingEntry) {
    routeLoadingStore.showLoading({
      theme: loadingEntry.theme,
      label: loadingEntry.label,
      targetPath: to.path,
    })
  } else {
    routeLoadingStore.resetLoading()
  }

  next()
})

router.afterEach(async (to) => {
  const routeLoadingStore = useRouteLoadingStore()

  if (!routeLoadingStore.active || routeLoadingStore.targetPath !== to.path) {
    return
  }

  const transitionId = routeLoadingStore.transitionId
  await nextTick()
  await routeLoadingStore.hideLoading(transitionId)
})

export default router

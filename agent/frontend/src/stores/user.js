import { defineStore } from 'pinia'
import { 
  setToken, getToken, removeToken, 
  setUsername, getUsername, 
  setRole, getRole,
  setUserId, getUserId,
  setUserInfo,
  isTokenExpired,
  isTokenExpiringSoon
} from '../utils/auth'
import { login as loginApi, refreshToken as refreshTokenApi, validateToken as validateTokenApi } from '../api/user'

/**
 * 用户状态管理 - 支持Token持久化和自动刷新
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    username: getUsername() || '',
    role: getRole() || 'USER',
    userId: getUserId() || '',
    refreshTimer: null
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.role === 'ADMIN'
  },

  actions: {
    /**
     * 登录
     */
    async login(loginData) {
      try {
        const response = await loginApi(loginData)
        if (response.code === 200 && response.data) {
          this.token = response.data.token
          this.username = response.data.username
          this.role = (response.data.role || 'USER').toUpperCase()
          this.userId = response.data.userId || ''
          
          // 持久化用户信息
          setUserInfo({
            token: response.data.token,
            username: response.data.username,
            role: this.role,
            userId: this.userId
          })
          
          // 启动token自动刷新
          this.startTokenRefresh()
          
          return { success: true }
        }
        return { success: false, message: response.message || '登录失败' }
      } catch (error) {
        return { success: false, message: error.message || '登录失败' }
      }
    },

    /**
     * 退出登录
     */
    logout() {
      this.stopTokenRefresh()
      this.token = ''
      this.username = ''
      this.role = 'USER'
      this.userId = ''
      removeToken()
    },

    /**
     * 从本地存储恢复用户状态
     */
    async restoreSession() {
      const token = getToken()
      if (!token) {
        return false
      }

      // 检查token是否过期
      if (isTokenExpired()) {
        console.log('Token已过期，尝试刷新...')
        const refreshed = await this.refreshToken()
        if (!refreshed) {
          this.logout()
          return false
        }
      }

      // 验证token有效性
      try {
        const valid = await validateTokenApi()
        if (valid) {
          this.token = token
          this.username = getUsername() || ''
          this.role = getRole() || 'USER'
          this.userId = getUserId() || ''
          
          // 启动token自动刷新
          this.startTokenRefresh()
          return true
        }
      } catch (error) {
        console.error('Token验证失败:', error)
      }

      this.logout()
      return false
    },

    /**
     * 刷新Token
     */
    async refreshToken() {
      try {
        const response = await refreshTokenApi()
        if (response.code === 200 && response.data) {
          this.token = response.data.token
          setToken(response.data.token)
          console.log('Token刷新成功')
          return true
        }
      } catch (error) {
        console.error('Token刷新失败:', error)
      }
      return false
    },

    /**
     * 启动Token自动刷新定时器
     */
    startTokenRefresh() {
      this.stopTokenRefresh()
      
      // 每分钟检查一次token状态
      this.refreshTimer = setInterval(async () => {
        if (isTokenExpired()) {
          console.log('Token已过期，尝试刷新...')
          const refreshed = await this.refreshToken()
          if (!refreshed) {
            this.logout()
            window.location.href = '/login'
          }
        } else if (isTokenExpiringSoon()) {
          console.log('Token即将过期，提前刷新...')
          await this.refreshToken()
        }
      }, 60000) // 每分钟检查一次
    },

    /**
     * 停止Token自动刷新定时器
     */
    stopTokenRefresh() {
      if (this.refreshTimer) {
        clearInterval(this.refreshTimer)
        this.refreshTimer = null
      }
    }
  }
})

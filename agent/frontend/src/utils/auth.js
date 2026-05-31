/**
 * Token管理工具 - 支持持久化和自动刷新
 */

const TOKEN_KEY = 'medical_ai_token'
const USERNAME_KEY = 'medical_ai_username'
const ROLE_KEY = 'medical_ai_role'
const USER_ID_KEY = 'medical_ai_user_id'
const TOKEN_EXPIRE_TIME_KEY = 'medical_ai_token_expire_time'

/**
 * 保存Token及相关信息
 */
export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
  // 解析token过期时间（JWT格式）
  try {
    const payload = parseJwt(token)
    if (payload && payload.exp) {
      localStorage.setItem(TOKEN_EXPIRE_TIME_KEY, payload.exp * 1000) // 转换为毫秒
    }
  } catch (e) {
    console.warn('Failed to parse token expiration:', e)
  }
}

/**
 * 获取Token
 */
export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

/**
 * 删除Token及所有用户信息
 */
export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USERNAME_KEY)
  localStorage.removeItem(ROLE_KEY)
  localStorage.removeItem(USER_ID_KEY)
  localStorage.removeItem(TOKEN_EXPIRE_TIME_KEY)
}

/**
 * 保存用户名
 */
export function setUsername(username) {
  localStorage.setItem(USERNAME_KEY, username)
}

/**
 * 获取用户名
 */
export function getUsername() {
  return localStorage.getItem(USERNAME_KEY)
}

/**
 * 保存用户ID
 */
export function setUserId(userId) {
  if (userId) {
    localStorage.setItem(USER_ID_KEY, userId)
  }
}

/**
 * 获取用户ID
 */
export function getUserId() {
  return localStorage.getItem(USER_ID_KEY)
}

/**
 * 保存角色
 */
export function setRole(role) {
  localStorage.setItem(ROLE_KEY, role || 'USER')
}

/**
 * 获取角色
 */
export function getRole() {
  return localStorage.getItem(ROLE_KEY) || 'USER'
}

/**
 * 是否管理员
 */
export function isAdmin() {
  return getRole() === 'ADMIN'
}

/**
 * 检查是否已登录
 */
export function isAuthenticated() {
  return !!getToken()
}

/**
 * 检查Token是否即将过期（提前5分钟）
 */
export function isTokenExpiringSoon() {
  const expireTime = localStorage.getItem(TOKEN_EXPIRE_TIME_KEY)
  if (!expireTime) return false
  
  const now = Date.now()
  const fiveMinutes = 5 * 60 * 1000
  return (parseInt(expireTime) - now) < fiveMinutes
}

/**
 * 检查Token是否已过期
 */
export function isTokenExpired() {
  const expireTime = localStorage.getItem(TOKEN_EXPIRE_TIME_KEY)
  if (!expireTime) return false
  
  return Date.now() >= parseInt(expireTime)
}

/**
 * 获取Token剩余有效时间（毫秒）
 */
export function getTokenRemainingTime() {
  const expireTime = localStorage.getItem(TOKEN_EXPIRE_TIME_KEY)
  if (!expireTime) return 0
  
  const remaining = parseInt(expireTime) - Date.now()
  return remaining > 0 ? remaining : 0
}

/**
 * 解析JWT Token
 */
function parseJwt(token) {
  try {
    const base64Url = token.split('.')[1]
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    )
    return JSON.parse(jsonPayload)
  } catch (e) {
    return null
  }
}

/**
 * 保存完整用户信息
 */
export function setUserInfo(userInfo) {
  if (userInfo.token) setToken(userInfo.token)
  if (userInfo.username) setUsername(userInfo.username)
  if (userInfo.role) setRole(userInfo.role)
  if (userInfo.userId) setUserId(userInfo.userId)
}

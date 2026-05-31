import request from './request'

/**
 * 用户API
 */

/**
 * 用户注册
 */
export function register(data) {
  return request({
    url: '/api/user/register',
    method: 'post',
    data
  })
}

/**
 * 用户登录
 */
export function login(data) {
  return request({
    url: '/api/user/login',
    method: 'post',
    data
  })
}

/**
 * 刷新Token
 */
export function refreshToken() {
  return request({
    url: '/api/user/refresh-token',
    method: 'post'
  })
}

/**
 * 验证Token有效性
 */
export function validateToken() {
  return request({
    url: '/api/user/validate-token',
    method: 'get'
  })
}

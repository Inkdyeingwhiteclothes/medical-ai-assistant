import request from './request'

/**
 * 使用情况 API
 */

/**
 * 获取当前用户每日使用次数（用于折线图）
 * @param {string} startDate - yyyy-MM-dd
 * @param {string} endDate - yyyy-MM-dd
 */
export function getDailyUsage(startDate, endDate) {
  return request({
    url: '/api/usage/daily',
    method: 'get',
    params: { start: startDate, end: endDate }
  })
}

import axios from 'axios'
import { getToken, removeToken, setToken } from '../utils/auth'
import router from '../router'

const apiBaseURL = import.meta.env.VITE_API_BASE_URL || ''

const request = axios.create({
  baseURL: apiBaseURL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

request.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

request.interceptors.response.use(
  response => response.data,
  async error => {
    if (error.response) {
      const { status, data } = error.response

      if (status === 401) {
        const token = getToken()
        if (token) {
          try {
            const refreshResponse = await axios.post(
              `${apiBaseURL}/api/user/refresh-token`,
              {},
              {
                headers: {
                  Authorization: `Bearer ${token}`
                }
              }
            )

            if (refreshResponse.data.code === 200 && refreshResponse.data.data) {
              const newToken = refreshResponse.data.data.token
              setToken(newToken)
              error.config.headers.Authorization = `Bearer ${newToken}`
              return axios.request(error.config)
            }
          } catch (refreshError) {
            console.error('Token刷新失败:', refreshError)
          }
        }

        removeToken()
        router.push('/login')
        return Promise.reject(new Error('登录已过期，请重新登录'))
      }

      const message = data?.message || `请求失败 (${status})`
      return Promise.reject(new Error(message))
    }

    return Promise.reject(new Error('网络错误，请检查网络连接'))
  }
)

export default request

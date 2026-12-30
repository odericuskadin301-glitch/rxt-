import axios from 'axios'
import { getToken, clearAuth } from '@/store/auth'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

// 请求拦截：附加访问令牌
request.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截：统一处理 Result 结构与鉴权错误
request.interceptors.response.use(
  (res) => {
    const body = res.data
    // 后端统一返回 { code, message, data, requestId, timestamp }
    if (body && typeof body.code === 'string' && body.code !== '00000') {
      const fieldErrors = Array.isArray(body.data?.errors) ? body.data.errors : []
      const detail = fieldErrors.map((e) => `${e.field}: ${e.message}`).join('；')
      const err = new Error(detail ? `${body.message || '请求失败'}：${detail}` : body.message || '请求失败')
      err.code = body.code
      err.errors = fieldErrors
      return Promise.reject(err)
    }
    return body ? body.data : body
  },
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      clearAuth()
    }
    const message =
      error.response?.data?.message || error.message || '网络异常，请稍后重试'
    const err = new Error(message)
    err.status = status
    return Promise.reject(err)
  },
)

export default request

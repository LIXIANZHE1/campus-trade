import axios from 'axios'
import { clearAuth } from '@/store/auth'

/**
 * 统一的 axios 实例：
 *  - 开发环境经 Vite 代理把 /api 转发到后端 8080，生产环境与页面同源，无需硬编码地址
 *  - 请求自动带 Authorization: Bearer <token>
 *  - 401 / code===401：清除本地登录态并跳回登录页（提示由调用方统一弹出）
 *  - 成功只返回 data 部分；失败统一抛出带中文提示的 Error
 */
const http = axios.create({
  baseURL: '/',
  timeout: 10000
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('campus_trade_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

let redirecting = false

http.interceptors.response.use(
  (response) => {
    const body = response.data
    // 后端统一返回 { code, message, data }
    if (body && body.code === 200) {
      return body.data
    }
    // 登录态失效：后端登录拦截器返回 HTTP 401 + { code: 401 }
    if (body && body.code === 401) {
      handleUnauthorized()
    }
    throw new Error(body?.message || '请求失败')
  },
  (error) => {
    const status = error.response?.status
    const body = error.response?.data
    if (status === 401 || body?.code === 401) {
      handleUnauthorized()
    }
    return Promise.reject(new Error(body?.message || error.message || '网络异常，请稍后重试'))
  }
)

function handleUnauthorized() {
  clearAuth()
  if (!redirecting) {
    redirecting = true
    // hash 路由下直接改 location，避免与 router 循环依赖
    window.location.hash = '#/login'
    setTimeout(() => {
      redirecting = false
    }, 1000)
  }
}

export default http

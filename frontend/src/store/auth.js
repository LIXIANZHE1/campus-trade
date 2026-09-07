import { reactive } from 'vue'

const TOKEN_KEY = 'campus_trade_token'
const USERNAME_KEY = 'campus_trade_username'

/**
 * 登录态 —— 轻量响应式 store（不引入 Pinia，项目规模足够）
 * token / username 持久化在 localStorage，刷新后自动恢复
 */
const auth = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  username: localStorage.getItem(USERNAME_KEY) || ''
})

export function setAuth(token, username) {
  auth.token = token
  auth.username = username
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(USERNAME_KEY, username)
}

export function clearAuth() {
  auth.token = ''
  auth.username = ''
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USERNAME_KEY)
}

export function isLoggedIn() {
  return !!auth.token
}

export default auth

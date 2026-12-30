import { reactive } from 'vue'

const TOKEN_KEY = 'agrifund_access_token'
const REFRESH_KEY = 'agrifund_refresh_token'
const USER_KEY = 'agrifund_user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

// 认证状态（响应式）
const state = reactive({
  accessToken: localStorage.getItem(TOKEN_KEY) || '',
  refreshToken: localStorage.getItem(REFRESH_KEY) || '',
  userInfo: readUser(),
})

export function setAuth({ accessToken, refreshToken, userInfo }) {
  state.accessToken = accessToken || ''
  state.refreshToken = refreshToken || ''
  state.userInfo = userInfo || null
  localStorage.setItem(TOKEN_KEY, state.accessToken)
  localStorage.setItem(REFRESH_KEY, state.refreshToken)
  localStorage.setItem(USER_KEY, JSON.stringify(state.userInfo))
}

export function clearAuth() {
  state.accessToken = ''
  state.refreshToken = ''
  state.userInfo = null
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(REFRESH_KEY)
  localStorage.removeItem(USER_KEY)
}

export function getToken() {
  return state.accessToken
}

export function isLoggedIn() {
  return Boolean(state.accessToken)
}

export default state

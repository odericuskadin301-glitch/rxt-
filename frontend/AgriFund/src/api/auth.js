import request from './request'

// M01-01 获取图形验证码
export function getCaptcha() {
  return request.get('/auth/captcha')
}

// M01-02 用户注册
export function register(data) {
  return request.post('/auth/register', data)
}

// M01-03 用户登录
export function login(data) {
  return request.post('/auth/login', data)
}

// M01-04 刷新访问令牌
export function refreshToken(refreshToken) {
  return request.post('/auth/refresh', { refreshToken })
}

// M01-05 退出登录
export function logout(refreshToken) {
  return request.post('/auth/logout', { refreshToken })
}

// M01-06 发送短信验证码
export function sendSmsCode(data) {
  return request.post('/auth/sms-code', data)
}

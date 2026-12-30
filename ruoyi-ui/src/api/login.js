import request from '@/utils/request'

// 登录方法
export function login(username, password, code, uuid, backupLogin) {
  const data = {
    username,
    password,
    code,
    uuid,
    backupLogin
  }
  return request({
    url: '/login',
    method: 'post',
    data: data
  })
}

// kerberos 登录方法
export function kerberosLogin() {
  return request({
    url: '/login',
    method: 'post'
  })
}

// 登录方法
export function getLoginWay() {
  return request({
    url: '/getLoginWay',
    method: 'post'
  })
}

// 获取用户详细信息
export function getInfo() {
  return request({
    url: '/getInfo',
    method: 'get'
  })
}

// 退出方法
export function logout() {
  return request({
    url: '/logout',
    method: 'post'
  })
}

// 获取验证码
export function getCodeImg() {
  return request({
    url: '/captchaImage',
    method: 'get'
  })
}

// 设置后台语言
export function setLanguage(language) {
  return request({
    url: '/setLanguage/' + language,
    method: 'get'
  })
}

// 商户登录
export function merchantLogin(data) {
  return request({
    url: '/merchantLogin',
    method: 'post',
    data: data
  })
}
import request from '@/utils/request'

// 登录方法
export function login(username, password, captchaVerification) {
  const data = {
    username,
    password,
    captchaVerification
  }
  return request({
    url: '/login',
    headers: {
      isToken: false,
      repeatSubmit: false
    },
    method: 'post',
    data: data
  })
}

// 注册方法
export function register(data) {
  return request({
    url: '/register',
    headers: {
      isToken: false
    },
    method: 'post',
    data: data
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


// 获取滑块验证码
export function reqGet(data) {
  return request({
    url: '/captcha/get',
    method: 'post', // 注意：AJ-Captcha 默认 get 接口通常也是 POST 请求发送参数
    data: data
  })
}

// 校验滑块验证码
export function reqCheck(data) {
  return request({
    url: '/captcha/check',
    method: 'post',
    data: data
  })
}

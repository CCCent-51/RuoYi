import request from '@/utils/request'


// 激活方法
export function activation(data) {
  return request({
    url: '/api/activate',
    headers: {
      isToken: false
    },
    method: 'post',
    data: data
  })
}


// 激活方法
export function checkLicense(data) {
  return request({
    url: '/api/check_license',
    headers: {
      isToken: false
    },
    method: 'post',
    data: data
  })
}

export function refreshTokenAPI(data) {
  return request({
    url: '/api/refresh_token',
    method: 'post',
    data: data
  })
}


export function activationDetail(data) {
  return request({
    url: '/api/activationDetail',
    method: 'post',
    data: data
  })
}



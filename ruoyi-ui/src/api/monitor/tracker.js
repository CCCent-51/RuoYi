import request from '@/utils/request'

// 获取前端在线用户
export function getHistory() {
  return request({
    url: '/getHistory',
    method: 'get'
  })
}

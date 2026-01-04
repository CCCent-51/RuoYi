import request from '@/utils/request'

export function getLaw() {
  return request({
    url: '/api/track/law',
    method: 'get'
  });
}

export function getTrend() {
  return request({
    url: '/api/track/trend',
    method: 'get'
  });
}

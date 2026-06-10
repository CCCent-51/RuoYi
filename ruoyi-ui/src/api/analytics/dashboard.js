import request from '@/utils/request'

// 获取概览统计
export function getOverview(query) {
  return request({
    url: '/analytics/dashboard/overview',
    method: 'get',
    params: query
  })
}

// 获取登录趋势（仪表盘用）
export function getLoginTrend(query) {
  return request({
    url: '/analytics/dashboard/login-trend',
    method: 'get',
    params: query
  })
}

// 获取地理分布（仪表盘用）
export function getGeoDistribution(query) {
  return request({
    url: '/analytics/dashboard/geo-distribution',
    method: 'get',
    params: query
  })
}

// 获取实时操作流
export function getRecentOperations(query) {
  return request({
    url: '/analytics/dashboard/recent-operations',
    method: 'get',
    params: query
  })
}

import request from '@/utils/request'

// 获取登录趋势详细数据
export function getLoginTrendDetail(query) {
  return request({
    url: '/analytics/login/trend',
    method: 'get',
    params: query
  })
}

// 获取时段热力图数据
export function getLoginHeatmap(query) {
  return request({
    url: '/analytics/login/heatmap',
    method: 'get',
    params: query
  })
}

// 获取Top活跃用户
export function getTopUsers(query) {
  return request({
    url: '/analytics/login/top-users',
    method: 'get',
    params: query
  })
}

// 获取地理分布详细数据
export function getGeoDistributionDetail(query) {
  return request({
    url: '/analytics/login/geo-distribution',
    method: 'get',
    params: query
  })
}

// 获取异地登录检测数据
export function getAbnormalLocation(query) {
  return request({
    url: '/analytics/login/abnormal-location',
    method: 'get',
    params: query
  })
}

// 获取设备环境统计
export function getDeviceStats(query) {
  return request({
    url: '/analytics/login/device-stats',
    method: 'get',
    params: query
  })
}

// 获取安全预警分析
export function getSecurityAlerts(query) {
  return request({
    url: '/analytics/login/security-alerts',
    method: 'get',
    params: query
  })
}

// 获取失败登录分析
export function getFailureAnalysis(query) {
  return request({
    url: '/analytics/login/failure-analysis',
    method: 'get',
    params: query
  })
}

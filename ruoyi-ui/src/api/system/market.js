import request from '@/utils/request'

// 源码市场管理接口
export function getMarketList(params) {
  return request({
    url: '/api/source/market-list',
    method: 'get',
    params
  })
}

export function getMarketDetail(id) {
  return request({
    url: `/api/source/market/${id}`,
    method: 'get'
  })
}

export function createMarket(data) {
  return request({
    url: '/api/source/market',
    method: 'post',
    data
  })
}

export function updateMarket(id, data) {
  return request({
    url: `/api/source/market/${id}`,
    method: 'put',
    data
  })
}

export function deleteMarket(id) {
  return request({
    url: `/api/source/market/${id}`,
    method: 'delete'
  })
}

export function batchDeleteMarket(ids) {
  return request({
    url: '/api/source/market/batch-delete',
    method: 'post',
    data: ids
  })
}

export function toggleMarketStatus(id) {
  return request({
    url: `/api/source/market/${id}/status`,
    method: 'put'
  })
}

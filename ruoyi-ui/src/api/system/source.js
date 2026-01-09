import request from '@/utils/request'
import {fingerprintGenerator} from "@/utils/fingerprint";

// 获取已下载资产列表（支持分页、搜索）
export function getInstalledAssets(params) {
  return request({
    url: '/api/source/installed-list',
    method: 'get',
    params
  })
}

// 保存/更新资产配置
export function updateAssetConfig(data) {
  return request({
    url: `/api/source/update-config`,
    method: 'put',
    data
  })
}

// 市场源码安装
export function installSource(id, hardwareHash) {
  return request({
    url: `/api/source/install/${id}`,
    method: 'post',
    data: {
      hardwareHash
    }
  })
}

// 删除资产
export function deleteAsset(id) {
  return request({
    url: `/api/source/delete/${id}`,
    method: 'delete'
  })
}

// 获取域名实时状态（在线/离线）
export function getDomainHealth(id) {
  return request({
    url: `/api/source/health/${id}`,
    method: 'get'
  })
}

export function getMarketList(params) {
  return request.get('/api/source/market-list', { params });
}

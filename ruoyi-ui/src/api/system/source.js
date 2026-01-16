import request from '@/utils/request'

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

// 部署相关接口
export function deploySource(id) {
  return request({
    url: `/api/source/deploy/${id}`,
    method: 'post'
  });
}

export function updateSource(id) {
  return request({
    url: `/api/source/update-source/${id}`,
    method: 'post'
  });
}

export function updateSourceAll() {
  return request({
    url: `/api/source/update-source-all`,
    method: 'post'
  });
}

export function getDeployStatus(id) {
  return request({
    url: `/api/source/deploy-status/${id}`,
    method: 'get'
  });
}

export function setAutoUpdate(id, autoUpdate) {
  return request({
    url: `/api/source/auto-update/${id}`,
    method: 'put',
    data: { autoUpdate }
  });
}

export function getDeployLog(data) {
  return request({
    url: `/api/source/deploy-log`,
    method: 'post',
    data
  });
}

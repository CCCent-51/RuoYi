import request from '@/utils/request'

// 分页查询系统访问控制日志
export function selectSysControlLogList(query) {
  return request({
    url: '/info/list',
    method: 'get',
    params: query
  })
}

// 删除系统访问控制日志
export function delSysControlLog(logIds) {
  return request({
    url: '/info/remove/' + logIds,
    method: 'delete'
  })
}

// 清空系统访问控制日志
export function cleanSysControlLog() {
  return request({
    url: '/info/clean',
    method: 'delete'
  })
}

export function exportSysControlLog(query) {
  return request({
    url: '/info/export',
    method: 'get',
    params: query,
    responseType: 'blob', // 关键1：指定响应类型为blob
    headers: {
      isBlob: true // 关键2：自定义请求头，标记为blob类型响应，供拦截器判断
    }
  })
}

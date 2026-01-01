import request from '@/utils/request'

export function getSystemConfig() {
  return request({
    url: '/system/config/get',
    method: 'post'
  })
}

export function saveSystemConfig(data) {
  return request({
    url: '/system/config/save',
    method: 'post',
    data: data
  })
}

// 导出方法优化：增加响应类型校验，超时时间配置
export function exportSystemConfig() {
  return request({
    url: '/system/config/export',
    method: 'get',
    responseType: 'blob',
    timeout: 30000,
    headers: {
      'Accept': 'application/json'
    }
  });
}

// 导入方法优化：明确表单数据类型
export function importSystemConfig(formData) {
  return request({
    url: '/system/config/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 30000
  })
}

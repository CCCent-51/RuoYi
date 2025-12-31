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

// 原有导出方法修正
export function exportSystemConfig() {
  return request({
    url: '/system/config/export',
    method: 'get',
    responseType: 'blob',
    timeout: 30000, // 导出超时时间设为30秒
    headers: {
      'Accept': 'application/json' // 明确告诉后端只接受JSON
    }
  });
}

// 导入方法无需修改（保持原有即可，后端已适配）
export function importSystemConfig(formData) {
  return request({
    url: '/system/config/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data' // 文件上传必须的请求头
    }
  })
}



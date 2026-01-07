import request from '@/utils/request'

// 查询列表
export function listLicense(query) {
  return request({
    url: '/api/list',
    method: 'get',
    params: query
  })
}

// 删除
export function delLicense(id) {
  return request({
    url: '/api/remove/' + id,
    method: 'delete'
  })
}

// 生成激活码
export function generateLicense(data) {
  return request({
    url: '/api/generate',
    method: 'post',
    data: data
  })
}

export function revokeLicense(id) {
  return request({
    url: '/api/revoke/' + id,
    method: 'put'
  })
}

// 修改备注
export function updateRemark(id, remark) {
  return request({
    url: '/api/updateRemark',
    method: 'put',
    data: { id, remark }
  })
}

// @/api/system/vcodeTemplate.js
import request from '@/utils/request'

export function getVcodeTemplates() {
  return request({
    url: '/system/vcode/template/list',
    method: 'get'
  })
}

export function getVcodeTemplate(id) {
  return request({
    url: `/system/vcode/template/${id}`,
    method: 'get'
  })
}

export function saveVcodeTemplate(data) {
  return request({
    url: '/system/vcode/template',
    method: 'post',
    data: data
  })
}

export function updateVcodeTemplate(data) {
  return request({
    url: '/system/vcode/template',
    method: 'put',
    data: data
  })
}

export function deleteVcodeTemplate(id) {
  return request({
    url: `/system/vcode/template/${id}`,
    method: 'delete'
  })
}

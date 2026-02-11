import { request } from '@umijs/max';

/**
 * 查询广告顺序配置列表
 */
export async function getAdOrderConfigList(
  params: {
    pageNum?: number;
    pageSize?: number;
    configName?: string;
    appId?: number;
    keyword?: string;
  },
  options?: { [key: string]: any },
) {
  return request<API.AdOrderConfigPageResult>('/api/adconfig/list', {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/**
 * 查询广告顺序配置详细
 */
export async function getAdOrderConfig(
  params: {
    id: number;
  },
  options?: { [key: string]: any },
) {
  return request<API.AdOrderConfigInfoResult>(`/api/adconfig/${params.id}`, {
    method: 'GET',
    ...(options || {}),
  });
}

/**
 * 新增广告顺序配置
 */
export async function addAdOrderConfig(
  params: API.AdOrderConfig,
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/adconfig', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: params,
    ...(options || {}),
  });
}

/**
 * 修改广告顺序配置
 */
export async function updateAdOrderConfig(
  params: API.AdOrderConfig,
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/adconfig', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: params,
    ...(options || {}),
  });
}

/**
 * 删除广告顺序配置（软删除）
 */
export async function removeAdOrderConfig(
  params: {
    ids: string; // 主键ID数组，用逗号分隔，如 "1,2,3"
  },
  options?: { [key: string]: any },
) {
  return request<API.Result>(`/api/adconfig/${params.ids}`, {
    method: 'DELETE',
    ...(options || {}),
  });
}


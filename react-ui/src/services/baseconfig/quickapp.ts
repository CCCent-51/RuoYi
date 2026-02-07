import { request } from '@umijs/max';

/**
 * 查询快应用列表
 */
export async function getQuickAppList(
  params: {
    pageNum?: number;
    pageSize?: number;
    appName?: string;
    appBundle?: string;
    appBundleShort?: string;
  },
  options?: { [key: string]: any },
) {
  return request<API.QuickAppPageResult>('/api/baseconfig/quickapp/list', {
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
 * 查询快应用详细
 */
export async function getQuickApp(appId: number) {
  return request<API.Result>(`/api/baseconfig/quickapp/${appId}`, {
    method: 'GET',
  });
}

/**
 * 新增快应用
 */
export async function addQuickApp(data: any) {
  return request<API.Result>('/api/baseconfig/quickapp', {
    method: 'POST',
    data,
  });
}

/**
 * 修改快应用
 */
export async function updateQuickApp(data: any) {
  return request<API.Result>('/api/baseconfig/quickapp', {
    method: 'PUT',
    data,
  });
}

/**
 * 删除快应用
 */
export async function removeQuickApp(ids: string) {
  return request<API.Result>(`/api/baseconfig/quickapp/${ids}`, {
    method: 'DELETE',
  });
}

/**
 * 搜索快应用(下拉选择用)
 */
export async function searchQuickApp(
  params: {
    keyword?: string;
  },
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/baseconfig/quickapp/search', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}


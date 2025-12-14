import { request } from '@umijs/max';

/**
 * 查询广告位列表
 */
export async function getAdSlotList(
  params: {
    pageNum?: number;
    pageSize?: number;
    slotName?: string;
    slotId?: number;
    adType?: string;
    status?: string;
  },
  options?: { [key: string]: any },
) {
  return request<API.AdSlotPageResult>('/api/adslot/list', {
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
 * 查询广告位详细
 */
export async function getAdSlot(
  params: {
    id: number;
  },
  options?: { [key: string]: any },
) {
  return request<API.AdSlotInfoResult>(`/api/adslot/${params.id}`, {
    method: 'GET',
    ...(options || {}),
  });
}

/**
 * 新增广告位
 */
export async function addAdSlot(
  params: API.AdSlot,
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/adslot', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: params,
    ...(options || {}),
  });
}

/**
 * 修改广告位
 */
export async function updateAdSlot(
  params: API.AdSlot,
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/adslot', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: params,
    ...(options || {}),
  });
}

/**
 * 删除广告位（软删除）
 */
export async function removeAdSlot(
  params: {
    ids: string; // 主键ID数组，用逗号分隔，如 "1,2,3"
  },
  options?: { [key: string]: any },
) {
  return request<API.Result>(`/api/adslot/${params.ids}`, {
    method: 'DELETE',
    ...(options || {}),
  });
}


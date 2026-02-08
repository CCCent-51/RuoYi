import { request } from '@umijs/max';

/**
 * 查询广告层级列表（根据配置ID）
 */
export async function getAdLevelListByConfigId(
  params: {
    configId: number;
  },
  options?: { [key: string]: any },
) {
  return request<API.AdLevelListResult>(`/api/adconfig/level/list/${params.configId}`, {
    method: 'GET',
    ...(options || {}),
  });
}

/**
 * 查询广告层级详细
 */
export async function getAdLevel(
  params: {
    id: number;
  },
  options?: { [key: string]: any },
) {
  return request<API.AdLevelInfoResult>(`/api/adconfig/level/${params.id}`, {
    method: 'GET',
    ...(options || {}),
  });
}

/**
 * 新增广告层级
 */
export async function addAdLevel(
  params: API.AdLevel,
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/adconfig/level', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: params,
    ...(options || {}),
  });
}

/**
 * 修改广告层级
 */
export async function updateAdLevel(
  params: API.AdLevel,
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/adconfig/level', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: params,
    ...(options || {}),
  });
}

/**
 * 删除广告层级（软删除）
 */
export async function removeAdLevel(
  params: {
    ids: string; // 主键ID数组，用逗号分隔，如 "1,2,3"
  },
  options?: { [key: string]: any },
) {
  return request<API.Result>(`/api/adconfig/level/${params.ids}`, {
    method: 'DELETE',
    ...(options || {}),
  });
}

/**
 * 搜索广告位（用于代码位ID多选）
 * 支持按广告位ID或名称模糊匹配
 */
export async function searchAdSlots(
  params: {
    keyword?: string; // 搜索关键词（匹配广告位ID或名称）
    appId?: number; // 快应用ID
  },
  options?: { [key: string]: any },
) {
  // 如果keyword是数字，尝试作为adSlotId精确查询；否则作为slotName模糊查询
  const isNumeric = params.keyword && !isNaN(Number(params.keyword));
  return request<API.AdSlotPageResult>('/api/adslot/list', {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    params: {
      pageNum: 1,
      pageSize: 50,
      slotName: isNumeric ? undefined : params.keyword, // 如果是数字，不传slotName
      adSlotIds: isNumeric ? params.keyword : undefined, // 如果是数字，作为 adSlotIds 精确查询（单个 id 也可）
      appId: params.appId,
    },
    ...(options || {}),
  });
}


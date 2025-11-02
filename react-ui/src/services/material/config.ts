import { request } from '@umijs/max';

/**
 * 查询素材配置列表
 */
export async function getMaterialConfigList(
  params: {
    pageNum?: number;
    pageSize?: number;
    packageType?: string;
    packageName?: string;
    manufacturer?: string;
    channel?: string;
    status?: string;
  },
  options?: { [key: string]: any },
) {
  return request<API.MaterialConfigPageResult>('/api/material/config/list', {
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
 * 查询素材配置详细
 */
export async function getMaterialConfig(
  params: {
    configId: number;
  },
  options?: { [key: string]: any },
) {
  return request<API.MaterialConfigInfoResult>(`/api/material/config/${params.configId}`, {
    method: 'GET',
    ...(options || {}),
  });
}

/**
 * 新增素材配置
 */
export async function addMaterialConfig(
  params: {
    materialConfig: API.MaterialConfig;
    backgroundMaterialIds?: number[];
    popupMaterialIds?: number[];
  },
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/material/config', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: {
      materialConfig: params.materialConfig,
      backgroundMaterialIds: params.backgroundMaterialIds || [],
      popupMaterialIds: params.popupMaterialIds || [],
    },
    ...(options || {}),
  });
}

/**
 * 修改素材配置
 */
export async function updateMaterialConfig(
  params: {
    materialConfig: API.MaterialConfig;
    backgroundMaterialIds?: number[];
    popupMaterialIds?: number[];
  },
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/material/config', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: {
      materialConfig: params.materialConfig,
      backgroundMaterialIds: params.backgroundMaterialIds || [],
      popupMaterialIds: params.popupMaterialIds || [],
    },
    ...(options || {}),
  });
}

/**
 * 删除素材配置
 */
export async function removeMaterialConfig(
  params: {
    ids: string;
  },
  options?: { [key: string]: any },
) {
  return request<API.Result>(`/api/material/config/${params.ids}`, {
    method: 'DELETE',
    ...(options || {}),
  });
}


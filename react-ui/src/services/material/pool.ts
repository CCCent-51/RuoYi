import { request } from '@umijs/max';

/**
 * 查询素材池列表
 */
export async function getMaterialPoolList(
  params: {
    pageNum?: number;
    pageSize?: number;
    title?: string;
    materialType?: string;
    status?: string;
  },
  options?: { [key: string]: any },
) {
  return request<API.MaterialPoolPageResult>('/api/material/pool/list', {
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
 * 查询素材池详细
 */
export async function getMaterialPool(
  params: {
    materialId: number;
  },
  options?: { [key: string]: any },
) {
  return request<API.MaterialPool>(`/api/material/pool/${params.materialId}`, {
    method: 'GET',
    ...(options || {}),
  });
}

/**
 * 新增素材池
 */
export async function addMaterialPool(
  params: API.MaterialPool,
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/material/pool', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: params,
    ...(options || {}),
  });
}

/**
 * 修改素材池
 */
export async function updateMaterialPool(
  params: API.MaterialPool,
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/material/pool', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: params,
    ...(options || {}),
  });
}

/**
 * 删除素材池
 */
export async function removeMaterialPool(
  params: {
    ids: string;
  },
  options?: { [key: string]: any },
) {
  return request<API.Result>(`/api/material/pool/${params.ids}`, {
    method: 'DELETE',
    ...(options || {}),
  });
}

/**
 * 上传素材图片
 */
export async function uploadMaterialImage(
  params: {
    file: File;
    materialType: string;
  },
  options?: { [key: string]: any },
) {
  const formData = new FormData();
  formData.append('file', params.file);
  formData.append('materialType', params.materialType);
  
  return request<API.Result>('/api/material/pool/upload', {
    method: 'POST',
    data: formData,
    requestType: 'form',
    ...(options || {}),
  });
}


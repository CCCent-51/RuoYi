import { request } from '@umijs/max';

// LinkConfig APIs
export async function getLinkConfigList(
  params: { pageNum?: number; pageSize?: number; title?: string; linkConfigId?: number },
  options?: { [key: string]: any },
) {
  return request<any>('/api/link/config/list', {
    method: 'GET',
    params: { ...params },
    ...(options || {}),
  });
}

export async function getLinkConfig(
  params: { linkConfigId: number },
  options?: { [key: string]: any },
) {
  return request<any>(`/api/link/config/${params.linkConfigId}`, {
    method: 'GET',
    ...(options || {}),
  });
}

export async function addLinkConfig(
  params: { linkConfig: API.LinkConfig },
  options?: { [key: string]: any },
) {
  return request<any>('/api/link/config', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json;charset=UTF-8' },
    data: params.linkConfig,
    ...(options || {}),
  });
}

export async function updateLinkConfig(
  params: { linkConfig: API.LinkConfig },
  options?: { [key: string]: any },
) {
  return request<any>('/api/link/config', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json;charset=UTF-8' },
    data: params.linkConfig,
    ...(options || {}),
  });
}

export async function removeLinkConfig(params: { ids: string }, options?: { [key: string]: any }) {
  return request<any>(`/api/link/config/${params.ids}`, {
    method: 'DELETE',
    ...(options || {}),
  });
}

// LaunchLink APIs
export async function getLaunchLinkList(
  params: { pageNum?: number; pageSize?: number; linkId?: string },
  options?: { [key: string]: any },
) {
  return request<any>('/api/launch/link/list', {
    method: 'GET',
    params: { ...params },
    ...(options || {}),
  });
}

export async function getLaunchLink(params: { id: number }, options?: { [key: string]: any }) {
  return request<any>(`/api/launch/link/${params.id}`, {
    method: 'GET',
    ...(options || {}),
  });
}

export async function addLaunchLink(params: { launchLink: API.LaunchLink }, options?: { [key: string]: any }) {
  return request<any>('/api/launch/link', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json;charset=UTF-8' },
    data: params.launchLink,
    ...(options || {}),
  });
}

export async function updateLaunchLink(params: { launchLink: API.LaunchLink }, options?: { [key: string]: any }) {
  return request<any>('/api/launch/link', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json;charset=UTF-8' },
    data: params.launchLink,
    ...(options || {}),
  });
}

export async function removeLaunchLink(params: { ids: string }, options?: { [key: string]: any }) {
  return request<any>(`/api/launch/link/${params.ids}`, {
    method: 'DELETE',
    ...(options || {}),
  });
}



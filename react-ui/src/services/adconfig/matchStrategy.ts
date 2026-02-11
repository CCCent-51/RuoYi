import { request } from '@umijs/max';

export async function getAdMatchStrategyList(
  params: {
    pageNum?: number;
    pageSize?: number;
    appId?: number;
  },
  options?: { [key: string]: any },
) {
  return request<API.AdMatchStrategyPageResult>('/api/adconfig/matchStrategy/list', {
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

export async function addAdMatchStrategy(
  params: API.AdMatchStrategyConfig,
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/adconfig/matchStrategy', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: params,
    ...(options || {}),
  });
}

export async function updateAdMatchStrategy(
  params: API.AdMatchStrategyConfig,
  options?: { [key: string]: any },
) {
  return request<API.Result>('/api/adconfig/matchStrategy', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data: params,
    ...(options || {}),
  });
}

export async function removeAdMatchStrategy(
  params: {
    ids: string;
  },
  options?: { [key: string]: any },
) {
  return request<API.Result>(`/api/adconfig/matchStrategy/${params.ids}`, {
    method: 'DELETE',
    ...(options || {}),
  });
}

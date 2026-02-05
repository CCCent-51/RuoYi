import { request } from '@umijs/max';

export async function getCallbackList(
  params: {
    pageNum?: number;
    pageSize?: number;
    uaLinkId?: string;
    uaGroupId?: string;
    sourceBundle?: string;
    excludeSourceBundle?: string;
    minMaxEcpmFen?: number;
    minAvgEcpmFen?: number;
    minArpuFen?: number;
    minExposureCount?: number;
    minClickCount?: number;
    launchSuccessTimeStart?: number;
    launchSuccessTimeEnd?: number;
    calcCompleted?: string;
    callbackType?: number | null;
    callbacked?: string;
    userLevel?: number;
  },
  options?: { [key: string]: any },
) {
  return request<any>('/api/callback/list', {
    method: 'GET',
    params: { ...params },
    ...(options || {}),
  });
}

export type CallbackPushResult = {
  total: number;
  successCount: number;
  failCount: number;
  skipCount: number;
  successIds: number[];
  skipIds: number[];
  failGroups: Record<string, number[]>;
};

export async function pushCallbackUsers(
  ids: number[],
  options?: { [key: string]: any },
) {
  return request<any>('/api/callback/push', {
    method: 'POST',
    data: { ids },
    ...(options || {}),
  });
}

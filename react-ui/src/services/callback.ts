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
  },
  options?: { [key: string]: any },
) {
  return request<any>('/api/callback/list', {
    method: 'GET',
    params: { ...params },
    ...(options || {}),
  });
}


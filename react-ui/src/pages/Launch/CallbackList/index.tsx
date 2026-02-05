import React, { useRef, useState } from 'react';
import type { Dayjs } from 'dayjs';
import { Button, message, Space, Tooltip } from 'antd';
import { ProTable, ActionType, ProColumns } from '@ant-design/pro-components';
import { getCallbackList, pushCallbackUsers } from '@/services/callback';
import { CALLBACK_TYPE, CALLBACK_TYPE_OPTIONS } from '@/enums/callbackType';
import dayjs from 'dayjs';

const CallbackList: React.FC = () => {
  const todayRange: [Dayjs, Dayjs] = [dayjs().startOf('day'), dayjs().endOf('day')];

  const formatUnixTime = (ts?: any): string => {
    const n = Number(ts);
    if (!n) {
      return '-';
    }
    return dayjs.unix(n).format('YYYY-MM-DD HH:mm:ss');
  };
  const actionRef = useRef<ActionType>();
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);

  const buildFailMessage = (failGroups?: Record<string, number[]>) => {
    if (!failGroups) {
      return '';
    }
    const entries = Object.entries(failGroups);
    if (entries.length === 0) {
      return '';
    }
    return entries
      .map(([reason, ids]) => {
        const idStr = (ids || []).join(',');
        return `${reason}(${(ids || []).length}条)：${idStr}`;
      })
      .join('；');
  };

  const doPush = async (ids: number[]) => {
    const res = await pushCallbackUsers(ids);
    if (res?.code !== 200) {
      throw new Error(res?.msg || '推送失败');
    }
    return res.data as {
      total: number;
      successCount: number;
      failCount: number;
      skipCount: number;
      successIds: number[];
      skipIds: number[];
      failGroups: Record<string, number[]>;
    };
  };

  // 处理单个推送
  const handlePush = async (record: any) => {
    try {
      const data = await doPush([Number(record.id)]);
      if (data.successCount > 0) {
        message.success('推送成功');
      } else if (data.skipCount > 0) {
        message.warning('该记录已推送，已跳过');
      } else {
        message.error(buildFailMessage(data.failGroups) || '推送失败');
      }

      // 成功/跳过后都刷新，保证按钮置灰
      actionRef.current?.reload();
    } catch (e: any) {
      message.error(e?.message || '推送失败');
    }
  };

  // 处理批量推送
  const handleBatchPush = async () => {
    if (selectedRowKeys.length === 0) {
      message.warning('请至少选择一条记录');
      return;
    }

    try {
      const ids = selectedRowKeys.map((k) => Number(k));
      const data = await doPush(ids);

      const parts: string[] = [];
      if (data.successCount > 0) {
        parts.push(`成功${data.successCount}条`);
      }
      if (data.skipCount > 0) {
        parts.push(`跳过${data.skipCount}条`);
      }
      if (data.failCount > 0) {
        parts.push(`失败${data.failCount}条`);
      }

      const failMsg = buildFailMessage(data.failGroups);
      if (data.failCount > 0) {
        message.error(`${parts.join('，')}${failMsg ? `：${failMsg}` : ''}`);
      } else {
        message.success(parts.join('，') || '推送完成');
      }

      // 成功/跳过的记录从勾选中移除，避免残留
      const removeIds = new Set<number>([...(data.successIds || []), ...(data.skipIds || [])]);
      if (removeIds.size > 0) {
        setSelectedRowKeys((prev) => prev.filter((k) => !removeIds.has(Number(k))));
      }

      actionRef.current?.reload();
    } catch (e: any) {
      message.error(e?.message || '批量推送失败');
    }
  };

  const columns: ProColumns<any>[] = [
    { title: '记录ID', dataIndex: 'id', width: 90, search: false },
    {
      title: '设备ID',
      dataIndex: 'deviceId',
      width: 220,
      search: false,
      render: (text) => {
        const val = text ? String(text) : '-';
        return (
          <Tooltip placement="topLeft" title={val === '-' ? '' : val}>
            <span>{val}</span>
          </Tooltip>
        );
      },
    },
    { title: '链接ID', dataIndex: 'uaLinkId', width: 120 },
    { title: '分组ID', dataIndex: 'uaGroupId', width: 120 },
    {
      title: '来源包名',
      dataIndex: 'sourceBundle',
      width: 220,
      render: (text) => {
        const val = text ? String(text) : '-';
        return (
          <Tooltip placement="topLeft" title={val === '-' ? '' : val}>
            <span>{val}</span>
          </Tooltip>
        );
      },
    },
    {
      title: '排除来源包名',
      dataIndex: 'excludeSourceBundle',
      hideInTable: true,
    },
    {
      title: '曝光量',
      dataIndex: 'exposureCount',
      width: 80,
      render: (_, record) => (typeof record.exposureCount === 'number' ? record.exposureCount : '-'),
      search: {
        transform: (value) =>
          value === undefined || value === null || value === '' ? {} : { minExposureCount: value },
      },
      fieldProps: {
        placeholder: '>=',
        precision: 0,
        min: 0,
      },
    },
    {
      title: '点击量',
      dataIndex: 'clickCount',
      width: 80,
      render: (_, record) => (typeof record.clickCount === 'number' ? record.clickCount : '-'),
      search: {
        transform: (value) =>
          value === undefined || value === null || value === '' ? {} : { minClickCount: value },
      },
      fieldProps: {
        placeholder: '>=',
        precision: 0,
        min: 0,
      },
    },
    {
      title: '最大ECPM(元)',
      dataIndex: 'maxEcpmFen',
      width: 120,
      render: (_, record) =>
        typeof record.maxEcpmFen === 'number' ? (record.maxEcpmFen / 100).toFixed(2) : '-',
      search: {
        transform: (value) => {
          if (value === undefined || value === null || value === '') {
            return {};
          }
          const n = Number(value);
          if (Number.isNaN(n)) {
            return {};
          }
          return { minMaxEcpmFen: Math.round(n * 100) };
        },
      },
      fieldProps: {
        placeholder: '>=',
        precision: 2,
        min: 0,
      },
    },
    {
      title: '平均ECPM(元)',
      dataIndex: 'avgEcpmFen',
      width: 120,
      render: (_, record) =>
        typeof record.avgEcpmFen === 'number' ? (record.avgEcpmFen / 100).toFixed(2) : '-',
      search: {
        transform: (value) => {
          if (value === undefined || value === null || value === '') {
            return {};
          }
          const n = Number(value);
          if (Number.isNaN(n)) {
            return {};
          }
          return { minAvgEcpmFen: Math.round(n * 100) };
        },
      },
      fieldProps: {
        placeholder: '>=',
        precision: 2,
        min: 0,
      },
    },
    {
      title: 'ARPU(分)',
      dataIndex: 'arpuFen',
      width: 100,
      search: {
        transform: (value) => {
          if (value === undefined || value === null || value === '') {
            return {};
          }
          const n = Number(value);
          if (Number.isNaN(n)) {
            return {};
          }
          return { minArpuFen: n };
        },
      },
      fieldProps: {
        placeholder: '>=',
        precision: 0,
        min: 0,
      },
    },
    {
      title: '用户分层',
      dataIndex: 'userLevel',
      width: 100,
      valueType: 'digit',
      search: {
        transform: (value) => {
          if (value === undefined || value === null || value === '') {
            return {};
          }
          const n = Number(value);
          if (Number.isNaN(n)) {
            return {};
          }
          return { userLevel: n };
        },
      },
      fieldProps: {
        placeholder: '=',
        precision: 0,
        min: -1,
      },
      render: (_, record) => (record.userLevel !== undefined && record.userLevel !== null ? record.userLevel : '-'),
    },
    // 三列相邻：计算完成 / 推送状态 / 回传方式
    {
      title: '计算完成',
      dataIndex: 'calcCompleted',
      width: 100,
      valueEnum: {
        Y: { text: '是' },
        N: { text: '否' },
      },
    },
    {
      title: '推送状态',
      dataIndex: 'callbacked',
      width: 100,
      valueEnum: {
        Y: { text: '已推送' },
        N: { text: '未推送' },
      },
    },
    {
      title: '回传方式',
      dataIndex: 'callbackType',
      width: 100,
      valueEnum: CALLBACK_TYPE,
      fieldProps: {
        options: CALLBACK_TYPE_OPTIONS,
      },
      render: (_, record) => {
        const type = record.callbackType as 1 | 2 | null | undefined;
        const text = type ? CALLBACK_TYPE[type] : '-';
        return <span>{text}</span>;
      },
    },

    { title: '推送状态操作', dataIndex: 'callbacked', hideInTable: true, hideInSearch: true },

    {
      title: '操作',
      width: 100,
      fixed: 'right',
      search: false,
      render: (_, record) => {
        const canPush = record.calcCompleted === 'Y' && record.callbacked === 'N';
        return (
          <Button type="link" size="small" disabled={!canPush} onClick={() => handlePush(record)}>
            推送
          </Button>
        );
      },
    },

    // 时间字段：相邻放在最后几列
    {
      title: '创建时间',
      dataIndex: 'createTimeUnix',
      width: 180,
      search: false,
      render: (_, record) => formatUnixTime(record?.createTimeUnix),
    },
    {
      title: '启动成功时间',
      dataIndex: 'launchSuccessTime',
      width: 180,
      valueType: 'dateTimeRange',
      initialValue: todayRange,
      render: (_, record) => formatUnixTime(record?.launchSuccessTime),
      search: {
        transform: (value) => ({
          launchSuccessTimeStart: value?.[0] ? dayjs(value[0]).unix() : undefined,
          launchSuccessTimeEnd: value?.[1] ? dayjs(value[1]).unix() : undefined,
        }),
      },
    },
    {
      title: '计算完成时间',
      dataIndex: 'calcFinishTime',
      width: 180,
      search: false,
      render: (_, record) => formatUnixTime(record?.calcFinishTime),
    },
    {
      title: '回传时间',
      dataIndex: 'callbackTime',
      width: 180,
      search: false,
      render: (_, record) => formatUnixTime(record?.callbackTime),
    },
  ];

  return (
    <ProTable
      headerTitle="回传列表"
      actionRef={actionRef}
      rowKey="id"
      search={{
        labelWidth: 120,
        defaultCollapsed: false,
      }}
      scroll={{ x: 2000 }}
      rowSelection={{
        selectedRowKeys,
        onChange: (keys) => setSelectedRowKeys(keys),
        getCheckboxProps: (record) => ({
          disabled: !(record.calcCompleted === 'Y' && record.callbacked === 'N'),
        }),
      }}
      tableAlertRender={({ selectedRowKeys }) => (
        <div>
          已选 <a style={{ fontWeight: 600 }}>{selectedRowKeys.length}</a> 项
          <a style={{ marginLeft: 8 }} onClick={() => setSelectedRowKeys([])}>
            取消选择
          </a>
        </div>
      )}
      tableAlertOptionRender={() => (
        <Space>
          <Button type="link" size="small" onClick={handleBatchPush}>
            批量推送
          </Button>
        </Space>
      )}
      request={async (params) => {
        const { current: pageNum, pageSize, ...searchParams } = params;
        const res = await getCallbackList({
          pageNum,
          pageSize,
          ...searchParams,
        });
        return {
          data: res.rows || [],
          total: res.total || 0,
          success: true,
        };
      }}
      columns={columns}
      pagination={{
        pageSize: 50,
        showSizeChanger: true,
        showQuickJumper: true,
      }}
    />
  );
};

export default CallbackList;

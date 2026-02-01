import React, { useRef, useState } from 'react';
import type { Dayjs } from 'dayjs';
import { Button, message, Space, Tooltip } from 'antd';
import { ProTable, ActionType, ProColumns } from '@ant-design/pro-components';
import { getCallbackList } from '@/services/callback';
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

  // 处理推送操作
  const handlePush = () => {
    message.info('本期暂未开放推送功能');
  };

  // 处理批量推送
  const handleBatchPush = () => {
    if (selectedRowKeys.length === 0) {
      message.warning('请至少选择一条记录');
      return;
    }
    message.info('本期暂未开放推送功能');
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
        transform: (value) => ({ minExposureCount: value }),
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
        transform: (value) => ({ minClickCount: value }),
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
        transform: (value) => ({ minMaxEcpmFen: Math.round(value * 100) }),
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
        transform: (value) => ({ minAvgEcpmFen: Math.round(value * 100) }),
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
        transform: (value) => ({ minArpuFen: value }),
      },
      fieldProps: {
        placeholder: '>=',
        precision: 0,
        min: 0,
      },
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
          <Button type="link" size="small" disabled={!canPush} onClick={() => handlePush()}>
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

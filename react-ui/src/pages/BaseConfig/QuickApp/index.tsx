import React, { useRef, useState } from 'react';
import { Button, message, Modal } from 'antd';
import { PlusOutlined, DeleteOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import { ActionType, ProColumns, ProTable, FooterToolbar, PageContainer } from '@ant-design/pro-components';
import dayjs from 'dayjs';

import { getQuickAppList, addQuickApp, updateQuickApp, removeQuickApp } from '@/services/baseconfig/quickapp';
import UpdateForm from './edit';

const formatUnixTime = (ts?: any): string => {
  const n = Number(ts);
  if (!n) {
    return '-';
  }
  return dayjs.unix(n).format('YYYY-MM-DD HH:mm:ss');
};

const handleAdd = async (fields: any) => {
  const hide = message.loading('正在添加');
  try {
    const resp = await addQuickApp({ ...fields });
    hide();
    if (resp.code === 200) {
      message.success('添加成功');
      return true;
    } else {
      message.error(resp.msg || '添加失败');
      return false;
    }
  } catch (error) {
    hide();
    message.error('添加失败请重试！');
    return false;
  }
};

const handleUpdate = async (fields: any) => {
  const hide = message.loading('正在更新');
  try {
    const resp = await updateQuickApp(fields);
    hide();
    if (resp.code === 200) {
      message.success('更新成功');
      return true;
    } else {
      message.error(resp.msg || '更新失败');
      return false;
    }
  } catch (error) {
    hide();
    message.error('更新失败请重试！');
    return false;
  }
};

const handleRemove = async (selectedRows: any[]) => {
  const hide = message.loading('正在删除');
  if (!selectedRows) return true;
  try {
    const resp = await removeQuickApp(selectedRows.map((row) => row.appId).join(','));
    hide();
    if (resp.code === 200) {
      message.success('删除成功，即将刷新');
    } else {
      message.error(resp.msg);
    }
    return true;
  } catch (error) {
    hide();
    message.error('删除失败，请重试');
    return false;
  }
};

const handleRemoveOne = async (row: any) => {
  const hide = message.loading('正在删除');
  try {
    const resp = await removeQuickApp(String(row.appId));
    hide();
    if (resp.code === 200) {
      message.success('删除成功，即将刷新');
    } else {
      message.error(resp.msg);
    }
    return true;
  } catch (error) {
    hide();
    message.error('删除失败，请重试');
    return false;
  }
};

const QuickAppList: React.FC = () => {
  const actionRef = useRef<ActionType>();
  const [modalVisible, setModalVisible] = useState(false);
  const [currentRow, setCurrentRow] = useState<any>();
  const [selectedRows, setSelectedRows] = useState<any[]>([]);

  const columns: ProColumns<any>[] = [
    {
      title: '应用ID',
      dataIndex: 'appId',
      width: 90,
      hideInSearch: true,
    },
    {
      title: '应用名称',
      dataIndex: 'appName',
      ellipsis: true,
    },
    {
      title: '应用包名',
      dataIndex: 'appBundle',
      ellipsis: true,
    },
    {
      title: '包名缩写',
      dataIndex: 'appBundleShort',
      ellipsis: true,
    },
    {
      title: '创建时间',
      dataIndex: 'createTimeUnix',
      width: 180,
      hideInSearch: true,
      render: (_, record) => formatUnixTime(record?.createTimeUnix),
    },
    {
      title: '更新时间',
      dataIndex: 'updateTimeUnix',
      width: 180,
      hideInSearch: true,
      render: (_, record) => formatUnixTime(record?.updateTimeUnix),
    },
    {
      title: '操作',
      valueType: 'option',
      width: 120,
      fixed: 'right',
      render: (_, record) => [
        <Button
          type="link"
          size="small"
          key="edit"
          onClick={() => {
            setCurrentRow(record);
            setModalVisible(true);
          }}
        >
          编辑
        </Button>,
        <Button
          type="link"
          size="small"
          danger
          key="remove"
          onClick={async () => {
            Modal.confirm({
              title: '删除应用',
              icon: <ExclamationCircleOutlined />,
              content: '确认删除该应用？此操作不可恢复。',
              okText: '确认删除',
              cancelText: '取消',
              okType: 'danger',
              onOk: async () => {
                const success = await handleRemoveOne(record);
                if (success) {
                  actionRef.current?.reload();
                }
              },
            });
          }}
        >
          删除
        </Button>,
      ],
    },
  ];

  return (
    <PageContainer>
      <ProTable<any>
        headerTitle="应用列表"
        actionRef={actionRef}
        rowKey="appId"
        search={{ labelWidth: 120 }}
        scroll={{ x: 1100 }}
        toolBarRender={() => [
          <Button
            type="primary"
            key="add"
            onClick={() => {
              setCurrentRow(undefined);
              setModalVisible(true);
            }}
          >
            <PlusOutlined /> 新建
          </Button>,
          <Button
            type="primary"
            key="remove"
            danger
            hidden={selectedRows?.length === 0}
            onClick={async () => {
              Modal.confirm({
                title: '批量删除应用',
                icon: <ExclamationCircleOutlined />,
                content: `确认删除所选 ${selectedRows.length} 个应用？此操作不可恢复。`,
                okText: '确认删除',
                cancelText: '取消',
                okType: 'danger',
                onOk: async () => {
                  const success = await handleRemove(selectedRows);
                  if (success) {
                    setSelectedRows([]);
                    actionRef.current?.reloadAndRest?.();
                  }
                },
              });
            }}
          >
            <DeleteOutlined /> 删除
          </Button>,
        ]}
        request={async (params) => {
          const res = await getQuickAppList({
            pageNum: params.current,
            pageSize: params.pageSize,
            appName: params.appName,
            appBundle: params.appBundle,
            appBundleShort: params.appBundleShort,
          });
          return {
            data: res.rows || [],
            total: res.total || 0,
            success: true,
          };
        }}
        columns={columns}
        rowSelection={{
          onChange: (_, rows) => setSelectedRows(rows),
        }}
        pagination={{
          showSizeChanger: true,
          showQuickJumper: true,
        }}
      />

      {selectedRows?.length > 0 && (
        <FooterToolbar
          extra={
            <div>
              已选择 <a style={{ fontWeight: 600 }}>{selectedRows.length}</a> 项
            </div>
          }
        >
          <Button
            danger
            onClick={async () => {
              Modal.confirm({
                title: '批量删除应用',
                icon: <ExclamationCircleOutlined />,
                content: `确认删除所选 ${selectedRows.length} 个应用？此操作不可恢复。`,
                okText: '确认删除',
                cancelText: '取消',
                okType: 'danger',
                onOk: async () => {
                  const success = await handleRemove(selectedRows);
                  if (success) {
                    setSelectedRows([]);
                    actionRef.current?.reloadAndRest?.();
                  }
                },
              });
            }}
          >
            批量删除
          </Button>
        </FooterToolbar>
      )}

      <UpdateForm
        open={modalVisible}
        values={currentRow || {}}
        onCancel={() => {
          setModalVisible(false);
          setCurrentRow(undefined);
        }}
        onSubmit={async (values: any) => {
          const success = values.appId ? await handleUpdate(values) : await handleAdd(values);
          if (success) {
            setModalVisible(false);
            setCurrentRow(undefined);
            actionRef.current?.reload();
            return true;
          }
          return false;
        }}
      />
    </PageContainer>
  );
};

export default QuickAppList;


import React, { useState, useRef } from 'react';
import { Button, message, Modal, Input } from 'antd';
import { ActionType, PageContainer, ProColumns, ProTable } from '@ant-design/pro-components';
import { PlusOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import { useNavigate } from '@umijs/max';
import { 
  getAdOrderConfigList, 
  removeAdOrderConfig, 
  addAdOrderConfig, 
  updateAdOrderConfig
} from '@/services/adconfig';
import UpdateForm from './edit';

const AdOrderConfigList: React.FC = () => {
  const navigate = useNavigate();
  const [modalVisible, setModalVisible] = useState<boolean>(false);
  const [currentRow, setCurrentRow] = useState<API.AdOrderConfig>();
  const [configName, setConfigName] = useState<string>('');
  const actionRef = useRef<ActionType>();

  /**
   * 添加节点
   */
  const handleAdd = async (fields: API.AdOrderConfig) => {
    const hide = message.loading('正在添加');
    try {
      const resp = await addAdOrderConfig({ ...fields });
      hide();
      if (resp.code === 200) {
        message.success('添加成功');
        return true;
      } else {
        message.error(resp.msg);
        return false;
      }
    } catch (error) {
      hide();
      message.error('添加失败请重试！');
      return false;
    }
  };

  /**
   * 更新节点
   */
  const handleUpdate = async (fields: API.AdOrderConfig) => {
    const hide = message.loading('正在更新');
    try {
      const resp = await updateAdOrderConfig(fields);
      hide();
      if (resp.code === 200) {
        message.success('更新成功');
        return true;
      } else {
        message.error(resp.msg);
        return false;
      }
    } catch (error) {
      hide();
      message.error('更新失败请重试！');
      return false;
    }
  };

  /**
   * 删除单个节点
   */
  const handleRemoveOne = async (selectedRow: API.AdOrderConfig) => {
    const hide = message.loading('正在删除');
    if (!selectedRow || !selectedRow.id) return true;
    try {
      const resp = await removeAdOrderConfig({ ids: String(selectedRow.id) });
      hide();
      if (resp.code === 200) {
        message.success('删除成功，即将刷新');
        return true;
      } else {
        message.error(resp.msg);
        return false;
      }
    } catch (error) {
      hide();
      message.error('删除失败，请重试');
      return false;
    }
  };

  const columns: ProColumns<API.AdOrderConfig>[] = [
    {
      title: '配置ID',
      dataIndex: 'id',
      valueType: 'text',
      width: 100,

    },
    {
      title: '配置名称',
      dataIndex: 'configName',
      valueType: 'text',
      ellipsis: true,
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      valueType: 'dateTime',

      sorter: true,
    },
    {
      title: '更新时间',
      dataIndex: 'updateTime',
      valueType: 'dateTime',

      sorter: true,
    },
    {
      title: '备注',
      dataIndex: 'remark',
      valueType: 'text',

      ellipsis: true,
    },
    {
      title: '操作',
      dataIndex: 'option',
      valueType: 'option',
      render: (_, record) => [
        <Button
          type="link"
          key="detail"
          onClick={() => {
            // 跳转到广告层级列表页面
            navigate(`/material/orderconfig/level/${record.id}`);
          }}
        >
          配置详情
        </Button>,
        <Button
          type="link"
          key="edit"
          onClick={() => {
            setCurrentRow(record);
            setModalVisible(true);
          }}
        >
          变更
        </Button>,
        <Button
          type="link"
          danger
          key="remove"
          onClick={async () => {
            Modal.confirm({
              title: '删除配置',
              icon: <ExclamationCircleOutlined />,
              content: '删除该配置后，此操作不可恢复，请确认是否继续？',
              okText: '确认删除',
              cancelText: '取消',
              okType: 'danger',
              onOk: async () => {
                const success = await handleRemoveOne(record);
                if (success) {
                  if (actionRef.current) {
                    actionRef.current.reload();
                  }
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
      <ProTable<API.AdOrderConfig>
        headerTitle="广告顺序配置"
        actionRef={actionRef}
        rowKey="id"
        search={false}
        toolBarRender={() => [
          <Input.Search
            key="configName"
            placeholder="请输入配置名称"
            allowClear
            value={configName}
            onChange={(e) => {
              setConfigName(e.target.value);
            }}
            onSearch={() => {
              actionRef.current?.reload();
            }}
            style={{ width: 320 }}
          />,
          <Button
            type="primary"
            key="add"
            onClick={() => {
              setCurrentRow(undefined);
              setModalVisible(true);
            }}
          >
            <PlusOutlined /> 新建配置
          </Button>,
        ]}
        request={async (params) => {
          const response = await getAdOrderConfigList({
            pageNum: params.current,
            pageSize: params.pageSize,
            configName: configName,
          });
          return {
            data: response.rows || [],
            success: true,
            total: response.total || 0,
          };
        }}
        columns={columns}
      />
      <UpdateForm
        onSubmit={async (values) => {
          let success = false;
          if (values.id) {
            success = await handleUpdate(values);
          } else {
            success = await handleAdd(values);
          }
          if (success) {
            setModalVisible(false);
            setCurrentRow(undefined);
            if (actionRef.current) {
              actionRef.current.reload();
            }
          }
        }}
        onCancel={() => {
          setModalVisible(false);
          setCurrentRow(undefined);
        }}
        updateModalVisible={modalVisible}
        values={currentRow || {}}
      />
    </PageContainer>
  );
};

export default AdOrderConfigList;


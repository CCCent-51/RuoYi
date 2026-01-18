import React, { useState, useRef } from 'react';
import { Button, message, Modal, Input, Select, Tag } from 'antd';
import { ActionType, PageContainer, ProColumns, ProTable } from '@ant-design/pro-components';
import { PlusOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import { 
  getAdSlotList, 
  removeAdSlot, 
  addAdSlot, 
  updateAdSlot,
  getAdSlot 
} from '@/services/adslot';
import { AdTypeEnum, AdTypeOptions, getAdTypeName } from '@/enums/adType';
import { AdSlotStatusEnum, getAdSlotStatusName } from '@/enums/adSlotStatus';
import { PriceModeOptions, getPriceModeName } from '@/enums/priceMode';
import UpdateForm from './edit';

const AdSlotList: React.FC = () => {
  const [modalVisible, setModalVisible] = useState<boolean>(false);
  const [currentRow, setCurrentRow] = useState<API.AdSlot>();
  const actionRef = useRef<ActionType>();
  const [selectedRows, setSelectedRows] = useState<API.AdSlot[]>([]);

  const columns: ProColumns<API.AdSlot>[] = [
    {
      title: '广告位ID',
      dataIndex: 'adSlotId',
      valueType: 'text',
      width: 150,
      render: (_, record) => record.adSlotId ?? '-',
      renderFormItem: () => {
        return <Input placeholder="请输入广告位ID" />;
      },
    },
    {
      title: '联盟广告位ID',
      dataIndex: 'adnSlotId',
      valueType: 'text',
      width: 200,
      render: (_, record) => record.adnSlotId ?? '-',
      renderFormItem: () => {
        return <Input placeholder="请输入联盟广告位ID" />;
      },
    },
    {
      title: '广告位名称',
      dataIndex: 'slotName',
      valueType: 'text',
      ellipsis: true,
      renderFormItem: () => {
        return <Input placeholder="请输入广告位名称" />;
      },
    },
    {
      title: '广告类型',
      dataIndex: 'adType',
      valueType: 'select',
      valueEnum: AdTypeEnum,
      render: (_, record) => getAdTypeName(record.adType),
      renderFormItem: () => (
        <Select placeholder="请选择广告类型" allowClear>
          {AdTypeOptions.map(option => (
            <Select.Option key={option.value} value={option.value}>
              {option.label}
            </Select.Option>
          ))}
        </Select>
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      valueType: 'select',
      valueEnum: AdSlotStatusEnum,
      render: (_, record) => {
        const statusName = getAdSlotStatusName(record.status);
        const color = record.status === '0' ? 'green' : 'default';
        return <Tag color={color}>{statusName}</Tag>;
      },
    },
    {
      title: '价格模式',
      dataIndex: 'priceMode',
      valueType: 'select',
      render: (_, record) => <span>{getPriceModeName(record.priceMode)}</span>,
      renderFormItem: () => (
        <Select placeholder="请选择价格模式" allowClear>
          {PriceModeOptions.map(option => (
            <Select.Option key={option.value} value={option.value}>
              {option.label}
            </Select.Option>
          ))}
        </Select>
      ),
    },
    {
      title: '广告位底价(元)',
      dataIndex: 'floorPrice',
      valueType: 'money',
      hideInSearch: true,
      render: (_, record) => {
        if (record.floorPrice === null || record.floorPrice === undefined) return '-';
        const num = Number(record.floorPrice);
        return num.toFixed(2);
      },
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      valueType: 'dateTime',
      hideInSearch: true,
      sorter: true,
    },
    {
      title: '更新时间',
      dataIndex: 'updateTime',
      valueType: 'dateTime',
      hideInSearch: true,
      sorter: true,
    },
    {
      title: '操作',
      dataIndex: 'option',
      valueType: 'option',
      render: (_, record) => [
        <Button
          type="link"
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
          danger
          key="remove"
          onClick={async () => {
            Modal.confirm({
              title: '删除广告位',
              icon: <ExclamationCircleOutlined />,
              content: '删除该广告位后，此操作不可恢复，请确认是否继续？',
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
        <Button
          type="link"
          key="copy"
          onClick={() => {
            // 复制逻辑：创建新记录，复制当前记录的所有字段（除了id和adSlotId）
            const copyRecord = { ...record };
            delete copyRecord.id;
            delete copyRecord.adSlotId; // 复制时主键自增，不复制adSlotId
            setCurrentRow(copyRecord);
            setModalVisible(true);
          }}
        >
          复制
        </Button>,
      ],
    },
  ];

  /**
   * 添加节点
   */
  const handleAdd = async (fields: API.AdSlot) => {
    const hide = message.loading('正在添加');
    try {
      const resp = await addAdSlot({ ...fields });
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
  const handleUpdate = async (fields: API.AdSlot) => {
    const hide = message.loading('正在更新');
    try {
      const resp = await updateAdSlot(fields);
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
  const handleRemoveOne = async (selectedRow: API.AdSlot) => {
    const hide = message.loading('正在删除');
    const targetId = selectedRow?.adSlotId ?? selectedRow?.id;
    if (!selectedRow || !targetId) {
      hide();
      return true;
    }
    try {
      const resp = await removeAdSlot({ ids: String(targetId) });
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

  return (
    <PageContainer>
      <ProTable<API.AdSlot>
        headerTitle="广告位管理"
        actionRef={actionRef}
        rowKey="adSlotId"
        search={{
          labelWidth: 120,
        }}
        toolBarRender={() => [
          <Button
            type="primary"
            key="add"
            onClick={() => {
              setCurrentRow(undefined);
              setModalVisible(true);
            }}
          >
            <PlusOutlined /> 新建广告位
          </Button>,
        ]}
        request={async (params) => {
          const response = await getAdSlotList({
            pageNum: params.current,
            pageSize: params.pageSize,
            slotName: params.slotName,
            adnSlotId: params.adnSlotId || params.adSlotId || params.slotId || undefined,
            adType: params.adType,
            status: params.status,
          });
          return {
            data: response.rows || [],
            success: true,
            total: response.total || 0,
          };
        }}
        rowSelection={{
          onChange: (_, selectedRows) => {
            setSelectedRows(selectedRows);
          },
        }}
        columns={columns}
      />
      <UpdateForm
        onSubmit={async (values) => {
          let success = false;
          const isEdit = !!(values.adSlotId || values.id);
          if (isEdit) {
            // 编辑
            success = await handleUpdate(values);
          } else {
            // 新增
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

export default AdSlotList;


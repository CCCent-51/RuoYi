import React, { useState, useRef } from 'react';
import { useIntl, FormattedMessage, useAccess } from '@umijs/max';
import { Button, message, Modal, Select } from 'antd';
import { ActionType, PageContainer, ProColumns, ProTable, FooterToolbar } from '@ant-design/pro-components';
import { PlusOutlined, DeleteOutlined, ExclamationCircleOutlined, EditOutlined } from '@ant-design/icons';
import { 
  getMaterialConfigList, 
  removeMaterialConfig, 
  addMaterialConfig, 
  updateMaterialConfig,
  getMaterialConfig 
} from '@/services/material/config';
import UpdateForm from './edit';
import { parseManufacturerNames, ManufacturerEnum, ManufacturerOptions } from '@/enums/manufacturer';

/**
 * 添加节点
 *
 * @param fields
 */
const handleAdd = async (params: {
  materialConfig: API.MaterialConfig;
  backgroundMaterialIds?: number[];
  popupMaterialIds?: number[];
}) => {
  const hide = message.loading('正在添加');
  try {
    const resp = await addMaterialConfig(params);
    hide();
    if (resp.code === 200) {
      message.success('添加成功');
    } else {
      message.error(resp.msg);
    }
    return true;
  } catch (error) {
    hide();
    message.error('添加失败请重试！');
    return false;
  }
};

/**
 * 更新节点
 *
 * @param fields
 */
const handleUpdate = async (params: {
  materialConfig: API.MaterialConfig;
  backgroundMaterialIds?: number[];
  popupMaterialIds?: number[];
}) => {
  const hide = message.loading('正在更新');
  try {
    const resp = await updateMaterialConfig(params);
    hide();
    if (resp.code === 200) {
      message.success('更新成功');
    } else {
      message.error(resp.msg);
    }
    return true;
  } catch (error) {
    hide();
    message.error('配置失败请重试！');
    return false;
  }
};

/**
 * 删除节点
 *
 * @param selectedRows
 */
const handleRemove = async (selectedRows: API.MaterialConfig[]) => {
  const hide = message.loading('正在删除');
  if (!selectedRows) return true;
  try {
    const resp = await removeMaterialConfig({ ids: selectedRows.map((row) => row.configId).join(',') });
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

const handleRemoveOne = async (selectedRow: API.MaterialConfig) => {
  const hide = message.loading('正在删除');
  if (!selectedRow) return true;
  try {
    const resp = await removeMaterialConfig({ ids: String(selectedRow.configId) });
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

const MaterialConfigList: React.FC = () => {
  const [modalVisible, setModalVisible] = useState<boolean>(false);
  const actionRef = useRef<ActionType>();
  const [currentRow, setCurrentRow] = useState<API.MaterialConfig>();
  const [selectedRows, setSelectedRows] = useState<API.MaterialConfig[]>([]);
  const access = useAccess();

  const columns: ProColumns<API.MaterialConfig>[] = [
    {
      title: '配置ID',
      dataIndex: 'configId',
      valueType: 'text',
      width: 100,
      hideInSearch: true,
    },
    {
      title: '所属包名',
      dataIndex: 'packageName',
      valueType: 'text',
      ellipsis: true,
    },
    {
      title: '包名类型',
      dataIndex: 'packageType',
      valueType: 'select',
      valueEnum: {
        '1': { text: '应用', status: 'Default' },
        '9': { text: '其他', status: 'Processing' },
      },
    },
    {
      title: '厂商',
      dataIndex: 'manufacturer',
      valueType: 'select',
      valueEnum: ManufacturerEnum,
      ellipsis: true,
      render: (_, record) => {
        if (!record.manufacturer) return '-';
        const names = parseManufacturerNames(record.manufacturer);
        return names.length > 0 ? names.join('、') : '-';
      },
      renderFormItem: (_, { type, defaultRender, ...rest }) => {
        if (type === 'form') {
          return null;
        }
        return (
          <Select
            placeholder="请选择厂商"
            allowClear
            mode="multiple"
            options={ManufacturerOptions}
            {...rest}
          />
        );
      },
    },
    {
      title: '渠道',
      dataIndex: 'channel',
      valueType: 'text',
      ellipsis: true,
      hideInSearch: true,
    },
    {
      title: '备注',
      dataIndex: 'remark',
      valueType: 'textarea',
      hideInSearch: true,
      ellipsis: true,
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      valueType: 'dateTime',
      hideInSearch: true,
      sorter: true,
    },
    {
      title: '修改时间',
      dataIndex: 'updateTime',
      valueType: 'dateTime',
      hideInSearch: true,
      sorter: true,
    },
    {
      title: <FormattedMessage id="pages.searchTable.titleOption" defaultMessage="操作" />,
      dataIndex: 'option',
      valueType: 'option',
      width: '180px',
      render: (_, record) => [
        <Button
          type="link"
          size="small"
          key="edit"
          icon={<EditOutlined />}
          onClick={() => {
            // 加载详情
            getMaterialConfig({ configId: record.configId! }).then((resp) => {
              if (resp.code === 200 && resp.data) {
                setCurrentRow(resp.data);
                setModalVisible(true);
              } else {
                message.error(resp.msg || '获取详情失败');
              }
            });
          }}
        >
          变更
        </Button>,
        <Button
          type="link"
          size="small"
          danger
          key="remove"
          icon={<DeleteOutlined />}
          onClick={async () => {
            Modal.confirm({
              title: '是否确认删除',
              icon: <ExclamationCircleOutlined />,
              content: '删除后不可恢复',
              okText: '确认',
              cancelText: '取消',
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
      <ProTable<API.MaterialConfig>
        headerTitle="素材配置列表"
        actionRef={actionRef}
        rowKey="configId"
        search={{
          labelWidth: 120,
        }}
        toolBarRender={() => [
          <Button
            type="primary"
            key="primary"
            onClick={() => {
              setCurrentRow(undefined);
              setModalVisible(true);
            }}
          >
            <PlusOutlined /> <FormattedMessage id="pages.searchTable.new" defaultMessage="新增" />
          </Button>,
          <Button
            type="primary"
            danger
            key="remove"
            disabled={selectedRows?.length === 0}
            onClick={async () => {
              Modal.confirm({
                title: '是否确认删除所选数据?',
                icon: <ExclamationCircleOutlined />,
                content: '删除后不可恢复',
                okText: '确认',
                cancelText: '取消',
                onOk: async () => {
                  const success = await handleRemove(selectedRows);
                  if (success) {
                    setSelectedRows([]);
                    actionRef.current?.reload();
                  }
                },
              });
            }}
          >
            <DeleteOutlined /> 批量删除
          </Button>,
        ]}
        request={async (params, sorter, filter) => {
          // 处理厂商搜索：将选择的厂商代码数组转换为JSON格式字符串
          let manufacturer = params.manufacturer;
          if (manufacturer) {
            if (Array.isArray(manufacturer)) {
              // 如果是数组，转换为JSON数组字符串
              manufacturer = JSON.stringify(manufacturer);
            } else if (typeof manufacturer === 'string') {
              // 如果是字符串，检查是否是JSON格式
              try {
                JSON.parse(manufacturer);
                // 已经是JSON格式，直接使用
              } catch (e) {
                // 不是JSON格式，转换为JSON数组
                manufacturer = JSON.stringify([manufacturer]);
              }
            }
          }
          const response = await getMaterialConfigList({
            pageNum: params.current,
            pageSize: params.pageSize,
            packageType: params.packageType,
            packageName: params.packageName,
            manufacturer: manufacturer,
          });
          return {
            data: response.rows || [],
            success: true,
            total: response.total || 0,
          };
        }}
        columns={columns}
        rowSelection={{
          onChange: (_, selectedRows) => {
            setSelectedRows(selectedRows);
          },
        }}
      />
      {selectedRows?.length > 0 && (
        <FooterToolbar
          extra={
            <div>
              已选择{' '}
              <a style={{ fontWeight: 600 }}>{selectedRows.length}</a>{' '}
              项&nbsp;&nbsp;
            </div>
          }
        >
          <Button
            onClick={async () => {
              Modal.confirm({
                title: '是否确认删除所选数据?',
                icon: <ExclamationCircleOutlined />,
                content: '删除后不可恢复',
                okText: '确认',
                cancelText: '取消',
                onOk: async () => {
                  const success = await handleRemove(selectedRows);
                  if (success) {
                    setSelectedRows([]);
                    actionRef.current?.reload();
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
        onSubmit={async (params) => {
          let success = false;
          if (params.materialConfig.configId) {
            success = await handleUpdate(params);
          } else {
            success = await handleAdd(params);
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
        open={modalVisible}
        values={currentRow || {}}
      />
    </PageContainer>
  );
};

export default MaterialConfigList;


import React, { useState, useRef } from 'react';
import { useIntl, FormattedMessage, useAccess } from '@umijs/max';
import { Button, message, Modal, Image } from 'antd';
import { ActionType, PageContainer, ProColumns, ProTable, FooterToolbar } from '@ant-design/pro-components';
import { PlusOutlined, DeleteOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import { 
  getMaterialPoolList, 
  removeMaterialPool, 
  addMaterialPool, 
  updateMaterialPool,
  getMaterialPool 
} from '@/services/material/pool';
import UpdateForm from './edit';

/**
 * 添加节点
 *
 * @param fields
 */
const handleAdd = async (fields: API.MaterialPool) => {
  const hide = message.loading('正在添加');
  try {
    const resp = await addMaterialPool({ ...fields });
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
const handleUpdate = async (fields: API.MaterialPool) => {
  const hide = message.loading('正在更新');
  try {
    const resp = await updateMaterialPool(fields);
    hide();
    if (resp.code === 200) {
      message.success('更新成功');
    } else {
      message.error(resp.msg);
    }
    return true;
  } catch (error) {
    hide();
    message.error('更新失败请重试！');
    return false;
  }
};

/**
 * 删除节点
 *
 * @param selectedRows
 */
const handleRemove = async (selectedRows: API.MaterialPool[]) => {
  const hide = message.loading('正在删除');
  if (!selectedRows) return true;
  try {
    const resp = await removeMaterialPool({ ids: selectedRows.map((row) => row.materialId).join(',') });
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

const handleRemoveOne = async (selectedRow: API.MaterialPool) => {
  const hide = message.loading('正在删除');
  if (!selectedRow) return true;
  try {
    const params = [selectedRow.materialId!];
    const resp = await removeMaterialPool({ ids: params.join(',') });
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

const MaterialPoolList: React.FC = () => {
  const [modalVisible, setModalVisible] = useState<boolean>(false);
  const [currentRow, setCurrentRow] = useState<API.MaterialPool>();
  const actionRef = useRef<ActionType>();
  const [selectedRows, setSelectedRows] = useState<API.MaterialPool[]>([]);
  const access = useAccess();

  /** 国际化配置 */
  const intl = useIntl();

  // 获取图片URL，如果是相对路径则通过API代理访问
  const getImageUrl = (url?: string) => {
    if (!url) return '';
    if (url.startsWith('http')) {
      return url;
    }
    // 如果是 /profile 开头的路径，需要通过 /api 代理访问
    if (url.startsWith('/profile')) {
      return `/api${url}`;
    }
    return url;
  };

  const columns: ProColumns<API.MaterialPool>[] = [
    {
      title: '素材编号ID',
      dataIndex: 'materialId',
      valueType: 'text',
      width: 100,
      hideInSearch: true,
    },
    {
      title: '标题',
      dataIndex: 'title',
      valueType: 'text',
      ellipsis: true,
    },
    {
      title: '素材类型',
      dataIndex: 'materialType',
      valueType: 'select',
      valueEnum: {
        '0': { text: '背景', status: 'Default' },
        '1': { text: '弹窗', status: 'Processing' },
      },
    },
    {
      title: '素材地址',
      dataIndex: 'materialUrl',
      valueType: 'text',
      hideInSearch: true,
      width: 120,
      render: (_, record) => {
        if (!record.materialUrl) return '-';
        const imageUrl = getImageUrl(record.materialUrl);
        return (
          <Image
            width={80}
            height={80}
            src={imageUrl}
            preview={{
              src: imageUrl,
            }}
            style={{ objectFit: 'cover' }}
          />
        );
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
      title: '修改时间',
      dataIndex: 'updateTime',
      valueType: 'dateTime',
      hideInSearch: true,
      sorter: true,
    },
    {
      title: <FormattedMessage id="pages.searchTable.titleOption" defaultMessage="操作" />,
      dataIndex: 'option',
      width: '120px',
      valueType: 'option',
      render: (_, record) => [
        <Button
          type="link"
          size="small"
          key="edit"
          onClick={() => {
            setModalVisible(true);
            setCurrentRow(record);
          }}
        >
          变更
        </Button>,
        <Button
          type="link"
          size="small"
          danger
          key="remove"
          onClick={async () => {
            Modal.confirm({
              title: '删除素材',
              icon: <ExclamationCircleOutlined />,
              content: '删除该素材后，素材配置中与此素材的关联关系将一并删除，此操作不可恢复，请确认是否继续？',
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
      <div style={{ width: '100%', float: 'right' }}>
        <ProTable<API.MaterialPool>
          headerTitle="素材池列表"
          actionRef={actionRef}
          rowKey="materialId"
          search={{
            labelWidth: 120,
          }}
          toolBarRender={() => [
            <Button
              type="primary"
              key="add"
              onClick={async () => {
                setCurrentRow(undefined);
                setModalVisible(true);
              }}
            >
              <PlusOutlined /> <FormattedMessage id="pages.searchTable.new" defaultMessage="新建" />
            </Button>,
            <Button
              type="primary"
              key="remove"
              danger
              hidden={selectedRows?.length === 0}
              onClick={async () => {
                Modal.confirm({
                  title: '批量删除素材',
                  icon: <ExclamationCircleOutlined />,
                  content: `删除所选 ${selectedRows.length} 个素材后，素材配置中与这些素材的关联关系将一并删除，此操作不可恢复，请确认是否继续？`,
                  okText: '确认删除',
                  cancelText: '取消',
                  okType: 'danger',
                  async onOk() {
                    const success = await handleRemove(selectedRows);
                    if (success) {
                      setSelectedRows([]);
                      actionRef.current?.reloadAndRest?.();
                    }
                  },
                  onCancel() {},
                });
              }}
            >
              <DeleteOutlined />
              <FormattedMessage id="pages.searchTable.delete" defaultMessage="删除" />
            </Button>,
          ]}
          request={async (params) => {
            const response = await getMaterialPoolList({
              pageNum: params.current,
              pageSize: params.pageSize,
              title: params.title,
              materialType: params.materialType,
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
      </div>
      {selectedRows?.length > 0 && (
        <FooterToolbar
          extra={
            <div>
              <FormattedMessage id="pages.searchTable.chosen" defaultMessage="已选择" />
              <a style={{ fontWeight: 600 }}>{selectedRows.length}</a>
              <FormattedMessage id="pages.searchTable.item" defaultMessage="项" />
            </div>
          }
        >
          <Button
            key="remove"
            danger
            onClick={async () => {
              Modal.confirm({
                title: '批量删除素材',
                icon: <ExclamationCircleOutlined />,
                content: `删除所选 ${selectedRows.length} 个素材后，素材配置中与这些素材的关联关系将一并删除，此操作不可恢复，请确认是否继续？`,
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
            <FormattedMessage id="pages.searchTable.batchDeletion" defaultMessage="批量删除" />
          </Button>
        </FooterToolbar>
      )}
      <UpdateForm
        onSubmit={async (values: API.MaterialPool) => {
          let success = false;
          if (values.materialId) {
            success = await handleUpdate({ ...values } as API.MaterialPool);
          } else {
            success = await handleAdd({ ...values } as API.MaterialPool);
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

export default MaterialPoolList;


import React, { useState, useRef, useEffect } from 'react';
import { Button, message, Modal, Tooltip } from 'antd';
import { ActionType, PageContainer, ProColumns, ProTable } from '@ant-design/pro-components';
import { PlusOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import { useParams } from '@umijs/max';
import { 
  getAdLevelListByConfigId, 
  removeAdLevel, 
  addAdLevel, 
  updateAdLevel
} from '@/services/adconfig/level';
import { getAdSlotList } from '@/services/adslot';
import { getSlotTypeName } from '@/enums/slotType';
import UpdateForm from './edit';
import { getAdOrderConfig } from '@/services/adconfig';

const AdLevelList: React.FC = () => {
  const params = useParams();
  const configId = params.id ? Number(params.id) : 0;
  const [modalVisible, setModalVisible] = useState<boolean>(false);
  const [currentRow, setCurrentRow] = useState<API.AdLevel>();
  const actionRef = useRef<ActionType>();
  const [adSlotIdsDisplayMap, setAdSlotIdsDisplayMap] = useState<Record<number, string>>({});
  const [appId, setAppId] = useState<number>();

  useEffect(() => {
    if (configId && configId !== 0) {
      getAdOrderConfig({ id: configId }).then((res) => {
        if (res.code === 200 && res.data) {
          setAppId(res.data.appId);
        }
      });
    }
  }, [configId]);

  /**
   * 格式化广告位ID与名称显示
   * adSlotIds存储的是adSlotId（系统内部ID），需要通过列表接口查询
   */
  const formatAdSlotIdsDisplay = async (adSlotIds?: string): Promise<string> => {
    if (!adSlotIds) return '-';
    const ids = adSlotIds.split(',').filter(id => id.trim());
    const displays: string[] = [];
    
    try {
      // 批量精确查询指定的 adSlotId 列表，避免拉取所有广告位
      const allSlots: Record<number, API.AdSlot> = {};
      const resp = await getAdSlotList({ pageNum: 1, pageSize: ids.length, adSlotIds: ids.join(',') });
      if (resp.code === 200 && resp.rows) {
        resp.rows.forEach(slot => {
          if (slot.adSlotId) {
            allSlots[slot.adSlotId] = slot;
          }
        });
      }

      // 根据adSlotId匹配并格式化显示（显示 adSlotId【slotName】）
      for (const id of ids) {
        const adSlotIdNum = Number(id.trim());
        if (!isNaN(adSlotIdNum) && allSlots[adSlotIdNum]) {
          const slot = allSlots[adSlotIdNum];
          displays.push(`${slot.adSlotId}【${slot.slotName}】`);
        } else {
          displays.push(id.trim());
        }
      }
    } catch (error) {
      // 如果查询失败，直接显示原始ID
      ids.forEach(id => displays.push(id.trim()));
    }
    
    return displays.join(', ');
  };

  /**
   * 添加节点
   */
  const handleAdd = async (fields: API.AdLevel) => {
    const hide = message.loading('正在添加');
    try {
      const resp = await addAdLevel({ ...fields });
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
  const handleUpdate = async (fields: API.AdLevel) => {
    const hide = message.loading('正在更新');
    try {
      const resp = await updateAdLevel(fields);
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
  const handleRemoveOne = async (selectedRow: API.AdLevel) => {
    const hide = message.loading('正在删除');
    if (!selectedRow || !selectedRow.id) return true;
    try {
      const resp = await removeAdLevel({ ids: String(selectedRow.id) });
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

  const columns: ProColumns<API.AdLevel>[] = [
    {
      title: 'ID',
      dataIndex: 'id',
      valueType: 'text',
      width: 80,
    },
    {
      title: '代码位类型',
      dataIndex: 'slotType',
      valueType: 'select',
      render: (_, record) => getSlotTypeName(record.slotType),
    },
    {
      title: '代码位价格',
      dataIndex: 'slotPrice',
      valueType: 'digit',
      render: (_, record) => {
        return record.slotPrice?.toFixed(2) || '0.00';
      },
    },
    {
      title: '代码位层级',
      dataIndex: 'levelOrder',
      valueType: 'digit',
    },
    {
      title: '广告位ID与名称',
      dataIndex: 'adSlotIds',
      valueType: 'text',
      ellipsis: true,
      render: (_, record) => {
        const displayText = adSlotIdsDisplayMap[record.id!] || record.adSlotIds || '-';
        return (
          <Tooltip title={displayText}>
            <span>{displayText}</span>
          </Tooltip>
        );
      },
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
              title: '删除层级',
              icon: <ExclamationCircleOutlined />,
              content: '删除该层级后，此操作不可恢复，请确认是否继续？',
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
    <PageContainer
      title="广告层级列表"
      onBack={() => window.history.back()}
    >
      <ProTable<API.AdLevel>
        headerTitle={`配置ID: ${configId} 的层级列表`}
        actionRef={actionRef}
        rowKey="id"
        search={false}
        toolBarRender={() => [
          <Button
            type="primary"
            key="add"
            onClick={() => {
              setCurrentRow({ configId } as API.AdLevel);
              setModalVisible(true);
            }}
          >
            <PlusOutlined /> 新增层级
          </Button>,
        ]}
        request={async () => {
          const response = await getAdLevelListByConfigId({ configId });
          if (response.code === 200) {
            // 处理代码位ID与名称的展示
            const levels = response.data || [];
            const displayMap: Record<number, string> = {};
            
            // 异步处理所有层级的slotIds显示
            await Promise.all(
              levels.map(async (level) => {
                if (level.id && level.adSlotIds) {
                  const display = await formatAdSlotIdsDisplay(level.adSlotIds);
                  displayMap[level.id] = display;
                }
              })
            );
            
            setAdSlotIdsDisplayMap(displayMap);
            
            return {
              data: levels,
              success: true,
              total: levels.length,
            };
          }
          return {
            data: [],
            success: false,
            total: 0,
          };
        }}
        columns={columns}
      />
      <UpdateForm
        configId={configId}
        appId={appId}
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

export default AdLevelList;


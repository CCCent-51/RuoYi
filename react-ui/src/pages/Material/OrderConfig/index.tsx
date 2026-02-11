import React, { useState, useRef, useEffect } from 'react';
import { Button, message, Modal, Input, Layout, Menu, Spin, Tooltip, Divider } from 'antd';
import { ActionType, PageContainer, ProColumns, ProTable } from '@ant-design/pro-components';
import { PlusOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import { useNavigate, useSearchParams } from '@umijs/max';
import { 
  getAdOrderConfigList, 
  removeAdOrderConfig, 
  addAdOrderConfig, 
  updateAdOrderConfig
} from '@/services/adconfig';
import { 
  getAdMatchStrategyList, 
  removeAdMatchStrategy 
} from '@/services/adconfig/matchStrategy';
import { getQuickAppList } from '@/services/baseconfig/quickapp';
import { 
  AdMatchStrategyFieldNameLabelMap, 
  AdMatchStrategyMatchTypeLabelMap 
} from '@/enums/adMatchStrategy';
import UpdateForm from './edit';
import MatchStrategyUpdateForm from './MatchStrategy/edit';

const { Sider, Content } = Layout;

const AdOrderConfigList: React.FC = () => {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const urlAppId = searchParams.get('appId');
  
  const [modalVisible, setModalVisible] = useState<boolean>(false);
  const [currentRow, setCurrentRow] = useState<API.AdOrderConfig>();
  const [configName, setConfigName] = useState<string>('');
  const actionRef = useRef<ActionType>();

  // 匹配策略相关状态
  const [strategyModalVisible, setStrategyModalVisible] = useState<boolean>(false);
  const [currentStrategy, setCurrentStrategy] = useState<API.AdMatchStrategyConfig>();
  const strategyActionRef = useRef<ActionType>();

  const [appList, setAppList] = useState<API.QuickApp[]>([]);
  const [activeAppId, setActiveAppId] = useState<number | undefined>(urlAppId ? Number(urlAppId) : undefined);
  const [appLoading, setAppLoading] = useState<boolean>(true);

  /**
   * 获取快应用列表并初始化选中项
   */
  const loadQuickApps = async () => {
    setAppLoading(true);
    try {
      const resp = await getQuickAppList({ pageNum: 1, pageSize: 50 });
      if (resp.code === 200 && resp.rows && resp.rows.length > 0) {
        const sortedApps = resp.rows.sort((a, b) => (a.appId || 0) - (b.appId || 0));
        setAppList(sortedApps);
        // 如果 URL 没带 appId，默认选中第一个
        if (!activeAppId) {
          const firstAppId = sortedApps[0].appId;
          setActiveAppId(firstAppId);
          setSearchParams({ appId: String(firstAppId) });
        }
      } else {
        message.warning('暂无有效的快应用数据');
      }
    } catch (error) {
      message.error('获取快应用列表失败');
    } finally {
      setAppLoading(false);
    }
  };

  useEffect(() => {
    loadQuickApps();
  }, []);

  useEffect(() => {
    if (activeAppId) {
      actionRef.current?.reload();
      strategyActionRef.current?.reload();
    }
  }, [activeAppId]);

  /**
   * 添加节点
   */
  const handleAdd = async (fields: API.AdOrderConfig) => {
    const hide = message.loading('正在添加');
    try {
      const resp = await addAdOrderConfig({ ...fields, appId: activeAppId });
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
      title: '应用ID',
      dataIndex: 'appId',
      valueType: 'text',
      width: 100,
    },
    {
      title: '配置名称',
      dataIndex: 'configName',
      valueType: 'text',
      width: 200,
      ellipsis: true,
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      valueType: 'dateTime',
      width: 180,
      sorter: true,
    },
    {
      title: '更新时间',
      dataIndex: 'updateTime',
      valueType: 'dateTime',
      width: 180,
      sorter: true,
    },
    {
      title: '备注',
      dataIndex: 'remark',
      valueType: 'text',
      width: 200,
      ellipsis: true,
      render: (text) => {
        const value = (text as string) || '-';
        return (
          <Tooltip title={value}>
            <span
              style={{
                display: 'inline-block',
                maxWidth: 180,
                overflow: 'hidden',
                whiteSpace: 'nowrap',
                textOverflow: 'ellipsis',
                verticalAlign: 'bottom',
              }}
            >
              {value}
            </span>
          </Tooltip>
        );
      },
    },
    {
      title: '操作',
      dataIndex: 'option',
      valueType: 'option',
      width: 200,
      fixed: 'right',
      render: (_, record) => [
        <Button
          type="link"
          key="detail"
          style={{ padding: '0 4px' }}
          onClick={() => {
            // 跳转到广告层级列表页面
            navigate(`/material/orderconfig/level/${record.id}?appId=${activeAppId}`);
          }}
        >
          配置详情
        </Button>,
        <Button
          type="link"
          key="edit"
          style={{ padding: '0 4px' }}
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
          style={{ padding: '0 4px' }}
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

  const strategyColumns: ProColumns<API.AdMatchStrategyConfig>[] = [
    {
      title: '策略ID',
      dataIndex: 'strategyId',
      width: 100,
    },
    {
      title: '关联配置',
      dataIndex: 'configName',
      ellipsis: true,
      render: (text, record) => (
        <Tooltip title={`配置ID: ${record.configId}`}>
          {text || '-'}
        </Tooltip>
      ),
    },
    {
      title: '序号',
      dataIndex: 'sequence',
      width: 80,
    },
    {
      title: '匹配条件',
      dataIndex: 'matchCondition',
      render: (text) => {
        try {
          const conditions = JSON.parse(text as string);
          return (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
              {conditions.map((item: any, index: number) => (
                <div key={index} style={{ fontSize: '12px' }}>
                  <span style={{ color: '#1890ff', fontWeight: 'bold' }}>
                    【{AdMatchStrategyFieldNameLabelMap[item.fieldName] || item.fieldName}
                  </span>
                  <span style={{ color: '#fa8c16', margin: '0 4px' }}>
                    {AdMatchStrategyMatchTypeLabelMap[item.matchType] || item.matchType}
                  </span>
                  <span style={{ color: '#52c41a' }}>{item.matchValue}】</span>
                </div>
              ))}
            </div>
          );
        } catch (e) {
          return text;
        }
      },
    },
    {
      title: '操作',
      valueType: 'option',
      width: 120,
      fixed: 'right',
      render: (_, record) => [
        <Button
          type="link"
          key="edit"
          style={{ padding: '0 4px' }}
          onClick={() => {
            setCurrentStrategy(record);
            setStrategyModalVisible(true);
          }}
        >
          变更
        </Button>,
        <Button
          type="link"
          danger
          key="remove"
          style={{ padding: '0 4px' }}
          onClick={() => {
            Modal.confirm({
              title: '删除策略',
              icon: <ExclamationCircleOutlined />,
              content: '确认删除该匹配策略吗？',
              okText: '确认删除',
              cancelText: '取消',
              okType: 'danger',
              onOk: async () => {
                const resp = await removeAdMatchStrategy({ ids: String(record.strategyId) });
                if (resp.code === 200) {
                  message.success('删除成功');
                  strategyActionRef.current?.reload();
                } else {
                  message.error(resp.msg);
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

  const activeApp = appList.find((a) => a.appId === activeAppId);

  return (
    <PageContainer>
      <Layout style={{ background: '#fff' }}>
        <Sider width={180} style={{ background: '#fff', borderRight: '1px solid #f0f0f0' }}>
          <div style={{ padding: '12px 16px', fontWeight: 500 }}>应用</div>
          <Spin spinning={appLoading}>
            <Menu
              mode="inline"
              selectedKeys={activeAppId ? [String(activeAppId)] : []}
              style={{ borderRight: 0 }}
              items={appList.map((app) => ({
                key: String(app.appId),
                label: (
                  <Tooltip title={`${app.appName || '-'}（${app.appId}）`} placement="right">
                    <div style={{ 
                      overflow: 'hidden', 
                      textOverflow: 'ellipsis', 
                      whiteSpace: 'nowrap' 
                    }}>
                      {`${app.appName || '-'}（${app.appId}）`}
                    </div>
                  </Tooltip>
                ),
              }))}
              onClick={(e) => {
                const nextAppId = Number(e.key);
                setActiveAppId(nextAppId);
                setSearchParams({ appId: e.key });
                setConfigName('');
                actionRef.current?.reload();
                strategyActionRef.current?.reload();
              }}
            />
          </Spin>
        </Sider>

        <Content style={{ paddingLeft: 16 }}>
          <div style={{ marginBottom: 12 }}>
            <ProTable<API.AdOrderConfig>
              headerTitle="广告顺序配置"
              size="small"
              actionRef={actionRef}
              rowKey="id"
              search={false}
              pagination={{ defaultPageSize: 10 }}
              scroll={{ x: 'max-content' }}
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
                  style={{ width: 240 }}
                />,
                <Button
                  type="primary"
                  key="add"
                  disabled={!activeAppId}
                  onClick={() => {
                    setCurrentRow(undefined);
                    setModalVisible(true);
                  }}
                >
                  <PlusOutlined /> 新建配置
                </Button>,
              ]}
              request={async (params) => {
                if (!activeAppId) {
                  return { data: [], success: true, total: 0 };
                }
                const response = await getAdOrderConfigList({
                  pageNum: params.current,
                  pageSize: params.pageSize,
                  configName: configName,
                  appId: activeAppId,
                });
                return {
                  data: response.rows || [],
                  success: true,
                  total: response.total || 0,
                };
              }}
              columns={columns}
            />
          </div>

          <Divider style={{ margin: '8px 0' }} />

          <div style={{ marginBottom: 12 }}>
            <ProTable<API.AdMatchStrategyConfig>
              headerTitle="匹配策略"
              actionRef={strategyActionRef}
              rowKey="strategyId"
              search={false}
              pagination={{ defaultPageSize: 10 }}
              scroll={{ x: 'max-content' }}
              toolBarRender={() => [
                <Button
                  type="primary"
                  key="addStrategy"
                  disabled={!activeAppId}
                  onClick={() => {
                    setCurrentStrategy(undefined);
                    setStrategyModalVisible(true);
                  }}
                >
                  <PlusOutlined /> 新建策略
                </Button>,
              ]}
              request={async (params) => {
                if (!activeAppId) {
                  return { data: [], success: true, total: 0 };
                }
                const response = await getAdMatchStrategyList({
                  pageNum: params.current,
                  pageSize: params.pageSize,
                  appId: activeAppId,
                });
                return {
                  data: response.rows || [],
                  success: true,
                  total: response.total || 0,
                };
              }}
              columns={strategyColumns}
            />
          </div>

          <UpdateForm
            activeApp={activeApp}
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

          <MatchStrategyUpdateForm
            activeApp={activeApp}
            activeAppId={activeAppId}
            updateModalVisible={strategyModalVisible}
            values={currentStrategy || {}}
            onOk={() => {
              setStrategyModalVisible(false);
              setCurrentStrategy(undefined);
              strategyActionRef.current?.reload();
            }}
            onCancel={() => {
              setStrategyModalVisible(false);
              setCurrentStrategy(undefined);
            }}
          />
        </Content>
      </Layout>
    </PageContainer>
  );
};

export default AdOrderConfigList;


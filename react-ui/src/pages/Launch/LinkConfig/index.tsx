import React, { useState, useRef } from 'react';
import { Button, message, Modal, Form, Input, InputNumber } from 'antd';
import dayjs from 'dayjs';
import { ActionType, PageContainer, ProColumns, ProTable } from '@ant-design/pro-components';
import { PlusOutlined, DeleteOutlined, EditOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import { getLinkConfigList, getLinkConfig, addLinkConfig, updateLinkConfig, removeLinkConfig } from '@/services/launch';

const yuanToFen = (yuan: any): number => {
  if (yuan === undefined || yuan === null || yuan === '') return 0;
  const n = Number(yuan);
  if (Number.isNaN(n)) return 0;
  return Math.round(n * 100);
};

const fenToYuan = (fen: any): number => {
  if (fen === undefined || fen === null || fen === '') return 0;
  const n = Number(fen);
  if (Number.isNaN(n)) return 0;
  return Number((n / 100).toFixed(2));
};

const handleAdd = async (values: any) => {
  const hide = message.loading('正在添加');
  try {
    // ensure numeric fields and serialize conditionContent to JSON string
    const payload = { ...values };
    if (payload.ratio) payload.ratio = parseInt(payload.ratio, 10);
    if (Array.isArray(payload.conditionContent)) {
      payload.conditionContent = JSON.stringify(
        payload.conditionContent.map((item: any) => ({
          ...item,
          maxEcpm: yuanToFen(item?.maxEcpm),
          avgEcpm: yuanToFen(item?.avgEcpm),
        })),
      );
    }
    const resp = await addLinkConfig({ linkConfig: payload });
    hide();
    if (resp.code === 200) {
      message.success('添加成功');
      return true;
    }
    message.error(resp.msg || '添加失败');
    return false;
  } catch (e) {
    hide();
    message.error('添加失败');
    return false;
  }
};

const handleUpdate = async (values: any) => {
  const hide = message.loading('正在更新');
  try {
    const payload = { ...values };
    if (payload.ratio) payload.ratio = parseInt(payload.ratio, 10);
    if (Array.isArray(payload.conditionContent)) {
      payload.conditionContent = JSON.stringify(
        payload.conditionContent.map((item: any) => ({
          ...item,
          maxEcpm: yuanToFen(item?.maxEcpm),
          avgEcpm: yuanToFen(item?.avgEcpm),
        })),
      );
    }
    const resp = await updateLinkConfig({ linkConfig: payload });
    hide();
    if (resp.code === 200) {
      message.success('更新成功');
      return true;
    }
    message.error(resp.msg || '更新失败');
    return false;
  } catch (e) {
    hide();
    message.error('更新失败');
    return false;
  }
};

const handleRemove = async (ids: string) => {
  const hide = message.loading('正在删除');
  try {
    const resp = await removeLinkConfig({ ids });
    hide();
    if (resp.code === 200) {
      message.success('删除成功');
      return true;
    }
    message.error(resp.msg || '删除失败');
    return false;
  } catch (e) {
    hide();
    message.error('删除失败');
    return false;
  }
};

const LinkConfigList: React.FC = () => {
  const [modalVisible, setModalVisible] = useState(false);
  const [form] = Form.useForm();
  const actionRef = useRef<ActionType>();
  const [editingId, setEditingId] = useState<number | undefined>();

  const columns: ProColumns<any>[] = [
    { title: '配置ID', dataIndex: 'linkConfigId', width: 120, hideInTable: false },
    { title: '标题', dataIndex: 'title' },
    { title: '比例', dataIndex: 'ratio', width: 100, hideInSearch: true },
    { title: '屏蔽包名', dataIndex: 'packageFilter', hideInSearch: true },
    {
      title: '创建时间',
      dataIndex: 'createTimeUnix',
      width: 180,
      render: (_, record) => {
        const ts = record.createTimeUnix || record.createTime;
        return ts ? dayjs.unix(ts).format('YYYY-MM-DD HH:mm:ss') : '-';
      },
      hideInSearch: true,
    },
    {
      title: '更新时间',
      dataIndex: 'updateTimeUnix',
      width: 180,
      render: (_, record) => {
        const ts = record.updateTimeUnix || record.updateTime;
        return ts ? dayjs.unix(ts).format('YYYY-MM-DD HH:mm:ss') : '-';
      },
      hideInSearch: true,
    },
    {
      title: '操作',
      valueType: 'option',
      width: 160,
      render: (_, record) => [
        <Button
          key="edit"
          type="link"
          onClick={async () => {
            const resp = await getLinkConfig({ linkConfigId: record.linkConfigId });
            if (resp.code === 200) {
              const data = resp.data || {};
              if (data.conditionContent && typeof data.conditionContent === 'string') {
                try {
                  const arr = JSON.parse(data.conditionContent);
                  data.conditionContent = Array.isArray(arr)
                    ? arr.map((item: any) => ({
                        ...item,
                        maxEcpm: fenToYuan(item?.maxEcpm),
                        avgEcpm: fenToYuan(item?.avgEcpm),
                      }))
                    : [];
                } catch (e) {
                  data.conditionContent = [];
                }
              }
              form.setFieldsValue(data);
              setEditingId(record.linkConfigId);
              setModalVisible(true);
            } else {
              message.error(resp.msg || '获取详情失败');
            }
          }}
        >
          <EditOutlined /> 编辑
        </Button>,
        <Button
          key="remove"
          danger
          type="link"
          onClick={() => {
            Modal.confirm({
              title: '是否确认删除',
              icon: <ExclamationCircleOutlined />,
              onOk: async () => {
                const ok = await handleRemove(String(record.linkConfigId));
                if (ok) actionRef.current?.reload();
              },
            });
          }}
        >
          <DeleteOutlined /> 删除
        </Button>,
      ],
    },
  ];

  return (
    <PageContainer>
      <ProTable
        headerTitle="链接配置列表"
        actionRef={actionRef}
        rowKey="linkConfigId"
        search={{ labelWidth: 120 }}
        request={async (params: any) => {
          const resp = await getLinkConfigList({
            pageNum: params.current,
            pageSize: params.pageSize,
            title: params.title,
            linkConfigId: params.linkConfigId,
          });
          return { data: resp.rows || [], success: true, total: resp.total || 0 };
        }}
        columns={columns}
        toolBarRender={() => [
          <Button
            key="add"
            type="primary"
            onClick={() => {
              form.resetFields();
              // 默认初始化3组配置
              form.setFieldsValue({
                conditionContent: [
                  { exposure: 0, click: 0, maxEcpm: 0.0, avgEcpm: 0.0, arpu: 0 },
                  { exposure: 0, click: 0, maxEcpm: 0.0, avgEcpm: 0.0, arpu: 0 },
                  { exposure: 0, click: 0, maxEcpm: 0.0, avgEcpm: 0.0, arpu: 0 },
                ],
              });
              setEditingId(undefined);
              setModalVisible(true);
            }}
          >
            <PlusOutlined /> 新增
          </Button>,
        ]}
      />

      <Modal
        title={editingId ? '编辑链接配置' : '新增链接配置'}
        width={1000}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        onOk={async () => {
          const values = await form.validateFields();
          if (editingId) {
            values.linkConfigId = editingId;
            const ok = await handleUpdate(values);
            if (ok) {
              setModalVisible(false);
              actionRef.current?.reload();
            }
          } else {
            const ok = await handleAdd(values);
            if (ok) {
              setModalVisible(false);
              actionRef.current?.reload();
            }
          }
        }}
      >
        <Form form={form} layout="vertical">
          <Form.Item name="title" label="标题" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="ratio" label="比例" rules={[{ required: true }]}>
            <InputNumber style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="packageFilter"
            label="屏蔽包名"
            rules={[
              {
                validator: async (_, value) => {
                  if (!value) return Promise.resolve();
                  // 禁止中文逗号或任意空白字符（包括空格、制表符、换行）
                  if (value.includes('，') || /\s/.test(value)) {
                    return Promise.reject(new Error('包名之间请用英文逗号分隔，不能含中文逗号或空白字符'));
                  }
                  // 允许英文逗号作为分隔符
                  const parts = value.split(',').map((p: string) => p.trim()).filter(Boolean);
                  if (parts.length === 0) return Promise.resolve();
                  for (const p of parts) {
                    if (!/^[A-Za-z0-9_.]+$/.test(p)) {
                      return Promise.reject(new Error('包名格式不合法，只允许字母数字下划线和点号'));
                    }
                  }
                  return Promise.resolve();
                },
              },
            ]}
          >
            <Input.TextArea rows={3} />
          </Form.Item>

          <Form.Item label="配置条件内容" labelAlign="left">
            <div style={{ display: 'flex', gap: 8, marginBottom: 8, paddingLeft: 8 }}>
              <div style={{ width: 120, textAlign: 'center', fontWeight: 600 }}>曝光数</div>
              <div style={{ width: 120, textAlign: 'center', fontWeight: 600 }}>点击数</div>
              <div style={{ width: 120, textAlign: 'center', fontWeight: 600 }}>最高eCPM(元)</div>
              <div style={{ width: 120, textAlign: 'center', fontWeight: 600 }}>平均eCPM(元)</div>
              <div style={{ width: 120, textAlign: 'center', fontWeight: 600 }}>ARPU(分)</div>
              <div style={{ flex: 1 }} />
            </div>
            <Form.List
              name="conditionContent"
              rules={[
                {
                  validator: async (_, names) => {
                    if (!names || names.length < 1) {
                      return Promise.reject(new Error('至少需要一组配置'));
                    }
                  },
                },
              ]}
            >
              {(fields, { add, remove }, { errors }) => (
                <div>
                  {fields.map((field) => (
                    <div
                      key={String(field.key)}
                      style={{
                        display: 'flex',
                        gap: 8,
                        marginBottom: 0,
                        padding: 6,
                        border: '1px dashed #e8e8e8',
                        borderRadius: 4,
                        alignItems: 'center',
                      }}
                    >
                      <Form.Item
                        {...field}
                        name={[field.name, 'exposure']}
                        fieldKey={[field.fieldKey as any, 'exposure']}
                        rules={[
                          { required: true, message: '请输入曝光数' },
                          {
                            validator: async (_, value) => {
                              // let required rule handle empty values
                              if (value === undefined || value === null) {
                                return Promise.resolve();
                              }
                              if (!Number.isInteger(value)) {
                                return Promise.reject(new Error('只能输入整数'));
                              }
                              return Promise.resolve();
                            },
                          },
                        ]}
                        style={{ width: 120, marginBottom: 0 }}
                      >
                        <InputNumber style={{ width: '100%' }} step={1} />
                      </Form.Item>
                      <Form.Item
                        {...field}
                        name={[field.name, 'click']}
                        fieldKey={[field.fieldKey as any, 'click']}
                        rules={[
                          { required: true, message: '请输入点击数' },
                          {
                            validator: async (_, value) => {
                              if (value === undefined || value === null) {
                                return Promise.resolve();
                              }
                              if (!Number.isInteger(value)) {
                                return Promise.reject(new Error('只能输入整数'));
                              }
                              return Promise.resolve();
                            },
                          },
                        ]}
                        style={{ width: 120, marginBottom: 0 }}
                      >
                        <InputNumber style={{ width: '100%' }} step={1} />
                      </Form.Item>
                      <Form.Item
                        {...field}
                        name={[field.name, 'maxEcpm']}
                        fieldKey={[field.fieldKey as any, 'maxEcpm']}
                        rules={[
                          { required: true, message: '请输入最高eCPM(元)' },
                          {
                            validator: async (_, value) => {
                              if (value === undefined || value === null) {
                                return Promise.resolve();
                              }
                              const n = Number(value);
                              if (Number.isNaN(n)) {
                                return Promise.reject(new Error('请输入数字'));
                              }
                              if (n < 0) {
                                return Promise.reject(new Error('不能小于0'));
                              }
                              // 避免浮点误差导致误判：把输入换算到“分”后看是否为整数
                              const fen = n * 100;
                              if (Math.abs(fen - Math.round(fen)) > 1e-6) {
                                return Promise.reject(new Error('最多支持2位小数'));
                              }
                              return Promise.resolve();
                            },
                          },
                        ]}
                        style={{ width: 120, marginBottom: 0 }}
                      >
                        <InputNumber style={{ width: '100%' }} step={0.01} precision={2} />
                      </Form.Item>
                      <Form.Item
                        {...field}
                        name={[field.name, 'avgEcpm']}
                        fieldKey={[field.fieldKey as any, 'avgEcpm']}
                        rules={[
                          { required: true, message: '请输入平均eCPM(元)' },
                          {
                            validator: async (_, value) => {
                              if (value === undefined || value === null) {
                                return Promise.resolve();
                              }
                              const n = Number(value);
                              if (Number.isNaN(n)) {
                                return Promise.reject(new Error('请输入数字'));
                              }
                              if (n < 0) {
                                return Promise.reject(new Error('不能小于0'));
                              }
                              // 避免浮点误差导致误判：把输入换算到“分”后看是否为整数
                              const fen = n * 100;
                              if (Math.abs(fen - Math.round(fen)) > 1e-6) {
                                return Promise.reject(new Error('最多支持2位小数'));
                              }
                              return Promise.resolve();
                            },
                          },
                        ]}
                        style={{ width: 120, marginBottom: 0 }}
                      >
                        <InputNumber style={{ width: '100%' }} step={0.01} precision={2} />
                      </Form.Item>
                      <Form.Item
                        {...field}
                        name={[field.name, 'arpu']}
                        fieldKey={[field.fieldKey as any, 'arpu']}
                        rules={[
                          { required: true, message: '请输入ARPU(分)' },
                          {
                            validator: async (_, value) => {
                              if (value === undefined || value === null) {
                                return Promise.resolve();
                              }
                              if (!Number.isInteger(value)) {
                                return Promise.reject(new Error('只能输入整数'));
                              }
                              return Promise.resolve();
                            },
                          },
                        ]}
                        style={{ width: 120, marginBottom: 0 }}
                      >
                        <InputNumber style={{ width: '100%' }} step={1} />
                      </Form.Item>
                      <Button danger style={{ alignSelf: 'center' }} onClick={() => remove(field.name)}>
                        -
                      </Button>
                    </div>
                  ))}
                  <Form.Item>
                    <Button type="dashed" onClick={() => add()} style={{ width: '100%' }}>
                      + 新增一组配置
                    </Button>
                    <Form.ErrorList errors={errors} />
                  </Form.Item>
                </div>
              )}
            </Form.List>
          </Form.Item>

          <Form.Item name="remark" label="备注">
            <Input.TextArea rows={2} />
          </Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
};

export default LinkConfigList;



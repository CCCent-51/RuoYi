import React, { useState, useRef, useEffect } from 'react';
import { Button, message, Modal, Form, Input, Select } from 'antd';
import dayjs from 'dayjs';
import { ActionType, PageContainer, ProColumns, ProTable } from '@ant-design/pro-components';
import { PlusOutlined, DeleteOutlined, EditOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import { getLaunchLinkList, getLaunchLink, addLaunchLink, updateLaunchLink, removeLaunchLink, getLinkConfigList } from '@/services/launch';

const { Option } = Select;

const handleAdd = async (values: any) => {
  const hide = message.loading('正在添加');
  try {
    const resp = await addLaunchLink({ launchLink: values });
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
    const resp = await updateLaunchLink({ launchLink: values });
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
    const resp = await removeLaunchLink({ ids });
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

const LaunchLinkList: React.FC = () => {
  const [modalVisible, setModalVisible] = useState(false);
  const [form] = Form.useForm();
  const actionRef = useRef<ActionType>();
  const [editingId, setEditingId] = useState<number | undefined>();
  const [linkConfigs, setLinkConfigs] = useState<any[]>([]);

  useEffect(() => {
    // 加载下拉选项
    getLinkConfigList({ pageNum: 1, pageSize: 100 }).then((resp) => {
      if (resp && resp.rows) {
        setLinkConfigs(resp.rows || []);
      }
    });
  }, []);

  const columns: ProColumns<any>[] = [
    { title: 'ID', dataIndex: 'id', width: 80, hideInSearch: true },
    { title: '链接ID', dataIndex: 'linkId' },
    { title: '检测链接', dataIndex: 'detectionUrl', ellipsis: true, hideInSearch: true },
    { title: 'hap链接', dataIndex: 'hapUrl', ellipsis: true, hideInSearch: true },
    {
      title: '链接配置',
      dataIndex: 'linkConfigId',
      render: (_, record) => {
        const cfg = linkConfigs.find((c) => c.linkConfigId === record.linkConfigId);
        return cfg ? `${cfg.linkConfigId}:${cfg.title}` : '-';
      },
      hideInSearch: true,
    },
    { title: '创建时间', dataIndex: 'createTimeUnix', width: 180, render: (_, record) => {
        const ts = record.createTimeUnix || record.createTime;
        return ts ? dayjs.unix(ts).format('YYYY-MM-DD HH:mm:ss') : '-';
      }, hideInSearch: true },
    { title: '更新时间', dataIndex: 'updateTimeUnix', width: 180, render: (_, record) => {
        const ts = record.updateTimeUnix || record.updateTime;
        return ts ? dayjs.unix(ts).format('YYYY-MM-DD HH:mm:ss') : '-';
      }, hideInSearch: true },
    {
      title: '操作',
      valueType: 'option',
      width: 160,
      render: (_, record) => [
        <Button
          key="edit"
          type="link"
          onClick={async () => {
            const resp = await getLaunchLink({ id: record.id });
            if (resp.code === 200) {
              form.setFieldsValue(resp.data || {});
              setEditingId(record.id);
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
                const ok = await handleRemove(String(record.id));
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
        headerTitle="投放链接列表"
        actionRef={actionRef}
        rowKey="id"
        search={{ labelWidth: 120 }}
        request={async (params: any) => {
          const resp = await getLaunchLinkList({
            pageNum: params.current,
            pageSize: params.pageSize,
            linkId: params.linkId,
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
              setEditingId(undefined);
              setModalVisible(true);
            }}
          >
            <PlusOutlined /> 新增
          </Button>,
        ]}
      />

      <Modal
        title={editingId ? '编辑投放链接' : '新增投放链接'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        onOk={async () => {
          const values = await form.validateFields();
          if (editingId) {
            values.id = editingId;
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
          <Form.Item name="linkId" label="链接ID" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="detectionUrl" label="检测链接" rules={[{ required: true }]}>
            <Input.TextArea autoSize={{ minRows: 2, maxRows: 6 }} />
          </Form.Item>
          <Form.Item name="hapUrl" label="hap链接">
            <Input.TextArea autoSize={{ minRows: 2, maxRows: 6 }} />
          </Form.Item>
          <Form.Item name="linkConfigId" label="链接配置ID" rules={[{ required: true }]}>
            <Select allowClear>
              {linkConfigs.map((c) => (
                <Option key={c.linkConfigId} value={c.linkConfigId}>
                  {`${c.linkConfigId}:${c.title}`}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <Input.TextArea rows={2} />
          </Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
};

export default LaunchLinkList;



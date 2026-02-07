import React, { useEffect, useMemo, useState } from 'react';
import { Modal, Select } from 'antd';
import { ProForm, ProFormText, ProFormDigit, ProFormSelect, ProFormTextArea } from '@ant-design/pro-components';
import { AdTypeOptions } from '@/enums/adType';
import { AdSlotStatusOptions } from '@/enums/adSlotStatus';
import { PriceModeOptions } from '@/enums/priceMode';
import { searchQuickApp } from '@/services/baseconfig/quickapp';

export type UpdateFormProps = {
  onSubmit: (values: API.AdSlot) => Promise<void>;
  onCancel: () => void;
  updateModalVisible: boolean;
  values: Partial<API.AdSlot>;
};

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const [form] = ProForm.useForm();
  const initialAppId = props.values.appId;
  const [quickAppOptions, setQuickAppOptions] = useState<any[]>([]);
  const [quickAppLoading, setQuickAppLoading] = useState<boolean>(false);

  const loadQuickApps = async (keyword?: string) => {
    setQuickAppLoading(true);
    try {
      const resp = await searchQuickApp({ keyword });
      setQuickAppOptions(((resp?.data as any[]) || []) as any);
    } finally {
      setQuickAppLoading(false);
    }
  };

  const debounceLoadQuickApps = useMemo(() => {
    let timer: any;
    return (keyword?: string) => {
      if (timer) clearTimeout(timer);
      timer = setTimeout(() => {
        loadQuickApps(keyword);
      }, 300);
    };
  }, []);

  useEffect(() => {
    if (props.updateModalVisible) {
      form.resetFields();
      form.setFieldsValue(props.values);
      if (props.values.appId) {
        setQuickAppOptions([
          {
            appId: props.values.appId,
            appName: props.values.appName,
            appBundle: props.values.appBundle,
          },
        ]);
      }
    }
  }, [props.updateModalVisible, props.values]);

  return (
    <Modal
      title={props.values.adSlotId || props.values.id ? '编辑广告位' : '新建广告位'}
      width={640}
      open={props.updateModalVisible}
      onCancel={() => {
        props.onCancel();
        form.resetFields();
      }}
      footer={null}
      destroyOnClose
    >
      <ProForm
        form={form}
        onFinish={async (values) => {
          const isEdit = !!(props.values.adSlotId || props.values.id);
          const appChanged = isEdit && initialAppId !== undefined && values.appId !== initialAppId;

          if (appChanged) {
            return new Promise<boolean>((resolve) => {
              Modal.confirm({
                content: '您修改了广告位所属的快应用，理论上该操作不被允许，可能发生未知错误，请再次确认是否更改？',
                okText: '确认更改',
                cancelText: '取消',
                onOk: async () => {
                  await props.onSubmit(values);
                  form.resetFields();
                  resolve(true);
                },
                onCancel: () => {
                  resolve(false);
                },
              });
            });
          }

          await props.onSubmit(values);
          form.resetFields();
          return true;
        }}
        initialValues={props.values}
        submitter={{
          searchConfig: {
            submitText: '确定',
            resetText: '取消',
          },
          resetButtonProps: {
            onClick: () => {
              props.onCancel();
            },
          },
        }}
      >
        {props.values.id && (
          <ProFormText
            name="id"
            label="主键ID"
            disabled
            tooltip="主键ID不可编辑"
          />
        )}
        {props.values.adSlotId && (
          <ProFormText
            name="adSlotId"
            label="广告位ID"
            disabled
            tooltip="广告位ID（数据库自增主键）不可编辑"
          />
        )}
        {/* always include adSlotId in form submission (hidden when not editing) */}
        <ProFormText
          name="adSlotId"
          hidden
        />
        <ProFormSelect
          name="appId"
          label="所属快应用"
          rules={[{ required: true, message: '请选择所属快应用' }]}
          placeholder="请选择所属快应用"
          fieldProps={{
            showSearch: true,
            allowClear: true,
            filterOption: false,
            loading: quickAppLoading,
            onSearch: debounceLoadQuickApps,
            onDropdownVisibleChange: (open) => {
              if (open) {
                loadQuickApps('');
              }
            },
            options: quickAppOptions.map((item) => ({
              label: `${item.appName}（${item.appBundle}）`,
              value: item.appId,
            })),
          }}
        />
        <ProFormText
          name="adnSlotId"
          label="联盟广告位ID"
          rules={[
            { required: true, message: '请输入联盟广告位ID' },
          ]}
          placeholder="请输入联盟广告位ID（唯一标识）"
          tooltip="联盟广告位ID为外部平台业务标识，需保证唯一"
        />
        <ProFormText
          name="slotName"
          label="广告位名称"
          rules={[{ required: true, message: '请输入广告位名称' }]}
          placeholder="请输入广告位名称"
        />
        <ProFormSelect
          name="adType"
          label="广告类型"
          options={AdTypeOptions}
          rules={[{ required: true, message: '请选择广告类型' }]}
          placeholder="请选择广告类型"
        />
        <ProFormSelect
          name="priceMode"
          label="价格模式"
          options={PriceModeOptions}
          rules={[{ required: true, message: '请选择价格模式' }]}
          placeholder="请选择价格模式"
        />
        <ProFormDigit
          name="floorPrice"
          label="广告位底价(元)"
          rules={[
            { required: true, message: '请输入广告位底价' },
            { type: 'number', min: 0, message: '广告位底价必须大于等于0' },
          ]}
          placeholder="请输入广告位底价（元）"
          fieldProps={{
            min: 0,
            precision: 2,
            step: 0.01,
          }}
        />
        <ProFormSelect
          name="status"
          label="状态"
          options={AdSlotStatusOptions}
          rules={[{ required: true, message: '请选择状态' }]}
          placeholder="请选择状态"
        />
        <ProFormTextArea
          name="remark"
          label="备注"
          placeholder="请输入备注信息"
          fieldProps={{
            rows: 4,
          }}
        />
      </ProForm>
    </Modal>
  );
};

export default UpdateForm;


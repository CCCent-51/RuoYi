import React, { useEffect } from 'react';
import { Modal } from 'antd';
import { ProForm, ProFormText, ProFormDigit, ProFormSelect, ProFormTextArea } from '@ant-design/pro-components';
import { AdTypeOptions } from '@/enums/adType';
import { AdSlotStatusOptions } from '@/enums/adSlotStatus';
import { PriceModeOptions } from '@/enums/priceMode';

export type UpdateFormProps = {
  onSubmit: (values: API.AdSlot) => Promise<void>;
  onCancel: () => void;
  updateModalVisible: boolean;
  values: Partial<API.AdSlot>;
};

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const [form] = ProForm.useForm();

  useEffect(() => {
    if (props.updateModalVisible) {
      form.resetFields();
      form.setFieldsValue(props.values);
    }
  }, [props.updateModalVisible, props.values]);

  return (
    <Modal
      title={props.values.id ? '编辑广告位' : '新建广告位'}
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
          await props.onSubmit(values);
          form.resetFields();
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
        <ProFormDigit
          name="slotId"
          label="广告位ID"
          rules={[
            { required: true, message: '请输入广告位ID' },
            { type: 'number', min: 1, message: '广告位ID必须大于0' },
          ]}
          placeholder="请输入广告位ID（唯一标识）"
          tooltip="广告位ID为业务标识，必须唯一"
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
          label="广告位低价(元)"
          rules={[
            { required: true, message: '请输入广告位低价' },
            { type: 'number', min: 0, message: '广告位低价必须大于等于0' },
          ]}
          placeholder="请输入广告位低价（元）"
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


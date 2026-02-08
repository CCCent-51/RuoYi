import React, { useEffect } from 'react';
import { Modal } from 'antd';
import { ProForm, ProFormText, ProFormTextArea } from '@ant-design/pro-components';

export type UpdateFormProps = {
  onSubmit: (values: API.AdOrderConfig) => Promise<void>;
  onCancel: () => void;
  updateModalVisible: boolean;
  values: Partial<API.AdOrderConfig>;
  activeApp?: API.QuickApp;
};

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const [form] = ProForm.useForm();

  useEffect(() => {
    if (props.updateModalVisible) {
      form.resetFields();
      form.setFieldsValue({
        ...props.values,
        appIdDisplay: props.activeApp ? `${props.activeApp.appName}（${props.activeApp.appId}）` : props.values.appId,
      });
    }
  }, [props.updateModalVisible, props.values, props.activeApp]);

  return (
    <Modal
      title={props.values.id ? '编辑配置' : '新建配置'}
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
            label="配置ID"
            disabled
            tooltip="配置ID不可编辑"
          />
        )}
        <ProFormText
          name="appIdDisplay"
          label="快应用ID"
          disabled
          tooltip="快应用ID由当前应用Tab决定，不可编辑"
        />
        <ProFormText
          name="configName"
          label="配置名称"
          rules={[{ required: true, message: '请输入配置名称' }]}
          placeholder="请输入配置名称"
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


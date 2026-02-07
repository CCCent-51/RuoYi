import React from 'react';
import { Form } from 'antd';
import { ModalForm, ProFormText } from '@ant-design/pro-components';

export type UpdateFormProps = {
  onCancel: (flag?: boolean, formVals?: any) => void;
  onSubmit: (values: any) => Promise<boolean>;
  open: boolean;
  values: any;
};

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const { open, onCancel, onSubmit, values } = props;
  const [form] = Form.useForm();
  const isEdit = !!values.appId;

  return (
    <ModalForm
      title={isEdit ? '编辑快应用' : '新建快应用'}
      width="500px"
      open={open}
      form={form}
      initialValues={values}
      modalProps={{
        destroyOnClose: true,
        onCancel: () => onCancel(),
      }}
      onFinish={onSubmit}
    >
      <ProFormText name="appId" hidden />
      <ProFormText
        name="appName"
        label="应用名称"
        placeholder="请输入应用名称"
        rules={[
          { required: true, message: '请输入应用名称' },
          { max: 30, message: '应用名称最大支持30个字符' },
        ]}
      />
      <ProFormText
        name="appBundle"
        label="应用包名"
        placeholder="请输入应用包名"
        disabled={isEdit}
        rules={[
          { required: true, message: '请输入应用包名' },
          { max: 50, message: '应用包名最大长度50个字符' },
          {
            pattern: /^[a-zA-Z0-9.]+$/,
            message: '包名只允许字母、数字和点(.)',
          },
          {
            validator: (_, value) => {
              if (value && value.includes(' ')) {
                return Promise.reject(new Error('包名不能包含空格'));
              }
              return Promise.resolve();
            },
          },
        ]}
      />
      <ProFormText
        name="appBundleShort"
        label="包名缩写"
        placeholder="请输入包名缩写"
        rules={[
          { required: true, message: '请输入包名缩写' },
          { max: 15, message: '包名缩写最大长度15个字符' },
          {
            pattern: /^[a-zA-Z0-9]+$/,
            message: '包名缩写只允许大小写字母和数字',
          },
        ]}
      />
    </ModalForm>
  );
};

export default UpdateForm;


import React, { useEffect, useState } from 'react';
import { Modal, Upload, message, Form } from 'antd';
import { ProForm, ProFormText, ProFormSelect, ProFormTextArea } from '@ant-design/pro-components';
import { PlusOutlined } from '@ant-design/icons';
import { uploadMaterialImage } from '@/services/material/pool';
import type { UploadFile, UploadProps } from 'antd/es/upload/interface';

export type UpdateFormProps = {
  onSubmit: (values: API.MaterialPool) => Promise<void>;
  onCancel: () => void;
  open: boolean;
  values: Partial<API.MaterialPool>;
};

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const [form] = Form.useForm();
  const [fileList, setFileList] = useState<UploadFile[]>([]);
  const [uploading, setUploading] = useState(false);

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

  useEffect(() => {
    if (props.open) {
      form.resetFields();
      form.setFieldsValue(props.values);
      // 如果有已上传的图片，设置fileList
      if (props.values.materialUrl) {
        setFileList([
          {
            uid: '-1',
            name: 'image',
            status: 'done',
            url: getImageUrl(props.values.materialUrl),
          },
        ]);
      } else {
        setFileList([]);
      }
    }
  }, [props.open, props.values]);

  const handleUpload: UploadProps['customRequest'] = async (options) => {
    const { file, onSuccess, onError } = options;
    setUploading(true);
    try {
      const uploadFile = file as File;
      const response = await uploadMaterialImage({
        file: uploadFile,
        materialType: form.getFieldValue('materialType') || '0',
      });
      if (response.code === 200) {
        // 从响应中获取fileName，可能在data中，也可能直接在response中
        const fileName = response.data?.fileName || (response as any).fileName;
        if (fileName) {
          form.setFieldsValue({ materialUrl: fileName });
          // 更新文件列表
          const imageUrl = getImageUrl(fileName);
          setFileList([
            {
              uid: (file as UploadFile).uid || '-1',
              name: uploadFile.name || 'image',
              status: 'done',
              url: imageUrl,
            },
          ]);
          message.success('上传成功');
          onSuccess?.(response as any);
        } else {
          message.error('上传失败：未获取到文件路径');
          onError?.(new Error('上传失败：未获取到文件路径') as any);
        }
      } else {
        message.error(response.msg || '上传失败');
        onError?.(new Error(response.msg || '上传失败') as any);
      }
    } catch (error) {
      message.error('上传失败');
      onError?.(error as any);
    } finally {
      setUploading(false);
    }
  };

  return (
    <Modal
      width={640}
      title={props.values.materialId ? '编辑素材' : '新增素材'}
      open={props.open}
      onCancel={() => {
        props.onCancel();
        form.resetFields();
        setFileList([]);
      }}
      footer={null}
      destroyOnClose
    >
      <ProForm
        form={form}
        onFinish={async (values) => {
          await props.onSubmit(values);
          form.resetFields();
          setFileList([]);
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
        <ProFormText
          name="materialId"
          label="素材编号ID"
          hidden
        />
        <ProFormText
          name="title"
          label="标题"
          placeholder="请输入标题"
          rules={[
            { required: true, message: '请输入标题' },
            { max: 50, message: '标题长度不能超过50个字符' }
          ]}
          extra="标题不能重复，请确保标题唯一"
        />
        <ProFormSelect
          name="materialType"
          label="素材类型"
          placeholder="请选择素材类型"
          disabled={!!props.values.materialId}
          options={[
            { label: '背景', value: '0' },
            { label: '弹窗', value: '1' },
          ]}
          rules={[{ required: true, message: '请选择素材类型' }]}
        />
        <Form.Item
          name="materialUrl"
          label="素材地址"
          rules={[{ required: true, message: '请上传图片' }]}
        >
          <Upload
            listType="picture-card"
            fileList={fileList}
            customRequest={handleUpload}
            beforeUpload={(file) => {
              // 验证文件类型
              const isValidType = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp'].includes(file.type);
              if (!isValidType) {
                message.error('只能上传jpg/png/gif/webp文件');
                return false;
              }
              // 验证文件大小（2MB）
              const isLt2M = file.size / 1024 / 1024 < 2;
              if (!isLt2M) {
                message.error('文件大小不能超过2MB');
                return false;
              }
              return true;
            }}
            onRemove={() => {
              form.setFieldsValue({ materialUrl: undefined });
              setFileList([]);
              return true;
            }}
            onChange={({ fileList: newFileList }) => {
              setFileList(newFileList);
            }}
            maxCount={1}
          >
            {fileList.length < 1 && <PlusOutlined />}
          </Upload>
          <div style={{ color: '#999', fontSize: '12px', marginTop: '8px' }}>
            只能上传jpg/png/gif/webp文件,且不超过2MB
          </div>
        </Form.Item>
        <ProFormTextArea
          name="remark"
          label="备注"
          placeholder="请输入备注"
        />
      </ProForm>
    </Modal>
  );
};

export default UpdateForm;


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

  const getImageUrl = (url?: string) => {
    if (!url) return '';
    if (url.startsWith('http')) return url;
    if (url.startsWith('/profile')) return `/api${url}`;
    return url;
  };

  // 初始化回显
  useEffect(() => {
    if (props.open) {
      form.resetFields();
      form.setFieldsValue(props.values);
      if (props.values.materialUrl) {
        setFileList([{ uid: '-1', name: 'image', status: 'done', url: getImageUrl(props.values.materialUrl) }]);
      } else {
        setFileList([]);
      }
    }
  }, [props.open, props.values]);

  // 自定义上传
  const handleUpload: UploadProps['customRequest'] = async ({ file, onSuccess, onError }) => {
    setUploading(true);
    try {
      const res = await uploadMaterialImage({
        file: file as File,
        materialType: form.getFieldValue('materialType') || '0',
      });
      if (res.code === 200) {
        const { objectKey, url, fileSize } = (res.data || res) as any;
        if (objectKey && url) {
          form.setFieldsValue({ materialUrl: url, ossObject: objectKey, fileSize });
          setFileList([{ uid: (file as UploadFile).uid || '-1', name: (file as any).name || 'image', status: 'done', url }]);
          message.success('上传成功');
          onSuccess && onSuccess(res as any);
        } else {
          message.error('上传失败：未获取到文件路径');
          onError && onError(new Error('未获取到URL/objectKey') as any);
        }
      } else {
        message.error(res.msg || '上传失败');
        onError && onError(new Error(res.msg || '上传失败') as any);
      }
    } catch (err) {
      message.error('上传失败');
      onError && onError(err as any);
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
      destroyOnClose>
      <ProForm
        form={form}
        onFinish={async (values) => {
          await props.onSubmit(values as API.MaterialPool);
          form.resetFields();
          setFileList([]);
        }}
        initialValues={props.values}
        submitter={{
          searchConfig: { submitText: '确定', resetText: '取消' },
          resetButtonProps: { onClick: () => props.onCancel() },
        }}>
        <ProFormText name="materialId" hidden />
        <ProFormText name="title" label="标题" placeholder="请输入标题" rules={[{ required: true }, { max: 50 }]} />
        <ProFormSelect
          name="materialType"
          label="素材类型"
          disabled={!!props.values.materialId}
          options={[{ label: '背景', value: '0' }, { label: '弹窗', value: '1' }]}
          rules={[{ required: true }]} />

        {/* 隐藏字段用于提交 */}
        <ProFormText name="ossObject" hidden />
        <ProFormText name="fileSize" hidden />

        <Form.Item name="materialUrl" label="素材图片" rules={[{ required: true, message: '请上传图片' }]}> 
          <Upload
            listType="picture-card"
            fileList={fileList}
            customRequest={handleUpload}
            beforeUpload={(file) => {
              const okType = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp'].includes(file.type);
              if (!okType) { message.error('只能上传jpg/png/gif/webp文件'); return false; }
              if (file.size / 1024 / 1024 >= 2) { message.error('文件大小不能超过2MB'); return false; }
              return true;
            }}
            onRemove={() => { form.setFieldsValue({ materialUrl: undefined, ossObject: undefined }); setFileList([]); return true; }}
            maxCount={1}>
            {fileList.length < 1 && <PlusOutlined />}
          </Upload>
          <div style={{ fontSize: 12, color: '#999' }}>只能上传jpg/png/gif/webp文件，且不超过2MB</div>
        </Form.Item>

        <ProFormTextArea name="remark" label="备注" placeholder="请输入备注" />
      </ProForm>
    </Modal>
  );
};

export default UpdateForm;

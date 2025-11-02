import React, { useEffect, useState } from 'react';
import { Modal, Form, Select, Tag, message } from 'antd';
import { ProForm, ProFormText, ProFormSelect, ProFormTextArea } from '@ant-design/pro-components';
import { getMaterialPoolList } from '@/services/material/pool';

export type UpdateFormProps = {
  onSubmit: (values: {
    materialConfig: API.MaterialConfig;
    backgroundMaterialIds: number[];
    popupMaterialIds: number[];
  }) => Promise<void>;
  onCancel: () => void;
  open: boolean;
  values: Partial<API.MaterialConfig>;
};

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const [form] = Form.useForm();
  const [backgroundMaterialIds, setBackgroundMaterialIds] = useState<number[]>([]);
  const [popupMaterialIds, setPopupMaterialIds] = useState<number[]>([]);
  const [backgroundOptions, setBackgroundOptions] = useState<API.MaterialPool[]>([]);
  const [popupOptions, setPopupOptions] = useState<API.MaterialPool[]>([]);
  const [loading, setLoading] = useState(false);

  // 加载背景素材选项
  const loadBackgroundOptions = async () => {
    try {
      const response = await getMaterialPoolList({
        materialType: '0', // 背景
        pageNum: 1,
        pageSize: 1000, // 加载所有背景素材
      });
      setBackgroundOptions(response.rows || []);
    } catch (error) {
      message.error('加载背景素材失败');
    }
  };

  // 加载弹窗素材选项
  const loadPopupOptions = async () => {
    try {
      const response = await getMaterialPoolList({
        materialType: '1', // 弹窗
        pageNum: 1,
        pageSize: 1000, // 加载所有弹窗素材
      });
      setPopupOptions(response.rows || []);
    } catch (error) {
      message.error('加载弹窗素材失败');
    }
  };

  useEffect(() => {
    if (props.open) {
      form.resetFields();
      form.setFieldsValue(props.values);
      // 加载关联的素材ID
      if (props.values.backgroundMaterials && props.values.backgroundMaterials.length > 0) {
        setBackgroundMaterialIds(
          props.values.backgroundMaterials.map((m) => m.materialId!).filter((id) => id !== undefined)
        );
      } else {
        setBackgroundMaterialIds([]);
      }
      if (props.values.popupMaterials && props.values.popupMaterials.length > 0) {
        setPopupMaterialIds(
          props.values.popupMaterials.map((m) => m.materialId!).filter((id) => id !== undefined)
        );
      } else {
        setPopupMaterialIds([]);
      }
      // 加载素材选项
      loadBackgroundOptions();
      loadPopupOptions();
    }
  }, [props.open, props.values]);

  // 获取图片URL
  const getImageUrl = (url?: string) => {
    if (!url) return '';
    if (url.startsWith('http')) {
      return url;
    }
    if (url.startsWith('/profile')) {
      return `/api${url}`;
    }
    return url;
  };

  // 获取素材标题
  const getMaterialOption = (material: API.MaterialPool) => {
    return {
      label: material.title || '',
      value: material.materialId,
      material: material,
    };
  };

  return (
    <Modal
      width={800}
      title={props.values.configId ? '编辑素材配置' : '新增素材配置'}
      open={props.open}
      onCancel={() => {
        props.onCancel();
        form.resetFields();
        setBackgroundMaterialIds([]);
        setPopupMaterialIds([]);
      }}
      footer={null}
      destroyOnClose
    >
      <ProForm
        form={form}
        onFinish={async (values) => {
          setLoading(true);
          try {
            await props.onSubmit({
              materialConfig: values,
              backgroundMaterialIds,
              popupMaterialIds,
            });
            form.resetFields();
            setBackgroundMaterialIds([]);
            setPopupMaterialIds([]);
          } finally {
            setLoading(false);
          }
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
          submitButtonProps: {
            loading: loading,
          },
        }}
      >
        <ProFormText name="configId" label="配置ID" hidden />
        <ProFormSelect
          name="packageType"
          label="包名类型"
          placeholder="请选择包名类型"
          options={[
            { label: '应用', value: '1' },
            { label: '其他', value: '9' },
          ]}
          rules={[{ required: true, message: '请选择包名类型' }]}
        />
        <ProFormText
          name="packageName"
          label="所属包名"
          placeholder="请输入所属包名"
          rules={[{ required: true, message: '请输入所属包名' }]}
        />
        <ProFormSelect
          name="manufacturer"
          label="厂商"
          placeholder="请选择或输入厂商"
          mode="tags"
          options={[
            { label: '荣耀', value: '荣耀' },
            { label: 'VIVO', value: 'VIVO' },
            { label: '华为', value: '华为' },
            { label: 'OPPO', value: 'OPPO' },
            { label: '小米', value: '小米' },
          ]}
          rules={[{ required: true, message: '请选择或输入厂商' }]}
        />
        <ProFormText
          name="channel"
          label="渠道"
          placeholder="请输入渠道"
        />
        <Form.Item
          label="背景图片"
          tooltip="从素材池中选择背景图片，可多选"
        >
          <Select
            mode="multiple"
            placeholder="请选择背景图片"
            value={backgroundMaterialIds}
            onChange={(values) => setBackgroundMaterialIds(values)}
            showSearch
            optionFilterProp="label"
            filterOption={(input, option) => {
              const material = option?.material as API.MaterialPool | undefined;
              return material?.title?.toLowerCase().includes(input.toLowerCase()) || false;
            }}
            options={backgroundOptions.map(getMaterialOption)}
            maxTagCount="responsive"
          />
          {backgroundMaterialIds.length > 0 && (
            <div style={{ marginTop: 8 }}>
              {backgroundMaterialIds.map((id) => {
                const material = backgroundOptions.find((m) => m.materialId === id);
                if (!material) return null;
                const imageUrl = getImageUrl(material.materialUrl);
                return (
                  <Tag
                    key={id}
                    closable
                    onClose={() => {
                      setBackgroundMaterialIds(backgroundMaterialIds.filter((i) => i !== id));
                    }}
                    style={{ marginBottom: 8 }}
                  >
                    {imageUrl && (
                      <img
                        src={imageUrl}
                        alt={material.title}
                        style={{
                          width: 20,
                          height: 20,
                          objectFit: 'cover',
                          borderRadius: 2,
                          marginRight: 4,
                          verticalAlign: 'middle',
                        }}
                      />
                    )}
                    {material.title}
                  </Tag>
                );
              })}
            </div>
          )}
        </Form.Item>
        <Form.Item
          label="弹窗图片"
          tooltip="从素材池中选择弹窗图片，可多选"
        >
          <Select
            mode="multiple"
            placeholder="请选择弹窗图片"
            value={popupMaterialIds}
            onChange={(values) => setPopupMaterialIds(values)}
            showSearch
            optionFilterProp="label"
            filterOption={(input, option) => {
              const material = option?.material as API.MaterialPool | undefined;
              return material?.title?.toLowerCase().includes(input.toLowerCase()) || false;
            }}
            options={popupOptions.map(getMaterialOption)}
            maxTagCount="responsive"
          />
          {popupMaterialIds.length > 0 && (
            <div style={{ marginTop: 8 }}>
              {popupMaterialIds.map((id) => {
                const material = popupOptions.find((m) => m.materialId === id);
                if (!material) return null;
                const imageUrl = getImageUrl(material.materialUrl);
                return (
                  <Tag
                    key={id}
                    closable
                    onClose={() => {
                      setPopupMaterialIds(popupMaterialIds.filter((i) => i !== id));
                    }}
                    style={{ marginBottom: 8 }}
                  >
                    {imageUrl && (
                      <img
                        src={imageUrl}
                        alt={material.title}
                        style={{
                          width: 20,
                          height: 20,
                          objectFit: 'cover',
                          borderRadius: 2,
                          marginRight: 4,
                          verticalAlign: 'middle',
                        }}
                      />
                    )}
                    {material.title}
                  </Tag>
                );
              })}
            </div>
          )}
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


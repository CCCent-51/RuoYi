import React, { useEffect, useState } from 'react';
import { Modal, Form, Select, message, Button, Image } from 'antd';
import { ProForm, ProFormText, ProFormSelect, ProFormTextArea } from '@ant-design/pro-components';
import { getMaterialPoolList } from '@/services/material/pool';
import { ManufacturerOptions, parseManufacturerCodes, formatManufacturerCodes } from '@/enums/manufacturer';
import {
  DndContext,
  closestCenter,
  KeyboardSensor,
  PointerSensor,
  useSensor,
  useSensors,
  DragEndEvent,
} from '@dnd-kit/core';
import {
  arrayMove,
  SortableContext,
  sortableKeyboardCoordinates,
  useSortable,
  verticalListSortingStrategy,
} from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import { MenuOutlined, DeleteOutlined } from '@ant-design/icons';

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

// 可排序素材项组件
interface SortableMaterialItemProps {
  id: number;
  material: API.MaterialPool;
  onDelete: () => void;
}

const SortableMaterialItem: React.FC<SortableMaterialItemProps> = ({ id, material, onDelete }) => {
  const {
    attributes,
    listeners,
    setNodeRef,
    transform,
    transition,
    isDragging,
  } = useSortable({ id });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
    opacity: isDragging ? 0.5 : 1,
  };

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

  const imageUrl = getImageUrl(material.materialUrl);

  return (
    <div
      ref={setNodeRef}
      style={{
        ...style,
        display: 'flex',
        alignItems: 'center',
        padding: '8px 12px',
        marginBottom: 8,
        border: '1px solid #d9d9d9',
        borderRadius: 4,
        backgroundColor: '#fff',
        cursor: 'grab',
      }}
    >
      <div
        {...attributes}
        {...listeners}
        style={{
          cursor: 'grab',
          marginRight: 8,
          color: '#999',
        }}
      >
        <MenuOutlined />
      </div>
      {imageUrl && (
        <Image
          src={imageUrl}
          alt={material.title}
          width={32}
          height={32}
          preview={{
            mask: '点击预览',
          }}
          style={{
            objectFit: 'cover',
            borderRadius: 2,
            marginRight: 8,
            cursor: 'pointer',
          }}
        />
      )}
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{ fontSize: 14, color: '#333', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
          {material.title || '未命名素材'}
        </div>
      </div>
      <Button
        type="text"
        danger
        icon={<DeleteOutlined />}
        onClick={onDelete}
        size="small"
      />
    </div>
  );
};

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const [form] = Form.useForm();
  const [backgroundMaterialIds, setBackgroundMaterialIds] = useState<number[]>([]);
  const [popupMaterialIds, setPopupMaterialIds] = useState<number[]>([]);
  const [backgroundOptions, setBackgroundOptions] = useState<API.MaterialPool[]>([]);
  const [popupOptions, setPopupOptions] = useState<API.MaterialPool[]>([]);
  const [loading, setLoading] = useState(false);

  // 拖拽传感器配置
  const sensors = useSensors(
    useSensor(PointerSensor),
    useSensor(KeyboardSensor, {
      coordinateGetter: sortableKeyboardCoordinates,
    })
  );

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
      // 处理厂商字段：从JSON字符串转换为数组
      const formValues: any = { ...props.values };
      if (formValues.manufacturer && typeof formValues.manufacturer === 'string') {
        try {
          const codes = parseManufacturerCodes(formValues.manufacturer);
          formValues.manufacturer = codes;
        } catch (e) {
          formValues.manufacturer = [];
        }
      } else {
        formValues.manufacturer = [];
      }
      form.setFieldsValue(formValues);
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

  // 处理背景素材拖拽结束
  const handleBackgroundDragEnd = (event: DragEndEvent) => {
    const { active, over } = event;
    if (over && active.id !== over.id) {
      setBackgroundMaterialIds((items) => {
        const oldIndex = items.indexOf(active.id as number);
        const newIndex = items.indexOf(over.id as number);
        return arrayMove(items, oldIndex, newIndex);
      });
    }
  };

  // 处理弹窗素材拖拽结束
  const handlePopupDragEnd = (event: DragEndEvent) => {
    const { active, over } = event;
    if (over && active.id !== over.id) {
      setPopupMaterialIds((items) => {
        const oldIndex = items.indexOf(active.id as number);
        const newIndex = items.indexOf(over.id as number);
        return arrayMove(items, oldIndex, newIndex);
      });
    }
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
            // 处理厂商字段：将数组转换为JSON字符串
            const submitValues = { ...values };
            if (Array.isArray(submitValues.manufacturer)) {
              submitValues.manufacturer = formatManufacturerCodes(submitValues.manufacturer);
            } else if (!submitValues.manufacturer) {
              submitValues.manufacturer = '[]';
            }
            await props.onSubmit({
              materialConfig: submitValues,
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
          placeholder="请选择厂商"
          mode="multiple"
          options={ManufacturerOptions}
          rules={[{ required: true, message: '请选择厂商' }]}
        />
        <ProFormText
          name="channel"
          label="渠道"
          placeholder="请输入渠道"
        />
        <Form.Item
          label="背景图片"
          tooltip="从素材池中选择背景图片，可多选，支持拖拽排序"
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
              <DndContext
                sensors={sensors}
                collisionDetection={closestCenter}
                onDragEnd={handleBackgroundDragEnd}
              >
                <SortableContext
                  items={backgroundMaterialIds}
                  strategy={verticalListSortingStrategy}
                >
                  {backgroundMaterialIds.map((id) => {
                    const material = backgroundOptions.find((m) => m.materialId === id);
                    if (!material) return null;
                    return (
                      <SortableMaterialItem
                        key={id}
                        id={id}
                        material={material}
                        onDelete={() => {
                          setBackgroundMaterialIds(backgroundMaterialIds.filter((i) => i !== id));
                        }}
                      />
                    );
                  })}
                </SortableContext>
              </DndContext>
            </div>
          )}
        </Form.Item>
        <Form.Item
          label="弹窗图片"
          tooltip="从素材池中选择弹窗图片，可多选，支持拖拽排序"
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
              <DndContext
                sensors={sensors}
                collisionDetection={closestCenter}
                onDragEnd={handlePopupDragEnd}
              >
                <SortableContext
                  items={popupMaterialIds}
                  strategy={verticalListSortingStrategy}
                >
                  {popupMaterialIds.map((id) => {
                    const material = popupOptions.find((m) => m.materialId === id);
                    if (!material) return null;
                    return (
                      <SortableMaterialItem
                        key={id}
                        id={id}
                        material={material}
                        onDelete={() => {
                          setPopupMaterialIds(popupMaterialIds.filter((i) => i !== id));
                        }}
                      />
                    );
                  })}
                </SortableContext>
              </DndContext>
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


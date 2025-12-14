import React, { useEffect, useState } from 'react';
import { Modal, Select, message } from 'antd';
import { ProForm, ProFormText, ProFormDigit, ProFormSelect } from '@ant-design/pro-components';
import { SlotTypeOptions } from '@/enums/slotType';
import { ManufacturerOptions } from '@/enums/manufacturer';
import { searchAdSlots } from '@/services/adconfig/level';
import { getAdSlotList } from '@/services/adslot';

export type UpdateFormProps = {
  configId: number;
  onSubmit: (values: API.AdLevel) => Promise<void>;
  onCancel: () => void;
  updateModalVisible: boolean;
  values: Partial<API.AdLevel>;
};

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const [form] = ProForm.useForm();
  const [slotOptions, setSlotOptions] = useState<Array<{label: string, value: number}>>([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (props.updateModalVisible) {
      form.resetFields();
      // 处理slotIds回显：将英文逗号分隔的字符串转换为数组（slotId数组）
      const slotIdsArray = props.values.slotIds 
        ? props.values.slotIds.split(',').map(id => Number(id.trim())).filter(id => !isNaN(id))
        : [];
      form.setFieldsValue({
        ...props.values,
        slotIds: slotIdsArray,
      });
      // 如果有已选中的广告位ID，加载对应的选项
      if (slotIdsArray.length > 0) {
        loadSlotOptionsForIds(slotIdsArray);
      } else {
        // 如果没有选中的ID，加载默认列表
        loadSlotOptions();
      }
    }
  }, [props.updateModalVisible, props.values]);

  // 加载广告位选项（用于已选中的slotId）
  const loadSlotOptionsForIds = async (slotIds: number[]) => {
    setLoading(true);
    try {
      // 先加载已选中的广告位
      const selectedSlots: API.AdSlot[] = [];
      for (const slotId of slotIds) {
        try {
          const resp = await getAdSlotList({ slotId, pageNum: 1, pageSize: 1 });
          if (resp.code === 200 && resp.rows && resp.rows.length > 0) {
            selectedSlots.push(resp.rows[0]);
          }
        } catch (error) {
          // 忽略单个查询失败
        }
      }
      
      // 再加载所有广告位列表（用于搜索）
      const allResp = await searchAdSlots({});
      const allSlots = allResp.code === 200 && allResp.rows ? allResp.rows : [];
      
      // 合并已选中的和所有广告位，去重
      const slotMap = new Map<number, API.AdSlot>();
      selectedSlots.forEach(slot => {
        if (slot.slotId) {
          slotMap.set(slot.slotId, slot);
        }
      });
      allSlots.forEach(slot => {
        if (slot.slotId && !slotMap.has(slot.slotId)) {
          slotMap.set(slot.slotId, slot);
        }
      });
      
      const options = Array.from(slotMap.values()).map(slot => ({
        label: `${slot.slotId} - ${slot.slotName}`,
        value: slot.slotId!,
      }));
      setSlotOptions(options);
    } catch (error) {
      message.error('加载广告位列表失败');
    } finally {
      setLoading(false);
    }
  };

  // 加载广告位选项
  const loadSlotOptions = async () => {
    setLoading(true);
    try {
      const resp = await searchAdSlots({});
      if (resp.code === 200 && resp.rows) {
        const options = resp.rows.map(slot => ({
          label: `${slot.slotId} - ${slot.slotName}`,
          value: slot.slotId!,
        }));
        setSlotOptions(options);
      }
    } catch (error) {
      message.error('加载广告位列表失败');
    } finally {
      setLoading(false);
    }
  };

  // 搜索广告位
  const handleSearch = async (value: string) => {
    if (!value) {
      loadSlotOptions();
      return;
    }
    setLoading(true);
    try {
      const resp = await searchAdSlots({ keyword: value });
      if (resp.code === 200 && resp.rows) {
        const options = resp.rows.map(slot => ({
          label: `${slot.slotId} - ${slot.slotName}`,
          value: slot.slotId!,
        }));
        setSlotOptions(options);
      }
    } catch (error) {
      message.error('搜索广告位失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal
      title={props.values.id ? '编辑层级' : '新增层级'}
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
          // 将slotIds数组转换为英文逗号分隔的字符串（slotId数组）
          const slotIds = Array.isArray(values.slotIds) 
            ? values.slotIds.join(',')
            : '';
          await props.onSubmit({
            ...values,
            slotIds,
            configId: props.configId,
          });
          form.resetFields();
        }}
        initialValues={{
          manufacturer: '1', // 默认"荣耀"
          slotType: 'N', // 默认"原生"
          slotPrice: 0.00,
          ...props.values,
        }}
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
            label="ID"
            disabled
            tooltip="ID不可编辑"
          />
        )}
        <ProFormSelect
          name="manufacturer"
          label="厂商"
          options={ManufacturerOptions}
          rules={[{ required: true, message: '请选择厂商' }]}
          placeholder="请选择厂商"
          initialValue="1"
        />
        <ProFormSelect
          name="slotType"
          label="代码位类型"
          options={SlotTypeOptions}
          rules={[{ required: true, message: '请选择代码位类型' }]}
          placeholder="请选择代码位类型"
          initialValue="N"
        />
        <ProFormDigit
          name="slotPrice"
          label="代码位价格"
          rules={[
            { required: true, message: '请输入代码位价格' },
            { type: 'number', min: 0, message: '代码位价格不能小于0' },
          ]}
          placeholder="请输入代码位价格"
          fieldProps={{
            precision: 2,
            min: 0,
          }}
          initialValue={0.00}
        />
        <ProFormDigit
          name="levelOrder"
          label="代码位层级"
          rules={[
            { required: true, message: '请输入代码位层级' },
            { type: 'number', min: 1, message: '代码位层级必须大于0' },
          ]}
          placeholder="请输入代码位层级（同一配置下不能重复）"
          tooltip="同一配置下的层级不能重复"
        />
        <ProForm.Item
          name="slotIds"
          label="代码位ID"
          rules={[{ required: true, message: '请选择代码位ID' }]}
        >
          <Select
            mode="multiple"
            showSearch
            placeholder="请选择代码位(可多选)"
            optionFilterProp="label"
            loading={loading}
            onSearch={handleSearch}
            onFocus={() => loadSlotOptions()}
            filterOption={false}
            options={slotOptions}
            style={{ width: '100%' }}
          />
        </ProForm.Item>
      </ProForm>
    </Modal>
  );
};

export default UpdateForm;


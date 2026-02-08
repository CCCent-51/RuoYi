import React, { useEffect, useState, useMemo } from 'react';
import { Modal, Select, message } from 'antd';
import { ProForm, ProFormText, ProFormDigit, ProFormSelect } from '@ant-design/pro-components';
import { SlotTypeOptions } from '@/enums/slotType';
import { ManufacturerOptions } from '@/enums/manufacturer';
import { searchAdSlots } from '@/services/adconfig/level';
import { getAdSlot } from '@/services/adslot';
import { debounce } from 'lodash';

export type UpdateFormProps = {
  configId: number;
  appId?: number;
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
      // 处理adSlotIds回显：将英文逗号分隔的字符串转换为数组（adSlotId数组）
      const adSlotIdsArray = props.values.adSlotIds
        ? props.values.adSlotIds.split(',').map(id => Number(id.trim())).filter(id => !isNaN(id))
        : [];
      form.setFieldsValue({
        ...props.values,
        adSlotIds: adSlotIdsArray,
      });
      // 如果有已选中的广告位ID，加载对应的选项
      if (adSlotIdsArray.length > 0) {
        loadAdSlotOptionsForIds(adSlotIdsArray);
      } else {
        // 如果没有选中的ID，加载默认列表
        loadSlotOptions();
      }
    }
  }, [props.updateModalVisible, props.values]);

  // 加载广告位选项（用于已选中的slotId）
  const loadAdSlotOptionsForIds = async (adSlotIds: number[]) => {
    setLoading(true);
    try {
      // 先加载已选中的广告位
      const selectedSlots: API.AdSlot[] = [];
      for (const adSlotId of adSlotIds) {
        try {
          const resp = await getAdSlot({ adSlotId });
          if (resp.code === 200 && resp.data) {
            selectedSlots.push(resp.data);
          }
        } catch (error) {
          // 忽略单个查询失败
        }
      }

      // 再加载所有广告位列表（用于搜索）
      const allResp = await searchAdSlots({ appId: props.appId });
      const allSlots = allResp.code === 200 && allResp.rows ? allResp.rows : [];

      // 合并已选中的和所有广告位，去重
      const slotMap = new Map<number, API.AdSlot>();
      selectedSlots.forEach(slot => {
        if (slot.adSlotId) {
          slotMap.set(slot.adSlotId, slot);
        }
      });
      allSlots.forEach(slot => {
        if (slot.adSlotId && !slotMap.has(slot.adSlotId)) {
          slotMap.set(slot.adSlotId, slot);
        }
      });

      const options = Array.from(slotMap.values()).map(slot => ({
        label: `${slot.adSlotId} - ${slot.slotName}`,
        value: slot.adSlotId!,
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
      const resp = await searchAdSlots({ appId: props.appId });
      if (resp.code === 200 && resp.rows) {
        const options = resp.rows.map(slot => ({
          label: `${slot.adSlotId} - ${slot.slotName}`,
          value: slot.adSlotId!,
        }));
        setSlotOptions(options);
      }
    } catch (error) {
      message.error('加载广告位列表失败');
    } finally {
      setLoading(false);
    }
  };

  const debouncedSearch = useMemo(
    () =>
      debounce(async (value: string) => {
        if (!value) {
          loadSlotOptions();
          return;
        }
        setLoading(true);
        try {
          const resp = await searchAdSlots({ keyword: value, appId: props.appId });
          if (resp.code === 200 && resp.rows) {
            const options = resp.rows.map((slot) => ({
              label: `${slot.adSlotId} - ${slot.slotName}`,
              value: slot.adSlotId!,
            }));
            setSlotOptions(options);
          }
        } catch (error) {
          message.error('搜索广告位失败');
        } finally {
          setLoading(false);
        }
      }, 300),
    [props.appId],
  );

  useEffect(() => {
    return () => {
      debouncedSearch.cancel();
    };
  }, [debouncedSearch]);

  // 搜索广告位
  const handleSearch = (value: string) => {
    debouncedSearch(value);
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
          // 将adSlotIds数组转换为英文逗号分隔的字符串（adSlotId数组）
          const adSlotIds = Array.isArray(values.adSlotIds)
            ? values.adSlotIds.join(',')
            : '';
          await props.onSubmit({
            ...values,
            adSlotIds,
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
          name="adSlotIds"
          label="广告位ID"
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


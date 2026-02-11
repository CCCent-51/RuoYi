import React, { useEffect, useMemo, useState } from 'react';
import { Modal, message } from 'antd';
import {
  ProForm,
  ProFormDigit,
  ProFormSelect,
  ProFormText,
  ProFormList,
  ProFormTextArea,
} from '@ant-design/pro-components';
import { getAdOrderConfigList } from '@/services/adconfig';
import { addAdMatchStrategy, updateAdMatchStrategy } from '@/services/adconfig/matchStrategy';
import {
  AdMatchStrategyFieldNameEnum,
  AdMatchStrategyFieldNameLabelMap,
  AdMatchStrategyMatchTypeEnum,
  AdMatchStrategyMatchTypeLabelMap,
} from '@/enums/adMatchStrategy';

export type MatchConditionItem = {
  fieldName?: string;
  matchType?: string;
  matchValue?: string;
};

export type UpdateFormProps = {
  onOk: () => void;
  onCancel: () => void;
  updateModalVisible: boolean;
  values: Partial<API.AdMatchStrategyConfig>;
  activeApp?: API.QuickApp;
  activeAppId?: number;
};

const MATCH_VALUE_MAX_LENGTH = 3000;

function validateMatchValue(value?: string): string | undefined {
  if (!value) return '请输入匹配值';
  if (value.length > MATCH_VALUE_MAX_LENGTH) return `匹配值长度不能超过${MATCH_VALUE_MAX_LENGTH}`;
  if (value.includes(' ')) return '匹配值不允许包含空格';
  if (value.includes('，')) return '匹配值仅支持英文逗号分隔';
  if (value.startsWith(',') || value.endsWith(',')) return '匹配值不允许以逗号开头或结尾';
  if (value.includes(',,')) return '匹配值不允许出现连续逗号';
  return undefined;
}

function safeJsonParse<T>(text?: string): T | undefined {
  if (!text) return undefined;
  try {
    return JSON.parse(text) as T;
  } catch (e) {
    return undefined;
  }
}

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const [form] = ProForm.useForm();
  const [configOptions, setConfigOptions] = useState<{ label: string; value: number }[]>([]);
  const [fetching, setFetching] = useState(false);
  const [searchTimer, setSearchTimer] = useState<any>(null);

  const appIdDisplay = useMemo(() => {
    if (props.activeApp) {
      return `${props.activeApp.appName || '-'}（${props.activeApp.appId}）`;
    }
    if (props.activeAppId) {
      return String(props.activeAppId);
    }
    return '-';
  }, [props.activeApp, props.activeAppId]);

  const loadConfigOptions = async (keyword?: string) => {
    if (!props.activeAppId) return;
    setFetching(true);
    try {
      const resp = await getAdOrderConfigList({
        pageNum: 1,
        pageSize: 20,
        appId: props.activeAppId,
        keyword: keyword || undefined,
      });
      const rows = resp.rows || [];
      setConfigOptions(
        rows.map((r) => ({
          value: r.id as number,
          label: `${r.configName || '-'}（${r.id}）`,
        })),
      );
    } catch (e) {
      message.error('获取关联配置失败');
    } finally {
      setFetching(false);
    }
  };

  useEffect(() => {
    if (props.updateModalVisible) {
      form.resetFields();

      const parsed = safeJsonParse<MatchConditionItem[]>(props.values.matchCondition);
      form.setFieldsValue({
        ...props.values,
        appIdDisplay,
        matchConditionList: parsed || [],
      });

      loadConfigOptions();
    }
    return () => {
      if (searchTimer) {
        clearTimeout(searchTimer);
      }
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [props.updateModalVisible]);

  return (
    <Modal
      title={props.values.strategyId ? '编辑策略' : '新建策略'}
      width={720}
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
          const matchConditionList: MatchConditionItem[] = values.matchConditionList || [];
          const fieldNames = matchConditionList
            .map((i) => i.fieldName)
            .filter((v): v is string => !!v);
          const uniqueCount = new Set(fieldNames).size;
          if (uniqueCount < fieldNames.length) {
            message.error('相同的条件字段最多只能有一个');
            return;
          }

          const payload: API.AdMatchStrategyConfig = {
            ...props.values,
            ...values,
            appId: props.activeAppId,
            matchCondition: JSON.stringify(matchConditionList),
          };
          delete (payload as any).appIdDisplay;
          delete (payload as any).matchConditionList;

          const resp = payload.strategyId
            ? await updateAdMatchStrategy(payload)
            : await addAdMatchStrategy(payload);

          if (resp.code === 200) {
            message.success(payload.strategyId ? '更新成功' : '新增成功');
            props.onOk();
            form.resetFields();
            return;
          }
          message.error(resp.msg || '操作失败');
        }}
        submitter={{
          searchConfig: {
            submitText: '确定',
            resetText: '取消',
          },
          resetButtonProps: {
            onClick: () => props.onCancel(),
          },
        }}
      >
        {props.values.strategyId && (
          <ProFormText name="strategyId" label="策略ID" disabled tooltip="策略ID不可编辑" />
        )}

        <ProFormText
          name="appIdDisplay"
          label="快应用ID"
          disabled
          tooltip="快应用ID由当前应用Tab决定，不可编辑"
        />

        <ProFormSelect
          name="configId"
          label="关联配置"
          rules={[{ required: true, message: '请选择关联配置' }]}
          showSearch
          debounceTime={0}
          fieldProps={{
            options: configOptions,
            loading: fetching,
            filterOption: false,
            onSearch: (val: string) => {
              if (searchTimer) clearTimeout(searchTimer);
              const t = setTimeout(() => {
                loadConfigOptions(val);
              }, 400);
              setSearchTimer(t);
            },
          }}
          placeholder="请输入配置ID或名称进行搜索"
        />

        <ProFormDigit
          name="sequence"
          label="序号"
          min={1}
          fieldProps={{ precision: 0 }}
          rules={[{ required: true, message: '请输入序号' }]}
        />

        <ProFormList
          name="matchConditionList"
          label="匹配条件"
          creatorButtonProps={{ creatorButtonText: '新增条件' }}
          min={0}
          itemRender={({ listDom, action }) => (
            <div
              style={{
                display: 'flex',
                gap: 12,
                alignItems: 'flex-start',
                border: '1px solid #f0f0f0',
                borderRadius: 6,
                padding: 12,
                background: '#fafafa',
                marginBottom: 12,
              }}
            >
              <div style={{ flex: 1 }}>{listDom}</div>
              <div style={{ marginTop: 4 }}>{action}</div>
            </div>
          )}
        >
          <div style={{ display: 'flex', gap: 12, alignItems: 'flex-start' }}>
            <div style={{ width: 160 }}>
              <ProFormSelect
                name="fieldName"
                label="字段名"
                rules={[{ required: true, message: '请选择字段名' }]}
                options={Object.values(AdMatchStrategyFieldNameEnum).map((v) => ({
                  label: AdMatchStrategyFieldNameLabelMap[v],
                  value: v,
                }))}
              />
            </div>
            <div style={{ width: 160 }}>
              <ProFormSelect
                name="matchType"
                label="匹配符"
                rules={[{ required: true, message: '请选择匹配符' }]}
                initialValue={AdMatchStrategyMatchTypeEnum.IN}
                options={Object.values(AdMatchStrategyMatchTypeEnum).map((v) => ({
                  label: AdMatchStrategyMatchTypeLabelMap[v],
                  value: v,
                }))}
              />
            </div>
            <div style={{ flex: 1, minWidth: 260 }}>
              <ProFormTextArea
                name="matchValue"
                label="匹配值"
                placeholder="请输入匹配值，支持输入多个，用英文逗号分隔"
                fieldProps={{ autoSize: { minRows: 1, maxRows: 6 }, maxLength: MATCH_VALUE_MAX_LENGTH, showCount: true }}
                rules={[
                  {
                    validator: async (_: any, value: string) => {
                      const err = validateMatchValue(value);
                      if (err) throw new Error(err);
                    },
                  },
                ]}

              />
            </div>
          </div>
        </ProFormList>

      </ProForm>
    </Modal>
  );
};

export default UpdateForm;


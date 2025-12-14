/**
 * 代码位类型枚举
 * 码值到中文名称的映射
 */
export const SlotTypeEnum = {
  'N': '原生',
} as const;

/**
 * 代码位类型选项（用于下拉选择）
 */
export const SlotTypeOptions = [
  { label: '原生', value: 'N' },
];

/**
 * 根据代码位类型代码获取名称
 * @param code 代码位类型代码
 * @returns 代码位类型名称
 */
export function getSlotTypeName(code: string | undefined): string {
  if (!code) return '';
  return SlotTypeEnum[code as keyof typeof SlotTypeEnum] || code;
}


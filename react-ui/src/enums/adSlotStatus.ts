/**
 * 广告位状态枚举
 * 码值到中文名称的映射
 */
export const AdSlotStatusEnum = {
  '0': '启用',
  '1': '未启用',
} as const;

/**
 * 广告位状态选项（用于下拉选择）
 */
export const AdSlotStatusOptions = [
  { label: '启用', value: '0' },
  { label: '未启用', value: '1' },
];

/**
 * 根据状态代码获取名称
 * @param code 状态代码
 * @returns 状态名称
 */
export function getAdSlotStatusName(code: string | undefined): string {
  if (!code) return '';
  return AdSlotStatusEnum[code as keyof typeof AdSlotStatusEnum] || code;
}


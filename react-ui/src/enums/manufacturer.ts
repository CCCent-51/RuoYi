/**
 * 厂商类型枚举
 * 数字到中文名称的映射
 */
export const ManufacturerEnum = {
  '1': '荣耀',
  '2': 'VIVO',
  '3': '华为',
  '4': 'OPPO',
  '5': '小米',
} as const;

/**
 * 厂商类型选项（用于下拉选择）
 */
export const ManufacturerOptions = [
  { label: '荣耀', value: '1' },
  { label: 'VIVO', value: '2' },
  { label: '华为', value: '3' },
  { label: 'OPPO', value: '4' },
  { label: '小米', value: '5' },
];

/**
 * 根据厂商代码获取名称
 * @param code 厂商代码
 * @returns 厂商名称
 */
export function getManufacturerName(code: string | number | undefined): string {
  if (!code) return '';
  return ManufacturerEnum[String(code) as keyof typeof ManufacturerEnum] || String(code);
}



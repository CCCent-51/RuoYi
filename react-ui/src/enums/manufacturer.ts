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

/**
 * 将JSON数组字符串转换为厂商名称数组
 * @param jsonStr JSON数组字符串，例如："[1,2,3]"
 * @returns 厂商名称数组，例如：["荣耀", "VIVO", "华为"]
 */
export function parseManufacturerNames(jsonStr: string | undefined): string[] {
  if (!jsonStr) return [];
  try {
    const codes: string[] = JSON.parse(jsonStr);
    return codes.map(code => getManufacturerName(code)).filter(name => name);
  } catch (e) {
    return [];
  }
}

/**
 * 将厂商名称数组转换为JSON数组字符串
 * @param names 厂商名称数组，例如：["荣耀", "VIVO"]
 * @returns JSON数组字符串，例如："[1,2]"
 */
export function formatManufacturerNames(names: string[]): string {
  if (!names || names.length === 0) return '[]';
  const codeMap: Record<string, string> = {};
  Object.entries(ManufacturerEnum).forEach(([code, name]) => {
    codeMap[name] = code;
  });
  const codes = names
    .map(name => codeMap[name])
    .filter(code => code);
  return JSON.stringify(codes);
}

/**
 * 将数字数组转换为JSON数组字符串
 * @param codes 厂商代码数组，例如：[1, 2, 3]
 * @returns JSON数组字符串，例如："[1,2,3]"
 */
export function formatManufacturerCodes(codes: (string | number)[]): string {
  if (!codes || codes.length === 0) return '[]';
  return JSON.stringify(codes.map(code => String(code)));
}

/**
 * 将JSON数组字符串转换为数字数组
 * @param jsonStr JSON数组字符串，例如："[1,2,3]"
 * @returns 数字数组，例如：["1", "2", "3"]
 */
export function parseManufacturerCodes(jsonStr: string | undefined): string[] {
  if (!jsonStr) return [];
  try {
    const codes: (string | number)[] = JSON.parse(jsonStr);
    return codes.map(code => String(code));
  } catch (e) {
    return [];
  }
}


/**
 * 广告类型枚举
 * 码值到中文名称的映射
 */
export const AdTypeEnum = {
  'B': 'Banner',
  'N': '信息流广告',
  'S': '开屏广告',
  'R': '激励视频广告',
  'I': '插屏广告',
  'M': '互推盒子广告',
} as const;

/**
 * 广告类型选项（用于下拉选择）
 */
export const AdTypeOptions = [
  { label: 'Banner', value: 'B' },
  { label: '信息流广告', value: 'N' },
  { label: '开屏广告', value: 'S' },
  { label: '激励视频广告', value: 'R' },
  { label: '插屏广告', value: 'I' },
  { label: '互推盒子广告', value: 'M' },
];

/**
 * 根据广告类型代码获取名称
 * @param code 广告类型代码
 * @returns 广告类型名称
 */
export function getAdTypeName(code: string | undefined): string {
  if (!code) return '';
  return AdTypeEnum[code as keyof typeof AdTypeEnum] || code;
}


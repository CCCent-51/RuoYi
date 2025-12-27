/**
 * 价格模式枚举与下拉选项
 */
export const PriceModeEnum = {
  'M': '托管(低价)',
  'B': 'bidding',
} as const;

export const PriceModeOptions = [
  { label: '托管(低价)', value: 'M' },
  { label: 'bidding', value: 'B' },
];

export function getPriceModeName(code: string | undefined): string {
  if (!code) return '';
  return PriceModeEnum[code as keyof typeof PriceModeEnum] || code;
}



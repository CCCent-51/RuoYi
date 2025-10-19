/**
 * 公开页面配置
 * 这些页面不需要登录即可访问
 */
export const PUBLIC_PAGES = [
  '/user/login',
  '/privacy-policy',
] as const;

/**
 * 检查指定路径是否为公开页面
 * @param pathname 页面路径
 * @returns 是否为公开页面
 */
export const isPublicPage = (pathname: string): boolean => {
  return PUBLIC_PAGES.includes(pathname as any);
};

/**
 * 获取所有公开页面路径
 * @returns 公开页面路径数组
 */
export const getPublicPages = (): readonly string[] => {
  return PUBLIC_PAGES;
};

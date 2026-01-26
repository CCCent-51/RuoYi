/**
 * 公开页面配置
 * 这些页面不需要登录即可访问
 */
export const PUBLIC_PAGES = [
  '/user/login',
  '/privacy-policy',
  '/app/policies',
] as const;

/**
 * 检查指定路径是否为公开页面
 * @param pathname 页面路径
 * @returns 是否为公开页面
 */
export const isPublicPage = (pathname: string): boolean => {
  // 先检查精确匹配的白名单
  if (PUBLIC_PAGES.includes(pathname as any)) return true;

  // 放行所有 /app/policies 下的页面，包含未来新增的文档页面
  if (pathname.startsWith('/app/policies')) return true;
  // 兼容现有的单页隐私政策路由（与 PrivacyPolicy.tsx 相同风格）
  const publicAppPages = [
    '/app/policies/duocai-weather-privacy',
    '/app/policies/duocai-weather-agreement',
    '/app/policies/qingyang-sport-privacy',
    '/app/policies/qingyang-sport-agreement',
    '/app/policies/zhimei-food-privacy',
    '/app/policies/zhimei-food-agreement',
  ];
  if (publicAppPages.includes(pathname)) return true;

  return false;
};

/**
 * 获取所有公开页面路径
 * @returns 公开页面路径数组
 */
export const getPublicPages = (): readonly string[] => {
  return PUBLIC_PAGES;
};

/**
 * 日志分析中心 - 路由配置
 * 
 * 使用说明：
 * 1. 将此配置添加到 src/router/index.js 的 constantRoutes 或 动态路由中
 * 2. 确保已经导入 Layout 组件
 * 3. 使用懒加载方式导入页面组件
 */
import Layout from '@/layout'

export const analyticsRoutes = {
  path: '/analytics',
  component: Layout,
  redirect: '/analytics/dashboard',
  name: 'Analytics',
  meta: {
    title: '日志分析',
    icon: 'chart'
  },
  children: [
    // 分析概览
    {
      path: 'dashboard',
      component: () => import('@/views/analytics/dashboard/index'),
      name: 'AnalyticsDashboard',
      meta: {
        title: '分析概览',
        icon: 'dashboard',
        noCache: false
      }
    },
    // 登录趋势
    {
      path: 'login-trend',
      component: () => import('@/views/analytics/login/trend/index'),
      name: 'LoginTrend',
      meta: {
        title: '登录趋势',
        icon: 'line-chart',
        noCache: false
      }
    },
    // 地理分布
    {
      path: 'login-geo',
      component: () => import('@/views/analytics/login/geo/index'),
      name: 'LoginGeo',
      meta: {
        title: '地理分布',
        icon: 'location',
        noCache: false
      }
    },
    // 设备统计
    {
      path: 'login-device',
      component: () => import('@/views/analytics/login/device/index'),
      name: 'LoginDevice',
      meta: {
        title: '设备统计',
        icon: 'monitor',
        noCache: false
      }
    },
    // 安全审计
    {
      path: 'login-security',
      component: () => import('@/views/analytics/login/security/index'),
      name: 'LoginSecurity',
      meta: {
        title: '安全审计',
        icon: 'lock',
        noCache: false
      }
    }
  ]
}

/**
 * 集成方式：
 * 
 * 方式1：添加到静态路由（推荐开发测试时使用）
 * 
 * // 在 src/router/index.js 中
 * import { analyticsRoutes } from './routes/analytics'
 * 
 * export const constantRoutes = [
 *   // ... 其他路由
 *   analyticsRoutes  // 添加日志分析路由
 * ]
 * 
 * 
 * 方式2：添加到动态路由（推荐生产环境）
 * 
 * 若依系统支持从数据库加载动态路由，只需：
 * 1. 执行 sql/analytics_menu.sql 插入菜单数据
 * 2. 重启后端服务
 * 3. 前端会自动加载菜单和路由
 * 
 * 
 * 注意事项：
 * 1. 确保 component 路径与实际文件路径一致
 * 2. icon 名称需要在 src/assets/icons 中存在
 * 3. 权限标识需要与后端配置一致
 */

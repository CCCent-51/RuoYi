// File: src/permission.js
import router from './router'
import store from './store'
import { Message } from 'element-ui'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isPathMatch } from '@/utils/validate'

// 引入工具类
import { getCorrectedDate, updateServerOffset, licenseTokenUtil } from '@/utils/fingerprint';
import { licenseApi } from '@/api/licenseApi';

const ACTIVATION_PATH = '/activation';
const LOGIN_PATH = '/login';

NProgress.configure({ showSpinner: false })

const whiteList = ['/login', '/register', '/activation']
const isWhiteList = (path) => whiteList.some(pattern => isPathMatch(pattern, path))

/**
 * 校验本地 Token 是否有效（带校准时间）
 */
function hasValidLicenseToken() {
  const encryptedToken = localStorage.getItem('license_token');
  if (!encryptedToken) return false;

  try {
    const payload = licenseTokenUtil.decryptToken(encryptedToken);
    if (!payload) return false;

    const expiry = new Date(payload.expiry);
    const currentTime = getCorrectedDate();
    // 调试日志：console.log('当前时间:', currentTime, '过期时间:', expiry);
    return currentTime <= expiry;
  } catch (e) {
    return false;
  }
}

/**
 * 核心验证逻辑
 */
async function checkLicenseValid() {
  // 1. 先看本地是否有效
  if (hasValidLicenseToken()) return true;

  // 2. 本地无效则尝试在线刷新（向后端确认）
  try {
    const result = await licenseApi.refreshToken();
    if (result && result.code === 200) {
      if (result.serverTime) updateServerOffset(result.serverTime);
      // 刷新成功后，后端通常会给新的token或延长有效期，这里确认为true
      return true;
    }
  } catch (e) {
    return false;
  }
  return false;
}

router.beforeEach(async (to, from, next) => {
  NProgress.start()

  if (getToken()) {
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else {
      // 🚨 第一步：许可证强制校验 (排除白名单和激活页自己)
      if (to.path !== ACTIVATION_PATH) {
        // 直接调用 Vuex 中的 action 统一获取状态
        const stats = await store.dispatch('license/getActivationDetail')

        // 🚨 这里的判断逻辑必须严谨：
        // 如果后端返回 code 错误，或者 remainingDownloads/expiryDate 不合法
        if (!stats || stats.remainingDownloads === undefined) {
          Message.error('系统未授权，请先激活')
          next({ path: ACTIVATION_PATH, replace: true })
          NProgress.done()
          return // 必须 return，防止继续往下走
        }
      }

      // 第二步：处理原有的路由逻辑
      if (store.getters.roles.length === 0) {
        try {
          await store.dispatch('GetInfo')
          const accessRoutes = await store.dispatch('GenerateRoutes')
          router.addRoutes(accessRoutes)
          next({ ...to, replace: true })
        } catch (error) {
          await store.dispatch('LogOut')
          next('/login')
        }
      } else {
        next()
      }
    }
  } else {
    if (whiteList.indexOf(to.path) !== -1) {
      next()
    } else {
      next(`/login?redirect=${to.fullPath}`)
      NProgress.done()
    }
  }
})

router.afterEach(() => NProgress.done())

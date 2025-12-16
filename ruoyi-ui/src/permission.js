// File: src/permission.js

import router from './router'
import store from './store'
import { Message } from 'element-ui'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isPathMatch } from '@/utils/validate'
import { isRelogin } from '@/utils/request'

// 🚨 引入您的工具类 - 确保路径正确
import { fingerprintGenerator, licenseTokenUtil } from '@/utils/fingerprint';
// 🚨 引入API接口
import { licenseApi } from '@/api/licenseApi';

// 🚨 许可证激活页面路径 - 根据您的实际路由配置调整
const ACTIVATION_PATH = '/activation'; // 或者 '/license/activation'
// 🚨 首页路径
const HOME_PATH = '/';

NProgress.configure({ showSpinner: false })

const whiteList = ['/login', '/register']

const isWhiteList = (path) => {
  return whiteList.some(pattern => isPathMatch(pattern, path))
}

// ----------------------------------------------------------------------
// 1. 校验函数：快速本地校验
// ----------------------------------------------------------------------

/**
 * 【同步】检查本地是否存在有效的许可证 Token (快速判断)
 * @returns {boolean} Token 在本地有效且未过期
 */
function hasValidLicenseToken() {
  const encryptedTokenT = localStorage.getItem('license_token');
  if (!encryptedTokenT) return false;

  try {
    const payload = licenseTokenUtil.decryptToken(encryptedTokenT);
    if (!payload) return false;

    const expiry = new Date(payload.expiry);
    const currentTime = new Date();

    // 检查时效性
    if (currentTime > expiry) {
      console.log('许可证已过期');
      localStorage.removeItem('license_token');
      return false;
    }

    // 🚨 可选：检查硬件指纹（如果您的业务需要严格绑定）
    // const currentHash = fingerprintGenerator.getHardwareFingerprint();
    // if (currentHash !== payload.hash) {
    //   console.log('硬件指纹不匹配');
    //   localStorage.removeItem('license_token');
    //   return false;
    // }

    return true;
  } catch (e) {
    console.error("本地许可证Token验证失败（解密错误）:", e);
    localStorage.removeItem('license_token');
    return false;
  }
}

// ----------------------------------------------------------------------
// 2. 异步校验/刷新函数
// ----------------------------------------------------------------------

/**
 * 【异步】当本地 Token 丢失或损坏时，尝试向服务器请求 Token 刷新
 * @returns {Promise<boolean>} 返回Promise，表示最终是否确认已激活
 */
async function checkLicenseStatusAndRefresh() {
  try {
    // 🚨 使用您的API实例调用刷新接口
    const result = await licenseApi.refreshToken();
    if (result && result.code === 200) {
      console.log("Token刷新成功");
      return true;
    } else {
      console.warn("Token刷新失败:", result?.msg || '未知错误');
      localStorage.removeItem('license_token');
      return false;
    }
  } catch (error) {
    console.error("在线检查和刷新失败:", error);
    localStorage.removeItem('license_token');
    return false;
  }
}

/**
 * 【异步】检查许可证状态（不刷新Token）
 * @returns {Promise<boolean>} 许可证是否有效
 */
async function checkLicenseStatus() {
  try {
    const hardwareHash = await fingerprintGenerator.generateStableFingerprint();
    const result = await licenseApi.checkLicenseStatus({ hardwareHash });

    return result && result.data === true;
  } catch (error) {
    console.error("检查许可证状态失败:", error);
    return false;
  }
}

// ----------------------------------------------------------------------
// 3. 路由守卫优化版本
// ----------------------------------------------------------------------

router.beforeEach(async (to, from, next) => {
  NProgress.start()

  if (getToken()) {
    // 用户已登录
    to.meta.title && store.dispatch('settings/setTitle', to.meta.title)

    if (to.path === '/login') {
      // 已登录用户访问登录页，重定向到首页
      next({ path: '/' })
      NProgress.done()
    } else if (isWhiteList(to.path)) {
      // 在白名单中，直接放行
      next()
    } else {
      // 需要权限验证的路由
      if (store.getters.roles.length === 0) {
        // 首次加载或角色信息丢失，重新获取用户信息
        isRelogin.show = true

        try {
          await store.dispatch('GetInfo')
          isRelogin.show = false

          // 🚨 关键：检查许可证状态
          const isLicenseValid = await validateLicense(to, next)
          if (!isLicenseValid) {
            return // validateLicense 内部会处理跳转
          }

          // 许可证有效，生成路由
          store.dispatch('GenerateRoutes').then(accessRoutes => {
            router.addRoutes(accessRoutes)
            // 确保路由守卫重新执行，带着完整的权限信息
            next({ ...to, replace: true })
          }).catch(e => {
            // 路由生成失败，视为严重错误
            Message.error('路由生成失败，请重新登录。');
            store.dispatch('LogOut').then(() => next(`/login`));
          });

          // 确保路由守卫重新执行
          next({ ...to, replace: true })

        } catch (error) {
          // 获取用户信息失败
          console.error('获取用户信息失败:', error)
          isRelogin.show = false
          await store.dispatch('LogOut')
          Message.error(error.message || '获取用户信息失败')
          next('/login')
        }
      } else {
        // 已有角色信息，直接验证许可证
        const isLicenseValid = await validateLicense(to, next)
        if (!isLicenseValid) {
          return // validateLicense 内部会处理跳转
        }

        // 许可证有效，放行
        next()
      }
    }
  } else {
    // 未登录用户
    if (isWhiteList(to.path)) {
      next()
    } else {
      next(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
      NProgress.done()
    }
  }
})

/**
 * 🚨 新增：统一的许可证验证逻辑
 */
async function validateLicense(to, next) {
  // 1. 快速本地校验
  const hasValidToken = hasValidLicenseToken()

  if (!hasValidToken) {
    // 本地Token无效，尝试在线刷新
    const refreshSuccess = await checkLicenseStatusAndRefresh()

    if (!refreshSuccess) {
      // 刷新失败，需要激活
      if (to.path === ACTIVATION_PATH || to.path === HOME_PATH) {
        // 允许访问激活页和首页
        next()
        return false // 返回false表示许可证无效，但允许访问当前页面
      } else {
        // 其他页面重定向到激活页
        Message.warning('许可证无效，请完成软件激活')
        next({ path: ACTIVATION_PATH, replace: true })
        NProgress.done()
        return false
      }
    } else {
      // 刷新成功，重新检查本地Token
      const newTokenValid = hasValidLicenseToken()
      if (!newTokenValid) {
        Message.error('许可证刷新失败，请重新激活')
        next({ path: ACTIVATION_PATH, replace: true })
        NProgress.done()
        return false
      }
    }
  }

  // 2. 许可证有效，但如果当前在激活页，重定向到首页
  if (to.path === ACTIVATION_PATH) {
    Message.success('许可证有效，跳转到首页')
    next({ path: HOME_PATH, replace: true })
    NProgress.done()
    return false
  }

  return true
}

router.afterEach(() => {
  NProgress.done()
})

// 🚨 导出工具函数，供其他组件使用
export {
  hasValidLicenseToken,
  checkLicenseStatusAndRefresh,
  checkLicenseStatus,
  validateLicense
}

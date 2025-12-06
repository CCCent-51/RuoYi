// File: src/permission.js

import router from './router'
import store from './store'
import { Message } from 'element-ui'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isPathMatch } from '@/utils/validate'
import { isRelogin } from '@/utils/request'
// 引入你的工具类
import { getHardwareFingerprint, decryptToken } from '@/utils/licenseUtils';
// 🚨 引入新的刷新接口
import { refreshTokenAPI } from '@/api/activation'; // 假设API封装在这个文件中

// 🚨 许可证激活页面路径
const ACTIVATION_PATH = '/activation';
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
    const payload = decryptToken(encryptedTokenT);
    if (!payload) return false;

    const expiry = new Date(payload.expiry);
    const currentHash = getHardwareFingerprint();

    // 检查时效性和硬件指纹
    if (new Date() > expiry || currentHash !== payload.hash) {
      localStorage.removeItem('license_token');
      return false;
    }
    return true;
  } catch (e) {
    console.error("Local license token validation failed (Decryption error).", e);
    localStorage.removeItem('license_token');
    return false;
  }
}

// ----------------------------------------------------------------------
// 2. 异步校验/刷新函数
// ----------------------------------------------------------------------

/**
 * 【异步】当本地 Token 丢失或损坏时，尝试向服务器请求 Token 刷新。
 * 成功刷新则存储新 Token。
 * @returns {Promise<boolean>} 返回Promise，表示最终是否确认已激活。
 */
async function checkLicenseStatusAndRefresh() {
  // 如果本地 Token 已经通过 hasValidLicenseToken 校验，则不应进入此异步函数。
  const hardwareHash = getHardwareFingerprint();

  try {
    const response = await refreshTokenAPI({ hardwareHash });

    // 假设后端成功返回 R.ok("msg", newToken)
    const newToken = response.data;

    if (response.code === 200 && newToken) {
      // 刷新成功，将新 Token 存储到本地
      localStorage.setItem('license_token', newToken);
      console.log("Token refreshed successfully.");
      return true;
    }

    // 刷新失败，许可证已失效或未激活
    localStorage.removeItem('license_token');
    return false;

  } catch (e) {
    // 网络错误或后端返回 4xx/5xx 错误，为了安全返回 false
    console.error("Online check and refresh failed.", e);
    localStorage.removeItem('license_token');
    return false;
  }
}


// ----------------------------------------------------------------------
// 3. 路由守卫 `router.beforeEach`
// ----------------------------------------------------------------------

router.beforeEach((to, from, next) => {
  NProgress.start()
  if (getToken()) {
    to.meta.title && store.dispatch('settings/setTitle', to.meta.title)

    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else if (isWhiteList(to.path)) {
      next()
    } else {
      if (store.getters.roles.length === 0) {
        isRelogin.show = true
        // 【第一步：用户首次加载/Token过期后重新登录】
        store.dispatch('GetInfo').then(() => {
          isRelogin.show = false

          // 🚨 关键：使用 then().finally() 确保无论成功失败，都执行路由跳转或加载
          checkLicenseStatusAndRefresh().then(isActivated => {
            if (isActivated) {
              // 校验通过，加载路由
              store.dispatch('GenerateRoutes').then(accessRoutes => {
                router.addRoutes(accessRoutes)
                // 确保路由守卫重新执行，带着完整的权限信息
                next({ ...to, replace: true })
              }).catch(e => {
                // 路由生成失败，视为严重错误
                Message.error('路由生成失败，请重新登录。');
                store.dispatch('LogOut').then(() => next(`/login`));
              });

            } else {
              // 校验失败（Token 无效/过期/刷新失败），强制跳转到激活页
              // 必须使用 replace: true 确保浏览历史不留下痕迹
              Message.warning('许可证失效，请完成软件激活。');
              next({ path: ACTIVATION_PATH, replace: true });
              NProgress.done();
            }
          }).catch(e => {
            // 捕获异步校验/刷新接口的网络错误
            console.error("Async check failed due to network or server error:", e);
            Message.error('网络错误或服务器无法验证许可证状态，请重试。');
            // 即使网络错误，也应该允许用户进入激活页尝试解决问题
            next({ path: ACTIVATION_PATH, replace: true });
            NProgress.done();
          });

        }).catch(err => {
          // GetInfo 本身失败（用户身份验证失败）
          store.dispatch('LogOut').then(() => {
            Message.error(err)
            next({ path: '/' })
          })
        })
      } else {
        // 【第二步：用户已获取权限后，进行路由跳转】
        // 此时依赖快速的本地校验，因为异步校验已在 GetInfo 阶段完成

        if (!hasValidLicenseToken()) {
          // A. 许可证本地校验失败 (例如：Token 过期)
          if (to.path === ACTIVATION_PATH || to.path === HOME_PATH) {
            next(); // 允许访问
          } else {
            // 阻止访问其他页面，强制重定向到激活页
            Message.warning('请先完成软件激活。');
            next({ path: ACTIVATION_PATH, replace: true });
            NProgress.done();
          }
        } else {
          // B. 许可证已激活 (本地校验通过)
          if (to.path === ACTIVATION_PATH) {
            // 如果已激活但仍在激活页，重定向到首页
            next({ path: HOME_PATH, replace: true });
          } else {
            next(); // 允许访问其他路由
          }
        }
      }
    }
  } else {
    // ... (未登录用户逻辑不变)
    if (isWhiteList(to.path)) {
      next()
    } else {
      next(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

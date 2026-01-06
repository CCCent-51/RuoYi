import axios from 'axios'
import {Notification, Message, MessageBox} from 'element-ui'
import { getToken } from '@/utils/auth'
import errorCode from '@/utils/errorCode'
import { fingerprintGenerator, getCorrectedDate, licenseTokenUtil } from '@/utils/fingerprint'
import store from "@/store";
import router from "@/router";

export let isRelogin = { show: false }

axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8'

const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API,
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(async config => {
  const isToken = (config.headers || {}).isToken === false
  if (getToken() && !isToken) {
    config.headers['Authorization'] = 'Bearer ' + getToken()
  }

  // 这里的白名单不需要拦截授权校验
  const licenseWhiteList = ['/login', '/getInfo', '/getRouters', '/captcha/get', '/captcha/check', '/license/activate', '/license/refresh'];
  const isCheckingLicense = !licenseWhiteList.some(url => config.url.includes(url));

  if (isCheckingLicense) {
    // 注入硬件指纹
    const hash = await fingerprintGenerator.generateStableFingerprint();
    config.headers['X-Hardware-Hash'] = hash;

    // 前端预校验：如果本地判断已过期，拦截请求
    const encryptedToken = localStorage.getItem('license_token');
    if (encryptedToken) {
      const payload = licenseTokenUtil.decryptToken(encryptedToken);
      if (payload && new Date(payload.expiry) < getCorrectedDate()) {
        // 🚨 优化点：仅抛出错误，不再此处处理跳转
        return Promise.reject(new Error('LICENSE_EXPIRED'));
      }
    }
  }

  return config
}, error => {
  return Promise.reject(error)
})

// 响应拦截器
service.interceptors.response.use(res => {
    // ========== 新增：判断是否为blob类型响应，若是直接返回原始res ==========
    const requestConfig = res.config;
    // 方式1：通过请求头标记判断
    const isBlobResponse = requestConfig.headers?.isBlob === true;
    // 方式2：通过responseType判断（双重保险）
    const responseType = requestConfig.responseType || '';
    if (isBlobResponse || responseType.toLowerCase() === 'blob') {
      // 直接返回原始响应对象，不做res.data包装
      return res;
    }

    const code = res.data.code || 200
    const msg = errorCode[code] || res.data.msg || errorCode['default']

    if (code === 401) {
      if (!isRelogin.show) {
        isRelogin.show = true;
        MessageBox.confirm('登录状态已过期，您可以继续留在该页面，或者重新登录', '系统提示', { confirmButtonText: '重新登录', cancelButtonText: '取消', type: 'warning' }).then(() => {
          isRelogin.show = false;
          store.dispatch('LogOut').then(() => {
            location.href = '/index';
          })
        }).catch(() => {
          isRelogin.show = false;
        });
      }
      return Promise.reject('无效的会话，或者会话已过期，请重新登录。')
    }
    // 🚨 核心优化：处理授权过期错误码
    else if (code === 403 || code === 602) {
      // 1. 同步 Vuex 状态，这会触发 Sidebar 的 UI 变动
      store.commit('license/SET_ACTIVATION_STATUS', false);
      // 1. 提示用户，但不再强制 router.push 跳转
      Message({
        message: '软件授权已失效，请重新激活',
        type: 'error',
        duration: 5000
      });

      // 2. 如果当前不在首页，强制跳转回首页
      if (router.currentRoute.path !== '/index' && router.currentRoute.path !== '/') {
        router.push('/index');
      }

      return Promise.reject(new Error('LICENSE_EXPIRED'))
    }
    else if (code !== 200) {
      Notification.error({ title: msg })
      return Promise.reject('error')
    } else {
      return res.data
    }
  },
  error => {
    // ========== 新增：blob请求异常处理（可选，优化体验） ==========
    const requestConfig = error.config;
    const isBlobResponse = requestConfig?.headers?.isBlob === true || requestConfig?.responseType?.toLowerCase() === 'blob';
    if (isBlobResponse) {
      Message({ message: 'Excel导出失败，请检查后端服务', type: 'error', duration: 5 * 1000 });
      return Promise.reject(error);
    }

    let { message } = error;

    // 🚨 优化点：统一处理预校验拦截的错误
    if (error.message === "LICENSE_EXPIRED") {
      store.commit('license/SET_ACTIVATION_STATUS', false);
      // 如果不在首页则跳转
      if (router.currentRoute.path !== '/index') router.push('/index');
    } else if (message == "Network Error") {
      message = "后端接口连接异常"
    } else if (message.includes("timeout")) {
      message = "系统接口请求超时"
    } else if (message.includes("Request failed with status code")) {
      message = "系统接口" + message.substr(message.length - 3) + "异常"
    }

    Message({ message: message, type: 'error', duration: 5 * 1000 })
    return Promise.reject(error)
  }
)

export default service

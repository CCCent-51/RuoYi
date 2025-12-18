import axios from 'axios'
import { Notification, MessageBox, Message, Loading } from 'element-ui'
import store from '@/store'
import { getToken } from '@/utils/auth'
import errorCode from '@/utils/errorCode'
import { tansParams, blobValidate } from "@/utils/ruoyi"
import cache from '@/plugins/cache'
import { saveAs } from 'file-saver'
import { fingerprintGenerator, getCorrectedDate, licenseTokenUtil } from '@/utils/fingerprint'
import router from '@/router' // 🚨 必须引入 router 用于跳转

let downloadLoadingInstance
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

  const licenseWhiteList = ['/login', '/getInfo', '/getRouters', '/captchaImage', '/license/activate', '/license/refresh'];
  const isCheckingLicense = !licenseWhiteList.some(url => config.url.includes(url));

  if (isCheckingLicense) {
    const hash = await fingerprintGenerator.generateStableFingerprint();
    config.headers['X-Hardware-Hash'] = hash;

    // 🚨 前端预校验：如果本地判断已过期，直接拦截请求，不发往后端
    const encryptedToken = localStorage.getItem('license_token');
    if (encryptedToken) {
      const payload = licenseTokenUtil.decryptToken(encryptedToken);
      if (payload && new Date(payload.expiry) < getCorrectedDate()) {
        // 发现过期，直接抛出错误进入响应拦截器的 error 处理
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
    // 🚨 关键修改：处理授权过期错误码（假设后端返回 403 或 602 代表授权问题）
    else if (code === 403 || code === 602) {
      Message({ message: '您的软件授权已过期，请重新激活', type: 'error', duration: 3000 });

      // 强制跳转到激活页面
      if (router.currentRoute.path !== '/activation') {
        router.push('/activation');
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
    let { message } = error;

    // 🚨 处理请求拦截器抛出的 LICENSE_EXPIRED 或者后端返回的 500 错误
    if (message === "LICENSE_EXPIRED") {
      message = "软件授权已过期，请重新激活";
      if (router.currentRoute.path !== '/activation') {
        router.push('/activation');
      }
    }

    if (message == "Network Error") {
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

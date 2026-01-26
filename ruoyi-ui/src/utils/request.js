import axios from 'axios'
import { Notification, Message, MessageBox } from 'element-ui'
import { getToken } from '@/utils/auth'
import errorCode from '@/utils/errorCode'
import store from "@/store"
import router from "@/router"

export let isRelogin = { show: false }

axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8'

const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API,
  timeout: 30000 // 建议增加到 30s 应对 VPN 环境
})

// --- 请求追踪映射表 ---
const pendingMap = new Map();

/**
 * 生成唯一的请求 Key
 */
function getRequestKey(config) {
  const { method, url, params, data } = config;
  // 特殊处理：某些请求如果不需要自动取消重复，可以在 config 中传入 repeat: true
  return [method, url, JSON.stringify(params), JSON.stringify(data)].join('&');
}

/**
 * 添加请求到追踪表
 */
function addPending(config) {
  // 如果配置了 repeat: true，则不进行重复校验（用于如文件同时上传等场景）
  if (config.repeat) return;

  const requestKey = getRequestKey(config);
  config.cancelToken = config.cancelToken || new axios.CancelToken((cancel) => {
    if (!pendingMap.has(requestKey)) {
      pendingMap.set(requestKey, cancel);
    }
  });
}

/**
 * 移除追踪记录
 */
function removePending(config) {
  const requestKey = getRequestKey(config);
  if (pendingMap.has(requestKey)) {
    const cancel = pendingMap.get(requestKey);
    cancel(requestKey); // 执行取消
    pendingMap.delete(requestKey);
  }
}

/**
 * 【关键】供路由守卫调用：清空所有正在进行的请求
 */
export const clearPending = () => {
  for (const [key, cancel] of pendingMap) {
    cancel('ROUTE_CHANGE');
  }
  pendingMap.clear();
};

// ================== 请求拦截器 ==================
service.interceptors.request.use(config => {
  // 1. 处理重复请求（若切换路由太快，这里会取消掉之前的重复接口）
  removePending(config);
  addPending(config);

  const isToken = (config.headers || {}).isToken === false
  if (getToken() && !isToken) {
    config.headers['Authorization'] = 'Bearer ' + getToken()
  }
  return config
}, error => {
  return Promise.reject(error)
})

// ================== 响应拦截器 ==================
service.interceptors.response.use(res => {
    // 1. 只要响应回来了，立即从追踪表中移除，防止影响下次请求
    removePending(res.config);

    const requestConfig = res.config;
    // 判断是否为 blob 类型响应
    const isBlobResponse = requestConfig.headers?.isBlob === true ||
      (requestConfig.responseType && requestConfig.responseType.toLowerCase() === 'blob');

    if (isBlobResponse) {
      return res; // Blob 请求直接返回原始对象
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
    else if (code === 403 || code === 602) {
      store.commit('license/SET_ACTIVATION_STATUS', false);
      Message({ message: '软件授权已失效，请重新激活', type: 'error', duration: 5000 });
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
    // 关键：即使出错（包括被取消的请求），也要移除记录
    if (error.config) {
      removePending(error.config);
    }

    // 如果是用户主动取消（路由跳转或重复点击），不弹出错误提示
    if (axios.isCancel(error)) {
      console.log('Request canceled:', error.message);
      return Promise.reject(error);
    }

    const requestConfig = error.config;
    const isBlobResponse = requestConfig?.headers?.isBlob === true || requestConfig?.responseType?.toLowerCase() === 'blob';
    if (isBlobResponse) {
      Message({ message: '文件处理异常', type: 'error', duration: 5 * 1000 });
      return Promise.reject(error);
    }

    let { message } = error;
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

import axios from 'axios'
import { Notification, Message, MessageBox } from 'element-ui'
import { getToken } from '@/utils/auth'
import errorCode from '@/utils/errorCode'
import store from "@/store"
import router from "@/router"
import crypto from '@/utils/crypto'

export let isRelogin = { show: false }
axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8'

const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API,
  timeout: 30000
})

// --- 请求追踪逻辑 (保持不变) ---
const pendingMap = new Map();
function getRequestKey(config) {
  const { method, url, params, data } = config;
  return [method, url, JSON.stringify(params), JSON.stringify(data)].join('&');
}
function addPending(config) {
  if (config.repeat) return;
  const requestKey = getRequestKey(config);
  config.cancelToken = config.cancelToken || new axios.CancelToken((cancel) => {
    if (!pendingMap.has(requestKey)) pendingMap.set(requestKey, cancel);
  });
}
function removePending(config) {
  const requestKey = getRequestKey(config);
  if (pendingMap.has(requestKey)) {
    const cancel = pendingMap.get(requestKey);
    cancel(requestKey);
    pendingMap.delete(requestKey);
  }
}
export const clearPending = () => {
  for (const [key, cancel] of pendingMap) cancel('ROUTE_CHANGE');
  pendingMap.clear();
};

// ================== 请求拦截器 ==================
service.interceptors.request.use(config => {
  removePending(config);
  addPending(config);

  if (getToken() && config.headers?.isToken !== false) {
    config.headers['Authorization'] = 'Bearer ' + getToken()
  }

  // 1. 定义白名单和特殊处理标识
  const isFileUpload = config.headers['Content-Type'] === 'multipart/form-data';
  const whiteList = ['/login', '/activate', '/captcha', '/api/v1/gateway']; // gateway本身也要放行
  const isWhiteList = whiteList.some(path => config.url.includes(path));

  // 2. 统一网关转发逻辑
  if (!isFileUpload && !isWhiteList) {
    // 构造内部转发协议包
    const internalRequest = {
      action: config.url, // 原始请求路径，例如: /system/user/list
      method: config.method.toUpperCase(), // 原始请求方法
      params: config.method.toUpperCase() === 'GET' ? config.params : config.data // 统一参数
    };

    // 3. 核心篡改：将所有请求指向网关入口
    // 注意：所有业务请求都会变成 POST 发送给网关
    config.url = '/api/v1/gateway';
    config.method = 'post';

    // 加密整个协议包
    config.data = {
      payload: crypto.encrypt(JSON.stringify(internalRequest))
    };

    // 清空原始的 params (防止 GET 请求的参数依然挂在 URL 后面)
    config.params = {};
  }
  return config
}, error => Promise.reject(error))

// ================== 响应拦截器 ==================
service.interceptors.response.use(res => {
    removePending(res.config);

    // --- 【关键修改】全量解密逻辑 ---
    // 如果返回的数据包含 payload 字段，说明是加密响应
    if (res.data && res.data.payload) {
      const { payload } = res.data; // 确保只拿 payload 字符串
      const decryptedBody = crypto.decrypt(payload);

      if (decryptedBody) {
        // 成功解密后，覆盖 res.data
        res.data = decryptedBody;
      } else {
        // 解密失败，为了防止后续业务代码 crash，给一个默认结构
        res.data = { code: 500, msg: "数据解析异常", data: null };
        return Promise.reject(new Error("DECRYPT_ERROR"));
      }
    }

    const licenseStatus = res.headers['x-license-status'];
    if (licenseStatus === '0') {
      store.commit('license/SET_ACTIVATION_STATUS', false);
      if (!['/index', '/'].includes(router.currentRoute.path)) {
        Message.error('软件授权已失效，请重新激活');
        router.push('/index');
      }
      return Promise.reject(new Error('LICENSE_EXPIRED'));
    }

    // --- 业务逻辑处理 (此时 res.data 已经是明文) ---
    const isBlobResponse = res.config.headers?.isBlob === true ||
      (res.config.responseType && res.config.responseType.toLowerCase() === 'blob');
    if (isBlobResponse) return res;

    const code = res.data.code || 200
    const msg = errorCode[code] || res.data.msg || errorCode['default']

    if (code === 401) {
      if (!isRelogin.show) {
        isRelogin.show = true;
        MessageBox.confirm('登录状态已过期，您可以继续留在该页面，或者重新登录', '系统提示', { confirmButtonText: '重新登录', cancelButtonText: '取消', type: 'warning' }).then(() => {
          isRelogin.show = false;
          store.dispatch('FedLogOut').then(() => {
            location.href = '/index'; // 强制刷新跳转，清理所有 Vue 状态
          })
        }).catch(() => { isRelogin.show = false; });
      }
      return Promise.reject('无效的会话，或者会话已过期，请重新登录。')
    } else if (code === 403 || code === 602) {
      store.commit('license/SET_ACTIVATION_STATUS', false);
      Message.error('软件授权已失效，请重新激活');
      if (!['/index', '/'].includes(router.currentRoute.path)) router.push('/index');
      return Promise.reject(new Error('LICENSE_EXPIRED'))
    } else if (code !== 200) {
      Notification.error({ title: msg })
      return Promise.reject('error')
    } else {
      return res.data
    }
  },
  error => {
    if (error.config) removePending(error.config);
    if (axios.isCancel(error)) return Promise.reject(error);
    Message.error(error.message);
    return Promise.reject(error)
  }
)

export default service

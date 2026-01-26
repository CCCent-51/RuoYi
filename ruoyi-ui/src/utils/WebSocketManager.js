import SockJS from 'sockjs-client';
import Stomp from 'stompjs';
import crypto from '@/utils/crypto';
import { getToken } from '@/utils/auth';

class WebSocketManager {
  constructor() {
    this.clients = new Map();
    this.subscribers = new Map();
  }

  // 初始化并连接
  connect(name, url, connectHeaders = {}, onConnected = null) {
    if (this.clients.get(name)?.connected) {
      if (onConnected) onConnected(); // 如果已经连上了，直接执行
      return;
    }

    const socket = new SockJS(url);
    const client = Stomp.over(socket);
    client.debug = null; // 彻底隐藏明文帧日志

    const headers = { ...connectHeaders, Authorization: 'Bearer ' + getToken() };

    client.connect(headers, () => {
      this.clients.set(name, client);

      // 执行该端点下积压的所有订阅
      this.subscribers.forEach((subs, topic) => {
        if (subs.endpoint === name) {
          this._doSubscribe(name, topic, subs.callbacks);
        }
      });
      if (onConnected) onConnected();
    }, (error) => {
      setTimeout(() => this.connect(name, url, connectHeaders), 5000);
    });
  }

  // 注册订阅回调
  subscribe(endpoint, topic, callback) {
    if (!this.subscribers.has(topic)) {
      this.subscribers.set(topic, { endpoint, callbacks: [] });
    }
    this.subscribers.get(topic).callbacks.push(callback);

    if (this.clients.get(endpoint)?.connected) {
      this._doSubscribe(endpoint, topic, [callback]);
    }
  }

  _doSubscribe(endpoint, topic, callbacks) {
    const client = this.clients.get(endpoint);
    client.subscribe(topic, (msg) => {
      const data = this._safeDecrypt(msg.body);
      if (!data) {
        return;
      }

      // 🚨 2. 直接执行回调，禁止调用任何可能触发 Axios 拦截器的公共方法
      callbacks.forEach(callback => {
        try {
          // 这里传入的是已经解密好的 Object，回调函数里直接 store.commit
          callback(data);
        } catch (e) {
        }
      });
    });
  }

  // 加密发送
  send(endpoint, destination, data = {}) {
    const client = this.clients.get(endpoint);
    if (!client || !client.connected) return;

    // 统一处理数据：如果是字符串则直接加密，如果是对象先序列化
    const payload = typeof data === 'string' ? data : JSON.stringify(data);
    const encrypted = crypto.encrypt(payload);
    client.send(destination, {}, encrypted);
  }

  _safeDecrypt(body) {
    if (!body) return null;
    try {
      let cleanBody = body.toString().trim().replace(/^"|"$/g, '');
      if (cleanBody.startsWith('"') && cleanBody.endsWith('"')) {
        cleanBody = cleanBody.substring(1, cleanBody.length - 1);
      }
      // 兼容性判断：如果是明文JSON则直接解析，否则AES解密
      if (cleanBody.startsWith('{') || cleanBody.startsWith('[')) {
        return JSON.parse(cleanBody);
      }
      const decrypted = crypto.decrypt(cleanBody);
      return typeof decrypted === 'string' ? JSON.parse(decrypted) : decrypted;
    } catch (e) {
      return null;
    }
  }
}

export default new WebSocketManager();

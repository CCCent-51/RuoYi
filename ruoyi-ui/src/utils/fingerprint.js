import CryptoJS from 'crypto-js';

// ----------------------------------------------------------------------
// 🚨 新增：服务器时间校准逻辑
// ----------------------------------------------------------------------
let timeOffset = 0;

/**
 * 更新服务器偏移时间 (ServerTime - LocalTime)
 */
export function updateServerOffset(serverTimestamp) {
  if (!serverTimestamp) return;
  const serverTime = new Date(serverTimestamp).getTime();
  const localTime = Date.now();
  timeOffset = serverTime - localTime;
  // 持久化偏移量，防止页面刷新后丢失校准
  localStorage.setItem('server_time_offset', timeOffset.toString());
}

/**
 * 获取校准后的当前时间
 */
export function getCorrectedDate() {
  const savedOffset = localStorage.getItem('server_time_offset');
  const offset = savedOffset ? parseInt(savedOffset) : timeOffset;
  return new Date(Date.now() + offset);
}

// ----------------------------------------------------------------------
// 硬件指纹生成器类
// ----------------------------------------------------------------------
class HardwareFingerprint {
  constructor() {
    this.features = new Map();
    this.fingerprintJSAvailable = false;
    this.initFingerprintJS();
  }

  async initFingerprintJS() {
    if (typeof window === 'undefined') return;
    try {
      if (window.FingerprintJS) {
        this.fingerprintJSAvailable = true;
      }
    } catch (error) {}
  }

  async generateStableFingerprint() {
    try {
      if (await this.tryFingerprintJS()) {
        return this.getFingerprintJSId();
      }
      return this.generateCustomFingerprint();
    } catch (error) {
      return this.generateFallbackFingerprint();
    }
  }

  async tryFingerprintJS() {
    if (typeof window === 'undefined') return false;
    try {
      const { load } = await import(/* webpackChunkName: "fingerprintjs" */ '@fingerprintjs/fingerprintjs');
      const fp = await load();
      const result = await fp.get();
      this.fingerprintJSId = result.visitorId;
      return true;
    } catch (error) {
      return false;
    }
  }

  async generateCustomFingerprint() {
    const stableFeatures = [];
    stableFeatures.push(navigator.userAgent);
    stableFeatures.push(navigator.language);
    stableFeatures.push(navigator.hardwareConcurrency?.toString() || 'unknown');
    stableFeatures.push(navigator.deviceMemory?.toString() || 'unknown');
    stableFeatures.push(new Date().getTimezoneOffset().toString());
    stableFeatures.push(Intl.DateTimeFormat().resolvedOptions().timeZone);

    const screenStable = {
      ratio: window.screen.width / window.screen.height,
      colorDepth: window.screen.colorDepth,
      orientation: window.screen.orientation?.type || 'unknown'
    };
    stableFeatures.push(JSON.stringify(screenStable));
    stableFeatures.push(this.getWebGLBaseInfo());

    const featureString = stableFeatures.join('|');
    return CryptoJS.SHA256(featureString).toString(CryptoJS.enc.Hex);
  }

  getWebGLBaseInfo() {
    try {
      const canvas = document.createElement('canvas');
      const gl = canvas.getContext('webgl') || canvas.getContext('experimental-webgl');
      if (!gl) return 'webgl-unsupported';
      const debugInfo = gl.getExtension('WEBGL_debug_renderer_info');
      const vendor = gl.getParameter(debugInfo.UNMASKED_VENDOR_WEBGL || gl.VENDOR);
      const renderer = gl.getParameter(debugInfo.UNMASKED_RENDERER_WEBGL || gl.RENDERER);
      return `${vendor}-${renderer}`;
    } catch (error) {
      return 'webgl-error';
    }
  }

  generateFallbackFingerprint() {
    const fallbackFeatures = [
      navigator.userAgent,
      navigator.language,
      navigator.hardwareConcurrency || 'unknown',
      screen.width + 'x' + screen.height,
      new Date().getTimezoneOffset()
    ];
    return CryptoJS.SHA256(fallbackFeatures.join('|')).toString(CryptoJS.enc.Hex);
  }

  getFingerprintJSId() {
    return this.fingerprintJSId || this.generateCustomFingerprint();
  }
}

export const fingerprintGenerator = new HardwareFingerprint();

// ----------------------------------------------------------------------
// 许可证Token工具
// ----------------------------------------------------------------------
const LOCAL_AES_KEY = "1234567890123456";
const KEY = CryptoJS.enc.Utf8.parse(LOCAL_AES_KEY);
const IV = CryptoJS.enc.Utf8.parse("1234567890123456");

export const licenseTokenUtil = {
  decryptToken(encryptedToken) {
    try {
      const decrypted = CryptoJS.AES.decrypt(encryptedToken, KEY, {
        mode: CryptoJS.mode.CBC,
        iv: IV,
        padding: CryptoJS.pad.Pkcs7
      });
      const jsonString = decrypted.toString(CryptoJS.enc.Utf8);
      return jsonString ? JSON.parse(jsonString) : null;
    } catch (error) {
      return null;
    }
  }
};

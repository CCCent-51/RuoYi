import CryptoJS from 'crypto-js';

// ----------------------------------------------------------------------
// 1. 服务器时间校准模块 (修正本地时间误差)
// ----------------------------------------------------------------------
let timeOffset = 0;

export function updateServerOffset(serverTimestamp) {
  if (!serverTimestamp) return;
  const serverTime = new Date(serverTimestamp).getTime();
  const localTime = Date.now();
  timeOffset = serverTime - localTime;
  localStorage.setItem('server_time_offset', timeOffset.toString());
}

export function getCorrectedDate() {
  const savedOffset = localStorage.getItem('server_time_offset');
  const offset = savedOffset ? parseInt(savedOffset) : timeOffset;
  return new Date(Date.now() + offset);
}

// ----------------------------------------------------------------------
// 2. 稳定指纹生成类 (核心加固逻辑)
// ----------------------------------------------------------------------
class HardwareFingerprint {
  constructor() {
    // 固化ID：一旦生成并在本设备激活成功，即使后面硬件指纹计算结果变了，也以这个 ID 为准
    this.storageKey = 'sys_app_permanent_id';
    this.cachedId = localStorage.getItem(this.storageKey);
  }

  /**
   * 获取稳定的机器 ID
   * @returns {Promise<string>}
   */
  async getStableFingerprint() {
    // 优先从本地存储获取已固化的 ID
    if (this.cachedId) {
      return this.cachedId;
    }

    // 如果是第一次运行，则计算物理指纹
    const hardwareId = await this.calculatePhysicalFingerprint();

    // 将计算出的指纹“固化”到本地存储
    localStorage.setItem(this.storageKey, hardwareId);
    this.cachedId = hardwareId;

    return hardwareId;
  }

  /**
   * 计算物理硬件特征 (规避易变参数)
   */
  async generateStableFingerprint() {
    const components = [];

    // A. 静态硬件 (不受浏览器更新影响)
    components.push(navigator.hardwareConcurrency || '8'); // CPU核心数
    components.push(navigator.platform || 'unknown');          // 操作系统平台
    components.push(navigator.deviceMemory || 'unknown');      // 内存大小

    // B. 屏幕特征 (取物理像素深度，不取实时宽高)
    components.push(`${window.screen.colorDepth}|${window.screen.pixelDepth}`);

    // C. 显卡底稿 (只取厂商和渲染引擎基础信息)
    components.push(this.getWebGLBaseInfo());

    // D. Canvas 像素级特征 (极高稳定性，基于字体渲染微差)
    components.push(this.getCanvasFingerprint());

    const combinedString = components.join('###');
    return CryptoJS.SHA256(combinedString).toString(CryptoJS.enc.Hex);
  }

  getCanvasFingerprint() {
    try {
      const canvas = document.createElement('canvas');
      const ctx = canvas.getContext('2d');
      canvas.width = 240;
      canvas.height = 60;
      ctx.textBaseline = "top";
      ctx.font = "14px 'Arial'";
      ctx.fillStyle = "#f60";
      ctx.fillRect(100, 5, 50, 20);
      ctx.fillStyle = "#069";
      ctx.fillText("License-Secure-😃", 10, 10);
      ctx.fillStyle = "rgba(102, 204, 0, 0.5)";
      ctx.fillText("License-Secure-😃", 12, 12);
      return canvas.toDataURL();
    } catch (e) {
      return 'canvas-error';
    }
  }

  getWebGLBaseInfo() {
    try {
      const canvas = document.createElement('canvas');
      const gl = canvas.getContext('webgl') || canvas.getContext('experimental-webgl');
      if (!gl) return 'no-webgl';
      const debugInfo = gl.getExtension('WEBGL_debug_renderer_info');
      // 关键：仅取供应商名称 UNMASKED_VENDOR_WEBGL，不取具体的 RENDERER 字符串
      // 因为 Renderer 字符串会随显卡驱动版本号改变
      return gl.getParameter(debugInfo.UNMASKED_VENDOR_WEBGL || gl.VENDOR);
    } catch (e) {
      return 'webgl-error';
    }
  }

  /**
   * 如果需要强制重新生成（如用户更换了账号授权）
   */
  resetFingerprint() {
    localStorage.removeItem(this.storageKey);
    this.cachedId = null;
  }
}

// 导出单例实例
export const fingerprintGenerator = new HardwareFingerprint();

// ----------------------------------------------------------------------
// 3. 许可证 Token 加解密工具
// ----------------------------------------------------------------------
const _s = "6543210987654321"; // 混淆后的字符串
const getK = () => CryptoJS.enc.Utf8.parse(_s.split("").reverse().join(""));
const getIV = () => CryptoJS.enc.Utf8.parse(_s.split("").reverse().join(""));

export const licenseTokenUtil = {
  /**
   * 解密后端下发的激活 Token
   */
  decryptToken(encryptedToken) {
    if (!encryptedToken) return null;
    try {
      const decrypted = CryptoJS.AES.decrypt(encryptedToken, getK(), {
        mode: CryptoJS.mode.CBC,
        iv: getIV(),
        padding: CryptoJS.pad.Pkcs7
      });
      const jsonString = decrypted.toString(CryptoJS.enc.Utf8);
      return jsonString ? JSON.parse(jsonString) : null;
    } catch (error) {
      console.error("Auth Decrypt Error");
      return null;
    }
  }
};

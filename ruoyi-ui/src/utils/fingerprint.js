import CryptoJS from 'crypto-js';

// 检查环境兼容性
const isBrowser = typeof window !== 'undefined';
let fingerprintJSAvailable = false;

if (isBrowser) {
  // 预加载检查，避免动态导入失败
  try {
    // 可以添加版本检查
    fingerprintJSAvailable = true;
  } catch (e) {
    // console.warn('FingerprintJS 不可用，使用降级方案');
  }
}

/**
 * 稳定性优化的硬件指纹生成器
 * 解决跨浏览器、跨设备的一致性问题[3](@ref)
 */
class HardwareFingerprint {
  constructor() {
    this.features = new Map();
    this.fingerprintJSAvailable = false;
    this.initFingerprintJS();
  }

  // 预初始化FingerprintJS
  async initFingerprintJS() {
    if (typeof window === 'undefined') return;

    try {
      // 检查FingerprintJS是否可用
      if (window.FingerprintJS) {
        this.fingerprintJSAvailable = true;
      }
    } catch (error) {
      // console.warn('FingerprintJS 初始化检查失败');
    }
  }

  /**
   * 生成稳定性优化的硬件指纹
   */
  async generateStableFingerprint() {
    try {
      // 优先尝试专业指纹库
      if (await this.tryFingerprintJS()) {
        return this.getFingerprintJSId();
      }

      // 降级方案：使用稳定性优化的自定义指纹
      return this.generateCustomFingerprint();
    } catch (error) {
      // console.error('指纹生成失败，使用降级方案:', error);
      return this.generateFallbackFingerprint();
    }
  }

  /**
   * 尝试使用 FingerprintJS 专业库
   */
  async tryFingerprintJS() {
    if (typeof window === 'undefined') return false;

    try {
      const { load } = await import(/* webpackChunkName: "fingerprintjs" */ '@fingerprintjs/fingerprintjs');
      const fp = await load();
      const result = await fp.get();

      // 存储VisitorID用于后续使用
      this.fingerprintJSId = result.visitorId;
      return true;
    } catch (error) {
      // console.warn('FingerprintJS 加载失败，使用自定义方案');
      return false;
    }
  }

  /**
   * 生成稳定性优化的自定义指纹[5](@ref)
   */
  async generateCustomFingerprint() {
    const stableFeatures = [];

    // 1. 核心稳定性特征（跨浏览器一致性高）
    stableFeatures.push(navigator.userAgent);
    stableFeatures.push(navigator.language);
    stableFeatures.push(navigator.hardwareConcurrency?.toString() || 'unknown');
    stableFeatures.push(navigator.deviceMemory?.toString() || 'unknown');
    stableFeatures.push(new Date().getTimezoneOffset().toString());
    stableFeatures.push(Intl.DateTimeFormat().resolvedOptions().timeZone);

    // 2. 屏幕特征（使用相对值提高稳定性）
    const screenStable = {
      ratio: window.screen.width / window.screen.height,
      colorDepth: window.screen.colorDepth,
      orientation: window.screen.orientation?.type || 'unknown'
    };
    stableFeatures.push(JSON.stringify(screenStable));

    // 3. WebGL基础信息（避免渲染差异）
    const webglInfo = this.getWebGLBaseInfo();
    stableFeatures.push(webglInfo);

    // 4. 字体检测（有限集合提高稳定性）
    const basicFonts = await this.detectBasicFonts();
    stableFeatures.push(basicFonts.join(','));

    // 5. 音频上下文指纹（高稳定性）
    const audioFingerprint = await this.getAudioFingerprint();
    stableFeatures.push(audioFingerprint);

    const featureString = stableFeatures.join('|');
    return CryptoJS.SHA256(featureString).toString(CryptoJS.enc.Hex);
  }

  /**
   * 获取WebGL基础信息（避免渲染差异）
   */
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

  /**
   * 检测基础字体（有限集合提高稳定性）
   */
  async detectBasicFonts() {
    const baseFonts = [
      'Arial', 'Times New Roman', 'Courier New',
      'Verdana', 'Georgia', 'Helvetica'
    ];

    const availableFonts = [];
    const testString = 'mmmmmmmmmmlli';
    const testSize = '72px';

    const canvas = document.createElement('canvas');
    const context = canvas.getContext('2d');
    const referenceWidth = context.measureText(testString).width;

    for (const font of baseFonts) {
      context.font = `${testSize} "${font}"`;
      const width = context.measureText(testString).width;
      if (width !== referenceWidth) {
        availableFonts.push(font);
      }
    }

    return availableFonts;
  }

  /**
   * 音频上下文指纹（高稳定性特征）
   */
  async getAudioFingerprint() {
    try {
      const audioContext = new (window.AudioContext || window.webkitAudioContext)();
      const oscillator = audioContext.createOscillator();
      const analyser = audioContext.createAnalyser();

      oscillator.connect(analyser);
      oscillator.start();

      // 简单分析，避免设备差异
      const data = new Float32Array(analyser.frequencyBinCount);
      analyser.getFloatFrequencyData(data);

      oscillator.stop();
      audioContext.close();

      return CryptoJS.SHA256(data.join(',')).toString(CryptoJS.enc.Hex).substring(0, 16);
    } catch (error) {
      return 'audio-unsupported';
    }
  }

  /**
   * 降级方案：基础指纹生成
   */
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

  /**
   * 获取指纹JS生成的ID（如果可用）
   */
  getFingerprintJSId() {
    return this.fingerprintJSId || this.generateCustomFingerprint();
  }
}

// 单例模式导出
export const fingerprintGenerator = new HardwareFingerprint();

/**
 * 许可证Token解密工具（与后端AESUtil匹配）
 */
const LOCAL_AES_KEY = "1234567890123456";
const KEY = CryptoJS.enc.Utf8.parse(LOCAL_AES_KEY);
const IV = CryptoJS.enc.Utf8.parse("1234567890123456"); // 假设后端IV也是16字节


export const licenseTokenUtil = {
  /**
   * 解密许可证Token
   */
  decryptToken(encryptedToken) {
    try {
      const decrypted = CryptoJS.AES.decrypt(encryptedToken,
        KEY,
        {
          mode: CryptoJS.mode.CBC,    // 🚨 改为CBC模式
          iv: IV,                     // 🚨 添加IV参数
          padding: CryptoJS.pad.Pkcs7
        });

      const jsonString = decrypted.toString(CryptoJS.enc.Utf8);
      if (!jsonString) {
        throw new Error('解密结果为空');
      }

      return JSON.parse(jsonString);
    } catch (error) {
      // console.error('Token解密失败:', error);
      return null;
    }
  },

  /**
   * 验证Token有效性
   */
  validateToken(token) {
    if (!token || !token.expiry) return false;

    const expiryDate = new Date(token.expiry);
    const now = new Date();

    return expiryDate > now;
  }
};

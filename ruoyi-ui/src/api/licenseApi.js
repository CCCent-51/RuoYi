import {fingerprintGenerator, licenseTokenUtil} from '@/utils/fingerprint';
import request from "@/utils/request";

/**
 * 许可证API客户端
 */
class LicenseApiClient {
  constructor(baseURL = '') {
    this.baseURL = baseURL;
    this.token = this.getStoredToken();
  }

  /**
   * 生成请求头
   */
  getHeaders(contentType = 'application/json') {
    const headers = {
      'Content-Type': contentType
    };

    // 添加Token到请求头
    if (this.token) {
      headers['Authorization'] = `Bearer ${this.token}`;
    }

    return headers;
  }

  /**
   * 激活许可证
   */
  async activateLicense(activationCode,hardwareHash) {

    const requestData = {
      activationCode: activationCode,
      hardwareHash: hardwareHash
    };

    const result = await request('/api/activate', {
      method: 'POST',
      data: requestData
    });

    if (result.data) {
      // 解密并存储Token
      const decryptedToken = licenseTokenUtil.decryptToken(result.data);
      if (decryptedToken) {
        this.storeToken(result.data, decryptedToken);
        this.token = result.data;
      }
    }

    return result;
  }

  /**
   * 检查许可证状态
   */
  async checkLicenseStatus() {
    const hardwareHash = await fingerprintGenerator.generateStableFingerprint();

    const result = await request('/api/check_license', {
      method: 'POST',
      data: { hardwareHash }
    });

    return result.data === true;
  }

  /**
   * 刷新Token
   */
  async refreshToken() {
    const hardwareHash = await fingerprintGenerator.generateStableFingerprint();

    const result = await request('/api/refresh_token', {
      method: 'POST',
      data: {  // 🚨 必须使用 JSON.stringify
        activationCode: '',    // 根据后端要求，即使为空也要传
        hardwareHash: hardwareHash
      }
    });

    if (result.data) {
      this.storeToken(result.data);
      this.token = result.data;
    }

    return result;
  }

  /**
   * 获取激活详情
   */
  async getActivationDetail() {
    const hardwareHash = await fingerprintGenerator.generateStableFingerprint();
    const result = await request('/api/activationDetail', {
      method: 'POST',
      data: { hardwareHash }
    });

    return result;
  }

  /**
   * 下载
   */
  async consumeDownload() {
    const hardwareHash = await fingerprintGenerator.generateStableFingerprint();
    return await request('/api/consume_download', {
      method: 'POST',
      data: {
        hardwareHash
      }
    });
  }

  /**
   * 存储Token到本地存储
   */
  storeToken(encryptedToken, decryptedToken = null) {
    try {
      localStorage.setItem('license_token', encryptedToken);
      localStorage.setItem('token_expiry', decryptedToken?.expiry || '');
      localStorage.setItem('last_validation', new Date().toISOString());
    } catch (error) {
      // console.warn('Token存储失败:', error);
    }
  }

  /**
   * 获取存储的Token
   */
  getStoredToken() {
    return localStorage.getItem('license_token') || null;
  }

  /**
   * 清除Token
   */
  clearToken() {
    localStorage.removeItem('license_token');
    localStorage.removeItem('token_expiry');
    localStorage.removeItem('last_validation');
    this.token = null;
  }

  /**
   * 验证本地Token有效性
   */
  isTokenValid() {
    const token = this.getStoredToken();
    if (!token) return false;

    try {
      const decrypted = licenseTokenUtil.decryptToken(token);
      return licenseTokenUtil.validateToken(decrypted);
    } catch (error) {
      return false;
    }
  }
}

// 创建全局实例
export const licenseApi = new LicenseApiClient(process.env.VUE_APP_API_BASEURL);

export default LicenseApiClient;

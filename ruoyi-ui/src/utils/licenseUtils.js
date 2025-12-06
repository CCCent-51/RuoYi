import CryptoJS from 'crypto-js';

// 🚨 必须与后端 LicenseConstants.CLIENT_SIDE_AES_KEY 保持一致
const LOCAL_AES_KEY = "1234567890123456";
const KEY = CryptoJS.enc.Utf8.parse(LOCAL_AES_KEY); // Parse the key

// 🚨 必须与后端 AESUtil.IV_BYTES 保持一致
const IV_STRING = "1234567890123456";
const IV = CryptoJS.enc.Utf8.parse(IV_STRING); // Parse the IV
  /**
 * 客户端硬件指纹 H 生成 (生产级优化版)
 * 结合多项浏览器特征，使用 SHA-256 算法生成稳定的指纹哈希。
 * @returns {string} 32 字符长度的指纹哈希 (HEX 编码)
 */
export function getHardwareFingerprint() {
  const features = [];

  // 1. 基础特征
  features.push(navigator.userAgent);
  features.push(`${window.screen.width}x${window.screen.height}`);

  // 2. 时区
  try {
    features.push(new Date().getTimezoneOffset());
  } catch (e) {
    features.push('TZ_FAIL');
  }

  // 3. 浏览器语言
  features.push(navigator.language);

  // 4. MIME 类型和插件 (以稳定字符串形式加入)
  // 避免直接操作复杂对象，确保 features 数组中只有字符串
  features.push(JSON.stringify(Array.from(navigator.mimeTypes, m => m.type)));
  features.push(JSON.stringify(Array.from(navigator.plugins, p => p.name)));

  // 5. Canvas 渲染指纹 (Canvas Fingerprinting)
  try {
    const canvas = document.createElement('canvas');
    const ctx = canvas.getContext('2d');

    // 写入特定的文字和样式，不同硬件/驱动的渲染结果会有微小差异
    ctx.textBaseline = 'top';
    ctx.font = '14px Arial';
    ctx.textBaseline = 'alphabetic';
    ctx.fillStyle = '#f60';
    ctx.fillRect(125, 1, 62, 20);
    ctx.fillStyle = '#069';
    ctx.fillText('License Fingerprint', 2, 15);

    // 导出 Base64 字符串
    const canvasData = canvas.toDataURL();
    features.push(canvasData);
  } catch (e) {
    features.push('CANVAS_FAIL');
  }

  // 6. 组合所有特征并生成 SHA-256 哈希
  const rawString = features.join('||');

  // 使用 SHA-256 算法生成哈希值
  const hash = CryptoJS.SHA256(rawString);

  // 将哈希对象转换为十六进制字符串 (默认是 64 字符)，截取前 32 字符以匹配常见数据库长度
  // 注意：SHA-256 应该是 64 个十六进制字符，如果数据库字段只有 32 长度，可能导致碰撞风险
  // 建议将数据库字段长度设置为 64，但如果必须保持 32 长度，则截取。
  return hash.toString(CryptoJS.enc.Hex);
}

/**
 * License Token T 的解密 (AES)
 * 必须匹配后端 AES/CBC/PKCS5Padding 和固定 IV 的配置。
 */
export function decryptToken(encryptedToken) {
  try {
    const cleanEncryptedToken = encryptedToken.replace(/[^A-Za-z0-9+/=]/g, '');

    const decrypted = CryptoJS.AES.decrypt(
      cleanEncryptedToken,
      KEY,
      {
        iv: IV,
        mode: CryptoJS.mode.CBC,
        padding: CryptoJS.pad.Pkcs7  // 保持 PKCS7 填充，因为它是最标准的
      }
    );

    // 关键：解密成功，但 toString() 失败。
    // 如果解密失败，通常会抛出异常，但这里返回了 sigBytes: 0 的 WordArray。

    const jsonString = decrypted.toString(CryptoJS.enc.Utf8);
    console.log(jsonString)

    if (!jsonString) {
      // 🚨 此时如果解密失败，几乎可以肯定密钥、IV 或模式不匹配。
      throw new Error("Decryption failed. Final check on Key/IV/Mode parity.");
    }

    // 5. 尝试解析 JSON
    return JSON.parse(jsonString);

  } catch (e) {
    console.error("Token 解密失败:", e);
    // 打印原始错误信息，便于排查
    if (e instanceof Error && e.message.includes("Malformed UTF-8 data")) {
      console.error("⚠️ 提示: 解密后的数据不是有效的 JSON 字符串，可能是配置不匹配。");
    }
    return null;
  }
}

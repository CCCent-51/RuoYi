import CryptoJS from 'crypto-js'

// 这里的 KEY 必须与后端 LicenseConstants.CLIENT_SIDE_AES_KEY 绝对一致
const KEY_STR = '1234567890123456';
const key = CryptoJS.enc.Utf8.parse(KEY_STR);

export default {
  /**
   * AES 加密
   */
  encrypt(data) {
    if (!data) return '';
    // 如果是对象则转 JSON 字符串
    const str = typeof data === 'string' ? data : JSON.stringify(data);
    const encrypted = CryptoJS.AES.encrypt(str, key, {
      mode: CryptoJS.mode.ECB,
      padding: CryptoJS.pad.Pkcs7
    });
    return encrypted.toString();
  },

  /**
   * AES 解密
   */
  decrypt(ciphertext) {
    if (!ciphertext) return null;
    try {
      // 1. 清洗：彻底移除可能的换行、空格和引号
      const cleanText = ciphertext.toString()
        .replace(/\\/g, '')
        .replace(/\n/g, '')
        .replace(/\r/g, '')
        .replace(/\s/g, '+')
        .replace(/^["']|["']$/g, '');

      // 2. 解密
      const decrypted = CryptoJS.AES.decrypt(cleanText, key, {
        mode: CryptoJS.mode.ECB,
        padding: CryptoJS.pad.Pkcs7
      });

      // 3. 容错转换：不要直接 toString(Utf8)，先转为 Hex 观察
      // 如果 Hex 长度为 0，说明 Key 错了或者密文损坏
      const hexStr = decrypted.toString();
      if (!hexStr) return null;

      // 4. 尝试转 UTF-8
      const result = decrypted.toString(CryptoJS.enc.Utf8);
      if (!result) {
        console.error("解密出的二进制流不是有效的UTF-8文本，请检查Key是否与后端一致");
        return null;
      }

      try {
        return JSON.parse(result);
      } catch (e) {
        return result; // 如果不是 JSON，直接返回原始解密字符串
      }
    } catch (error) {
      console.error("AES Decrypt Exception:", error);
      return null;
    }
  }
}

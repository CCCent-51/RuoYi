package com.ruoyi.common.utils.aes;

import com.ruoyi.common.constant.LicenseConstants;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class AESUtil {

    // 🚨 核心参数
    private static final String ALGORITHM = "AES";
    private static final String PADDING_MODE = "AES/CBC/PKCS5Padding";

    // 固定的 IV（初始化向量）- 必须是 16 字节，且加密和解密时必须相同
    // ⚠️ 实际应用中，IV 最好是随机生成并与密文一起传输，但对于对称的 License Token 场景，固定 IV 简化了实现，只要密钥安全即可。
    private static final byte[] IV_BYTES = "1234567890123456".getBytes(StandardCharsets.UTF_8);

    /**
     * Helper Method: 根据配置的密钥字符串生成 SecretKeySpec
     */
    private static SecretKeySpec getKeySpec(String key) throws Exception {
        // 确保密钥长度符合 AES-128 (16 字节)
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length != 16) {
            throw new IllegalArgumentException("AES key must be 16 bytes (AES-128).");
        }
        return new SecretKeySpec(keyBytes, ALGORITHM);
    }

    /**
     * 加密数据
     * @param data 待加密的明文字符串
     * @param key 密钥 (从 LicenseConstants.CLIENT_SIDE_AES_KEY 获取)
     * @return Base64 编码的密文
     */
    public static String encrypt(String data, String key) throws Exception {
        SecretKeySpec keySpec = getKeySpec(key);
        IvParameterSpec ivSpec = new IvParameterSpec(IV_BYTES);

        // 初始化 Cipher
        Cipher cipher = Cipher.getInstance(PADDING_MODE);
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

        // 执行加密
        byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));

        // 🚨 关键修改点：使用 NO_WRAP 确保 Base64 字符串中没有换行符
        return Base64.getEncoder().withoutPadding().encodeToString(encryptedBytes);
    }

    public static void main(String[] args) {
        String data = "Tcfks6iRzNS7E/S05s/pXdyAAJxGVk99Fm9CIqrFMZ1NJXcCMdkeiOF6orfbDseDAuAAJzmU1QDPsCSai9mdTdChP36ekXj4j581JabFFvJsi1T1V+WpgQwxp6VfClWoy46CzlLRp/GN6EN29U1rlatjMZHKTqYH7m/+W8R0gHs";
        try {
            String decrypt = decrypt(data, LicenseConstants.CLIENT_SIDE_AES_KEY);
            System.out.printf("decrypt:%s\n", decrypt);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 解密数据
     * @param encryptedData Base64 编码的密文
     * @param key 密钥
     * @return 解密后的明文字符串
     */
    public static String decrypt(String encryptedData, String key) throws Exception {
        SecretKeySpec keySpec = getKeySpec(key);
        IvParameterSpec ivSpec = new IvParameterSpec(IV_BYTES);

        // 初始化 Cipher
        Cipher cipher = Cipher.getInstance(PADDING_MODE);
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

        // 解码 Base64 并执行解密
        byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedData));

        // 返回明文
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}
package com.ruoyi.common.constant;

public class LicenseConstants {
    // 激活码 K 签名密钥：用于生成和验证 K 的签名 (HMAC)，绝不能泄露到客户端
    public static final String HMAC_SIGNING_KEY = "YourSuperSecureHMACKeyForLicenseK_123456";

    // Token T 加密密钥：用于 AES 加密 License Token T，需要在客户端混淆
    public static final String CLIENT_SIDE_AES_KEY = "1234567890123456";

    // 激活码 K 数据段和签名段的分隔符
    public static final String K_SEPARATOR = ".";
}
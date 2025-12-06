package com.ruoyi.common.utils.sign;

import com.ruoyi.common.constant.LicenseConstants;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class SignatureUtil {
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    /**
     * 生成签名
     */
    public static String signData(String data) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        SecretKeySpec secretKey = new SecretKeySpec(LicenseConstants.HMAC_SIGNING_KEY.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
        mac.init(secretKey);
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
    }

    /**
     * 验证签名
     */
    public static boolean verifySignature(String data, String signature) throws Exception {
        String calculatedSignature = signData(data);
        return calculatedSignature.equals(signature);
    }
}
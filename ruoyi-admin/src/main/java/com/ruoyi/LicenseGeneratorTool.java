package com.ruoyi;

import com.alibaba.fastjson2.JSONObject;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Scanner;
import java.util.UUID;

/**
 * 离线激活码生成工具（开发者自用）
 */
public class LicenseGeneratorTool {

    // 1. 填入你刚才生成的 RSA 私钥
    private static final String PRIVATE_KEY_STR = "MIIEugIBADANBgkqhkiG9w0BAQEFAASCBKQwggSgAgEAAoIBAQDCCaK50XaYWfBzwlw8EoNy0XBtBN8JLjiPMT7VKvKYaHMs3soNqEUGvNY2cUssp3J+4+TLWlZC3/9OvhvlNkicsdUnT1znDysBNyY3e0c1f+2Jf6i1XU1l1R4ScQuKvCijCYpEPnJibVBd297TqiAbVqakGqTFq1Uis+ZtmSSzcn4pghGOW1pKLDnDwoAzpC2y0bAutvacyLe559vQ4I0XYHiFgyV2KbWp168785KUq7ZE1CQOuqIB13qrGlq/DlMhXoNIlCzQsEYljV2SbEBDC4e7odtEOq3MAE3RNz1h8zPMe2+9TRUYyGLq9O1fkxhcOV3vDDnyeNktHWPauv/jAgMBAAECgf8hRVqbVHQHvVUHtH/nAkMf4swy04/91qROJhqo340SIvpJHf66CjNXL/rKeW/5oVnKD3m65exbu1jm5GsrDCeXYwo/GfX2T+k0lGJ5LZ7WvwM8jyShqIKyfXwCASXuF1BDVdpePB8rrRukzsPcT5zT91eCMWWJHILMccgFscvmiUxB0oGyZoIk6/3KwN9tKVnPNSoi4NMRpBdnJ9rLARJFg82g4/mq5ZB3a+xQrarqshI38boEjfP1cyB6/Zp3MKSnjr1ShmK97eR2wal7R3fQs2JJ32F3F9Sp4ay9PpICmqPJojVLokx6dH9QxJnkL81UbmaTD8Pzz2houlZvc8ECgYEAyuO5fxjYSV9YlyFjvRErfvtV+B1aHhGRJ9HvC6raame9py8nVIyPD37zkArOaKRd/jzGb4/IybIpHbZ823+PjsjElIKiFp9dsePDyYSRnxF4TYqxSxsqEGPPjYyIvS367kLXO7YxWW7XnqhTSETn1xCN+G2fDbiFM5Y/SsLS0kECgYEA9NS3YsSGkzZFB5c97XqsvK/Hr6cZK4n5kJLkK04kB1M1IiYcapnbpHt3SVlZHd01gjJnd68MztJe5qyAtu+ShAEMVN5jHbsTzzMeVMuIlVNaDkhyME04SkqZ47XlBdXBucToOBRFKY5jwf1LfSuN5B5lVs5FOZlOE+0X7nOWASMCgYAKKRFXDhV2xzGWj/OAumVlPIz3mfCzZMnSJq9D9FBv17YlszTTBR789ayY4BGqJ+EVJFIDsD2r7CIm/MaP73lu+xrtHQWlAGIe0HszklIAl01hBLsQOdIHdBgmzIzkfHL+j5ZbxSn/go+FwIQ7MEgz+v5BHKxEcaMqDDIrOkp4gQKBgFcj9vmidTukT0F6ZUJHLYAjGHG+icjjXP5GKgv3zf8FcJ3s7qRKitCqWTS0JnHosAjdI9KHbYmXesujjlSORJnTPa5fUOveEBjpWtxXbQ+pER6QToQ+l9BpaQiRTyiagk86dGSxYkR+N6duHhY5EFGnN+6DkEQF+rJA6wml/jf9AoGACvLA7+QH/7G8WN1FgxrB5JgNYDHCXkThWQ05VyoC2sH438cLw02/mcGEbeS8C31eAiFZikLQ7wvr89/WI3rNQpdTTX7V2xkbp+1lnLRFc5cksbkEOyKaQzq70+PHi1ZfggeqTtl+54VAbIc+qWA0A/HhIGRCjH+Esytz/BHxpdo=";

    private static final String SIGN_ALGORITHMS = "SHA256withRSA";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            System.out.println("=== 若依系统激活码生成工具 ===");
            
            // 输入用户的机器码
            System.out.print("1. 请输入用户的机器码 (deviceId): ");
            String deviceId = scanner.nextLine().trim();
            
            // 输入有效期
            System.out.print("2. 请输入授权天数 (如 365): ");
            int duration = Integer.parseInt(scanner.nextLine().trim());

            // 3. 构造 Data 元数据 (必须与服务器端 Service 解析的 Key 一致)
            JSONObject dataMap = new JSONObject();
            dataMap.put("uid", UUID.randomUUID().toString().replace("-", ""));
            dataMap.put("deviceId", deviceId); // 绑定机器码
            dataMap.put("duration", duration);
            
            String codeData = Base64.getEncoder().encodeToString(dataMap.toJSONString().getBytes());

            // 4. 生成签名
            String signature = sign(codeData, PRIVATE_KEY_STR);

            // 5. 组合最终激活码
            String licenseKey = codeData + "." + signature;

            System.out.println("\n================ 生成结果 ================");
            System.out.println("激活码如下，请复制发给客户：");
            System.out.println(licenseKey);
            System.out.println("==========================================");

        } catch (Exception e) {
            System.err.println("生成失败：" + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    /**
     * 私钥签名逻辑
     */
    private static String sign(String data, String privateKeyStr) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(privateKeyStr);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey priKey = keyFactory.generatePrivate(keySpec);

        Signature sig = Signature.getInstance(SIGN_ALGORITHMS);
        sig.initSign(priKey);
        sig.update(data.getBytes());
        return Base64.getEncoder().encodeToString(sig.sign());
    }
}
package com.ruoyi;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.util.Base64;

public class RSAKeyGenerator {
    public static void main(String[] args) throws Exception {
        // 1. 初始化密钥对生成器，指定 RSA 算法
        KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
        // 2. 指定密钥长度为 2048 位
        keyPairGen.initialize(2048, new SecureRandom());
        
        // 3. 生成密钥对
        KeyPair keyPair = keyPairGen.generateKeyPair();
        
        // 4. 获取 Base64 编码的公钥和私钥
        String publicKey = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
        String privateKey = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
        
        System.out.println("========= RSA 公钥 (填入服务器 SysLicenseServiceImpl) =========");
        //MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAwgmiudF2mFnwc8JcPBKDctFwbQTfCS44jzE+1SrymGhzLN7KDahFBrzWNnFLLKdyfuPky1pWQt//Tr4b5TZInLHVJ09c5w8rATcmN3tHNX/tiX+otV1NZdUeEnELirwoowmKRD5yYm1QXdve06ogG1ampBqkxatVIrPmbZkks3J+KYIRjltaSiw5w8KAM6QtstGwLrb2nMi3uefb0OCNF2B4hYMldim1qdevO/OSlKu2RNQkDrqiAdd6qxpavw5TIV6DSJQs0LBGJY1dkmxAQwuHu6HbRDqtzABN0Tc9YfMzzHtvvU0VGMhi6vTtX5MYXDld7ww58njZLR1j2rr/4wIDAQAB
        System.out.println(publicKey);
        System.out.println("\n========= RSA 私钥 (自己妥善保存，用于生成激活码) =========");
        //MIIEugIBADANBgkqhkiG9w0BAQEFAASCBKQwggSgAgEAAoIBAQDCCaK50XaYWfBzwlw8EoNy0XBtBN8JLjiPMT7VKvKYaHMs3soNqEUGvNY2cUssp3J+4+TLWlZC3/9OvhvlNkicsdUnT1znDysBNyY3e0c1f+2Jf6i1XU1l1R4ScQuKvCijCYpEPnJibVBd297TqiAbVqakGqTFq1Uis+ZtmSSzcn4pghGOW1pKLDnDwoAzpC2y0bAutvacyLe559vQ4I0XYHiFgyV2KbWp168785KUq7ZE1CQOuqIB13qrGlq/DlMhXoNIlCzQsEYljV2SbEBDC4e7odtEOq3MAE3RNz1h8zPMe2+9TRUYyGLq9O1fkxhcOV3vDDnyeNktHWPauv/jAgMBAAECgf8hRVqbVHQHvVUHtH/nAkMf4swy04/91qROJhqo340SIvpJHf66CjNXL/rKeW/5oVnKD3m65exbu1jm5GsrDCeXYwo/GfX2T+k0lGJ5LZ7WvwM8jyShqIKyfXwCASXuF1BDVdpePB8rrRukzsPcT5zT91eCMWWJHILMccgFscvmiUxB0oGyZoIk6/3KwN9tKVnPNSoi4NMRpBdnJ9rLARJFg82g4/mq5ZB3a+xQrarqshI38boEjfP1cyB6/Zp3MKSnjr1ShmK97eR2wal7R3fQs2JJ32F3F9Sp4ay9PpICmqPJojVLokx6dH9QxJnkL81UbmaTD8Pzz2houlZvc8ECgYEAyuO5fxjYSV9YlyFjvRErfvtV+B1aHhGRJ9HvC6raame9py8nVIyPD37zkArOaKRd/jzGb4/IybIpHbZ823+PjsjElIKiFp9dsePDyYSRnxF4TYqxSxsqEGPPjYyIvS367kLXO7YxWW7XnqhTSETn1xCN+G2fDbiFM5Y/SsLS0kECgYEA9NS3YsSGkzZFB5c97XqsvK/Hr6cZK4n5kJLkK04kB1M1IiYcapnbpHt3SVlZHd01gjJnd68MztJe5qyAtu+ShAEMVN5jHbsTzzMeVMuIlVNaDkhyME04SkqZ47XlBdXBucToOBRFKY5jwf1LfSuN5B5lVs5FOZlOE+0X7nOWASMCgYAKKRFXDhV2xzGWj/OAumVlPIz3mfCzZMnSJq9D9FBv17YlszTTBR789ayY4BGqJ+EVJFIDsD2r7CIm/MaP73lu+xrtHQWlAGIe0HszklIAl01hBLsQOdIHdBgmzIzkfHL+j5ZbxSn/go+FwIQ7MEgz+v5BHKxEcaMqDDIrOkp4gQKBgFcj9vmidTukT0F6ZUJHLYAjGHG+icjjXP5GKgv3zf8FcJ3s7qRKitCqWTS0JnHosAjdI9KHbYmXesujjlSORJnTPa5fUOveEBjpWtxXbQ+pER6QToQ+l9BpaQiRTyiagk86dGSxYkR+N6duHhY5EFGnN+6DkEQF+rJA6wml/jf9AoGACvLA7+QH/7G8WN1FgxrB5JgNYDHCXkThWQ05VyoC2sH438cLw02/mcGEbeS8C31eAiFZikLQ7wvr89/WI3rNQpdTTX7V2xkbp+1lnLRFc5cksbkEOyKaQzq70+PHi1ZfggeqTtl+54VAbIc+qWA0A/HhIGRCjH+Esytz/BHxpdo=
        System.out.println(privateKey);
    }
}
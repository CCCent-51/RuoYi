package com.ruoyi.common.utils;

import com.ruoyi.common.utils.sign.Md5Utils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
public class EnvironmentFingerprintUtil {
    // 必须在 docker-compose 中挂载此路径
    @Value("${ruoyi.fingerprintFile:}")
    private String FINGERPRINT_FILE;

    public String generateEnvironmentHash() {
        try {
            File file = new File(FINGERPRINT_FILE);
            if (file.exists()) {
                return FileUtils.readFileToString(file, StandardCharsets.UTF_8).trim();
            }

            // 第一次运行，生成唯一标识（基于物理信息+UUID）
            String rawId = System.getProperty("os.arch") + "_" + UUID.randomUUID().toString();
            String hashId = Md5Utils.hash(rawId);

            // 写入文件持久化
            FileUtils.writeStringToFile(file, hashId, StandardCharsets.UTF_8);
            return hashId;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String getSimpleEnvironmentId() {
        return generateEnvironmentHash().substring(0, 8).toUpperCase();
    }
}
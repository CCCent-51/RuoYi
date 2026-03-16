package com.ruoyi.common.flood.service.impl;

import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.flood.model.RequestSignature;
import com.ruoyi.common.flood.service.SignatureService;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.sign.Md5Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

/**
 * 签名验证服务实现
 *
 * @author ruoyi
 */
@Service
public class SignatureServiceImpl implements SignatureService {

    private static final Logger log = LoggerFactory.getLogger(SignatureServiceImpl.class);

    @Autowired
    private RedisCache redisCache;

    private static final String NONCE_PREFIX = CacheConstants.RATE_LIMIT_KEY + "nonce:";

    // 默认时间戳容差 5 分钟
    private static final int DEFAULT_TIMESTAMP_TOLERANCE = 300;

    // Nonce 过期时间 10 分钟
    private static final int NONCE_EXPIRE_SECONDS = 600;

    @Override
    public boolean verifySignature(HttpServletRequest request, String appSecret) {
        return verifySignature(request, null, appSecret);
    }

    @Override
    public boolean verifySignature(HttpServletRequest request, String body, String appSecret) {
        String appId = request.getHeader("X-App-Id");
        String timestampStr = request.getHeader("X-Timestamp");
        String nonce = request.getHeader("X-Nonce");
        String signature = request.getHeader("X-Signature");

        if (StringUtils.isEmpty(appId) || StringUtils.isEmpty(timestampStr)
                || StringUtils.isEmpty(nonce) || StringUtils.isEmpty(signature)) {
            log.warn("签名验证失败：缺少必要参数");
            return false;
        }

        try {
            long timestamp = Long.parseLong(timestampStr);
            RequestSignature reqSig = new RequestSignature(appId, timestamp, nonce, signature);
            reqSig.setBodyHash(body);
            return verifySignature(reqSig, appSecret);
        } catch (NumberFormatException e) {
            log.warn("签名验证失败：时间戳格式错误");
            return false;
        }
    }

    @Override
    public boolean verifySignature(RequestSignature signature, String appSecret) {
        if (signature == null || StringUtils.isEmpty(appSecret)) {
            return false;
        }

        // 1. 验证时间戳
        if (!isTimestampValid(signature.getTimestamp(), DEFAULT_TIMESTAMP_TOLERANCE)) {
            log.warn("签名验证失败：时间戳过期, timestamp={}", signature.getTimestamp());
            return false;
        }

        // 2. 验证 nonce（防重放）
        if (isNonceUsed(signature.getNonce())) {
            log.warn("签名验证失败：nonce 已使用, nonce={}", signature.getNonce());
            return false;
        }

        // 3. 验证签名
        String expectedSignature = generateSignature(
                signature.getAppId(),
                signature.getTimestamp(),
                signature.getNonce(),
                signature.getBodyHash(),
                appSecret
        );

        if (!expectedSignature.equals(signature.getSignature())) {
            log.warn("签名验证失败：签名不匹配");
            return false;
        }

        // 4. 标记 nonce 已使用
        markNonceUsed(signature.getNonce(), NONCE_EXPIRE_SECONDS);

        return true;
    }

    @Override
    public String generateSignature(String appId, long timestamp, String nonce, String body, String appSecret) {
        // 按参数名排序拼接
        TreeMap<String, String> params = new TreeMap<>();
        params.put("appId", appId);
        params.put("timestamp", String.valueOf(timestamp));
        params.put("nonce", nonce);
        if (StringUtils.isNotEmpty(body)) {
            params.put("body", body);
        }

        StringBuilder sb = new StringBuilder();
        for (java.util.Map.Entry<String, String> entry : params.entrySet()) {
            sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
        }
        sb.append("key=").append(appSecret);

        return Md5Utils.hash(sb.toString()).toUpperCase();
    }

    @Override
    public boolean isNonceUsed(String nonce) {
        if (StringUtils.isEmpty(nonce)) {
            return true;
        }
        String key = NONCE_PREFIX + nonce;
        return redisCache.getCacheObject(key) != null;
    }

    @Override
    public void markNonceUsed(String nonce, int expire) {
        if (StringUtils.isEmpty(nonce)) {
            return;
        }
        String key = NONCE_PREFIX + nonce;
        redisCache.setCacheObject(key, "1", expire, TimeUnit.SECONDS);
    }

    @Override
    public boolean isTimestampValid(long timestamp, int tolerance) {
        long now = System.currentTimeMillis();
        long diff = Math.abs(now - timestamp);
        return diff <= tolerance * 1000L;
    }
}

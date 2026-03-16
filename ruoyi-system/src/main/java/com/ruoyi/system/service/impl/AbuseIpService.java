package com.ruoyi.system.service.impl;

import com.ruoyi.common.enums.IpUsageType;
import com.ruoyi.system.domain.dto.IpSecurityProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class AbuseIpService {

    @Value("${abuseipdb.api-key}")
    private String apiKey;

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    private RestTemplate restTemplate = new RestTemplate();

    private static final String API_URL = "https://api.abuseipdb.com/api/v2/check";
    private static final String CACHE_KEY_PREFIX = "ip_abuse_score:";

    /**
     * 获取 IP 的滥用评分
     * @param ipAddress 待检测 IP
     * @param maxAgeInDays 查多少天内的记录（建议 90 天）
     */
    public Integer getAbuseScore(String ipAddress) {
        String cacheKey = CACHE_KEY_PREFIX + ipAddress;
        
        // 1. 先查缓存
        Integer cachedScore = (Integer) redisTemplate.opsForValue().get(cacheKey);
        if (cachedScore != null) {
            return cachedScore;
        }

        // 2. 缓存未命中，调用 AbuseIPDB API
        try {
            RestTemplate restTemplate = new RestTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Key", apiKey);
            headers.set("Accept", "application/json");
            
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL)
                    .queryParam("ipAddress", ipAddress)
                    .queryParam("maxAgeInDays", 90)
                    .queryParam("verbose", false);

            HttpEntity<?> entity = new HttpEntity<>(headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
                Integer score = (Integer) data.get("abuseConfidenceScore");
                
                // 3. 写入缓存（过期时间建议设置为 1-24 小时，根据业务对实时性要求而定）
                redisTemplate.opsForValue().set(cacheKey, score, 12, TimeUnit.HOURS);
                return score;
            }
        } catch (Exception e) {
            log.error("AbuseIPDB API 调用失败: {}", e.getMessage());
            // Fail-safe: API 报错时返回 0（放行），避免业务中断
            return 0;
        }
        return 0;
    }

    public IpSecurityProfile getFullProfile(String ipAddress) {
        String cacheKey = CACHE_KEY_PREFIX + ipAddress;

        // 1. 优先从 Redis 获取
        IpSecurityProfile cached = (IpSecurityProfile) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) return cached;

        // 2. 构造请求
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Key", apiKey);
            headers.set("Accept", "application/json");

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL)
                    .queryParam("ipAddress", ipAddress)
                    .queryParam("maxAgeInDays", 90)
                    .queryParam("verbose", true); // 开启 verbose 以获取 usageType

            HttpEntity<?> entity = new HttpEntity<>(headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                    builder.toUriString(), HttpMethod.GET, entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");

                // 3. 解析并构建 Profile 对象
                IpSecurityProfile profile = IpSecurityProfile.builder()
                        .ip(ipAddress)
                        .abuseScore((Integer) data.get("abuseConfidenceScore"))
                        .countryCode((String) data.get("countryCode"))
                        .isp((String) data.get("isp"))
                        .domain((String) data.get("domain"))
                        // 将 API 返回的字符串转换为我们定义的枚举
                        .usageType(IpUsageType.fromApiValue((String) data.get("usageType")))
                        .build();

                // 4. 写入缓存，建议缓存 6-12 小时
                redisTemplate.opsForValue().set(cacheKey, profile, 12, TimeUnit.HOURS);
                return profile;
            }
        } catch (Exception e) {
            log.error("AbuseIPDB 详细配置查询失败: {}", e.getMessage());
        }

        // Fail-safe: 返回一个默认的“干净”画像，确保业务不因三方 API 故障而中断
        return IpSecurityProfile.builder().ip(ipAddress).abuseScore(0).usageType(IpUsageType.UNKNOWN).build();
    }
}
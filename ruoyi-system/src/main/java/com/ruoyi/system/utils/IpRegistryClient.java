package com.ruoyi.system.utils;

import com.ruoyi.system.domain.IpRegistryResponse;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

public class IpRegistryClient {
    private static final String SINGLE_IP_URL = "https://api.ipregistry.co/{ip}?key={key}";

    private RestTemplate restTemplate = new RestTemplate();

    // 单个IP查询接口
    public IpRegistryResponse getIpInfo(String ip, String key) {
        Map<String, String> params = new HashMap<>();
        params.put("ip", ip);
        params.put("key", key);
        return restTemplate.getForObject(SINGLE_IP_URL, IpRegistryResponse.class, params);
    }
}
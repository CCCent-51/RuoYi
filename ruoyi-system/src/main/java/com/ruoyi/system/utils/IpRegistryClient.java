package com.ruoyi.system.utils;

import com.ruoyi.system.domain.IpRegistryResponse;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

public class IpRegistryClient {
    // 替换为你的API Key
    private static final String API_KEY = "YOUR_API_KEY";
    private static final String SINGLE_IP_URL = "https://api.ipregistry.co/{ip}?key={key}";

    private RestTemplate restTemplate = new RestTemplate();

    // 单个IP查询接口
    public IpRegistryResponse getIpInfo(String ip) {
        Map<String, String> params = new HashMap<>();
        params.put("ip", ip);
        params.put("key", API_KEY);
        return restTemplate.getForObject(SINGLE_IP_URL, IpRegistryResponse.class, params);
    }
}
package com.ruoyi.system.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;
import java.util.regex.Pattern;

public class IpCountryUtil {
    // IP合法性校验正则
    private static final Pattern IP_PATTERN = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$");
    // Ipapi API地址（免费版）
    private static final String IPAPI_URL = "http://ipapi.co/%s/json/";
    // HTTP客户端（单例）
    private static final OkHttpClient OK_HTTP_CLIENT = new OkHttpClient();
    // JSON解析器（单例）
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 校验IP格式是否合法（仅IPv4）
     */
    public static boolean isValidIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        return IP_PATTERN.matcher(ip).matches();
    }

    /**
     * 查询IP所属国家（返回国家名称，如"China"）
     */
    public static String getCountryByIp(String ip) throws IOException {
        if ("127.0.0.1".equals( ip)||"localhost".equals(ip)){
            return "服务器本机";
        }
        // 1. 校验IP合法性
        if (!isValidIp(ip)) {
            throw new IllegalArgumentException("无效的IP地址：" + ip);
        }

        // 2. 构建API请求
        String requestUrl = String.format(IPAPI_URL, ip);
        Request request = new Request.Builder().url(requestUrl).build();

        // 3. 发送请求并解析响应
        try (Response response = OK_HTTP_CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API请求失败，状态码：" + response.code());
            }
            String responseBody = response.body() != null ? response.body().string() : null;
            JsonNode jsonNode = OBJECT_MAPPER.readTree(responseBody);

            // 4. 提取国家字段（country_name为国家全称，country为缩写如CN）
            JsonNode countryNode = jsonNode.get("country_name");
            if (countryNode == null || countryNode.isNull()) {
                return "未知国家";
            }
            return countryNode.asText();
        }
    }
}
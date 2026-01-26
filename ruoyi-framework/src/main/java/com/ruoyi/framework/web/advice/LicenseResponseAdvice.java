package com.ruoyi.framework.web.advice;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.constant.LicenseConstants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.aes.AESUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice(basePackages = "com.ruoyi")
public class LicenseResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // 1. 获取当前请求的 URI
        ServletRequestAttributes sra = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (sra == null) return false;
        String uri = sra.getRequest().getRequestURI();

        // 2. 排除名单：验证码接口、登录接口、以及静态资源
        if (uri.contains("/login") || uri.contains("/captcha") || uri.contains("/logout")) {
            return false;
        }

        // 3. 排除 StringHttpMessageConverter 导致的转义问题 (如果你有返回纯 String 的接口)
        // 这种接口建议手动处理或统一返回 AjaxResult
        return !converterType.getName().contains("StringHttpMessageConverter");
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {

        // 1. 如果返回体为空，或者是文件流、字节数组，直接返回
        if (body == null || body instanceof byte[] || body instanceof String) {
            return body;
        }

        try {
            // 1. 强制使用 FastJSON 的最简序列化，避免复杂的循环引用检查导致字符串异常
            String content = JSON.toJSONString(body);

            // 2. 这里的 Key 必须与前端定义的 1234567812345678 绝对一致
            String encrypted = AESUtil.encrypt(content, LicenseConstants.CLIENT_SIDE_AES_KEY);

            // 3. 彻底清除密文中的任何换行符或空格，防止传输污染
            encrypted = encrypted.replaceAll("[\\s\\t\\n\\r]", "");

            Map<String, String> result = new HashMap<>();
            result.put("payload", encrypted);

            // 4. 强制指定 Header，告诉浏览器这是标准 JSON
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

            return result;
        } catch (Exception e) {
            log.error("响应加密异常", e);
            return body;
        }
    }
}
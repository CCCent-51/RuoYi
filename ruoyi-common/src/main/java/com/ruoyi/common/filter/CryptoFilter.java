package com.ruoyi.common.filter;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.constant.LicenseConstants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.aes.AESUtil;
import org.springframework.util.StreamUtils;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class CryptoFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String uri = httpRequest.getRequestURI();

        // 如果是验证码、登录等接口，直接跳过解密，原样传递
        if (uri.contains("/captcha/") || uri.contains("/login") || uri.contains("/register")) {
            chain.doFilter(request, response);
            return;
        }

        String contentType = httpRequest.getContentType();
        // 只处理 JSON 请求
        if (contentType != null && contentType.contains("application/json")) {
            // 包装 Request 以便多次读取流
            CryptoRequestWrapper wrapper = new CryptoRequestWrapper(httpRequest);
            chain.doFilter(wrapper, response);
        } else {
            chain.doFilter(request, response);
        }
    }

    // 内部类：请求包装器
    private static class CryptoRequestWrapper extends HttpServletRequestWrapper {
        private final byte[] body;

        public CryptoRequestWrapper(HttpServletRequest request) throws IOException {
            super(request);
            String sessionBody = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
            
            byte[] processedBody = sessionBody.getBytes(StandardCharsets.UTF_8);

            if (StringUtils.isNotEmpty(sessionBody) && sessionBody.contains("payload")) {
                try {
                    JSONObject json = JSON.parseObject(sessionBody);
                    String payload = json.getString("payload");
                    if (StringUtils.isNotEmpty(payload)) {
                        // 执行解密
                        String decrypted = AESUtil.decrypt(payload.trim().replaceAll(" ", "+"), 
                                                         LicenseConstants.CLIENT_SIDE_AES_KEY);
                        if (decrypted != null) {
                            processedBody = decrypted.getBytes(StandardCharsets.UTF_8);
                        }
                    }
                } catch (Exception e) {
                    // 解密失败或格式不对，保持原样，不抛异常
                    System.err.println("Filter解密跳过: " + e.getMessage());
                }
            }
            this.body = processedBody;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream bais = new ByteArrayInputStream(body);
            return new ServletInputStream() {
                @Override
                public int read() { return bais.read(); }
                @Override
                public boolean isFinished() { return false; }
                @Override
                public boolean isReady() { return true; }
                @Override
                public void setReadListener(ReadListener readListener) {}
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(getInputStream()));
        }
    }
}
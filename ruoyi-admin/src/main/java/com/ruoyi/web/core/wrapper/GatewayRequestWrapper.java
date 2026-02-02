package com.ruoyi.web.core.wrapper;

import com.alibaba.fastjson2.JSONObject;
import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

public class GatewayRequestWrapper extends HttpServletRequestWrapper {
    private final String internalPath;
    private final String method;
    private final JSONObject params;
    private final byte[] body;

    public GatewayRequestWrapper(HttpServletRequest request, String path, String method, JSONObject params) {
        super(request);
        this.internalPath = path;
        this.method = method != null ? method.toUpperCase() : "POST";
        this.params = params != null ? params : new JSONObject();
        // 将参数转回 JSON 字节流，兼容 @RequestBody
        this.body = this.params.toJSONString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String getMethod() {
        return this.method;
    }

    @Override
    public String getRequestURI() {
        return internalPath;
    }

    @Override
    public String getServletPath() {
        return internalPath;
    }

    /**
     * 兼容 @RequestParam 和 实体类参数绑定
     */
    @Override
    public String getParameter(String name) {
        Object value = params.get(name);
        if (value == null) {
            return super.getParameter(name);
        }

        // 如果是 JSONObject 或 Map，不要 toString，否则 Spring 绑定实体类会报错
        // 只有简单类型（String, Number, Boolean）才返回 String
        if (value instanceof Map || value instanceof Iterable) {
            return null;
        }

        return String.valueOf(value);
    }

    @Override
    public String[] getParameterValues(String name) {
        Object value = params.get(name);
        if (value == null) {
            return super.getParameterValues(name);
        }
        // 同理，过滤复杂对象
        if (value instanceof Map || value instanceof Iterable) {
            return null;
        }
        return new String[]{String.valueOf(value)};
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> map = new HashMap<>();
        // 首先放入原有的参数
        map.putAll(super.getParameterMap());

        // 放入解密后的参数
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            // 过滤掉会导致冲突的复杂 Map 对象
            if ("params".equals(key) && value instanceof Map) {
                continue;
            }
            map.put(key, new String[]{String.valueOf(value)});
        }
        return Collections.unmodifiableMap(map);
    }

    @Override
    public Enumeration<String> getParameterNames() {
        return Collections.enumeration(params.keySet());
    }

    /**
     * 兼容 @RequestBody
     */
    @Override
    public ServletInputStream getInputStream() {
        ByteArrayInputStream bais = new ByteArrayInputStream(body);
        return new ServletInputStream() {
            @Override
            public int read() { return bais.read(); }
            @Override public boolean isFinished() { return bais.available() == 0; }
            @Override public boolean isReady() { return true; }
            @Override public void setReadListener(ReadListener readListener) {}
        };
    }

    @Override
    public String getQueryString() {
        // 如果是 GET 请求，将 params 转换为 k=v&k2=v2 格式
        if ("GET".equalsIgnoreCase(this.method)) {
            StringBuilder sb = new StringBuilder();
            for (String key : params.keySet()) {
                if (!sb.isEmpty()) sb.append("&");
                sb.append(key).append("=").append(params.get(key));
            }
            return sb.toString();
        }
        return super.getQueryString();
    }

    @Override
    public String getContentType() {
        // 如果是 GET 请求，不再需要 application/json，避免某些拦截器误判
        if ("GET".equalsIgnoreCase(this.method)) {
            return null;
        }
        return super.getContentType();
    }
}
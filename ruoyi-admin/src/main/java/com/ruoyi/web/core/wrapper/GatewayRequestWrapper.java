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
        if (value != null) {
            return String.valueOf(value);
        }
        return super.getParameter(name);
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> map = new HashMap<>();
        for (String key : params.keySet()) {
            Object value = params.get(key);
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
}
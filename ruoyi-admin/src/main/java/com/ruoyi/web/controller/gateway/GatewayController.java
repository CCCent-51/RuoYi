package com.ruoyi.web.controller.gateway;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.constant.LicenseConstants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.aes.AESUtil;
import com.ruoyi.web.core.wrapper.GatewayRequestWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.DispatcherServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class GatewayController {

    @Autowired
    private DispatcherServlet dispatcherServlet; // 注入 Spring MVC 核心分发器

    @PostMapping("/gateway")
    public void handleRequest(@RequestBody Map<String, String> requestMap,
                              HttpServletRequest request,
                              HttpServletResponse response) throws Exception {
        // 1. 获取并解密 payload
        String payload = requestMap.get("payload");
        String decrypted = AESUtil.decrypt(payload, LicenseConstants.CLIENT_SIDE_AES_KEY);
        JSONObject json = JSON.parseObject(decrypted);

        String action = json.getString("action");
        String method = json.getString("method");
        JSONObject params = json.getJSONObject("params");

        if (params != null) {
            // 如果 params 字段本身是一个空字符串或空对象 "{}"
            // 必须移除它，否则会干扰 RuoYi BaseEntity 中的 Map<String, Object> params 绑定
            if (params.containsKey("params")) {
                Object innerParams = params.get("params");
                if (innerParams == null || (innerParams instanceof String && StringUtils.isEmpty((String) innerParams))
                        || (innerParams instanceof Map && ((Map<?, ?>) innerParams).isEmpty())) {
                    params.remove("params");
                }
            }
        }

        // 2. 构造“伪造”的 Request
        // 使用 HttpServletRequestWrapper 篡改请求路径和 Body
        GatewayRequestWrapper requestWrapper = new GatewayRequestWrapper(request, action, method, params);

        // 3. 内存转发：直接交给 DispatcherServlet 处理
        // 它会根据 internalPath 自动找到对应的 Controller 方法并执行
        dispatcherServlet.service(requestWrapper, response);
    }
}
package com.ruoyi.common.flood.filter;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.flood.service.SignatureService;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 请求签名过滤器
 * 功能：验证请求签名，防止重放攻击
 *
 * @author ruoyi
 */
@Component
public class RequestSignatureFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestSignatureFilter.class);

    @Autowired
    private SignatureService signatureService;

    @Value("${flood.prevention.enabled:true}")
    private boolean enabled;

    @Value("${flood.prevention.signature.enabled:false}")
    private boolean signatureEnabled;

    @Value("${flood.prevention.signature.app-secret:}")
    private String appSecret;

    @Value("${flood.prevention.signature.exclude-paths:/login,/register,/captcha,/swagger}")
    private String excludePathsStr;

    private Set<String> excludePaths = new HashSet<>();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        if (StringUtils.isNotEmpty(excludePathsStr)) {
            excludePaths.addAll(Arrays.asList(excludePathsStr.split(",")));
        }
        log.info("请求签名过滤器初始化完成，排除路径: {}", excludePaths);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (!enabled || !signatureEnabled) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();

        // 检查排除路径
        for (String excludePath : excludePaths) {
            if (uri.startsWith(excludePath)) {
                chain.doFilter(request, response);
                return;
            }
        }

        // 验证签名
        if (!signatureService.verifySignature(httpRequest, appSecret)) {
            log.warn("签名验证失败: uri={}", uri);
            AjaxResult result = AjaxResult.error(403, "请求签名验证失败");
            ServletUtils.renderString(httpResponse, JSON.toJSONString(result));
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        log.info("请求签名过滤器销毁");
    }
}

package com.ruoyi.common.flood.filter;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.flood.enums.BlockType;
import com.ruoyi.common.flood.service.BlackListService;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.ip.IpUtils;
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
 * IP 黑名单过滤器
 * 功能：拦截黑名单 IP 的请求
 *
 * @author ruoyi
 */
@Component
public class IpBlacklistFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(IpBlacklistFilter.class);

    @Autowired
    private BlackListService blackListService;

    @Value("${flood.prevention.enabled:true}")
    private boolean enabled;

    @Value("${flood.prevention.ip-blacklist.enabled:true}")
    private boolean ipBlacklistEnabled;

    // 白名单 IP（不受限制）
    @Value("${flood.prevention.ip-whitelist:}")
    private String ipWhitelistStr;

    private Set<String> ipWhitelist = new HashSet<>();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        if (StringUtils.isNotEmpty(ipWhitelistStr)) {
            ipWhitelist.addAll(Arrays.asList(ipWhitelistStr.split(",")));
        }
        log.info("IP 黑名单过滤器初始化完成，白名单: {}", ipWhitelist);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (!enabled || !ipBlacklistEnabled) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String ip = IpUtils.getIpAddr(httpRequest);

        // 检查白名单
        if (ipWhitelist.contains(ip)) {
            chain.doFilter(request, response);
            return;
        }

        // 检查黑名单
        if (blackListService.isInBlackList(ip, BlockType.IP)) {
            log.warn("拦截黑名单 IP 请求: ip={}, uri={}", ip, httpRequest.getRequestURI());
            AjaxResult result = AjaxResult.error(403, "访问被拒绝：IP 已被封禁");
            ServletUtils.renderString(httpResponse, JSON.toJSONString(result));
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        log.info("IP 黑名单过滤器销毁");
    }
}

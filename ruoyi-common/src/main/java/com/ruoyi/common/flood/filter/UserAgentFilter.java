package com.ruoyi.common.flood.filter;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * User-Agent 过滤器
 * 功能：拦截恶意爬虫和异常 User-Agent
 *
 * @author ruoyi
 */
@Component
public class UserAgentFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(UserAgentFilter.class);

    @Value("${flood.prevention.enabled:true}")
    private boolean enabled;

    @Value("${flood.prevention.user-agent.enabled:true}")
    private boolean userAgentEnabled;

    @Value("${flood.prevention.user-agent.block-empty:true}")
    private boolean blockEmptyUserAgent;

    @Value("${flood.prevention.user-agent.block-patterns:}")
    private String blockPatternsStr;

    @Value("${flood.prevention.user-agent.allow-patterns:}")
    private String allowPatternsStr;

    private Set<Pattern> blockPatterns = new HashSet<>();
    private Set<Pattern> allowPatterns = new HashSet<>();

    // 默认拦截的恶意 User-Agent 模式
    private static final String[] DEFAULT_BLOCK_PATTERNS = {
            "(?i).*bot.*",
            "(?i).*crawler.*",
            "(?i).*spider.*",
            "(?i).*scraper.*",
            "(?i)curl.*",
            "(?i)wget.*",
            "(?i)python.*",
            "(?i)java.*",
            "(?i)scrapy.*",
            "(?i)httpclient.*",
            "(?i)okhttp.*",
            "(?i)postman.*"
    };

    // 默认允许的 User-Agent 模式
    private static final String[] DEFAULT_ALLOW_PATTERNS = {
            "(?i).*baiduspider.*",
            "(?i).*googlebot.*",
            "(?i).*bingbot.*",
            "(?i).*yahoo.*",
            "(?i).*slurp.*"
    };

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 添加默认拦截模式
        for (String pattern : DEFAULT_BLOCK_PATTERNS) {
            blockPatterns.add(Pattern.compile(pattern));
        }

        // 添加自定义拦截模式
        if (StringUtils.isNotEmpty(blockPatternsStr)) {
            for (String pattern : blockPatternsStr.split(",")) {
                blockPatterns.add(Pattern.compile(pattern.trim(), Pattern.CASE_INSENSITIVE));
            }
        }

        // 添加默认允许模式
        for (String pattern : DEFAULT_ALLOW_PATTERNS) {
            allowPatterns.add(Pattern.compile(pattern));
        }

        // 添加自定义允许模式
        if (StringUtils.isNotEmpty(allowPatternsStr)) {
            for (String pattern : allowPatternsStr.split(",")) {
                allowPatterns.add(Pattern.compile(pattern.trim(), Pattern.CASE_INSENSITIVE));
            }
        }

        log.info("User-Agent 过滤器初始化完成，拦截模式: {}, 允许模式: {}",
                blockPatterns.size(), allowPatterns.size());
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (!enabled || !userAgentEnabled) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String userAgent = httpRequest.getHeader("User-Agent");

        // 检查空 User-Agent
        if (StringUtils.isEmpty(userAgent)) {
            if (blockEmptyUserAgent) {
                log.warn("拦截空 User-Agent 请求: ip={}, uri={}",
                        httpRequest.getRemoteAddr(), httpRequest.getRequestURI());
                AjaxResult result = AjaxResult.error(403, "访问被拒绝：无效的请求");
                ServletUtils.renderString(httpResponse, JSON.toJSONString(result));
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        // 检查允许模式（白名单优先）
        for (Pattern pattern : allowPatterns) {
            if (pattern.matcher(userAgent).matches()) {
                chain.doFilter(request, response);
                return;
            }
        }

        // 检查拦截模式
        for (Pattern pattern : blockPatterns) {
            if (pattern.matcher(userAgent).matches()) {
                log.warn("拦截恶意 User-Agent: ua={}, ip={}, uri={}",
                        userAgent, httpRequest.getRemoteAddr(), httpRequest.getRequestURI());
                AjaxResult result = AjaxResult.error(403, "访问被拒绝");
                ServletUtils.renderString(httpResponse, JSON.toJSONString(result));
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        log.info("User-Agent 过滤器销毁");
    }
}

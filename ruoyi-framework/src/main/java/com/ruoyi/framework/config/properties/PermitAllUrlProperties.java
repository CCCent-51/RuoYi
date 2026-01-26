package com.ruoyi.framework.config.properties;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.RegExUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.condition.PatternsRequestCondition;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import com.ruoyi.common.annotation.Anonymous;

/**
 * 设置Anonymous注解允许匿名访问的url
 * * @author ruoyi
 */
@Configuration
@ConfigurationProperties(prefix = "security.ignore")
public class PermitAllUrlProperties implements InitializingBean, ApplicationContextAware
{
    private static final Pattern PATTERN = Pattern.compile("\\{(.*?)\\}");

    private ApplicationContext applicationContext;

    @Setter
    @Getter
    private List<String> urls = new ArrayList<>();

    public String ASTERISK = "*";

    @Override
    public void afterPropertiesSet()
    {
        // 1. 明确指定 Bean 名称，解决多 HandlerMapping 冲突
        RequestMappingHandlerMapping mapping = applicationContext.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class);
        Map<RequestMappingInfo, HandlerMethod> map = mapping.getHandlerMethods();

        // 2. 使用 Set 集合去重，防止同一个 Controller 映射多个路径时产生大量重复数据
        Set<String> urlSet = new HashSet<>();

        map.keySet().forEach(info -> {
            HandlerMethod handlerMethod = map.get(info);

            // 3. 跨版本安全获取路径
            Set<String> patterns = getPatterns(info);
            if (patterns.isEmpty()) {
                return;
            }

            // 4. 获取方法或类上的 Anonymous 注解
            Anonymous method = AnnotationUtils.findAnnotation(handlerMethod.getMethod(), Anonymous.class);
            Anonymous controller = AnnotationUtils.findAnnotation(handlerMethod.getBeanType(), Anonymous.class);

            if (method != null || controller != null) {
                patterns.forEach(url -> urlSet.add(RegExUtils.replaceAll(url, PATTERN, ASTERISK)));
            }
        });

        this.urls.addAll(urlSet);
    }

    /**
     * 适配 Spring Boot 2.6/2.7+ 的路径获取逻辑
     * 解决 PatternsRequestCondition 可能为 null 导致的 NPE
     */
    private Set<String> getPatterns(RequestMappingInfo info)
    {
        // Spring Boot 2.6 以前的版本及开启 ant_path_matcher 后的标准取法
        PatternsRequestCondition patternsCondition = info.getPatternsCondition();
        if (patternsCondition != null)
        {
            return patternsCondition.getPatterns();
        }

        // Spring Boot 2.6+ 默认 PathPatternParser 的取法
        if (info.getPathPatternsCondition() != null)
        {
            return info.getPathPatternsCondition().getPatternValues();
        }

        return new HashSet<>();
    }

    @Override
    public void setApplicationContext(ApplicationContext context) throws BeansException
    {
        this.applicationContext = context;
    }

}
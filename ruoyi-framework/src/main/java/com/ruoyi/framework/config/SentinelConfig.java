package com.ruoyi.framework.config;

// 注意：Sentinel 依赖暂时注释，如需使用请取消 pom.xml 中的注释
// import com.alibaba.csp.sentinel.adapter.spring.webmvc.callback.BlockExceptionHandler;
// import com.alibaba.csp.sentinel.slots.block.BlockException;
// import com.alibaba.csp.sentinel.slots.block.authority.AuthorityException;
// import com.alibaba.csp.sentinel.slots.block.degrade.DegradeException;
// import com.alibaba.csp.sentinel.slots.block.flow.FlowException;
// import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowException;
// import com.alibaba.csp.sentinel.slots.system.SystemBlockException;
// import com.alibaba.fastjson2.JSON;
// import com.ruoyi.common.core.domain.AjaxResult;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// import org.springframework.http.HttpStatus;

// import javax.servlet.http.HttpServletRequest;
// import javax.servlet.http.HttpServletResponse;

/**
 * Sentinel 配置类
 * 功能：熔断限流、系统保护
 * <p>
 * 注意：当前 Sentinel 依赖已注释，如需使用请：
 * 1. 在 pom.xml 中取消 Sentinel 相关依赖的注释
 * 2. 取消本类中的代码注释
 *
 * @author ruoyi
 */
@Configuration
public class SentinelConfig {

    // private static final Logger log = LoggerFactory.getLogger(SentinelConfig.class);

    /*
     * 自定义限流异常处理
     */
    /*
    @Bean
    public BlockExceptionHandler blockExceptionHandler() {
        return new BlockExceptionHandler() {
            @Override
            public void handle(HttpServletRequest request, HttpServletResponse response, BlockException e) throws Exception {
                String message = "访问被拒绝";
                int status = HttpStatus.TOO_MANY_REQUESTS.value();

                if (e instanceof FlowException) {
                    message = "访问过于频繁，请稍后再试";
                    log.warn("触发限流: uri={}, rule={}", request.getRequestURI(), e.getRule());
                } else if (e instanceof DegradeException) {
                    message = "服务暂不可用，请稍后再试";
                    status = HttpStatus.SERVICE_UNAVAILABLE.value();
                    log.warn("触发熔断降级: uri={}, rule={}", request.getRequestURI(), e.getRule());
                } else if (e instanceof ParamFlowException) {
                    message = "热点参数限流";
                    log.warn("触发热点参数限流: uri={}, rule={}", request.getRequestURI(), e.getRule());
                } else if (e instanceof SystemBlockException) {
                    message = "系统负载过高，请稍后再试";
                    status = HttpStatus.SERVICE_UNAVAILABLE.value();
                    log.warn("触发系统保护: uri={}, rule={}", request.getRequestURI(), e.getRule());
                } else if (e instanceof AuthorityException) {
                    message = "无权限访问";
                    status = HttpStatus.FORBIDDEN.value();
                    log.warn("触发授权规则: uri={}, rule={}", request.getRequestURI(), e.getRule());
                }

                response.setStatus(status);
                response.setContentType("application/json;charset=UTF-8");
                AjaxResult result = AjaxResult.error(status, message);
                response.getWriter().write(JSON.toJSONString(result));
            }
        };
    }
    */
}

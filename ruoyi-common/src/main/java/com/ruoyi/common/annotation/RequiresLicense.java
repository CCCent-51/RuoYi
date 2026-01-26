package com.ruoyi.common.annotation;

import java.lang.annotation.*;

/**
 * 授权校验注解
 * 挂在 Controller 或 Service 方法上，未激活则禁止执行
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresLicense {
}
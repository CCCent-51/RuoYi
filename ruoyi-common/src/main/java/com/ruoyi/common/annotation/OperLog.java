package com.ruoyi.common.annotation;

import com.ruoyi.common.enums.BusinessType;

import java.lang.annotation.*;

/**
 * 自定义日志注解（标记需要记录日志的方法）
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {
    /** 操作描述 */
    String value() default "";
    /** 操作类型（如：查询/新增/修改/删除/指令下发） */
    BusinessType type() default BusinessType.OTHER;
}
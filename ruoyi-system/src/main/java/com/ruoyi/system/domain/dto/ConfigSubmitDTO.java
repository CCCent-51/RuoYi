package com.ruoyi.system.domain.dto;

import lombok.Data;

/**
 * 配置提交DTO
 */
@Data
public class ConfigSubmitDTO {
    /** 防红安全配置（前端传递的JSON字符串） */
    private String antiRedForm;

    /** 核心业务模式配置（前端传递的JSON字符串） */
    private String backendForm;

    /** 卡头识别策略配置（前端传递的JSON字符串） */
    private String cardHeadForm;

    /** TG通知链路配置（前端传递的JSON字符串） */
    private String tgForm;
}
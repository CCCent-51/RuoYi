package com.ruoyi.system.domain.dto;

import lombok.Data;

/**
 * 配置提交DTO
 */
@Data
public class ConfigSubmitDTO {
    /** 防红安全配置（前端传递的JSON字符串） */
    private String antiRedConfig;

    /** 核心业务模式配置（前端传递的JSON字符串） */
    private String backendConfig;

    /** 卡头识别策略配置（前端传递的JSON字符串） */
    private String cardHeadConfig;

    /** TG通知链路配置（前端传递的JSON字符串） */
    private String tgBackupConfig;
}
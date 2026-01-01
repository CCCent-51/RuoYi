package com.ruoyi.system.domain.dto;

import lombok.Data;
import java.util.Map;

/**
 * 配置导入导出DTO
 */
@Data
public class ConfigImportExportDTO {
    /** 用户名 */
    private String username;

    /** 配置版本 */
    private String version;

    /** 导出时间 */
    private String exportTime;

    /** 防红安全配置（Map格式，便于解析） */
    private Map<String, Object> antiRedConfig;

    /** 核心业务模式配置（Map格式） */
    private Map<String, Object> backendConfig;

    /** 卡头识别策略配置（Map格式） */
    private Map<String, Object> cardHeadConfig;

    /** TG通知链路配置（Map格式） */
    private Map<String, Object> tgBackupConfig;
}
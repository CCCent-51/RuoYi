package com.ruoyi.system.domain.dto;

import lombok.Data;

@Data
public class ConfigImportExportDTO {
    /** 用户名（导出时关联，导入时可指定） */
    private String username;
    /** 防红安全配置 */
    private Object antiRedForm;
    /** 核心业务模式配置 */
    private Object backendForm;
    /** 卡头识别策略配置 */
    private Object cardHeadForm;
    /** TG通知链路配置 */
    private Object tgForm;
    /** 配置版本（可选，用于区分配置迭代） */
    private String version = "0.0.1";
    /** 导出时间（可选） */
    private String exportTime;
}
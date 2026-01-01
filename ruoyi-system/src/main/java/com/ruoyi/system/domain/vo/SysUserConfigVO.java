package com.ruoyi.system.domain.vo;

import lombok.Data;
import java.util.Map;

/**
 * 用户配置聚合VO（整合主表+明细表数据，返回给前端）
 */
@Data
public class SysUserConfigVO {
    /** 防红安全配置（键值对Map） */
    private Map<String, Object> antiRedConfig;

    /** 核心业务模式配置（键值对Map） */
    private Map<String, Object> backendConfig;

    /** 卡头识别策略配置（键值对Map） */
    private Map<String, Object> cardHeadConfig;

    /** TG通知链路配置（键值对Map） */
    private Map<String, Object> tgBackupConfig;
}
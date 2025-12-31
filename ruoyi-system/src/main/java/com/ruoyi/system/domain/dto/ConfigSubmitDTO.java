package com.ruoyi.system.domain.dto;

import lombok.Data;

@Data
public class ConfigSubmitDTO {
    /** 用户名（前端传递，或从登录态中获取，推荐后者更安全） */
    private String username;
    /** 防红安全配置（前端传递的JSON对象，后端用String接收或直接用Map） */
    private String antiRedForm;
    /** 核心业务模式配置 */
    private String backendForm;
    /** 卡头识别策略配置 */
    private String cardHeadForm;
    /** TG通知链路配置 */
    private String tgForm;
}
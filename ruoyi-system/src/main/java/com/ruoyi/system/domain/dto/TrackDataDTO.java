package com.ruoyi.system.domain.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class TrackDataDTO {
    // 基础信息（来自user_session）
    private Long id;
    private String sessionId;       // 会话ID（替代原id）
    private String domain;          // 域名（domain_url）
    private String ip;              // IP（user_ip）
    private String createTime;      // 会话创建时间
    private String lastActivePage;  // 最后活跃页面
    // 页面步骤（来自page_access_link + page_history_data）
    private List<StepDTO> steps;
    private List<StepRawDTO> stepsRaw;
    // 汇总信息（来自business_latest_summary）
    private Map<String, String> businessPreview;
    // 拓展字段
    private String userAgent;
    private String deviceInfo;
    private String lastOperator;
}

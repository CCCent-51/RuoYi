package com.ruoyi.system.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BusinessLatestSummary {
    /** 汇总数据唯一标识 */
    private Long summaryId;

    /** 关联会话ID */
    private String sessionId;

    private String userAgent;

    private String deviceInfo;

    /** 最新业务汇总数据（JSON字符串，完整存储businessPreview字段） */
    private String summaryContent;

    /** 汇总更新时间 */
    private LocalDateTime updateTime;
}
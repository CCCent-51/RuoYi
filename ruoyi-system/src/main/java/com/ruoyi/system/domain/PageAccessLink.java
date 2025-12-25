package com.ruoyi.system.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PageAccessLink {
    /** 页面链路唯一标识 */
    private Long linkId;

    /** 关联会话ID */
    private String sessionId;

    /** 页面名称 */
    private String pageName;

    /** 页面类型（complete/active） */
    private String pageType;

    /** 页面进入时间（毫秒级） */
    private LocalDateTime entryTime;

    /** 页面离开时间（毫秒级） */
    private LocalDateTime leaveTime;

    /** 页面访问顺序 */
    private Integer accessSort;

    /** 页面级动态拓展信息（JSON字符串） */
    private String pageExtInfo;
}
package com.ruoyi.system.domain;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PageHistoryData {
    /** 历史数据唯一标识 */
    private Long historyId;

    /** 关联页面链路ID */
    private Long linkId;

    /** 数据唯一标识（基于_updateTime，防重复） */
    private String dataUniqueKey;

    /** 页面动态填写数据（JSON字符串，完整存储dataList字段） */
    private String dataContent;

    /** 页面内数据填写顺序 */
    private Integer dataSort;

    /** 数据记录时间 */
    private LocalDateTime createTime;
}
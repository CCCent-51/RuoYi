package com.ruoyi.system.domain.vo;

import lombok.Data;
import java.util.Date;
import java.util.Map;

@Data
public class CapturedDataVO {
    private Integer id;
    private String assetTitle;    // user_assets.title
    private String marketTitle;   // source_market.title
    private String domain;
    private String mainAccount;
    private String ipAddress;
    private String location;
    private String deviceType;
    private Integer marketStatus;
    private Date marketUpdateTime;

    // 解析后的 JSON 内容，前端直接循环渲染键值对
    private String payload;
    private Map<String, Object> payloadMap;

    private Integer isRead;
    private Date createTime;
}
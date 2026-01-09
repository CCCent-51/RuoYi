package com.ruoyi.system.domain.dto;

import lombok.Data;

import java.util.Date;

@Data
public class AssetDomainDTO {
    private Long id;
    private Long assetId;
    private String domain;
    private String fullUrl;
    private Boolean isOnline;
    private Integer responseMs;
    private Date lastCheckTime;
    private Integer httpCode;
    private String errorLog;
    private Integer sslStatus;
    private Date sslExpiry;
    private Date createTime;
}
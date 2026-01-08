package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "asset_domains")
public class AssetDomains {
    @TableId(type = IdType.AUTO)
    private Long id; // ,
    private Long assetId; //  '关联已安装资产ID',
    private String domain; // '纯域名: example.com',
    private String fullUrl; // '完整路径: example.com/zon.jp',
    private Integer isOnline; // '是否在线: 1-在线, 0-离线',
    private LocalDateTime lastCheckTime; //  '最后一次检测时间',
    private Integer httpCode; //  '最后一次返回的HTTP状态码(如200, 502, 404)',
    private Long responseMs; //  '响应延迟(毫秒)',
    private String errorLog; //  '离线时的错误摘要(如: Connection Timeout)',
    private Integer sslStatus; // '0-未配置, 1-配置中, 2-已生效',
    private LocalDateTime sslExpiry; //  '证书到期时间',
    private LocalDateTime createTime; //
}

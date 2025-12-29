package com.ruoyi.system.domain.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 域名配置查询DTO（支持分页+条件查询）
 */
@Data
public class AccessConfigQueryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页条数 */
    private Integer pageSize = 10;

    /** 配置名称（模糊查询） */
    private String configName;

    /** 域名（模糊查询） */
    private String domainName;

    /** 配置状态（1=启用，0=禁用，null=全部） */
    private Integer status;
}
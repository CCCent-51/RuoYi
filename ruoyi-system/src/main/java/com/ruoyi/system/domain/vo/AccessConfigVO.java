package com.ruoyi.system.domain.vo;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 域名配置展示VO（主表+子表数据）
 */
@Data
public class AccessConfigVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 配置名称 */
    private String configName;

    /** 域名 */
    private String domainName;

    /** 办公网站地址 */
    private String officeWebAddress;

    /** IP类型检查开关（1=开启，0=关闭） */
    private Integer checkIpType;

    /** IPregistry API开关（1=开启，0=关闭） */
    private Integer openIpregistry;

    /** 配置状态（1=启用，0=禁用） */
    private Integer status;

    /** 创建人 */
    private String createBy;

    /** 创建时间 */
    private Date createTime;

    /** 国家黑名单列表 */
    private List<String> countryBlackList;

    /** 设备拦截列表 */
    private List<String> clientInterceptList;

    /** IP类型拦截列表 */
    private List<String> ipTypeInterceptList;
}
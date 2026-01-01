package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 用户配置项明细表（键值对存储）
 * @TableName sys_user_config_item
 */
@Data
@TableName("sys_user_config_item")
public class SysUserConfigItem {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联配置主表ID */
    private Long configMainId;

    /** 配置键（如：apiKeys、modeSetting） */
    private String configKey;

    /** 配置值 */
    private String configValue;

    /** 配置描述 */
    private String configDesc;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}
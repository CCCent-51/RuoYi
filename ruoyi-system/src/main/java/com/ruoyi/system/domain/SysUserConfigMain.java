package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 用户配置主表
 * @TableName sys_user_config_main
 */
@Data
@TableName("sys_user_config_main")
public class SysUserConfigMain {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名（关联用户表，唯一关联键） */
    private String username;

    /** 配置类型（anti_red/backend/card_head/tg_backup） */
    private String configType;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}
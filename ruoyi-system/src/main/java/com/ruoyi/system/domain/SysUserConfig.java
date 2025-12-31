package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("sys_user_config")
public class SysUserConfig {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 用户名 */
    private String username;
    /** 防红安全配置（JSON字符串） */
    private String antiRedConfig;
    /** 核心业务模式配置（JSON字符串） */
    private String backendConfig;
    /** 卡头识别策略配置（JSON字符串） */
    private String cardHeadConfig;
    /** TG通知链路配置（JSON字符串） */
    private String tgBackupConfig;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
}
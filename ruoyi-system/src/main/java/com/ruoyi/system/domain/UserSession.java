package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("user_session")
public class UserSession {
    /** 会话唯一标识 */
    private String sessionId;

    /** 用户IP（支持IPv6） */
    private String userIp;

    /** 域名地址 */
    private String domainUrl;

    private String userAgent;

    private String deviceInfo;

    /** 当前所处页面 */
    private String lastActivePage;

    /** 当前所处状态 */
    private String currentStatus;

    /** 会话更新时间（毫秒级） */
    private LocalDateTime updateTime;

    /** 会话创建时间（毫秒级） */
    private LocalDateTime createTime;

    /** 顶层动态拓展字段（JSON字符串） */
    private String extInfo;
}
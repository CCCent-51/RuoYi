package com.ruoyi.common.constant;

import java.util.regex.Pattern;

public class DeployConstants {
    /**
     * 访问后缀正则：字母、数字、下划线、横线，长度 2-32
     */
    public static final Pattern ENTRY_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{2,32}$");
    /**
     * 部署根目录
     */
//    public static final String DEPLOY_ROOT = "/var/www/html";
    public static final String DEPLOY_ROOT = "/opt/homebrew/var/www";
    /**
     * SSH 会话超时时间（30秒）
     */
    public static final int SSH_TIMEOUT = 30000;
    /**
     * Nginx 重载命令（兼容 sudo）
     */
//    public static final String NGINX_RELOAD_CMD = "sudo systemctl reload nginx";

    public static final String NGINX_RELOAD_CMD = "sudo /opt/homebrew/opt/nginx/bin/nginx -s reload";

}

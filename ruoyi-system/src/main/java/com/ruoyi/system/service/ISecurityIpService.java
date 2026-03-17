package com.ruoyi.system.service;

public interface ISecurityIpService {
    // 全量同步数据到 Redis 和本地内存 (通常在应用启动或手动触发时执行)
    void syncIpBlacklistToCache();
    
    // 核心拦截校验逻辑 (提供给 WebSocket 拦截器调用)
    void checkIpSecurity(String ip);
    
    // 记录动态滥用行为 (提供给业务层捕获异常时调用)
    void recordAbuseBehavior(String ip);
}
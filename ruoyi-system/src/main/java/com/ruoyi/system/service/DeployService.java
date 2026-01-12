package com.ruoyi.system.service;

import java.util.Map;

public interface DeployService {
    
    /**
     * 异步部署源码到服务器
     */
    void asyncDeploy(Long assetId);
    
    /**
     * 同步部署
     */
    boolean deploy(Long assetId);
    
    /**
     * 更新源码
     */
    boolean updateSource(Long assetId);
    
    /**
     * 获取部署状态
     */
    Map<String, Object> getDeployStatus(Long assetId);

    boolean updateSourceAll();
}
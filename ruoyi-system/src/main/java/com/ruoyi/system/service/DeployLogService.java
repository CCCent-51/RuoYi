package com.ruoyi.system.service;

import com.ruoyi.system.domain.DeployLog;

import java.util.List;

public interface DeployLogService {
    List<DeployLog> getDeployLogList(Long assetId);
}

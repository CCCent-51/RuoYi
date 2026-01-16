package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.system.domain.DeployLog;
import com.ruoyi.system.mapper.DeployLogMapper;
import com.ruoyi.system.service.DeployLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeployLogServiceImpl implements DeployLogService {

    private final DeployLogMapper deployLogMapper;

    @Override
    public List<DeployLog> getDeployLogList(Long assetId) {
        LambdaQueryWrapper<DeployLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeployLog::getAssetId, assetId);
        List<DeployLog> deployLogs = deployLogMapper.selectList(wrapper);
        return deployLogs.isEmpty() ? List.of() : deployLogs;
    }
}

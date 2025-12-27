package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.system.domain.AccessNumLog;
import com.ruoyi.system.mapper.AccessNumLogMapper;
import com.ruoyi.system.service.AccessNumLogService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Service
public class AccessNumLogServiceImpl implements AccessNumLogService {

    @Autowired
    private AccessNumLogMapper accessNumLogMapper;

    @Override
    public void insert(AccessNumLog accessNumLog) {
        List<AccessNumLog> numLogs = accessNumLogMapper.selectList(new LambdaQueryWrapper<AccessNumLog>() {{
            eq(AccessNumLog::getIp, accessNumLog.getIp());
            eq(AccessNumLog::getLoginTime, accessNumLog.getLoginTime());
        }});
        if (ObjectUtils.isNotEmpty(numLogs)) return;
        accessNumLogMapper.insert(accessNumLog);
    }

    @Override
    public List<AccessNumLog> list(LambdaQueryWrapper<AccessNumLog> lambdaQueryWrapper) {
        return accessNumLogMapper.selectList(lambdaQueryWrapper);
    }
}

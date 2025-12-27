package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.HaiLog;
import com.ruoyi.system.mapper.HaiLogMapper;
import com.ruoyi.system.service.HaiLogService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HaiLogServiceImpl implements HaiLogService {

    @Autowired
    private HaiLogMapper haiLogMapper;

    @Override
    public List<HaiLog> selectHaiLogList(LambdaQueryWrapper<HaiLog> queryWrapper) {
        return haiLogMapper.selectList(queryWrapper);
    }

    @Override
    public Result saveLog(HaiLog haiLog) {
        int insert = haiLogMapper.insert(haiLog);
        return insert>0? Result.OK():Result.FAIL("日志添加失败");
    }

    @Override
    public Result<?> listByIps(List<String> ips) {
        LambdaQueryWrapper<HaiLog> haiLogLambdaQueryWrapper = new LambdaQueryWrapper<>();
        haiLogLambdaQueryWrapper.orderByDesc(HaiLog::getOperTime);
        if (ObjectUtils.isNotEmpty(ips)){
            haiLogLambdaQueryWrapper.in(HaiLog::getOperIp,ips);
        }
        List<HaiLog> haiLogs = haiLogMapper.selectList(haiLogLambdaQueryWrapper);
        if (ObjectUtils.isEmpty(haiLogs))
            return Result.error("当前ip未查询到执行/操作日志");
        return Result.ok(haiLogs);
    }
}

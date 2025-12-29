package com.ruoyi.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.AccessNumLog;
import com.ruoyi.system.domain.UserSession;

import java.util.Collection;
import java.util.List;

public interface AccessNumLogService {

    void insert(AccessNumLog accessNumLog);

    List<AccessNumLog> list(LambdaQueryWrapper<AccessNumLog> lambdaQueryWrapper);

    long count(LambdaQueryWrapper<AccessNumLog> objectLambdaQueryWrapper);
}

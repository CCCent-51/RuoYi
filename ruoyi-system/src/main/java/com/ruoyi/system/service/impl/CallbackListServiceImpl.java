package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.QuickAppUserMapper;
import com.ruoyi.system.domain.QuickAppUser;
import com.ruoyi.system.domain.dto.CallbackListQueryDTO;
import com.ruoyi.system.service.ICallbackListService;

/**
 * 回传列表服务实现
 */
@Service
public class CallbackListServiceImpl implements ICallbackListService
{
    @Autowired
    private QuickAppUserMapper quickAppUserMapper;

    /**
     * 查询回传列表
     *
     * @param query 查询参数
     * @return 列表
     */
    @Override
    public List<QuickAppUser> selectCallbackList(CallbackListQueryDTO query)
    {
        return quickAppUserMapper.selectCallbackList(query);
    }
}


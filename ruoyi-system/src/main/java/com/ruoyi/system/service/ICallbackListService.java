package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.QuickAppUser;
import com.ruoyi.system.domain.dto.CallbackListQueryDTO;

/**
 * 回传列表服务接口
 */
public interface ICallbackListService
{
    /**
     * 查询回传列表
     *
     * @param query 查询参数
     * @return 列表
     */
    List<QuickAppUser> selectCallbackList(CallbackListQueryDTO query);
}


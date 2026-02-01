package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.vo.CallbackPushResultVO;

/**
 * 用户回传服务接口
 *
 * @author ruoyi
 * @date 2025-01-23
 */
public interface IUserCallbackService {

    /**
     * 执行用户回传任务
     */
    void executeUserCallbackTask();

    /**
     * 手动推送（回传）
     *
     * @param ids 快应用用户表主键ID列表，单次最多50个
     * @return 手动推送结果
     */
    CallbackPushResultVO manualPush(List<Long> ids);
}

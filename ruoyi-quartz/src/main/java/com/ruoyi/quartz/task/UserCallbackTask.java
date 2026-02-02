package com.ruoyi.quartz.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ruoyi.system.service.IUserCallbackService;

/**
 * 用户回传定时任务
 *
 * @author ruoyi
 * @date 2025-01-23
 */
@Component("userCallbackTask")
public class UserCallbackTask {

    private static final Logger log = LoggerFactory.getLogger(UserCallbackTask.class);

    @Autowired
    private IUserCallbackService userCallbackService;

    /**
     * 执行用户回传任务（默认配置）
     * 定时任务配置参数：
     * - 执行频率：大约每分钟单机执行一次
     */
    public void executeDefault() {
        log.info("UserCallbackTask.executeDefault# 触发用户回传定时任务（默认配置）");
        executeCallback();
    }

    /**
     * 执行用户回传任务（可配置参数）
     *
     * @param params 任务参数（暂未使用）
     */
    public void executeWithParams(String params) {
        log.info("UserCallbackTask.executeWithParams# 触发用户回传定时任务，参数: {}", params);
        executeCallback();
    }

    /**
     * 执行用户回传核心逻辑
     */
    private void executeCallback() {
        long startTime = System.currentTimeMillis();

        try {
            log.info("UserCallbackTask.executeCallback# 用户回传定时任务开始执行");

            // 执行用户回传任务
            userCallbackService.executeUserCallbackTask();

            long endTime = System.currentTimeMillis();
            log.info("UserCallbackTask.executeCallback# 用户回传定时任务执行完成，耗时: {} ms", (endTime - startTime));

        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            log.error("UserCallbackTask.executeCallback# 用户回传定时任务执行失败，耗时: {} ms", (endTime - startTime), e);

            // 可以在这里添加告警通知逻辑
            // 例如：发送邮件、短信、钉钉消息等
        }
    }
}

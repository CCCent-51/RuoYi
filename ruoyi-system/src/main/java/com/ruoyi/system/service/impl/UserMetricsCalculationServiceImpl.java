package com.ruoyi.system.service.impl;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.enums.EventType;
import com.ruoyi.system.domain.EventTracking;
import com.ruoyi.system.domain.QuickAppUser;
import com.ruoyi.system.domain.UserMetricsCalculationConfig;
import com.ruoyi.system.service.IEventTrackingService;
import com.ruoyi.system.service.IQuickAppUserService;
import com.ruoyi.system.service.IUserMetricsCalculationService;

/**
 * 用户指标计算服务实现
 *
 * @author ruoyi
 * @date 2025-01-18
 */
@Service
public class UserMetricsCalculationServiceImpl implements IUserMetricsCalculationService
{
    private static final Logger log = LoggerFactory.getLogger(UserMetricsCalculationServiceImpl.class);

    @Autowired
    private IQuickAppUserService quickAppUserService;

    @Autowired
    private IEventTrackingService eventTrackingService;

    /** 线程池：3个核心线程，CallerRun拒绝策略 */
    private static final ExecutorService EXECUTOR_SERVICE = new ThreadPoolExecutor(
        3, 3, 0L, TimeUnit.MILLISECONDS,
        new LinkedBlockingQueue<>(1000),
        new ThreadPoolExecutor.CallerRunsPolicy());

    /**
     * 执行用户指标计算任务
     *
     * @param config 计算配置
     */
    @Override
    public void executeUserMetricsCalculation(UserMetricsCalculationConfig config)
    {
        log.info("开始执行用户指标计算任务，配置参数：{}", config);

        long startTime = System.currentTimeMillis();
        AtomicInteger processedCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        try {
            // 计算时间范围
            long currentTime = System.currentTimeMillis() / 1000; // 秒级时间戳
            Integer startTimeParam = null;
            Integer endTimeParam = null;

            if (config.getUserTablaScanBeginSeconds() != null && config.getUserTablaScanBeginSeconds() > 0) {
                startTimeParam = (int) (currentTime - config.getUserTablaScanBeginSeconds());
            }

            if (config.getUserTablaScanEndSeconds() != null && config.getUserTablaScanEndSeconds() > 0) {
                endTimeParam = (int) (currentTime - config.getUserTablaScanEndSeconds());
            }

            log.info("扫描时间范围：startTime={}, endTime={}", startTimeParam, endTimeParam);

            Long lastId = 0L;
            List<Long> userIds;

            // 分页扫描用户表
            while (!(userIds = quickAppUserService.selectUncalculatedUserIdsByTimeRange(
                    startTimeParam, endTimeParam, lastId, config.getUserScanPageSize())).isEmpty()) {

                log.info("扫描到 {} 个用户待处理", userIds.size());

                // 将用户ID分配给线程池处理
                List<CompletableFuture<Void>> futures = userIds.stream()
                    .map(userId -> CompletableFuture.runAsync(() -> {
                        try {
                            processUserMetrics(userId, config);
                            processedCount.incrementAndGet();
                        } catch (Exception e) {
                            log.error("处理用户指标计算失败，用户ID：{}", userId, e);
                            errorCount.incrementAndGet();
                        }
                    }, EXECUTOR_SERVICE))
                    .collect(Collectors.toList());

                // 等待当前批次处理完成
                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

                // 更新lastId用于下一页
                lastId = userIds.get(userIds.size() - 1);

                log.info("当前批次处理完成，已处理总数：{}，错误数：{}", processedCount.get(), errorCount.get());
            }

        } catch (Exception e) {
            log.error("用户指标计算任务执行失败", e);
        } finally {
            long endTime = System.currentTimeMillis();
            log.info("用户指标计算任务执行完成，总耗时：{}ms，已处理用户数：{}，错误数：{}",
                    (endTime - startTime), processedCount.get(), errorCount.get());
        }
    }

    /**
     * 处理单个用户的指标计算
     *
     * @param userId 用户ID
     * @param config 计算配置
     */
    @Transactional(rollbackFor = Exception.class)
    private void processUserMetrics(Long userId, UserMetricsCalculationConfig config)
    {
        // 1. 根据主键id查询用户表数据
        QuickAppUser user = quickAppUserService.selectQuickAppUserById(userId);
        if (user == null) {
            log.warn("用户不存在，ID：{}", userId);
            return;
        }

        // 2. 查询该用户在埋点表中的事件列表
        Integer startTime = user.getLaunchSuccessTime() - 5; // 用户启动成功时间 - 5秒
        Integer endTime = user.getLaunchSuccessTime() + config.getCalculateRangeSeconds();

        List<EventTracking> events = eventTrackingService.selectEventListByUserAndTime(
            user.getDeviceId(), user.getUaLinkId(), startTime, endTime);

        if (events.isEmpty()) {
            log.info("用户 {} 在指定时间范围内无埋点事件", userId);
            // 仍然需要更新计算状态
            updateUserMetrics(user, 0, 0, null, null, null);
            return;
        }

        // 3. 计算指标
        int exposureCount = 0; // 曝光量（广告展示事件）
        int clickCount = 0;    // 点击量（广告点击事件）
        Integer maxEcpmFen = null; // 点击事件的最高ecpm
        Integer totalEcpmFen = 0;   // 展示事件ecpm总和，用于计算平均值
        int ecpmCount = 0;         // 展示事件有ecpm的事件数量

        // TODO: 谷晶 二期需要检查下方计算指标逻辑是否合理，是否符合业务预期。
        for (EventTracking event : events) {
            if (event.getEventType() != null) {
                if (EventType.isAdExposure(event.getEventType())) { // 广告展示事件
                    exposureCount++;
                    if (event.getEcpmFen() != null) {
                        totalEcpmFen += event.getEcpmFen();
                        ecpmCount++;
                        // 广告展示事件的ecpm不参与最高ecpm计算
                    }
                } else if (EventType.isAdClick(event.getEventType())) { // 广告点击事件
                    clickCount++;
                    if (event.getEcpmFen() != null) {
                        // 广告点击事件的ecpm不参与平均ecpm计算（只用于最高ecpm）
                        if (maxEcpmFen == null || event.getEcpmFen() > maxEcpmFen) {
                            maxEcpmFen = event.getEcpmFen();
                        }
                    }
                }
            }
        }

        // 计算平均ecpm（展示事件总ecpm / 展示事件数量）
        Integer avgEcpmFen = null;
        if (ecpmCount > 0) {
            avgEcpmFen = totalEcpmFen / ecpmCount;
        }

        // 计算ARPU：展示事件总ecpm / 1000（转化为单个请求）
        Integer arpuFen = null;
        if (exposureCount > 0 && totalEcpmFen > 0) {
            arpuFen = totalEcpmFen / 1000;
        }

        // 4. 更新用户指标
        updateUserMetrics(user, exposureCount, clickCount, maxEcpmFen, avgEcpmFen, arpuFen);

        log.info("用户 {} 指标计算完成：曝光量={}, 点击量={}, 最高ecpm={}, 平均ecpm={}, arpu={}",
                userId, exposureCount, clickCount, maxEcpmFen, avgEcpmFen, arpuFen);
    }

    /**
     * 更新用户指标数据
     */
    private void updateUserMetrics(QuickAppUser user, int exposureCount, int clickCount,
                                  Integer maxEcpmFen, Integer avgEcpmFen, Integer arpuFen)
    {
        user.setExposureCount(exposureCount);
        user.setClickCount(clickCount);
        user.setMaxEcpmFen(maxEcpmFen);
        user.setAvgEcpmFen(avgEcpmFen);
        user.setArpuFen(arpuFen);
        user.setCalcCompleted("Y"); // 标记为已计算完成

        quickAppUserService.updateUserMetrics(user);
    }
}

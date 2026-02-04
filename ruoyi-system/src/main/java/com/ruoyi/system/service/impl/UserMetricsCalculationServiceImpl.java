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

import com.ruoyi.common.enums.EventType;
import com.ruoyi.common.utils.GenerateKeyUtils;
import com.ruoyi.system.domain.EventTracking;
import com.ruoyi.system.domain.LaunchLink;
import com.ruoyi.system.domain.QuickAppUser;
import com.ruoyi.system.domain.UserMetricsCalculationConfig;
import com.ruoyi.system.service.IEventTrackingService;
import com.ruoyi.system.service.IQuickAppUserService;
import com.ruoyi.system.service.ILaunchLinkService;
import com.ruoyi.system.service.ILinkConfigService;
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
    private static final java.util.List<Integer> eventTypes = java.util.Arrays.asList(
        com.ruoyi.common.enums.EventType.AD_EXPOSURE.getCode(),
        com.ruoyi.common.enums.EventType.AD_CLICK.getCode()
    );

    @Autowired
    private IQuickAppUserService quickAppUserService;

    @Autowired
    private IEventTrackingService eventTrackingService;

    @Autowired
    private ILaunchLinkService launchLinkService;

    @Autowired
    private ILinkConfigService linkConfigService;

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
        log.info("UserMetricsCalculationServiceImpl.executeUserMetricsCalculation# 开始执行用户指标计算任务，配置参数：{}", config);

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

            log.info("UserMetricsCalculationServiceImpl.executeUserMetricsCalculation# 扫描时间范围：startTime={}, endTime={}", startTimeParam, endTimeParam);

            Long lastId = 0L;
            List<Long> userIds;

            // 分页扫描用户表
            while (!(userIds = quickAppUserService.selectUncalculatedUserIdsByTimeRange(
                    startTimeParam, endTimeParam, lastId, config.getUserScanPageSize())).isEmpty()) {

                log.info("UserMetricsCalculationServiceImpl.executeUserMetricsCalculation# 扫描到 {} 个用户待处理", userIds.size());

                // 将用户ID分配给线程池处理
                List<CompletableFuture<Void>> futures = userIds.stream()
                    .map(userId -> CompletableFuture.runAsync(() -> {
                        try {
                            processUserMetrics(userId, config);
                            processedCount.incrementAndGet();
                        } catch (Exception e) {
                            log.error("UserMetricsCalculationServiceImpl.executeUserMetricsCalculation# 处理用户指标计算失败，用户ID：{}", userId, e);
                            errorCount.incrementAndGet();
                        }
                    }, EXECUTOR_SERVICE))
                    .collect(Collectors.toList());

                // 等待当前批次处理完成
                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

                // 更新lastId用于下一页
                lastId = userIds.get(userIds.size() - 1);

                log.info("UserMetricsCalculationServiceImpl.executeUserMetricsCalculation# 当前批次处理完成，已处理总数：{}，错误数：{}", processedCount.get(), errorCount.get());
            }

        } catch (Exception e) {
            log.error("UserMetricsCalculationServiceImpl.executeUserMetricsCalculation# 用户指标计算任务执行失败", e);
        } finally {
            long endTime = System.currentTimeMillis();
            log.info("UserMetricsCalculationServiceImpl.executeUserMetricsCalculation# 用户指标计算任务执行完成，总耗时：{}ms，已处理用户数：{}，错误数：{}",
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
        // 以毫秒为单位查询（event_tracking.event_time）
        Long startTimeMillis = (long) user.getLaunchSuccessTime() * 1000L - 5 * 1000L; // 启动成功时间 - 5秒
        Long endTimeMillis = (long) user.getLaunchSuccessTime() * 1000L + (long) config.getCalculateRangeSeconds() * 1000L;

        List<EventTracking> events = eventTrackingService.selectEventListByUserAndTime(
            user.getDeviceId(), user.getUaLinkId(), startTimeMillis, endTimeMillis, eventTypes);

        if (events.isEmpty()) {
            log.info("用户 {} 在指定时间范围内无埋点事件", userId);
            // 仍然需要更新计算状态
            user.setCalcCompleted("Y"); // 标记为已计算完成
            updateUserMetrics(user, 0, 0, null, null, null,  -1, (int) (System.currentTimeMillis() / 1000));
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
                        // 更新最高ecpm（仅曝光事件）
                        if (maxEcpmFen == null || event.getEcpmFen() > maxEcpmFen) {
                            maxEcpmFen = event.getEcpmFen();
                        }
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

        // 4. 计算用户分层
        Integer userLevel = calculateUserLevel(user.getUaLinkId(), exposureCount, clickCount, maxEcpmFen, avgEcpmFen, arpuFen);


        // 6. 更新用户指标
        updateUserMetrics(user, exposureCount, clickCount, maxEcpmFen, avgEcpmFen, arpuFen, userLevel, (int) (System.currentTimeMillis() / 1000));

        log.info("用户 {} 指标计算完成：曝光量={}, 点击量={}, 最高ecpm={}, 平均ecpm={}, arpu={}, 用户分层={}",
                userId, exposureCount, clickCount, maxEcpmFen, avgEcpmFen, arpuFen, userLevel);
    }

    /**
     * 更新用户指标数据
     */
    private void updateUserMetrics(QuickAppUser user, int exposureCount, int clickCount,
                                  Integer maxEcpmFen, Integer avgEcpmFen, Integer arpuFen,
                                   Integer userLevel, Integer calcFinishTime)
    {
        user.setExposureCount(exposureCount);
        user.setClickCount(clickCount);
        user.setMaxEcpmFen(maxEcpmFen);
        user.setAvgEcpmFen(avgEcpmFen);
        user.setArpuFen(arpuFen);
        user.setCalcCompleted("Y"); // 标记为已计算完成
        user.setUserLevel(userLevel);
        user.setCalcFinishTime(calcFinishTime);

        quickAppUserService.updateUserMetrics(user);
    }

    /**
     * 生成用户key
     *
     * @param uaLinkId 推广链接ID
     * @param uaGroupId 推广广告组ID
     * @param calcCompleted 计算完成状态
     * @param callbacked 回传状态
     * @return 用户key字符串
     */
    private String generateUserKey(String uaLinkId, String uaGroupId, String calcCompleted, String callbacked) {
        return GenerateKeyUtils.generateUserKey(uaLinkId, uaGroupId, calcCompleted, callbacked);
    }

    /**
     * 计算用户分层
     *
     * @param uaLinkId 用户链接ID
     * @param exposureCount 曝光量
     * @param clickCount 点击量
     * @param maxEcpmFen 最高eCPM
     * @param avgEcpmFen 平均eCPM
     * @param arpuFen ARPU
     * @return 用户分层，如果没有匹配的分层返回-1
     */
    private Integer calculateUserLevel(String uaLinkId, int exposureCount, int clickCount,
                                      Integer maxEcpmFen, Integer avgEcpmFen, Integer arpuFen) {
        try {
            // 1. 根据uaLinkId查询linkConfigId
            LaunchLink launchLink = launchLinkService.selectLaunchLinkByLinkIdFromLocalCache(uaLinkId);
            Long linkConfigId = launchLink != null ? launchLink.getLinkConfigId() : null;
            if (linkConfigId == null) {
                log.warn("未找到链接配置，uaLinkId: {}", uaLinkId);
                return -1;
            }

            // 2. 根据linkConfigId查询LinkConfig
            com.ruoyi.system.domain.LinkConfig linkConfig = linkConfigService.selectLinkConfigByIdFromLocalCache(linkConfigId);
            if (linkConfig == null) {
                log.warn("未找到链接配置记录，linkConfigId: {}", linkConfigId);
                return -1;
            }

            // 3. 获取分层条件列表
            List<com.ruoyi.system.domain.ConditionItem> conditionList = linkConfig.getConditionContentList();
            if (conditionList == null || conditionList.isEmpty()) {
                log.warn("链接配置中没有分层条件，linkConfigId: {}", linkConfigId);
                return -1;
            }

            // 4. 依次匹配每一层条件
            for (int level = 1; level <= conditionList.size(); level++) {
                com.ruoyi.system.domain.ConditionItem condition = conditionList.get(level - 1);

                // 检查5个指标是否都大于等于当前层级的条件
                // 注意：如果条件字段为null，则认为该条件不需要匹配
                boolean exposureMatch = condition.getExposure() == null || exposureCount >= condition.getExposure();
                boolean clickMatch = condition.getClick() == null || clickCount >= condition.getClick();
                boolean maxEcpmMatch = condition.getMaxEcpm() == null || (maxEcpmFen != null && maxEcpmFen >= condition.getMaxEcpm());
                boolean avgEcpmMatch = condition.getAvgEcpm() == null || (avgEcpmFen != null && avgEcpmFen >= condition.getAvgEcpm());
                boolean arpuMatch = condition.getArpu() == null || (arpuFen != null && arpuFen >= condition.getArpu());

                if (exposureMatch && clickMatch && maxEcpmMatch && avgEcpmMatch && arpuMatch) {
                    log.debug("用户匹配到第{}层，uaLinkId: {}, 条件: exposure>={}, click>={}, maxEcpm>={}, avgEcpm>={}, arpu>={}",
                            level, uaLinkId, condition.getExposure(), condition.getClick(),
                            condition.getMaxEcpm(), condition.getAvgEcpm(), condition.getArpu());
                    return level;
                }
            }

            // 没有匹配到任何层级
            log.debug("用户未匹配到任何层级，uaLinkId: {}", uaLinkId);
            return -1;

        } catch (Exception e) {
            log.error("计算用户分层失败，uaLinkId: {}", uaLinkId, e);
            return -1;
        }
    }

}

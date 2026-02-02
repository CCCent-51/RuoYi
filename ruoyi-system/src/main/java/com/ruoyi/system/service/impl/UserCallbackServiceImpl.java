package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.system.domain.CallbackResponse;

import com.ruoyi.common.constant.CallbackConstants;
import com.ruoyi.common.enums.CallbackTypeEnum;
import com.ruoyi.common.utils.GenerateKeyUtils;
import com.ruoyi.system.domain.CallbackStatistics;
import com.ruoyi.system.domain.QuickAppUser;
import com.ruoyi.system.mapper.CallbackStatisticsMapper;
import com.ruoyi.system.mapper.QuickAppUserMapper;
import com.ruoyi.system.service.IQuickAppUserService;
import com.ruoyi.system.service.IUserCallbackService;
import com.ruoyi.system.domain.vo.CallbackPushResultVO;

/**
 * 用户回传服务实现类
 *
 * @author ruoyi
 * @date 2025-01-23
 */
@Service
public class UserCallbackServiceImpl implements IUserCallbackService {

    @Autowired
    private ThreadPoolExecutor manualCallbackExecutor;

    private static final Logger log = LoggerFactory.getLogger(UserCallbackServiceImpl.class);

    @Autowired
    private CallbackStatisticsMapper callbackStatisticsMapper;

    @Autowired
    private QuickAppUserMapper quickAppUserMapper;

    @Autowired
    private IQuickAppUserService quickAppUserService;

    @Autowired
    private RestTemplate restTemplate;

    /** 线程池A：处理统计记录回传任务 */
    private final ExecutorService threadPoolA = new ThreadPoolExecutor(
            CallbackConstants.THREAD_POOL_A_CORE_SIZE,
            CallbackConstants.THREAD_POOL_A_MAX_SIZE,
            CallbackConstants.THREAD_POOL_KEEP_ALIVE_TIME,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(CallbackConstants.THREAD_POOL_A_QUEUE_SIZE),
            new ThreadFactory() {
                private final AtomicInteger threadNumber = new AtomicInteger(1);
                @Override
                public Thread newThread(Runnable r) {
                    return new Thread(r, "Callback-ThreadA-" + threadNumber.getAndIncrement());
                }
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    /** 线程池B：处理单个用户回传任务 */
    private final ExecutorService threadPoolB = new ThreadPoolExecutor(
            CallbackConstants.THREAD_POOL_B_CORE_SIZE,
            CallbackConstants.THREAD_POOL_B_MAX_SIZE,
            CallbackConstants.THREAD_POOL_KEEP_ALIVE_TIME,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(CallbackConstants.THREAD_POOL_B_QUEUE_SIZE),
            new ThreadFactory() {
                private final AtomicInteger threadNumber = new AtomicInteger(1);
                @Override
                public Thread newThread(Runnable r) {
                    return new Thread(r, "Callback-ThreadB-" + threadNumber.getAndIncrement());
                }
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    @Override
    public CallbackPushResultVO manualPush(List<Long> ids)
    {
        long startTime = System.currentTimeMillis();
        CallbackPushResultVO result = new CallbackPushResultVO();

        if (ids == null || ids.isEmpty())
        {
            result.setTotal(0);
            result.setSuccessCount(0);
            result.setFailCount(0);
            result.setSkipCount(0);
            result.setSuccessIds(Collections.emptyList());
            result.setSkipIds(Collections.emptyList());
            result.setFailGroups(Collections.emptyMap());
            return result;
        }

        if (ids.size() > 50)
        {
            result.setTotal(ids.size());
            result.setSuccessCount(0);
            result.setFailCount(ids.size());
            result.setSkipCount(0);
            result.setSuccessIds(Collections.emptyList());
            result.setSkipIds(Collections.emptyList());
            Map<String, List<Long>> failGroups = new HashMap<>();
            failGroups.put("单次最多推送50条", new ArrayList<>(ids));
            result.setFailGroups(failGroups);
            return result;
        }

        List<Long> uniqueIds = new ArrayList<>(new LinkedHashSet<>(ids));
        result.setTotal(uniqueIds.size());

        CompletionService<ManualPushItemResult> completionService = new ExecutorCompletionService<>(manualCallbackExecutor);
        int submitCount = 0;
        for (Long id : uniqueIds)
        {
            completionService.submit(() -> executeManualPushSingle(id));
            submitCount++;
        }

        List<Long> successIds = new ArrayList<>();
        List<Long> skipIds = new ArrayList<>();
        Map<String, List<Long>> failGroups = new LinkedHashMap<>();

        for (int i = 0; i < submitCount; i++)
        {
            try
            {
                ManualPushItemResult item = completionService.take().get();
                if (item == null)
                {
                    continue;
                }

                if (item.status == ManualPushStatus.SUCCESS)
                {
                    successIds.add(item.id);
                }
                else if (item.status == ManualPushStatus.SKIP)
                {
                    skipIds.add(item.id);
                }
                else
                {
                    String reason = item.reason == null ? "回传失败" : item.reason;
                    failGroups.computeIfAbsent(reason, k -> new ArrayList<>()).add(item.id);
                }
            }
            catch (Exception e)
            {
                log.error("UserCallbackServiceImpl.manualPush# 等待手动推送结果异常", e);
            }
        }

        result.setSuccessIds(successIds);
        result.setSkipIds(skipIds);
        result.setSuccessCount(successIds.size());
        result.setSkipCount(skipIds.size());
        int failCount = 0;
        for (List<Long> v : failGroups.values())
        {
            failCount += v.size();
        }
        result.setFailCount(failCount);
        result.setFailGroups(failGroups);

        long costMs = System.currentTimeMillis() - startTime;
        log.info("UserCallbackServiceImpl.manualPush# 手动推送完成，total={}, successCount={}, failCount={}, skipCount={}, costMs={}",
                result.getTotal(), result.getSuccessCount(), result.getFailCount(), result.getSkipCount(), costMs);

        return result;
    }

    private enum ManualPushStatus
    {
        SUCCESS,
        FAIL,
        SKIP
    }

    private static class ManualPushItemResult
    {
        private final Long id;
        private final ManualPushStatus status;
        private final String reason;

        private ManualPushItemResult(Long id, ManualPushStatus status, String reason)
        {
            this.id = id;
            this.status = status;
            this.reason = reason;
        }
    }

    private ManualPushItemResult executeManualPushSingle(Long id)
    {
        try
        {
            QuickAppUser user = quickAppUserMapper.selectQuickAppUserDetailById(id);
            if (user == null)
            {
                return new ManualPushItemResult(id, ManualPushStatus.FAIL, "记录不存在");
            }

            if ("Y".equals(user.getCallbacked()))
            {
                return new ManualPushItemResult(id, ManualPushStatus.SKIP, "已推送");
            }

            if (!"Y".equals(user.getCalcCompleted()))
            {
                return new ManualPushItemResult(id, ManualPushStatus.FAIL, "未计算完成");
            }

            boolean success = new UserCallbackTask(id, CallbackTypeEnum.MANUAL).call();
            if (success)
            {
                return new ManualPushItemResult(id, ManualPushStatus.SUCCESS, null);
            }
            return new ManualPushItemResult(id, ManualPushStatus.FAIL, "回传失败");
        }
        catch (Exception e)
        {
            log.error("UserCallbackServiceImpl.executeManualPushSingle# 手动推送执行异常，id:{}", id, e);
            return new ManualPushItemResult(id, ManualPushStatus.FAIL, "系统异常");
        }
    }

    @Override
    public void executeUserCallbackTask() {
        log.info("UserCallbackServiceImpl.executeUserCallbackTask# 开始执行用户回传定时任务");

        try {
            // 获取今天的日期（yyyyMMdd格式）
            Integer today = Integer.parseInt(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));

            Long lastId = 0L;
            int totalStatisticsCount = 0;
            List<CallbackStatistics> statisticsList;

            // 分页查询需要回传的统计记录
            while (!(statisticsList = callbackStatisticsMapper.selectCallbackStatisticsForCallback(
                    today, lastId, CallbackConstants.CALLBACK_PAGE_SIZE)).isEmpty()) {

                totalStatisticsCount += statisticsList.size();
                log.info("UserCallbackServiceImpl.executeUserCallbackTask# 查询到 {} 条统计记录待处理，本轮lastId={}",
                        statisticsList.size(), lastId);

                // 提交到线程池A处理
                for (CallbackStatistics statistics : statisticsList) {
                    threadPoolA.submit(new CallbackTask(statistics));
                    lastId = statistics.getId();
                }
            }

            if (totalStatisticsCount == 0) {
                log.info("UserCallbackServiceImpl.executeUserCallbackTask# 本次未查询到任何待回传统计记录，today={}", today);
            } else {
                log.info("UserCallbackServiceImpl.executeUserCallbackTask# 用户回传定时任务执行完成，本次共处理统计记录数={}", totalStatisticsCount);
            }

        } catch (Exception e) {
            log.error("UserCallbackServiceImpl.executeUserCallbackTask# 用户回传定时任务执行失败", e);
        }
    }

    /**
     * 线程池A的任务：处理单个统计记录的回传逻辑
     */
    private class CallbackTask implements Runnable {
        private final CallbackStatistics statistics;

        public CallbackTask(CallbackStatistics statistics) {
            this.statistics = statistics;
        }

        @Override
        public void run() {
            long startTime = System.currentTimeMillis();
            try {
                log.info("CallbackTask.run# 开始处理统计记录: dimensionKey={}, totalEcpmFen={}, callbackCoefficient={}",
                        statistics.getDimensionKey(), statistics.getTotalEcpmFen(), statistics.getCallbackCoefficient());

                // 3.1 计算需回传总数
                Integer needCallbackTotal = calculateNeedCallbackTotal(statistics);
                log.info("CallbackTask.run# 统计记录 {} 需回传总数: {}", statistics.getDimensionKey(), needCallbackTotal);

                // 如果回传系数为0或需回传总数为0，跳过处理
                if (needCallbackTotal <= 0) {
                    log.info("CallbackTask.run# 统计记录 {} 需回传总数为0，跳过处理", statistics.getDimensionKey());
                    return;
                }

                // 3.2 计算本次任务执行需要回传的人数
                Integer currentNeedCallback = needCallbackTotal - (statistics.getCallbackedCount() != null ? statistics.getCallbackedCount() : 0);
                log.info("CallbackTask.run# 统计记录 {} 本次需要回传人数: {}", statistics.getDimensionKey(), currentNeedCallback);

                if (currentNeedCallback <= 0) {
                    log.info("CallbackTask.run# 统计记录 {} 本次无需回传，跳过处理", statistics.getDimensionKey());
                    return;
                }

                // 3.3 开始查询高价值用户并进行回传
                executeUserCallback(statistics, needCallbackTotal);

            } catch (Exception e) {
                log.error("CallbackTask.run# 处理统计记录失败: {}", statistics.getId(), e);
            } finally {
                // 日志记录本次执行耗时，将耗时转化为小时、分钟、秒三种格式。
                long endTime = System.currentTimeMillis();
                long duration = (endTime - startTime)/1000;
                long hours = duration / 3600;
                long minutes = (duration % 3600) / 60;
                long seconds = duration % 60;
                log.info("CallbackTask.run# 统计记录处理完成,耗时={}小时{}分{}秒,id:{}, dimensionKey:{}, ", 
                 hours, minutes, seconds, statistics.getId(), statistics.getDimensionKey());
            }


        }

        /**
         * 计算需回传总数
         */
        private Integer calculateNeedCallbackTotal(CallbackStatistics statistics) {
            // 如果回传系数为0，返回0
            if (statistics.getCallbackCoefficient() == null || statistics.getCallbackCoefficient() == 0) {
                return 0;
            }

            // 需回传总数 = 当前预估ecpm总和 / (回传系数 * 1000)，向上取整
            BigDecimal totalEcpm = BigDecimal.valueOf(statistics.getTotalEcpmFen() != null ? statistics.getTotalEcpmFen() : 0);
            BigDecimal coefficient = BigDecimal.valueOf(statistics.getCallbackCoefficient());
            BigDecimal divisor = coefficient.multiply(BigDecimal.valueOf(1000));

            if (divisor.compareTo(BigDecimal.ZERO) == 0) {
                return 0;
            }

            return totalEcpm.divide(divisor, 0, RoundingMode.CEILING).intValue();
        }

        /**
         * 执行用户回传逻辑
         */
        private void executeUserCallback(CallbackStatistics statistics, Integer needCallbackTotal) {
            String userKey = GenerateKeyUtils.generateUserCallbackKeyByDimension(statistics.getDimensionKey());

            // 统一时间窗口处理：初次使用 INITIAL_TIME_RANGE，后续使用 TIME_EXTENSION_INTERVAL
            long methodStart = System.currentTimeMillis();

            Integer currentTime = (int) (System.currentTimeMillis() / 1000);
            Integer startTime = currentTime - CallbackConstants.INITIAL_TIME_RANGE;
            Integer endTime = currentTime;
            final Integer initialStartTime = startTime;
            boolean reachedCreateTime = false;

            int totalCallbacked = 0;
            boolean continueQuery = true;
            // 标记是否已经安排并执行了最后窗口（基于 create_time_unix），防止重复执行最后窗口导致死循环
            boolean lastWindowPlanned = false;

            int loopCounter = 0;
            final int MAX_LOOP_SAFE = 200; // 安全阈值，超过则怀疑死循环并主动退出
            while (totalCallbacked < needCallbackTotal && continueQuery) {
                loopCounter++;
                if (loopCounter > MAX_LOOP_SAFE) {
                    log.error("executeUserCallback# 可能进入死循环，主动退出：dimensionKey={}, id={}, loopCounter={}, startTime={}, endTime={}, totalCallbacked={}, needCallbackTotal={}, createTimeUnix={}, lastWindowPlanned={}",
                            statistics.getDimensionKey(), statistics.getId(), loopCounter, startTime, endTime, totalCallbacked, needCallbackTotal, statistics.getCreateTimeUnix(), lastWindowPlanned);
                    break;
                }
                // 查询每个用户分层
                for (int userLevel = 1; userLevel <= CallbackConstants.MAX_USER_LEVEL && continueQuery; userLevel++) {
                    log.info("executeUserCallback# 查询用户分层 {}: dimensionKey={}, userKey={}, startTime={}, endTime={}",
                            userLevel, statistics.getDimensionKey(), userKey, startTime, endTime);

                    Long lastUserId = 0L;
                    List<Long> userIds;

                    // 分页查询用户ID
                    while (!(userIds = quickAppUserMapper.selectHighValueUserIds(
                            userKey, userLevel, startTime, endTime, lastUserId, CallbackConstants.USER_PAGE_SIZE)).isEmpty()) {

                        log.info("executeUserCallback# 查询到 {} 个用户ID进行回传: dimensionKey={}, userLevel={}, startTime={}, endTime={}",
                                userIds.size(), statistics.getDimensionKey(), userLevel, startTime, endTime);

                        // 提交到线程池B进行回传
                        CompletionService<Boolean> completionService = new ExecutorCompletionService<>(threadPoolB);
                        int submittedCount = 0;

                        for (Long userId : userIds) {
                            completionService.submit(new UserCallbackTask(userId));
                            submittedCount++;
                            lastUserId = userId;

                            // 如果达到需要回传的数量，停止查询
                            if (totalCallbacked >= needCallbackTotal) {
                                continueQuery = false;
                                break;
                            }
                        }

                        // 等待所有回传任务完成
                        for (int i = 0; i < submittedCount; i++) {
                            try {
                                Future<Boolean> future = completionService.take();
                                Boolean success = future.get();
                                if (success != null && success) {
                                    totalCallbacked++;
                                }
                            } catch (Exception e) {
                                log.error("executeUserCallback# 等待用户回传任务结果失败: dimensionKey={}, userLevel={}", statistics.getDimensionKey(), userLevel, e);
                            }
                        }

                        if (!continueQuery) {
                            break;
                        }
                    }

                    // 检查是否达到需要回传的数量
                    if (totalCallbacked >= needCallbackTotal) {
                        continueQuery = false;
                    }
                }

                // 达到数量则退出
                if (totalCallbacked >= needCallbackTotal) {
                    break;
                }

                // 计算下一个非重叠时间窗口（newEnd = startTime - 1）
                int[] nextWindow = computeNextWindowNonOverlapping(startTime, CallbackConstants.TIME_EXTENSION_INTERVAL, statistics.getCreateTimeUnix());
                int newStart = nextWindow[0];
                int newEnd = nextWindow[1];
                boolean isReachedCreate = nextWindow[2] == 1;

                if (isReachedCreate) {
                    // 计划并执行最后窗口一次，若已经执行过最后窗口则退出，避免重复
                    if (!lastWindowPlanned) {
                        lastWindowPlanned = true;
                        reachedCreateTime = true;
                        startTime = newStart;
                        endTime = newEnd;
                        log.info("executeUserCallback# 继续往前推时间查询（计划最后窗口）: dimensionKey={}, startTime={}, endTime={}",
                                statistics.getDimensionKey(), startTime, endTime);
                        // 执行该最后窗口一次
                        continue;
                    } else {
                        log.info("executeUserCallback# 最后窗口已执行，停止继续回退: dimensionKey={}, create_time_unix={}", statistics.getDimensionKey(), statistics.getCreateTimeUnix());
                        break;
                    }
                }

                // 向前推移正常窗口（非重叠）
                startTime = newStart;
                endTime = newEnd;
                log.info("executeUserCallback# 继续往前推时间查询: dimensionKey={}, startTime={}, endTime={}, totalCallbacked={}, needCallbackTotal={}",
                        statistics.getDimensionKey(), startTime, endTime, totalCallbacked, needCallbackTotal);
            }

            // 更新统计记录
            statistics.setNeedCallbackTotal(needCallbackTotal);
            Integer currentCallbackedCount = statistics.getCallbackedCount() != null ? statistics.getCallbackedCount() : 0;
            statistics.setCallbackedCount(currentCallbackedCount + totalCallbacked);
            statistics.setUpdateTimeUnix((int) (System.currentTimeMillis() / 1000));

            callbackStatisticsMapper.updateCallbackStatisticsForCallback(statistics);
            String pushedStr = formatSecondsToHoursMinutes(Math.max(0, initialStartTime - startTime));

            String finishReason = totalCallbacked >= needCallbackTotal ? "找到满足数量结束" : (reachedCreateTime ? "时间倒退达到统计记录创建时间结束" : "异常情况，理论不会出现");

            String durationStr = formatMillisToHMS(System.currentTimeMillis() - methodStart);

            log.info("executeUserCallback# 统计记录(id:{}) {} 处理完成: 需回传总数={}, 已回传数={}, 本次回传数={}, 结束原因={}, 共往前推移={}, 耗时={}",
                    statistics.getId(), statistics.getDimensionKey(), needCallbackTotal, statistics.getCallbackedCount(), totalCallbacked, finishReason, pushedStr, durationStr);
        }
    }

    /**
     * 计算下一个非重叠时间窗口
     *
     * 返回数组：[newStart, newEnd, reachedCreateFlag(0/1)]
     */
    private int[] computeNextWindowNonOverlapping(int currentStart, int intervalSeconds, Integer createTimeUnix) {
        int newEnd = currentStart - 1;
        int newStart = newEnd - intervalSeconds + 1;
        boolean reachedCreate = false;

        // createTimeUnix为null则打error日志,默认值为当前时间往前推6小时
        if (createTimeUnix == null) {
            log.error("computeNextWindowNonOverlapping# createTimeUnix为null，计算下一个非重叠时间窗口失败，用默认值：currentStart={}, intervalSeconds={}", currentStart, intervalSeconds);
            createTimeUnix = (int) (System.currentTimeMillis() / 1000) - 6 * 3600;
        }

        if (newStart <= createTimeUnix) {
            newStart = createTimeUnix;
            if (newEnd < newStart) {
                newEnd = newStart;
            }
            reachedCreate = true;
        }

        return new int[] { newStart, newEnd, reachedCreate ? 1 : 0 };
    }

    private String formatSecondsToHoursMinutes(int seconds) {
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        return hours + "小时," + minutes + "分钟";
    }

    private String formatMillisToHMS(long millis) {
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return hours + "小时," + minutes + "分钟," + seconds + "秒";
    }

    /**
     * 线程池B的任务：处理单个用户的回传
     */
    private class UserCallbackTask implements Callable<Boolean> {
        private final Long userId;

        private final CallbackTypeEnum callbackType;

        public UserCallbackTask(Long userId) {
            this.userId = userId;
            this.callbackType = CallbackTypeEnum.AUTO;
        }

        public UserCallbackTask(Long userId, CallbackTypeEnum callbackType) {
            this.userId = userId;
            this.callbackType = callbackType;
        }

        @Override
        public Boolean call() {
            try {
                log.debug("UserCallbackTask.call# 开始处理用户回传: userId={}, callbackType={}", userId, callbackType.getDesc());

                // 3.3.1 根据用户ID查询用户详情
                QuickAppUser user = quickAppUserMapper.selectQuickAppUserDetailById(userId);
                if (user == null) {
                    log.warn("UserCallbackTask.call# 用户不存在: userId={}", userId);
                    return false;
                }

                // 3.3.2 组装回传接口参数并发起回传
                boolean success = performCallback(user);

                // 3.3.3 更新用户回传状态
                if (success) {
                    Integer callbackTime = (int) (System.currentTimeMillis() / 1000);
                    quickAppUserService.updateUserCallbackStatus(userId, "Y", callbackTime, callbackType.getCode(),
                            user.getUaLinkId(), user.getUaGroupId(), user.getCalcCompleted());
                    log.info("UserCallbackTask.call# 用户回传成功: userId={}, uaTrackId={}, callbackType={}", userId, user.getUaTrackId(), callbackType.getDesc());
                } else {
                    log.warn("UserCallbackTask.call# 用户回传失败: userId={}, uaTrackId={}, callbackType={}", userId, user.getUaTrackId(), callbackType.getDesc());
                }

                return success;

            } catch (Exception e) {
                log.error("UserCallbackTask.call# 用户回传任务执行失败: userId={}", userId, e);
                return false;
            }
        }

        /**
         * 执行回传接口调用
         */
        private boolean performCallback(QuickAppUser user) {
            try {
                // 获取接口地址（优先使用环境变量，否则使用默认生产环境）
                String callbackUrl = System.getenv(CallbackConstants.CALLBACK_URL_ENV_VAR);
                if (callbackUrl == null || callbackUrl.trim().isEmpty()) {
                    callbackUrl = CallbackConstants.CALLBACK_URL;
                }

                // 构建回传参数
                String trackId = user.getUaTrackId();
                Integer conversionId = CallbackConstants.QUICK_APP_EVENT_ID;
                String advertiserId = user.getUaAdvertiserId();

                // 转换时间戳为毫秒级，并向上取毫秒
                Long conversionTime = (long) user.getLaunchSuccessTime() * CallbackConstants.MILLISECONDS_PER_SECOND
                        + CallbackConstants.MILLISECOND_OFFSET;

                // 构建GET请求URL
                UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(callbackUrl)
                        .queryParam("trackId", trackId)
                        .queryParam("conversionId", conversionId)
                        .queryParam("advertiserId", advertiserId)
                        .queryParam("conversionTime", conversionTime);

                String requestUrl = builder.toUriString();

                log.info("performCallback# 开始调用回传接口: url={}, trackId={}, conversionId={}, advertiserId={}, conversionTime={}",
                        callbackUrl, trackId, conversionId, advertiserId, conversionTime);

                // 发送GET请求（记录耗时）
                long httpStart = System.currentTimeMillis();
                ResponseEntity<String> response = restTemplate.getForEntity(requestUrl, String.class);
                long httpEnd = System.currentTimeMillis();
                long httpMs = httpEnd - httpStart;
                log.info("performCallback# HTTP请求耗时: {} ms, userId={}, trackId={}, status={}", httpMs, user.getId(), trackId, response.getStatusCode());

                // 解析响应
                if (response.getStatusCode().is2xxSuccessful()) {
                    String responseBody = response.getBody();

                    // 尝试解析为 CallbackResponse 实体
                    CallbackResponse callbackResponse = null;
                    if (responseBody != null && !responseBody.isEmpty()) {
                        try {
                            callbackResponse = JSON.parseObject(responseBody, CallbackResponse.class);
                        } catch (Exception ex) {
                            log.warn("performCallback# 解析回传接口响应为 CallbackResponse 失败: userId={}, responseBody={}", user.getId(), responseBody, ex);
                        }
                    }

                    // 打印结构化的 JSON 响应日志（统一使用 JSON 序列化）
                    Object logObject = (callbackResponse != null ? callbackResponse : responseBody);
                    log.info("performCallback# 回传接口返回（JSON）: userId={}, response={}", user.getId(),
                            JSON.toJSONString(logObject));

                    // 根据解析结果判断是否成功（接口文档：code==0 成功）
                    if (callbackResponse != null) {
                        return callbackResponse.getCode() != null && callbackResponse.getCode() == 0;
                    }

                    // 兜底判断：未能解析为结构化对象，简单判断响应体中不包含 error 字样则认为成功
                    if (responseBody != null && !responseBody.contains("error")) {
                        return true;
                    }

                    // 统一使用 JSON 序列化输出错误响应
                    log.warn("performCallback# 回传接口返回错误响应: userId={}, response={}", user.getId(),
                            JSON.toJSONString(responseBody));
                    return false;
                } else {
                    // 非2xx场景，同样将返回体做 JSON 序列化，便于排查
                    log.warn("performCallback# 回传接口调用失败: userId={}, statusCode={}, response={}",
                            user.getId(), response.getStatusCode(), JSON.toJSONString(response.getBody()));
                    return false;
                }

            } catch (Exception e) {
                log.error("performCallback# 回传接口调用异常: userId={}, trackId={}", user.getId(), user.getUaTrackId(), e);
                return false;
            }
        }
    }
}

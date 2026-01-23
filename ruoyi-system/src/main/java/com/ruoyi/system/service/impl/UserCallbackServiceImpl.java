package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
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
import com.ruoyi.common.utils.GenerateKeyUtils;
import com.ruoyi.system.domain.CallbackStatistics;
import com.ruoyi.system.domain.QuickAppUser;
import com.ruoyi.system.mapper.CallbackStatisticsMapper;
import com.ruoyi.system.mapper.QuickAppUserMapper;
import com.ruoyi.system.service.IQuickAppUserService;
import com.ruoyi.system.service.IUserCallbackService;

/**
 * 用户回传服务实现类
 *
 * @author ruoyi
 * @date 2025-01-23
 */
@Service
public class UserCallbackServiceImpl implements IUserCallbackService {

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
    public void executeUserCallbackTask() {
        log.info("开始执行用户回传定时任务");

        try {
            // 获取今天的日期（yyyyMMdd格式）
            Integer today = Integer.parseInt(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));

            Long lastId = 0L;
            List<CallbackStatistics> statisticsList;

            // 分页查询需要回传的统计记录
            while (!(statisticsList = callbackStatisticsMapper.selectCallbackStatisticsForCallback(
                    today, lastId, CallbackConstants.CALLBACK_PAGE_SIZE)).isEmpty()) {

                log.info("查询到 {} 条统计记录待处理", statisticsList.size());

                // 提交到线程池A处理
                for (CallbackStatistics statistics : statisticsList) {
                    threadPoolA.submit(new CallbackTask(statistics));
                    lastId = statistics.getId();
                }
            }

            log.info("用户回传定时任务执行完成");

        } catch (Exception e) {
            log.error("用户回传定时任务执行失败", e);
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
            try {
                log.info("开始处理统计记录: dimensionKey={}, totalEcpmFen={}, callbackCoefficient={}",
                        statistics.getDimensionKey(), statistics.getTotalEcpmFen(), statistics.getCallbackCoefficient());

                // 3.1 计算需回传总数
                Integer needCallbackTotal = calculateNeedCallbackTotal(statistics);
                log.info("统计记录 {} 需回传总数: {}", statistics.getDimensionKey(), needCallbackTotal);

                // 如果回传系数为0或需回传总数为0，跳过处理
                if (needCallbackTotal <= 0) {
                    log.info("统计记录 {} 需回传总数为0，跳过处理", statistics.getDimensionKey());
                    return;
                }

                // 3.2 计算本次任务执行需要回传的人数
                Integer currentNeedCallback = needCallbackTotal - (statistics.getCallbackedCount() != null ? statistics.getCallbackedCount() : 0);
                log.info("统计记录 {} 本次需要回传人数: {}", statistics.getDimensionKey(), currentNeedCallback);

                if (currentNeedCallback <= 0) {
                    log.info("统计记录 {} 本次无需回传，跳过处理", statistics.getDimensionKey());
                    return;
                }

                // 3.3 开始查询高价值用户并进行回传
                executeUserCallback(statistics, needCallbackTotal);

            } catch (Exception e) {
                log.error("处理统计记录失败: {}", statistics.getId(), e);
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

            // 获取当前时间戳，用于时间范围查询
            Integer currentTime = (int) (System.currentTimeMillis() / 1000);
            Integer startTime = currentTime - CallbackConstants.INITIAL_TIME_RANGE;
            Integer endTime = currentTime;

            int totalCallbacked = 0;
            boolean continueQuery = true;

            // 从用户分层1开始到5
            for (int userLevel = 1; userLevel <= CallbackConstants.MAX_USER_LEVEL && continueQuery; userLevel++) {
                log.info("查询用户分层 {}: dimensionKey={}, userKey={}, startTime={}, endTime={}",
                        userLevel, statistics.getDimensionKey(), userKey, startTime, endTime);

                Long lastUserId = 0L;
                List<Long> userIds;

                // 分页查询用户ID
                while (!(userIds = quickAppUserMapper.selectHighValueUserIds(
                        userKey, userLevel, startTime, endTime, lastUserId, CallbackConstants.USER_PAGE_SIZE)).isEmpty()) {

                    log.info("查询到 {} 个用户ID进行回传: dimensionKey={}, userLevel={}, startTime={}, endTime={}",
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
                            log.error("等待用户回传任务结果失败: dimensionKey={}, userLevel={}", statistics.getDimensionKey(), userLevel, e);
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

            // 如果还未达到需要回传的数量，继续往前推时间
            while (totalCallbacked < needCallbackTotal && continueQuery) {
                startTime = startTime - CallbackConstants.TIME_EXTENSION_INTERVAL;
                endTime = endTime - CallbackConstants.TIME_EXTENSION_INTERVAL;
                log.info("继续往前推时间查询: dimensionKey={}, startTime={}, endTime={}, totalCallbacked={}, needCallbackTotal={}",
                        statistics.getDimensionKey(), startTime, endTime, totalCallbacked, needCallbackTotal);

                // 重新从用户分层1开始查询
                for (int userLevel = 1; userLevel <= CallbackConstants.MAX_USER_LEVEL && continueQuery; userLevel++) {
                    Long lastUserId = 0L;
                    List<Long> userIds;

                    while (!(userIds = quickAppUserMapper.selectHighValueUserIds(
                            userKey, userLevel, startTime, endTime, lastUserId, CallbackConstants.USER_PAGE_SIZE)).isEmpty()) {

                        CompletionService<Boolean> completionService = new ExecutorCompletionService<>(threadPoolB);
                        int submittedCount = 0;

                        for (Long userId : userIds) {
                            completionService.submit(new UserCallbackTask(userId));
                            submittedCount++;
                            lastUserId = userId;

                            if (totalCallbacked >= needCallbackTotal) {
                                continueQuery = false;
                                break;
                            }
                        }

                        // 等待回传任务完成
                        for (int i = 0; i < submittedCount; i++) {
                            try {
                                Future<Boolean> future = completionService.take();
                                Boolean success = future.get();
                                if (success != null && success) {
                                    totalCallbacked++;
                                }
                            } catch (Exception e) {
                                log.error("等待用户回传任务结果失败: dimensionKey={}, userLevel={}", statistics.getDimensionKey(), userLevel, e);
                            }
                        }

                        if (!continueQuery) {
                            break;
                        }
                    }

                    if (totalCallbacked >= needCallbackTotal) {
                        continueQuery = false;
                    }
                }
            }

            // 更新统计记录
            statistics.setNeedCallbackTotal(needCallbackTotal);
            Integer currentCallbackedCount = statistics.getCallbackedCount() != null ? statistics.getCallbackedCount() : 0;
            statistics.setCallbackedCount(currentCallbackedCount + totalCallbacked);
            statistics.setUpdateTimeUnix((int) (System.currentTimeMillis() / 1000));

            callbackStatisticsMapper.updateCallbackStatisticsForCallback(statistics);

            log.info("统计记录 {} 处理完成: 需回传总数={}, 已回传数={}, 本次回传数={}",
                    statistics.getDimensionKey(), needCallbackTotal, statistics.getCallbackedCount(), totalCallbacked);
        }
    }

    /**
     * 线程池B的任务：处理单个用户的回传
     */
    private class UserCallbackTask implements Callable<Boolean> {
        private final Long userId;

        public UserCallbackTask(Long userId) {
            this.userId = userId;
        }

        @Override
        public Boolean call() {
            try {
                log.debug("开始处理用户回传: userId={}", userId);

                // 3.3.1 根据用户ID查询用户详情
                QuickAppUser user = quickAppUserMapper.selectQuickAppUserDetailById(userId);
                if (user == null) {
                    log.warn("用户不存在: userId={}", userId);
                    return false;
                }

                // 3.3.2 组装回传接口参数并发起回传
                boolean success = performCallback(user);

                // 3.3.3 更新用户回传状态
                if (success) {
                    Integer callbackTime = (int) (System.currentTimeMillis() / 1000);
                    quickAppUserService.updateUserCallbackStatus(userId, "Y", callbackTime,
                            user.getUaLinkId(), user.getUaGroupId(), user.getCalcCompleted());
                    log.info("用户回传成功: userId={}, uaTrackId={}", userId, user.getUaTrackId());
                } else {
                    log.warn("用户回传失败: userId={}, uaTrackId={}", userId, user.getUaTrackId());
                }

                return success;

            } catch (Exception e) {
                log.error("用户回传任务执行失败: userId={}", userId, e);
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

                log.info("开始调用回传接口: url={}, trackId={}, conversionId={}, advertiserId={}, conversionTime={}",
                        callbackUrl, trackId, conversionId, advertiserId, conversionTime);

                // 发送GET请求
                ResponseEntity<String> response = restTemplate.getForEntity(requestUrl, String.class);

                // 解析响应
                if (response.getStatusCode().is2xxSuccessful()) {
                    String responseBody = response.getBody();

                    // 尝试解析为 CallbackResponse 实体
                    CallbackResponse callbackResponse = null;
                    if (responseBody != null && !responseBody.isEmpty()) {
                        try {
                            callbackResponse = JSON.parseObject(responseBody, CallbackResponse.class);
                        } catch (Exception ex) {
                            log.warn("解析回传接口响应为 CallbackResponse 失败: userId={}, responseBody={}", user.getId(), responseBody, ex);
                        }
                    }

                    // 打印结构化的 JSON 响应日志
                    log.info("回传接口返回（JSON）: userId={}, response={}", user.getId(),
                            JSON.toJSONString(callbackResponse != null ? callbackResponse : responseBody));

                    // 根据解析结果判断是否成功（接口文档：code==0 成功）
                    if (callbackResponse != null) {
                        return callbackResponse.getCode() != null && callbackResponse.getCode() == 0;
                    }

                    // 兜底判断：未能解析为结构化对象，简单判断响应体中不包含 error 字样则认为成功
                    if (responseBody != null && !responseBody.contains("error")) {
                        return true;
                    }

                    log.warn("回传接口返回错误响应: userId={}, response={}", user.getId(), responseBody);
                    return false;
                } else {
                    log.warn("回传接口调用失败: userId={}, statusCode={}, response={}",
                            user.getId(), response.getStatusCode(), response.getBody());
                    return false;
                }

            } catch (Exception e) {
                log.error("回传接口调用异常: userId={}, trackId={}", user.getId(), user.getUaTrackId(), e);
                return false;
            }
        }
    }
}

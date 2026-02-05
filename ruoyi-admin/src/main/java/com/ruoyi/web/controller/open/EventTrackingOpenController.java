package com.ruoyi.web.controller.open;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.constant.OpenWebStatus;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.enums.EventType;
import com.ruoyi.system.domain.EventTracking;
import com.ruoyi.system.service.IEventTrackingService;
import com.ruoyi.system.domain.CallbackStatistics;
import com.ruoyi.system.domain.LaunchLink;
import com.ruoyi.system.domain.LinkConfig;
import com.ruoyi.system.domain.QuickAppUser;
import com.ruoyi.system.service.ICallbackStatisticsService;
import com.ruoyi.system.service.ILaunchLinkService;
import com.ruoyi.system.service.ILinkConfigService;
import com.ruoyi.system.service.IQuickAppUserService;
import com.ruoyi.common.utils.GenerateKeyUtils;
import com.ruoyi.system.domain.dto.DeliveryParamsInfo;
import com.ruoyi.system.util.DeliveryParamsParseUtils;
import com.ruoyi.web.controller.open.dto.EventTrackingBatchRequest;
import com.ruoyi.web.controller.open.dto.EventTrackingMetricDTO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 埋点数据开放接口（无鉴权）
 *
 * 提供批量写入埋点数据的接口，单次最多支持10条记录。
 *
 * 前端入参字段与数据库字段保持一致，使用驼峰命名，所有入参类型为字符串，服务端做类型转换。
 *
 * 不允许前端传入 `id` 和 `dbCreateTimeMilliUnix`，其中 `dbCreateTimeMilliUnix` 由服务端实时生成。
 *
 * @author ruoyi
 * @date 2026-01-24
 */
@Api(tags = "埋点数据开放接口")
@RestController
@Anonymous
@RequestMapping("/open/event")
public class EventTrackingOpenController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(EventTrackingOpenController.class);

    @Autowired
    private IEventTrackingService eventTrackingService;

    @Autowired
    private ICallbackStatisticsService callbackStatisticsService;

    @Autowired
    private ILaunchLinkService launchLinkService;

    @Autowired
    private ILinkConfigService linkConfigService;

    @Autowired
    private IQuickAppUserService quickAppUserService;

    @ApiOperation(value = "批量写入埋点数据（最多10条）", notes = "提供批量写入埋点数据的接口，单次最多支持10条记录。前端入参字段与数据库字段保持一致，使用驼峰命名，所有入参类型为字符串，服务端做类型转换。不允许前端传入 id 和 dbCreateTimeMilliUnix，其中 dbCreateTimeMilliUnix 由服务端实时生成。")
    @PostMapping("/tracking/batch")
    public R<?> batchInsert(@RequestBody(required = false)  EventTrackingBatchRequest request) {

        try {
            log.info("EventTrackingOpenController.batchInsert# request={}", com.alibaba.fastjson2.JSON.toJSONString(request));
        } catch (Exception e) {
            log.info("EventTrackingOpenController.batchInsert# request serialize failed msg={}", e.getMessage());
        }

        // 1. 校验请求
        List<EventTrackingMetricDTO> records = validateAndGetMetricList(request);
        if (records == null) {
            if (request != null && request.getMetricList() != null && request.getMetricList().size() > 10) {
                return R.fail("单次最多支持10条记录");
            }
            return R.fail("请求体不能为空");
        }

        // 2. 解析投放参数（不解码）；解析不到时字段均为 null
        DeliveryParamsInfo deliveryParams = DeliveryParamsParseUtils.parse(request.getOriginalDeliveryParams());
        deliveryParams = deliveryParams == null ? new DeliveryParamsInfo() : deliveryParams;
        String parsedUaLinkId = trimToNull(deliveryParams.getUaLinkId());
        String parsedUaGroupId = trimToNull(deliveryParams.getUaGroupId());
        boolean enableStatistics = parsedUaLinkId != null && parsedUaGroupId != null;

        // 3. 组装入库数据（逐条映射 + 覆盖投放字段 + 记录跳过索引）
        long nowMillis = System.currentTimeMillis();
        List<Integer> skippedIndexes = new ArrayList<>();
        List<EventTracking> toInsert = buildInsertList(records, deliveryParams, parsedUaLinkId, parsedUaGroupId,
                nowMillis, skippedIndexes);

        // 检查重要字段并打印日志
        printCheckLog(toInsert);

        // 4. 批量入库
        int inserted = insertBatch(toInsert);
        if (inserted < 0) {
            return R.fail("数据库插入失败");
        }

        // 5. 启动成功事件写入用户表（仅第一条，插入异常不影响主流程）
        try {
            insertFirstLaunchSuccessUser(toInsert);
        } catch (Exception ex) {
            log.error("EventTrackingOpenController.batchInsert# 插入quick_app_user异常(可忽略) msg={}", ex.getMessage());
        }

        // 6. 更新回传统计：完全依赖解析结果构建 dimensionKey
        // 仅当 enableStatistics 为 true 才进行预计收益计算与统计表更新，避免不必要的遍历
        if (enableStatistics) {
            int sumEcpmFen = computeSumEcpmFen(toInsert);
            if (sumEcpmFen > 0) {
                updateCallbackStatistics(parsedUaLinkId, parsedUaGroupId, sumEcpmFen);
            } else {
                // 打印日志
                log.info("EventTrackingOpenController.batchInsert# 预估收益为0 parsedUaLinkId={} parsedUaGroupId={}", parsedUaLinkId, parsedUaGroupId);
            }
        } else {
            // 打印日志
            log.info("EventTrackingOpenController.batchInsert# 不更新回传统计表 parsedUaLinkId={} parsedUaGroupId={}", parsedUaLinkId, parsedUaGroupId);
        }

        return buildResponse(inserted, skippedIndexes);
    }

    private void printCheckLog(List<EventTracking> toInsert) {
        // 检查重要字段并打印日志
        for (EventTracking et : toInsert) {
            // 如果是曝光事件，则检查ecpmFen是否为空
            if (Objects.equals(et.getEventType(), EventType.AD_EXPOSURE.getCode()) && et.getEcpmFen() == null) {
                log.error("EventTrackingOpenController.printCheckLog# 曝光事件ecpmFen为空 et={}", com.alibaba.fastjson2.JSON.toJSONString(et));
            }
            // 如果是点击事件，则检查adButton是否为空
            if (Objects.equals(et.getEventType(), EventType.AD_CLICK.getCode()) && et.getEcpmFen() == null) {
                log.error("EventTrackingOpenController.printCheckLog# 点击事件ecpmFen为空 et={}", com.alibaba.fastjson2.JSON.toJSONString(et));
            }
            
        }
    }

    /**
     * 校验并返回 metricList
     */
    private List<EventTrackingMetricDTO> validateAndGetMetricList(EventTrackingBatchRequest request) {
        if (request == null || request.getMetricList() == null || request.getMetricList().isEmpty()) {
            return null;
        }
        if (request.getMetricList().size() > 10) {
            // 这里沿用原有约束：单次最多 10 条
            return null;
        }
        return request.getMetricList();
    }

    /**
     * 预计算：展示事件(1040)的 ecpmFen 之和
     */
    private int computeSumEcpmFen(List<EventTracking> records) {
        int sum = 0;
        for (int i = 0; i < records.size(); i++) {
            EventTracking rec = records.get(i);
            if (Objects.equals(rec.getEventType(), EventType.AD_EXPOSURE.getCode()) && rec.getEcpmFen() != null) {
                sum += rec.getEcpmFen();
            }
        }
        return sum;
    }

    /**
     * 将前端入参记录列表转换为 EventTracking 入库列表：
     * - 逐条做类型转换
     * - 覆盖/填充 originalDeliveryParams 解析出的投放字段
     * - 设置 dbCreateTimeMilliUnix
     */
    private List<EventTracking> buildInsertList(
            List<EventTrackingMetricDTO> records,
            DeliveryParamsInfo deliveryParams,
            String parsedUaLinkId,
            String parsedUaGroupId,
            long nowMillis,
            List<Integer> skippedIndexes) {
        List<EventTracking> toInsert = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            EventTrackingMetricDTO item = records.get(i);
            try {
                EventTracking et = mapToEventTracking(item, i);
                fillDeliveryFields(et, deliveryParams, parsedUaLinkId, parsedUaGroupId);
                et.setDbCreateTimeMilliUnix(nowMillis);
                toInsert.add(et);
            } catch (Exception e) {
                skippedIndexes.add(i);
                log.error("EventTrackingOpenController.batchInsert# 单条埋点映射失败 idx={} msg={}", i, e.getMessage());
            }
        }
        return toInsert;
    }

    /**
     * 覆盖/填充投放参数字段（缺失按 DDL 默认：字符串 null）
     */
    private void fillDeliveryFields(EventTracking et, DeliveryParamsInfo deliveryParams, String uaLinkId,
            String uaGroupId) {
        et.setOaid(trimToNull(deliveryParams.getOaid()));
        et.setUserIp(trimToNull(deliveryParams.getUserIp()));
        et.setRequestId(trimToNull(deliveryParams.getRequestId()));
        et.setUaChannelId(trimToNull(deliveryParams.getUaChannelId()));
        et.setUaLinkId(uaLinkId);
        et.setUaLandingId(trimToNull(deliveryParams.getUaLandingId()));
        et.setUaSiteId(trimToNull(deliveryParams.getUaSiteId()));
        et.setUaAccountId(trimToNull(deliveryParams.getUaAccountId()));
        et.setUaPlanId(trimToNull(deliveryParams.getUaPlanId()));
        et.setUaGroupId(uaGroupId);
        et.setUaCreativeId(trimToNull(deliveryParams.getUaCreativeId()));
        et.setUaTrackId(trimToNull(deliveryParams.getUaTrackId()));
        et.setUaAdvertiserId(trimToNull(deliveryParams.getUaAdvertiserId()));
    }

    /**
     * 批量入库，失败返回 -1
     */
    private int insertBatch(List<EventTracking> toInsert) {
        if (toInsert == null || toInsert.isEmpty()) {
            return 0;
        }
        try {
            return eventTrackingService.insertEventTrackingBatch(toInsert);
        } catch (Exception e) {
            log.error("EventTrackingOpenController.batchInsert# 批量入库失败 count={} msg={}", toInsert.size(),
                    e.getMessage());
            return -1;
        }
    }

    /**
     * 更新/初始化 callback_statistics（任务六）
     * 维度来源：解析结果 uaLinkId + uaGroupId
     */
    private void updateCallbackStatistics(String uaLinkId, String uaGroupId, int sumEcpmFen) {
        String dimensionKey = GenerateKeyUtils.generateDimensionKey(uaLinkId, uaGroupId);
        java.time.LocalDate today = java.time.LocalDate.now();
        int callbackDate = Integer.parseInt(today.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE));
        // 为了防止初始化时 quick_app_user.create_time_unix 早于统计表时间，
        // 这里将统计表时间向前推 10 秒，但不早于当天 0 点。
        long currentSec = System.currentTimeMillis() / 1000L;
        long startOfDaySec = java.time.LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault()).toEpochSecond();
        int nowSeconds = (int) Math.max(currentSec - 10, startOfDaySec);
        try {
            int updated = callbackStatisticsService.updateTotalEcpmFenByDimension(dimensionKey, callbackDate,
                    sumEcpmFen, nowSeconds);
            if (updated == 0) {
                CallbackStatistics cs = new CallbackStatistics();
                cs.setUaLinkId(uaLinkId);
                cs.setUaGroupId(uaGroupId);
                cs.setUaCreativeId(null);
                cs.setDimensionKey(dimensionKey);
                cs.setCallbackDate(callbackDate);
                cs.setTotalEcpmFen(sumEcpmFen);
                cs.setCallbackCoefficient(getCallbackCoefficient(uaLinkId));
                cs.setNeedCallbackTotal(0);
                cs.setCallbackedCount(0);
                cs.setCreateTimeUnix(nowSeconds);
                cs.setUpdateTimeUnix(nowSeconds);
                cs.setValid(1);
                try {
                    callbackStatisticsService.insertCallbackStatistics(cs);
                    log.info("EventTrackingOpenController.batchInsert# 统计表插入成功 dim={} date={} sumEcpmFen={}", dimensionKey, callbackDate, sumEcpmFen);
                } catch (Exception ex) {
                    log.error("EventTrackingOpenController.batchInsert# 统计表插入失败(可忽略) dim={} date={} msg={}",
                            dimensionKey, callbackDate, ex.getMessage());
                }
            } else {
                log.info("EventTrackingOpenController.batchInsert# 统计表更新成功 dim={} date={} sumEcpmFen={}", dimensionKey, callbackDate, sumEcpmFen);
            }
        } catch (Exception e) {
            log.error("EventTrackingOpenController.batchInsert# 统计表更新失败 dim={} date={} msg={}", dimensionKey,
                    callbackDate, e.getMessage());
        }
    }

    /**
     * 回传系数：从 LaunchLink -> LinkConfig.ratio 获取，异常兜底为 0
     */
    private Integer getCallbackCoefficient(String uaLinkId) {
        Integer callbackCoeff = 0;
        try {
            LaunchLink q = new LaunchLink();
            q.setLinkId(uaLinkId);
            List<LaunchLink> llist = launchLinkService.selectLaunchLinkList(q);
            if (llist != null && !llist.isEmpty()) {
                LaunchLink launchLink = llist.get(0);
                if (launchLink != null && launchLink.getLinkConfigId() != null) {
                    LinkConfig lc = linkConfigService.selectLinkConfigById(launchLink.getLinkConfigId());
                    if (lc != null && lc.getRatio() != null) {
                        callbackCoeff = lc.getRatio();
                    }
                }
            }
        } catch (Exception ex) {
            log.error("EventTrackingOpenController.batchInsert# 获取回传系数失败 linkId={} msg={}", uaLinkId, ex.getMessage());
        }
        return callbackCoeff;
    }

    private R<?> buildResponse(int inserted, List<Integer> skippedIndexes) {
        if (skippedIndexes == null || skippedIndexes.isEmpty()) {
            return OpenWebStatus.SUCCESS.buildSuccess("inserted:" + inserted);
        }
        String msg = String.format("partial: inserted=%d skipped=%s", inserted, skippedIndexes.toString());
        return R.fail(msg);
    }

    /**
     * 将前端传入的 DTO 转换为 EventTracking 实体，负责类型转换。
     * 不抛出异常时返回已填充的实体，必要时抛出运行时异常以由上层捕获并记录错误索引。
     */
    private EventTracking mapToEventTracking(EventTrackingMetricDTO m, int idx) {
        EventTracking et = new EventTracking();

        // 字符串字段（直接设置，按需求描述中的字段名）
        et.setAppBundle(trimToNull(m.getAppBundle()));
        et.setAppVersion(trimToNull(m.getAppVersion()));
        et.setEngineVersion(trimToNull(m.getEngineVersion()));
        et.setEngineSubVersion(trimToNull(m.getEngineSubVersion()));
        et.setDeviceId(trimToNull(m.getDeviceID()));
        et.setUuid(trimToNull(m.getUuid()));
        et.setDeviceBrand(trimToNull(m.getDeviceBrand()));
        et.setDeviceModel(trimToNull(m.getDeviceModel()));
        et.setOsType(trimToNull(m.getOsType()));
        et.setOsVersion(trimToNull(m.getOsVersion()));
        et.setAdType(trimToNull(m.getAdType()));
        et.setAdnId(trimToNull(m.getAdnID()));
        et.setAdnAppId(trimToNull(m.getAdnAppID()));
        et.setAdnAdSlotId(trimToNull(m.getAdnAdSlotID()));
        et.setErrorCode(trimToNull(m.getErrorCode()));
        et.setMsg(trimToNull(m.getMsg()));
        et.setAdBrand(trimToNull(m.getAdBrand()));
        et.setSourceBundle(trimToNull(m.getSourceBundle()));

        // 数值字段（安全转换，单字段转换失败只记录简短错误并将该字段置空）
        et.setAppId(parseInteger(m.getAppID(), "appID", idx));
        et.setQaPlatformVersion(parseInteger(m.getQAplatformVersion(), "QAplatformVersion", idx));
        et.setNetwork(trimToNull(m.getNetwork()));
        et.setCityId(parseInteger(m.getCityID(), "cityID", idx));
        et.setCountryId(parseInteger(m.getCountryID(), "countryID", idx));
        et.setUserType(parseInteger(m.getUserType(), "userType", idx));
        et.setEventType(parseInteger(m.getEventType(), "eventType", idx));
        et.setEventTime(parseLong(m.getEventTime(), "eventTime", idx));
        et.setAdConfigId(parseInteger(m.getAdConfigID(), "adConfigID", idx));
        et.setEcpmFen(parseInteger(m.getEcpmFen(), "ecpmFen", idx));
        et.setConvertType(parseInteger(m.getConvertType(), "convertType", idx));
        et.setAdButton(parseInteger(m.getAdButton(), "adButton", idx));

        // eventTime: 前端传入（毫秒），如果不存在则使用当前时间
        Long eventTime = parseLong(m.getEventTime(), "eventTime", idx);
        if (eventTime == null) {
            eventTime = System.currentTimeMillis();
        }
        et.setEventTime(eventTime);

        return et;
    }

    private String trimToNull(String s) {
        if (s == null)
            return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private Integer parseInteger(String s, String field, int idx) {
        if (s == null)
            return null;
        try {
            String t = s.trim();
            if (t.isEmpty())
                return null;
            return Integer.valueOf(t);
        } catch (NumberFormatException e) {
            // concise log: index, field, value
            log.error("EventTrackingOpenController.batchInsert# 数值解析失败(int) idx={} field={} val={}", idx, field, s);
            return null;
        }
    }

    private Long parseLong(String s, String field, int idx) {
        if (s == null)
            return null;
        try {
            String t = s.trim();
            if (t.isEmpty())
                return null;
            return Long.valueOf(t);
        } catch (NumberFormatException e) {
            log.error("EventTrackingOpenController.batchInsert# 数值解析失败(long) idx={} field={} val={}", idx, field, s);
            return null;
        }
    }

    // 注意：仅保留带 field/idx 的 parse 方法，避免出现“未使用方法”的告警，且便于定位具体字段/记录索引的异常日志。

    private void insertFirstLaunchSuccessUser(List<EventTracking> insertedList) {
        if (insertedList == null || insertedList.isEmpty()) {
            return;
        }

        EventTracking first = null;
        for (EventTracking et : insertedList) {
            if (et != null && et.getEventType() != null
                    && EventType.LAUNCH_SUCCESS.getCode().equals(et.getEventType())) {
                first = et;
                break;
            }
        }

        if (first == null || !GenerateKeyUtils.checkDimensionKey(first.getUaLinkId(), first.getUaGroupId())) {
            return;
        }

        QuickAppUser user = new QuickAppUser();
        user.setDeviceId(trimToNull(first.getDeviceId()));
        user.setSourceBundle(trimToNull(first.getSourceBundle()));
        user.setUaChannelId(trimToNull(first.getUaChannelId()));
        user.setUaAccountId(trimToNull(first.getUaAccountId()));
        user.setUaPlanId(trimToNull(first.getUaPlanId()));
        user.setUaGroupId(trimToNull(first.getUaGroupId()));
        user.setUaCreativeId(trimToNull(first.getUaCreativeId()));
        user.setUaTrackId(trimToNull(first.getUaTrackId()));
        user.setUaAdvertiserId(trimToNull(first.getUaAdvertiserId()));
        user.setUaLinkId(trimToNull(first.getUaLinkId()));
        user.setUaSiteId(trimToNull(first.getUaSiteId()));
        user.setUaLandingId(trimToNull(first.getUaLandingId()));

        Integer nowSeconds = (int) (System.currentTimeMillis() / 1000L);
        Integer launchSuccessSeconds = null;
        if (first.getEventTime() != null) {
            launchSuccessSeconds = (int) (first.getEventTime() / 1000L);
        }
        user.setLaunchSuccessTime(launchSuccessSeconds);

        user.setExposureCount(0);
        user.setClickCount(0);
        user.setMaxEcpmFen(null);
        user.setAvgEcpmFen(null);
        user.setArpuFen(null);

        user.setCalcCompleted("N");
        user.setCallbacked("N");
        user.setCallbackTime(null);
        user.setCallbackType(null);

        String userKey = GenerateKeyUtils.generateUserKey(user.getUaLinkId(), user.getUaGroupId(),
                user.getCalcCompleted(), user.getCallbacked());

        user.setUserKey(userKey);
        user.setUserLevel(-1);
        user.setCalcFinishTime(null);
        user.setCreateTimeUnix(nowSeconds);

        try {
            quickAppUserService.insertQuickAppUser(user);
        } catch (Exception e) {
            log.error(
                    "EventTrackingOpenController.insertFirstLaunchSuccessUser# 插入quick_app_user失败(可忽略) userKey={} msg={}",
                    userKey, e.getMessage());
        }
    }
}

package com.ruoyi.web.controller.open;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
import com.ruoyi.system.domain.EventTracking;
import com.ruoyi.system.service.IEventTrackingService;
import com.ruoyi.system.domain.CallbackStatistics;
import com.ruoyi.system.domain.LaunchLink;
import com.ruoyi.system.domain.LinkConfig;
import com.ruoyi.system.service.ICallbackStatisticsService;
import com.ruoyi.system.service.ILaunchLinkService;
import com.ruoyi.system.service.ILinkConfigService;
import com.ruoyi.common.utils.GenerateKeyUtils;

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
public class EventTrackingOpenController extends BaseController
{
    private static final Logger log = LoggerFactory.getLogger(EventTrackingOpenController.class);

    @Autowired
    private IEventTrackingService eventTrackingService;
    
    @Autowired
    private ICallbackStatisticsService callbackStatisticsService;
    
    @Autowired
    private ILaunchLinkService launchLinkService;

    @Autowired
    private ILinkConfigService linkConfigService;

    @ApiOperation("批量写入埋点数据（最多10条）")
    @PostMapping("/tracking/batch")
    public R<?> batchInsert(@RequestBody List<Map<String, String>> records)
    {
        if (records == null || records.isEmpty())
        {
            return R.fail("请求体不能为空");
        }

        if (records.size() > 10)
        {
            return R.fail("单次最多支持10条记录");
        }

        long nowMillis = System.currentTimeMillis();
        List<Integer> skippedIndexes = new ArrayList<>();
        List<EventTracking> toInsert = new ArrayList<>();
        // 预计算：sum ecpmFen for展示事件(1040)，并尝试找到第一个有效的 uaLink/uaGroup 用于 dimensionKey
        int sumEcpmFen = 0;
        String foundUaLinkId = null;
        String foundUaGroupId = null;

        for (int i = 0; i < records.size(); i++)
        {
            Map<String, String> rec = records.get(i);
            Integer etype = parseInteger(rec.get("eventType"), "eventType", i);
            if (etype != null && etype == 1040)
            {
                Integer ef = parseInteger(rec.get("ecpmFen"), "ecpmFen", i);
                if (ef != null)
                {
                    sumEcpmFen += ef;
                }
            }
            if (foundUaLinkId == null)
            {
                String link = trimToNull(rec.get("UAlinkID"));
                String group = trimToNull(rec.get("UAgroupID"));
                if (link != null && group != null)
                {
                    foundUaLinkId = link;
                    foundUaGroupId = group;
                }
            }
        }

        for (int i = 0; i < records.size(); i++)
        {
            Map<String, String> item = records.get(i);
            try
            {
                EventTracking et = mapToEventTracking(item, i);
                et.setDbCreateTimeMilliUnix(nowMillis);
                toInsert.add(et);
            }
            catch (Exception e)
            {
                // unexpected mapping error - skip this record but keep logs concise
                skippedIndexes.add(i);
                log.error("et_map_err idx={} msg={}", i, e.getMessage());
            }
        }

        int inserted = 0;
        if (!toInsert.isEmpty())
        {
            try
            {
                inserted = eventTrackingService.insertEventTrackingBatch(toInsert);
            }
            catch (Exception e)
            {
                // batch insert failed, log concise error and return failure
                log.error("batch_insert_err count={} msg={}", toInsert.size(), e.getMessage());
                return R.fail("数据库插入失败");
            }
        }

        // 更新回传统计（任务六）：先尝试基于 dimension_key 更新 total_ecpm_fen，若更新行数为0则插入新记录
        if (sumEcpmFen > 0 && foundUaLinkId != null && foundUaGroupId != null)
        {
            String dimensionKey = GenerateKeyUtils.generateDimensionKey(foundUaLinkId, foundUaGroupId);
            java.time.LocalDate today = java.time.LocalDate.now();
            int callbackDate = Integer.parseInt(today.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE));
            int nowSeconds = (int)(System.currentTimeMillis() / 1000L);
            try
            {
                int updated = callbackStatisticsService.updateTotalEcpmFenByDimension(dimensionKey, callbackDate, sumEcpmFen, nowSeconds);
                if (updated == 0)
                {
                    // insert new record
                    CallbackStatistics cs = new CallbackStatistics();
                    cs.setUaLinkId(foundUaLinkId);
                    cs.setUaGroupId(foundUaGroupId);
                    cs.setUaCreativeId(null);
                    cs.setDimensionKey(dimensionKey);
                    cs.setCallbackDate(callbackDate);
                    cs.setTotalEcpmFen(sumEcpmFen);
                    // set callbackCoefficient from LaunchLink -> LinkConfig.ratio if available
                    Integer callbackCoeff = 0;
                    try
                    {
                        LaunchLink q = new LaunchLink();
                        q.setLinkId(foundUaLinkId);
                        List<LaunchLink> llist = launchLinkService.selectLaunchLinkList(q);
                        if (llist != null && !llist.isEmpty())
                        {
                            LaunchLink launchLink = llist.get(0);
                            if (launchLink != null && launchLink.getLinkConfigId() != null)
                            {
                                LinkConfig lc = linkConfigService.selectLinkConfigById(launchLink.getLinkConfigId());
                                if (lc != null && lc.getRatio() != null)
                                {
                                    callbackCoeff = lc.getRatio();
                                }
                            }
                        }
                    }
                    catch (Exception ex)
                    {
                        log.error("EventTrackingOpenController.batchInsert# get_callback_coeff_err linkId={} msg={}", foundUaLinkId, ex.getMessage());
                    }
                    cs.setCallbackCoefficient(callbackCoeff);
                    cs.setNeedCallbackTotal(0);
                    cs.setCallbackedCount(0);
                    cs.setCreateTimeUnix(nowSeconds);
                    cs.setUpdateTimeUnix(nowSeconds);
                    cs.setValid(1);
                    try
                    {
                        callbackStatisticsService.insertCallbackStatistics(cs);
                    }
                    catch (Exception ex)
                    {
                        // 插入可能因唯一键冲突或并发插入导致失败，记录精简 error 并忽略
                        log.error("EventTrackingOpenController.batchInsert# callback_insert_err dim={} date={} msg={}", dimensionKey, callbackDate, ex.getMessage());
                    }
                }
            }
            catch (Exception e)
            {
                log.error("EventTrackingOpenController.batchInsert# callback_update_err dim={} date={} msg={}", dimensionKey, callbackDate, e.getMessage());
            }
        }

        if (skippedIndexes.isEmpty())
        {
            return OpenWebStatus.SUCCESS.buildSuccess("inserted:" + inserted);
        }
        else
        {
            String msg = String.format("partial: inserted=%d skipped=%s", inserted, skippedIndexes.toString());
            return R.fail(msg);
        }
    }

    /**
     * 将前端传入的 String->String map 转换为 EventTracking 实体，负责类型转换。
     * 不抛出异常时返回已填充的实体，必要时抛出运行时异常以由上层捕获并记录错误索引。
     */
    private EventTracking mapToEventTracking(Map<String, String> m, int idx)
    {
        EventTracking et = new EventTracking();

        // 字符串字段（直接设置，按需求描述中的字段名）
        et.setAppBundle(trimToNull(m.get("appBundle")));
        et.setAppVersion(trimToNull(m.get("appVersion")));
        et.setEngineVersion(trimToNull(m.get("engineVersion")));
        et.setEngineSubVersion(trimToNull(m.get("engineSubVersion")));
        et.setDeviceId(trimToNull(m.get("deviceID")));
        et.setOaid(trimToNull(m.get("oaid")));
        et.setUuid(trimToNull(m.get("uuid")));
        et.setDeviceBrand(trimToNull(m.get("deviceBrand")));
        et.setDeviceModel(trimToNull(m.get("deviceModel")));
        et.setOsType(trimToNull(m.get("osType")));
        et.setOsVersion(trimToNull(m.get("osVersion")));
        et.setUserIp(trimToNull(m.get("userIp")));
        et.setRequestId(trimToNull(m.get("requestID")));
        et.setAdType(trimToNull(m.get("adType")));
        et.setAdnId(trimToNull(m.get("adnID")));
        et.setAdnAppId(trimToNull(m.get("adnAppID")));
        et.setAdnAdSlotId(trimToNull(m.get("adnAdSlotID")));
        et.setErrorCode(trimToNull(m.get("errorCode")));
        et.setMsg(trimToNull(m.get("msg")));
        et.setAdBrand(trimToNull(m.get("adBrand")));
        // 前端字段中使用大写 UA 前缀，兼容前端传入的 `UATrackId` / `UAAdvertiserId`
        et.setUaTrackId(trimToNull(m.get("UATrackId")));
        et.setUaAdvertiserId(trimToNull(m.get("UAAdvertiserId")));
        et.setSourceBundle(trimToNull(m.get("sourceBundle")));
        et.setUaChannelId(trimToNull(m.get("UAchannelID")));
        et.setUaLinkId(trimToNull(m.get("UAlinkID")));
        et.setUaLandingId(trimToNull(m.get("UAlandingID")));
        et.setUaSiteId(trimToNull(m.get("UAsiteID")));
        et.setUaAccountId(trimToNull(m.get("UAaccountID")));
        et.setUaPlanId(trimToNull(m.get("UAplanID")));
        et.setUaGroupId(trimToNull(m.get("UAgroupID")));
        et.setUaCreativeId(trimToNull(m.get("UAcreativeID")));

        // 数值字段（安全转换，单字段转换失败只记录简短错误并将该字段置空）
        et.setAppId(parseInteger(m.get("appID"), "appID", idx));
        et.setQaPlatformVersion(parseInteger(m.get("QAplatformVersion"), "QAplatformVersion", idx));
        et.setNetwork(parseInteger(m.get("network"), "network", idx));
        et.setCityId(parseInteger(m.get("cityID"), "cityID", idx));
        et.setCountryId(parseInteger(m.get("countryID"), "countryID", idx));
        et.setUserType(parseInteger(m.get("userType"), "userType", idx));
        et.setEventType(parseInteger(m.get("eventType"), "eventType", idx));
        et.setEventTime(parseLong(m.get("eventTime"), "eventTime", idx));
        et.setAdConfigId(parseInteger(m.get("adConfigID"), "adConfigID", idx));
        et.setEcpmFen(parseInteger(m.get("ecpmFen"), "ecpmFen", idx));
        et.setConvertType(parseInteger(m.get("convertType"), "convertType", idx));
        et.setAdButton(parseInteger(m.get("adButton"), "adButton", idx));

        // createTimeMilliUnix: 前端传入（毫秒），如果不存在则使用当前时间
        Long createTime = parseLong(m.get("createTimeMilliUnix"), "createTimeMilliUnix", idx);
        if (createTime == null)
        {
            createTime = System.currentTimeMillis();
        }
        et.setCreateTimeMilliUnix(createTime);

        return et;
    }

    private String trimToNull(String s)
    {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    

    private Integer parseInteger(String s)
    {
        // kept for compatibility; prefer overload with field/idx
        return parseInteger(s, "unknown", -1);
    }

    private Integer parseInteger(String s, String field, int idx)
    {
        if (s == null) return null;
        try
        {
            String t = s.trim();
            if (t.isEmpty()) return null;
            return Integer.valueOf(t);
        }
        catch (NumberFormatException e)
        {
            // concise log: index, field, value
            log.error("parse_int_err idx={} field={} val={}", idx, field, s);
            return null;
        }
    }

    private Long parseLong(String s, String field, int idx)
    {
        if (s == null) return null;
        try
        {
            String t = s.trim();
            if (t.isEmpty()) return null;
            return Long.valueOf(t);
        }
        catch (NumberFormatException e)
        {
            log.error("parse_long_err idx={} field={} val={}", idx, field, s);
            return null;
        }
    }

    private Long parseLong(String s)
    {
        // kept for compatibility; prefer overload with field/idx
        return parseLong(s, "unknown", -1);
    }
}



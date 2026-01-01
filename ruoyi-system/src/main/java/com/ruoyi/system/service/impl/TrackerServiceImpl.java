package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.system.domain.BusinessLatestSummary;
import com.ruoyi.system.domain.PageAccessLink;
import com.ruoyi.system.domain.PageHistoryData;
import com.ruoyi.system.domain.UserSession;
import com.ruoyi.system.mapper.TrackerMapper;
import com.ruoyi.system.service.ITrackerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TrackerServiceImpl implements ITrackerService {

    @Autowired
    private TrackerMapper trackerMapper;

    /**
     * 异步持久化会话&页面动态数据（去重优化，避免重复存储历史数据）
     */
    @Async("threadPoolTaskExecutor")
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void asyncPersistToDb(JSONObject currentState) {
        try {
            String sessionId = currentState.getString("sessionId");
            log.info("开始持久化会话动态数据（去重优化），sessionId: {}", sessionId);

            // ====================== 步骤1：组装并UPSERT 会话主表（补充deviceInfo赋值） ======================
            UserSession userSession = assembleUserSession(currentState);
            trackerMapper.upsertUserSession(userSession);

            // ====================== 步骤2：处理页面链路（增量插入，维护访问顺序）（不变） ======================
            List<String> existPageNames = trackerMapper.getExistPageNamesBySessionId(sessionId);
            Integer maxAccessSort = trackerMapper.getMaxAccessSortBySessionId(sessionId);
            // 修复：maxAccessSort为空时默认赋值0
            if (maxAccessSort == null) {
                maxAccessSort = 0;
            }
            List<JSONObject> pageLinkJsonList = currentState.getJSONArray("pageLink").toList(JSONObject.class);
            List<PageAccessLink> newPageLinkList = new ArrayList<>();
            List<String> allPageNames = pageLinkJsonList.stream()
                    .map(json -> json.getString("page"))
                    .collect(Collectors.toList());
            List<String> newPageNames = new ArrayList<>();
            int nextAccessSort = maxAccessSort + 1;

            for (JSONObject pageLinkJson : pageLinkJsonList) {
                String pageName = pageLinkJson.getString("page");
                if (existPageNames.contains(pageName)) {
                    continue; // 存量页面跳过
                }
                PageAccessLink pageAccessLink = assemblePageAccessLink(pageLinkJson, sessionId, nextAccessSort);
                newPageLinkList.add(pageAccessLink);
                newPageNames.add(pageName);
                nextAccessSort++;
            }
            if (!newPageLinkList.isEmpty()) {
                trackerMapper.batchInsertPageAccessLink(newPageLinkList);
            }

            // ====================== 步骤3：处理页面历史数据（核心去重改造） ======================
            if (!pageLinkJsonList.isEmpty()) {
                // 3.1 获取所有页面（存量+增量）的pageName→linkId映射
                List<Map<String, Object>> pageName2LinkIdList = trackerMapper.getPageName2LinkId(sessionId, allPageNames);
                Map<String, Long> pageName2LinkIdMap = new HashMap<>();
                pageName2LinkIdList.forEach(map ->
                        pageName2LinkIdMap.put((String) map.get("page_name"), Long.valueOf(map.get("link_id").toString()))
                );

                // 3.2 组装页面历史数据（先去重，再维护顺序）
                List<PageHistoryData> historyDataList = new ArrayList<>();
                for (JSONObject pageLinkJson : pageLinkJsonList) {
                    String pageName = pageLinkJson.getString("page");
                    Long linkId = pageName2LinkIdMap.get(pageName);
                    if (linkId == null) {
                        log.warn("页面链路不存在，pageName: {}", pageName);
                        continue;
                    }

                    // 【去重关键1】查询该页面已存在的数据唯一标识列表
                    List<String> existUniqueKeys = trackerMapper.getExistDataUniqueKeysByLinkId(linkId);
                    // 查询该页面当前最大数据顺序
                    Integer maxDataSort = trackerMapper.getMaxDataSortByLinkId(linkId);
                    // 修复：maxDataSort为空时默认赋值0
                    if (maxDataSort == null) {
                        maxDataSort = 0;
                    }
                    int nextDataSort = maxDataSort + 1;

                    // 解析该页面的所有历史数据
                    List<JSONObject> dataList = pageLinkJson.getJSONArray("dataList").toList(JSONObject.class);
                    for (JSONObject dataJson : dataList) {
                        // 【去重关键2】提取数据唯一标识（基于_updateTime，保证唯一）
                        String dataUniqueKey = dataJson.getString("_updateTime");
                        if (dataUniqueKey == null || dataUniqueKey.trim().isEmpty()) {
                            log.warn("数据缺少唯一标识（_updateTime），跳过存储，dataJson: {}", dataJson);
                            continue;
                        }

                        // 【去重关键3】筛选增量数据：仅存储不存在的唯一标识数据
                        if (existUniqueKeys.contains(dataUniqueKey)) {
                            log.debug("数据已存在，无需重复存储，pageName: {}, uniqueKey: {}", pageName, dataUniqueKey);
                            continue;
                        }

                        // 组装历史数据（新增dataUniqueKey字段）
                        PageHistoryData historyData = assemblePageHistoryData(dataJson, linkId, dataUniqueKey, nextDataSort);
                        historyDataList.add(historyData);
                        nextDataSort++;
                    }
                }

                // 3.3 批量插入增量历史数据（无重复）
                if (!historyDataList.isEmpty()) {
                    trackerMapper.batchInsertPageHistoryData(historyDataList);
                    log.info("批量插入增量历史数据{}条", historyDataList.size());
                } else {
                    log.info("无增量历史数据，无需插入");
                }
            }

            // ====================== 步骤4：组装并UPSERT 最新业务汇总（补充deviceInfo赋值） ======================
            BusinessLatestSummary businessSummary = assembleBusinessLatestSummary(currentState);
            trackerMapper.upsertBusinessLatestSummary(businessSummary);

            log.info("会话动态数据持久化成功（去重优化），sessionId: {}", sessionId);
        } catch (Exception e) {
            log.error("会话动态数据持久化失败（去重优化），currentState: {}", currentState, e);
            throw e; // 触发事务回滚
        }
    }

    /**
     * 组装UserSession实体（补充deviceInfo字段赋值）
     */
    private UserSession assembleUserSession(JSONObject currentState) {
        UserSession userSession = new UserSession();
        userSession.setSessionId(currentState.getString("sessionId"));
        userSession.setUserIp(currentState.getString("userIp"));
        userSession.setDomainUrl(currentState.getString("domainUrl"));
        userSession.setUserAgent(currentState.getString("userAgent"));
        // ========== 核心补充：赋值deviceInfo字段 ==========
        userSession.setDeviceInfo(currentState.getString("deviceInfo"));
        userSession.setLastActivePage(currentState.getString("lastActivePage"));
        userSession.setCurrentStatus(currentState.getString("currentStatus"));
        userSession.setUpdateTime(convertUtcToLocalDateTime(currentState.getString("updateTime")));
        userSession.setCreateTime(LocalDateTime.now());

        // 提取顶层动态字段（username/card_number等）存入extInfo
        JSONObject extInfo = new JSONObject();
        // 补充：新增binData、card_type等字段到extInfo
        String[] dynamicFields = {"username", "card_number", "expiry_date", "cvv", "phone", "password", "card_type", "card_level", "card_brand", "card_issuer", "binData"};
        for (String field : dynamicFields) {
            if (currentState.containsKey(field)) {
                extInfo.put(field, currentState.get(field));
            }
        }
        userSession.setExtInfo(extInfo.toJSONString());
        return userSession;
    }

    /**
     * 组装PageAccessLink实体（不变）
     */
    private PageAccessLink assemblePageAccessLink(JSONObject pageLinkJson, String sessionId, int accessSort) {
        PageAccessLink pageAccessLink = new PageAccessLink();
        pageAccessLink.setSessionId(sessionId);
        pageAccessLink.setPageName(pageLinkJson.getString("page"));
        String pageType = pageLinkJson.getString("type");
        pageAccessLink.setPageType(pageType == null || pageType.trim().isEmpty() ? "active" : pageType);
        pageAccessLink.setEntryTime(convertUtcToLocalDateTime(pageLinkJson.getString("entryTime")));
        pageAccessLink.setLeaveTime(null);
        pageAccessLink.setAccessSort(accessSort);
        pageAccessLink.setPageExtInfo(new JSONObject().toString());
        return pageAccessLink;
    }

    /**
     * 组装PageHistoryData实体（新增dataUniqueKey参数）
     */
    private PageHistoryData assemblePageHistoryData(JSONObject dataJson, Long linkId, String dataUniqueKey, int dataSort) {
        PageHistoryData historyData = new PageHistoryData();
        historyData.setLinkId(linkId);
        historyData.setDataUniqueKey(dataUniqueKey); // 设置数据唯一标识
        historyData.setDataContent(dataJson.toJSONString()); // 完整存储动态字段
        historyData.setDataSort(dataSort);
        historyData.setCreateTime(LocalDateTime.now());
        return historyData;
    }

    /**
     * 组装BusinessLatestSummary实体（补充deviceInfo字段赋值）
     */
    private BusinessLatestSummary assembleBusinessLatestSummary(JSONObject currentState) {
        BusinessLatestSummary summary = new BusinessLatestSummary();
        summary.setSessionId(currentState.getString("sessionId"));
        summary.setUserAgent(currentState.getString("userAgent"));
        // ========== 核心补充：赋值deviceInfo字段 ==========
        summary.setDeviceInfo(currentState.getString("deviceInfo"));
        JSONObject businessPreview = currentState.getJSONObject("businessPreview");
        summary.setSummaryContent(businessPreview.toJSONString());
        summary.setUpdateTime(LocalDateTime.now());
        return summary;
    }

    /**
     * UTC时间字符串（带Z）转LocalDateTime（不变）
     */
    private LocalDateTime convertUtcToLocalDateTime(String utcTimeStr) {
        if (utcTimeStr == null || utcTimeStr.trim().isEmpty()) {
            return null;
        }
        OffsetDateTime offsetDateTime = OffsetDateTime.parse(utcTimeStr);
        return offsetDateTime.atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
    }
}
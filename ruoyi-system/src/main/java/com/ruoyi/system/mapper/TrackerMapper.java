package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.BusinessLatestSummary;
import com.ruoyi.system.domain.PageAccessLink;
import com.ruoyi.system.domain.PageHistoryData;
import com.ruoyi.system.domain.UserSession;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface TrackerMapper {

    /**
     * UPSERT用户会话（存在则更新，不存在则插入）
     */
    void upsertUserSession(UserSession userSession);

    /**
     * 根据会话ID查询已存在的页面名称列表
     */
    List<String> getExistPageNamesBySessionId(@Param("sessionId") String sessionId);

    /**
     * 根据会话ID查询最大访问顺序
     */
    Integer getMaxAccessSortBySessionId(@Param("sessionId") String sessionId);

    /**
     * 批量插入页面访问链路
     */
    void batchInsertPageAccessLink(List<PageAccessLink> pageAccessLinkList);

    /**
     * 根据会话ID和页面名称列表查询页面名称与链路ID的映射
     */
    List<Map<String, Object>> getPageName2LinkId(@Param("sessionId") String sessionId, @Param("pageNames") List<String> pageNames);

    /**
     * 根据页面链路ID查询已存在的数据唯一标识列表
     */
    List<String> getExistDataUniqueKeysByLinkId(@Param("linkId") Long linkId);

    /**
     * 根据页面链路ID查询最大数据顺序
     */
    Integer getMaxDataSortByLinkId(@Param("linkId") Long linkId);

    /**
     * 批量插入页面历史数据
     */
    void batchInsertPageHistoryData(List<PageHistoryData> pageHistoryDataList);

    /**
     * UPSERT最新业务汇总（存在则更新，不存在则插入）
     */
    void upsertBusinessLatestSummary(BusinessLatestSummary businessLatestSummary);
}
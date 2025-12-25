package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.BusinessLatestSummary;
import com.ruoyi.system.domain.PageAccessLink;
import com.ruoyi.system.domain.PageHistoryData;
import com.ruoyi.system.domain.UserSession;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 会话&页面动态数据持久化Mapper接口（去重优化）
 */
public interface TrackerMapper {

    // ====================== 会话主表操作 ======================
    int upsertUserSession(UserSession userSession);

    // ====================== 页面链路表操作 ======================
    List<String> getExistPageNamesBySessionId(@Param("sessionId") String sessionId);
    Integer getMaxAccessSortBySessionId(@Param("sessionId") String sessionId);
    int batchInsertPageAccessLink(@Param("list") List<PageAccessLink> pageAccessLinkList);
    List<Map<String, Object>> getPageName2LinkId(@Param("sessionId") String sessionId, @Param("pageNames") List<String> pageNames);

    // ====================== 页面历史数据操作（新增去重相关） ======================
    /**
     * 根据页面链路ID查询已有数据的唯一标识列表（用于去重）
     */
    List<String> getExistDataUniqueKeysByLinkId(@Param("linkId") Long linkId);
    Integer getMaxDataSortByLinkId(@Param("linkId") Long linkId);
    int batchInsertPageHistoryData(@Param("list") List<PageHistoryData> pageHistoryDataList);

    // ====================== 最新业务汇总操作 ======================
    int upsertBusinessLatestSummary(BusinessLatestSummary businessLatestSummary);
}